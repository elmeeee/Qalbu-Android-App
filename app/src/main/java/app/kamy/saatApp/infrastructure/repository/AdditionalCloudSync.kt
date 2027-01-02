package app.kamy.saatApp.infrastructure.repository

import android.content.Context
import android.content.SharedPreferences
import app.kamy.saatApp.features.personaljourney.PersonalJourneyStore
import app.kamy.saatApp.features.personaljourney.WomenGuideChecklistStore
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.google.firebase.firestore.Source
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton
import dagger.hilt.android.qualifiers.ApplicationContext

/**
 * Syncs user-created data not covered by the typed Quran/worship sync.
 * Each section has its own revision. Concurrent edits are never silently overwritten.
 */
@Singleton
class AdditionalCloudSync @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    val sections = setOf(
        "saat_fidyah_store", "saat_ramadan", "saat_ten_last_nights",
        "hajj_checklist_prefs", "saat_ramadan_countdown", "saat_prayer_tracker_prefs",
        "saat_local_reading", "saat_quick_access_prefs", "kimi_preferences", "saat_dhikr",
        "personal_journey_private", "women_guide_checklist_private", "saat_faraidh_scenarios"
    )
    private val ephemeralKeys = setOf(
        "reminderPermissionOffered",
        "countdown_last_shown_date",
        "last_read_ts_3d",
        "reminder_3d_sent",
        "last_read_ts_7d",
        "reminder_7d_sent",
        "last_notif_date"
    )
    private val sensitive = setOf("personal_journey_private", "women_guide_checklist_private", "saat_faraidh_scenarios")
    private val accountStores = sections + setOf(
        "quran_last_read_reminder_prefs",
        "saat_quran_personal", "saat_prayer_tracker", "saat_encyclopedia_reading"
    )
    private val meta = context.getSharedPreferences("saat_additional_sync_meta", Context.MODE_PRIVATE)
    private val syncMutex = Mutex()
    private fun prefs(name: String) = context.getSharedPreferences(name, Context.MODE_PRIVATE)
    private fun accountKey(uid: String) = MessageDigest.getInstance("SHA-256")
        .digest(uid.toByteArray()).joinToString("") { "%02x".format(it) }

    fun isSensitiveEnabled(uid: String) = meta.getBoolean("consent_${accountKey(uid)}", false)

    /** Keep a private local copy when switching accounts, including unsynced edits. */
    @Synchronized
    fun prepareAccount(uid: String?) {
        val previous = meta.getString("owner", null)
        val next = uid?.let(::accountKey)
        if (previous == next) return
        if (previous == null && next != null && !meta.getBoolean("has_owned_data", false)) {
            meta.edit().putString("owner", next).putBoolean("has_owned_data", true).commit()
            return
        }
        if (previous != null) {
            val editor = meta.edit()
            accountStores.forEach { section -> editor.putString("stash_${previous}_$section", encode(prefs(section), enforceLimit = false)) }
            check(editor.commit())
        }
        accountStores.forEach { section ->
            val saved = next?.let { meta.getString("stash_${it}_$section", null) }
            if (saved == null) prefs(section).edit().clear().commit()
            else restore(section, saved)
        }
        PersonalJourneyStore.from(context).reloadFromStorage()
        WomenGuideChecklistStore.from(context).reloadFromStorage()
        meta.edit().putString("owner", next).apply()
    }

    suspend fun setSensitiveEnabled(uid: String, enabled: Boolean) {
        require(auth.currentUser?.uid == uid)
        val user = firestore.collection("users").document(uid)
        val batch = firestore.batch()
        batch.set(user.collection("syncSettings").document("sensitive"), mapOf("uid" to uid, "enabled" to enabled))
        if (!enabled) {
            sensitive.forEach { batch.delete(user.collection("appBackup").document(it)) }
        }
        batch.commit().await()
        meta.edit().putBoolean("consent_${accountKey(uid)}", enabled).commit()
        if (!enabled) {
            val editor = meta.edit()
            sensitive.forEach { editor.remove("base_${accountKey(uid)}_$it") }
            editor.commit()
        }
    }

    enum class Resolution { DEVICE, CLOUD }

    suspend fun sync(uid: String, resolution: Resolution? = null) = syncMutex.withLock {
        require(auth.currentUser?.uid == uid)
        val owner = accountKey(uid)
        check(meta.getString("owner", null) == owner) { "Account data is not ready for sync." }
        if (isSensitiveEnabled(uid)) {
            val consent = firestore.collection("users").document(uid).collection("syncSettings")
                .document("sensitive").get(Source.SERVER).await().getBoolean("enabled")
            if (consent != true) meta.edit().putBoolean("consent_$owner", false).apply()
        }
        val conflicts = mutableListOf<String>()
        for (section in sections) {
            if (section in sensitive && !isSensitiveEnabled(uid)) continue
            check(auth.currentUser?.uid == uid)
            val local = encode(prefs(section))
            val key = "base_${owner}_$section"
            val base = meta.getString(key, null)
            val ref = firestore.collection("users").document(uid).collection("appBackup").document(section)
            // A transaction protects against another device writing between read and write.
            val result = firestore.runTransaction { transaction ->
                if (section in sensitive) {
                    val consent = transaction.get(firestore.collection("users").document(uid)
                        .collection("syncSettings").document("sensitive")).getBoolean("enabled")
                    check(consent == true) { "Sensitive cloud sync is disabled for this account." }
                }
                val remote = transaction.get(ref).getString("payload")
                when (BackupDecision.choose(local, remote, base, resolution)) {
                    BackupDecision.Action.PUSH -> {
                        transaction.set(ref, mapOf("uid" to uid, "payload" to local))
                        local
                    }
                    BackupDecision.Action.PULL -> remote
                    BackupDecision.Action.SAME -> local
                    BackupDecision.Action.CONFLICT -> {
                        if (section == "saat_local_reading" && remote != null) {
                            val winner = pickNewerReadingProgress(local, remote)
                            if (winner == local) {
                                transaction.set(ref, mapOf("uid" to uid, "payload" to local))
                            }
                            winner
                        } else if (section == "saat_dhikr" && base == null && remote != null) {
                            val merged = mergeDhikrFreshInstall(local, remote)
                            if (merged != remote) {
                                transaction.set(ref, mapOf("uid" to uid, "payload" to merged))
                            }
                            merged
                        } else {
                            null
                        }
                    }
                }
            }.await()
            if (result == null) {
                conflicts += section
                continue
            }
            // Do not overwrite edits made while the network request was in flight.
            if (encode(prefs(section)) != local) continue
            if (result != local) restore(section, result)
            meta.edit().putString(key, result).apply()
        }
        check(conflicts.isEmpty()) {
            "Conflicting changes in ${conflicts.size} data sections (${conflicts.joinToString()}). Both copies were retained."
        }
        Unit
    }

    fun deletionRefs(uid: String) = sections.map {
        firestore.collection("users").document(uid).collection("appBackup").document(it)
    }

    fun forgetAccount(uid: String) {
        val owner = accountKey(uid)
        val editor = meta.edit().remove("consent_$owner")
        sections.forEach { editor.remove("base_${owner}_$it") }
        accountStores.forEach { editor.remove("stash_${owner}_$it") }
        editor.commit()
    }

    @Synchronized fun eraseLocalAccount(uid: String) {
        val owner = accountKey(uid)
        if (meta.getString("owner", null) == owner) {
            accountStores.forEach { prefs(it).edit().clear().commit() }
            PersonalJourneyStore.from(context).reloadFromStorage()
            WomenGuideChecklistStore.from(context).reloadFromStorage()
            meta.edit().remove("owner").commit()
        }
        forgetAccount(uid)
    }

    private fun isEphemeralKey(key: String): Boolean =
        key.startsWith("force_") || key in ephemeralKeys

    private fun pickNewerReadingProgress(local: String, remote: String): String {
        val localUpdated = runCatching {
            JSONObject(local).optJSONObject("updated_at")?.optLong("v", 0L) ?: 0L
        }.getOrDefault(0L)
        val remoteUpdated = runCatching {
            JSONObject(remote).optJSONObject("updated_at")?.optLong("v", 0L) ?: 0L
        }.getOrDefault(0L)
        return if (localUpdated >= remoteUpdated) local else remote
    }

    private fun mergeDhikrFreshInstall(local: String, remote: String): String = runCatching {
        val localObj = JSONObject(local)
        val remoteObj = JSONObject(remote)
        val merged = JSONObject(remoteObj.toString())
        val keys = localObj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            val localEntry = localObj.getJSONObject(key)
            if (!merged.has(key)) {
                merged.put(key, localEntry)
            } else if ((key.startsWith("count_") || key.startsWith("total_") || key.startsWith("daily_")) &&
                localEntry.optString("t") == "i"
            ) {
                val remoteVal = merged.getJSONObject(key).optInt("v", 0)
                val localVal = localEntry.optInt("v", 0)
                if (localVal > remoteVal) {
                    merged.put(key, localEntry)
                }
            }
        }
        merged.toString()
    }.getOrDefault(remote)

    private fun encode(prefs: SharedPreferences, enforceLimit: Boolean = true): String {
        val obj = JSONObject()
        prefs.all.toSortedMap().forEach { (key, value) ->
            if (isEphemeralKey(key)) return@forEach
            val type = when (value) {
                is String -> "s"
                is Boolean -> "b"
                is Int -> "i"
                is Long -> "l"
                is Float -> "f"
                is Set<*> -> "ss"
                else -> return@forEach
            }
            val data = if (value is Set<*>) JSONArray(value.sortedBy { it.toString() }) else value
            obj.put(key, JSONObject().put("t", type).put("v", data))
        }
        val encoded = obj.toString()
        require(!enforceLimit || encoded.toByteArray(Charsets.UTF_8).size <= 180000) { "Data section exceeds backup size limit." }
        return encoded
    }

    private fun restore(section: String, raw: String) {
        require(section in accountStores)
        val target = prefs(section)
        val preserved = target.all.filterKeys(::isEphemeralKey)
        val obj = JSONObject(raw)
        val editor = target.edit().clear()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (isEphemeralKey(key)) continue
            val entry = obj.getJSONObject(key)
            when (entry.getString("t")) {
                "s" -> editor.putString(key, entry.getString("v"))
                "b" -> editor.putBoolean(key, entry.getBoolean("v"))
                "i" -> editor.putInt(key, entry.getInt("v"))
                "l" -> editor.putLong(key, entry.getLong("v"))
                "f" -> editor.putFloat(key, entry.getDouble("v").toFloat())
                "ss" -> {
                    val array = entry.getJSONArray("v")
                    editor.putStringSet(key, (0 until array.length()).map { array.getString(it) }.toSet())
                }
            }
        }
        preserved.forEach { (key, value) ->
            when (value) {
                is String -> editor.putString(key, value)
                is Boolean -> editor.putBoolean(key, value)
                is Int -> editor.putInt(key, value)
                is Long -> editor.putLong(key, value)
                is Float -> editor.putFloat(key, value)
                is Set<*> -> editor.putStringSet(key, value.filterIsInstance<String>().toSet())
            }
        }
        check(editor.commit())
        if (section == "personal_journey_private") PersonalJourneyStore.from(context).reloadFromStorage()
        if (section == "women_guide_checklist_private") WomenGuideChecklistStore.from(context).reloadFromStorage()
    }
}

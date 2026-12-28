package app.kamy.saatApp.premium

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class SyncDevice(val id: String, val registeredAt: Long, val current: Boolean)

class SyncDeviceLimitException(message: String) : Exception(message)

/**
 * Best-effort registration for the existing client-only Firestore sync.
 * A client cannot prove its RevenueCat entitlement to Firestore rules.
 */
object SyncDevices {
    @Synchronized
    fun deviceId(context: Context): String {
        val file = File(context.noBackupFilesDir, "sync-install-id")
        return runCatching { file.readText().trim() }.getOrNull()?.takeIf { it.isNotEmpty() }
            ?: UUID.randomUUID().toString().also { file.writeText(it) }
    }

    private fun ref(uid: String) = FirebaseFirestore.getInstance()
        .collection("users").document(uid).collection("devices").document("sync")

    suspend fun ensure(context: Context, uid: String) = withContext(Dispatchers.IO) {
        // Leave existing sync untouched until subscriptions have been configured.
        if (!PremiumAccess.state.value.configured) return@withContext
        require(FirebaseAuth.getInstance().currentUser?.uid == uid)
        val identity = withTimeoutOrNull(15_000L) {
            PremiumAccess.state.first { it.userId == uid && (it.ready || it.error) }
        }
        check(identity?.ready == true) { context.getString(app.kamy.saatApp.R.string.premium_unavailable) }
        val id = deviceId(context)
        val limit = if (PremiumAccess.isActive()) 3 else 1
        val doc = ref(uid)
        val accepted = FirebaseFirestore.getInstance().runTransaction { tx ->
            val snap = tx.get(doc)
            val slots = (snap.get("slots") as? Map<*, *>).orEmpty()
                .entries.mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? Number)?.toLong()?.let { key to it } } }
                .toMap().toMutableMap()
            val allowed = slots.entries.sortedWith(compareBy({ it.value }, { it.key })).take(limit).map { it.key }
            if (id !in slots && slots.size >= limit || id in slots && id !in allowed) return@runTransaction false
            if (id !in slots) {
                slots[id] = System.currentTimeMillis()
                tx.set(doc, mapOf("uid" to uid, "slots" to slots))
            }
            true
        }.await()
        if (!accepted) throw SyncDeviceLimitException(context.getString(app.kamy.saatApp.R.string.premium_device_limit))
        Unit
    }

    suspend fun list(context: Context, uid: String): List<SyncDevice> {
        val id = deviceId(context)
        return (ref(uid).get().await().get("slots") as? Map<*, *>).orEmpty().entries.mapNotNull { (k, v) ->
            (k as? String)?.let { key -> (v as? Number)?.toLong()?.let { SyncDevice(key, it, key == id) } }
        }.sortedBy { it.registeredAt }
    }

    suspend fun remove(uid: String, id: String) {
        val doc = ref(uid)
        FirebaseFirestore.getInstance().runTransaction { tx ->
            val slots = (tx.get(doc).get("slots") as? Map<*, *>).orEmpty()
                .entries.mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? Number)?.toLong()?.let { key to it } } }
                .toMap().toMutableMap()
            slots.remove(id)
            tx.set(doc, mapOf("uid" to uid, "slots" to slots))
            true
        }.await()
    }
}

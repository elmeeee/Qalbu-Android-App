package app.kamy.saatApp.premium

import android.app.Activity
import app.kamy.saatApp.BuildConfig
import com.google.firebase.auth.FirebaseAuth
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.PurchasesTransactionException
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.awaitCustomerInfo
import com.revenuecat.purchases.awaitLogIn
import com.revenuecat.purchases.awaitLogOut
import com.revenuecat.purchases.awaitOfferings
import com.revenuecat.purchases.awaitPurchase
import com.revenuecat.purchases.awaitRestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PremiumState(
    val configured: Boolean = false,
    val userId: String? = null,
    val ready: Boolean = false,
    val active: Boolean = false,
    val packages: List<Package> = emptyList(),
    val busy: Boolean = false,
    val error: Boolean = false
)

/** Firebase owns identity. RevenueCat owns subscription state. No entitlement is read from Firestore. */
object PremiumAccess {
    const val ENTITLEMENT = "sāatnya_pro"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val identities = Channel<String?>(Channel.CONFLATED)
    private val mutable = MutableStateFlow(PremiumState())
    val state = mutable.asStateFlow()
    private var started = false

    fun start(application: android.app.Application) {
        if (started) return
        started = true
        val key = BuildConfig.REVENUECAT_GOOGLE_KEY.trim()
        if (!key.startsWith("goog_") && !key.startsWith("test_")) return
        val auth = FirebaseAuth.getInstance()
        if (runCatching { Purchases.configure(PurchasesConfiguration.Builder(application, key).build()) }.isFailure) return
        mutable.value = PremiumState(configured = true)
        Purchases.sharedInstance.updatedCustomerInfoListener = object : UpdatedCustomerInfoListener {
            override fun onReceived(customerInfo: CustomerInfo) {
                val uid = auth.currentUser?.uid
                if (uid != null && Purchases.sharedInstance.appUserID == uid && mutable.value.userId == uid && mutable.value.ready) {
                    mutable.value = mutable.value.copy(active = customerInfo.entitlements[ENTITLEMENT]?.isActive == true)
                }
            }
        }
        scope.launch {
            for (uid in identities) {
                mutable.value = PremiumState(configured = true, userId = uid, busy = uid != null)
                try {
                    val sdk = Purchases.sharedInstance
                    val info = if (uid == null) {
                        if (!sdk.isAnonymous) sdk.awaitLogOut()
                        null
                    } else {
                        val customer = if (sdk.appUserID != uid) sdk.awaitLogIn(uid).customerInfo else sdk.awaitCustomerInfo()
                        customer
                    }
                    if (auth.currentUser?.uid == uid) {
                        mutable.value = PremiumState(
                            configured = true, userId = uid, ready = uid != null,
                            active = uid != null && info?.entitlements?.get(ENTITLEMENT)?.isActive == true
                        )
                    }
                } catch (_: Exception) {
                    if (auth.currentUser?.uid == uid) {
                        mutable.value = PremiumState(configured = true, userId = uid, error = true)
                    }
                }
            }
        }
        auth.addAuthStateListener {
            val uid = it.currentUser?.uid
            // Immediately revoke the previous account's UI access while identity changes.
            if (mutable.value.userId != uid) mutable.value = PremiumState(configured = true, userId = uid)
            identities.trySend(uid)
        }
    }

    fun refresh() = scope.launch {
        val uid = mutable.value.userId ?: return@launch
        if (!mutable.value.ready) {
            identities.trySend(uid)
            return@launch
        }
        mutable.value = mutable.value.copy(busy = true, error = false)
        try {
            val info = Purchases.sharedInstance.awaitCustomerInfo()
            val packages = Purchases.sharedInstance.awaitOfferings().current?.availablePackages.orEmpty()
            if (isCurrent(uid)) mutable.value = mutable.value.copy(
                active = info.entitlements[ENTITLEMENT]?.isActive == true,
                packages = packages, busy = false, error = packages.isEmpty()
            )
        } catch (_: Exception) {
            if (isCurrent(uid)) mutable.value = mutable.value.copy(busy = false, error = true)
        }
    }

    fun purchase(activity: Activity, pkg: Package) = scope.launch {
        val uid = mutable.value.userId ?: return@launch
        if (!mutable.value.ready || mutable.value.busy || !isCurrent(uid)) return@launch
        mutable.value = mutable.value.copy(busy = true, error = false)
        try {
            val info = Purchases.sharedInstance.awaitPurchase(PurchaseParams.Builder(activity, pkg).build()).customerInfo
            if (isCurrent(uid)) mutable.value = mutable.value.copy(active = info.entitlements[ENTITLEMENT]?.isActive == true, busy = false)
        } catch (e: PurchasesTransactionException) {
            if (isCurrent(uid)) mutable.value = mutable.value.copy(busy = false, error = !e.userCancelled)
        } catch (_: Exception) {
            if (isCurrent(uid)) mutable.value = mutable.value.copy(busy = false, error = true)
        }
    }

    fun restore() = scope.launch {
        val uid = mutable.value.userId ?: return@launch
        if (!mutable.value.ready || mutable.value.busy || !isCurrent(uid)) return@launch
        mutable.value = mutable.value.copy(busy = true, error = false)
        try {
            val info = Purchases.sharedInstance.awaitRestore()
            if (isCurrent(uid)) mutable.value = mutable.value.copy(active = info.entitlements[ENTITLEMENT]?.isActive == true, busy = false)
        } catch (_: Exception) {
            if (isCurrent(uid)) mutable.value = mutable.value.copy(busy = false, error = true)
        }
    }

    /** Apply the result returned by RevenueCat UI only to the same signed-in account. */
    fun onPaywallCustomerInfo(uid: String?, info: CustomerInfo): Boolean? {
        if (uid == null || !isCurrent(uid) || !mutable.value.ready ||
            Purchases.sharedInstance.appUserID != uid) return null
        val active = info.entitlements[ENTITLEMENT]?.isActive == true
        if (BuildConfig.DEBUG) {
            android.util.Log.d("SaatPremium", "Paywall result: $ENTITLEMENT active=$active")
        }
        mutable.value = mutable.value.copy(active = active, busy = false)
        return active
    }

    fun isActive(): Boolean = mutable.value.ready && mutable.value.active &&
        mutable.value.userId == FirebaseAuth.getInstance().currentUser?.uid

    /** Safe accessor for support/email display; falls back to Firebase UID when RC isn't configured. */
    fun currentAppUserId(fallbackUid: String? = null): String? {
        if (mutable.value.configured) {
            runCatching { Purchases.sharedInstance.appUserID }.getOrNull()
                ?.takeIf { it.isNotBlank() }
                ?.let { return it }
        }
        return mutable.value.userId ?: fallbackUid ?: FirebaseAuth.getInstance().currentUser?.uid
    }

    private fun isCurrent(uid: String) = mutable.value.userId == uid &&
        FirebaseAuth.getInstance().currentUser?.uid == uid
}

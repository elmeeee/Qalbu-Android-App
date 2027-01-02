package app.kamy.saatApp.infrastructure.notifications

import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

data class AdhanReliabilityStatus(
    val notificationsEnabled: Boolean,
    val ringChannelBlocked: Boolean,
    val canScheduleExactAlarms: Boolean,
    val canUseFullScreenIntent: Boolean,
    val ignoringBatteryOptimizations: Boolean,
    val recentlyHeldBack: Boolean
) {
    val issueCount: Int
        get() = listOf(
            !notificationsEnabled,
            ringChannelBlocked,
            !canScheduleExactAlarms,
            !canUseFullScreenIntent,
            !ignoringBatteryOptimizations,
            recentlyHeldBack
        ).count { it }

    val hasIssues: Boolean
        get() = issueCount > 0
}

object AdhanReliabilityChecker {

    fun isRingChannelBlocked(context: Context): Boolean {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            ?: return false
        val channel = manager.getNotificationChannel(NotificationChannels.ADHAN_PLAYBACK) ?: return false
        return channel.importance == NotificationManager.IMPORTANCE_NONE
    }

    fun check(context: Context): AdhanReliabilityStatus {
        val appContext = context.applicationContext
        val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val powerManager = appContext.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val notificationsEnabled = NotificationManagerCompat.from(appContext).areNotificationsEnabled()
        val ringChannelBlocked = isRingChannelBlocked(appContext)
        val canScheduleExact = ExactAlarmScheduler.canScheduleExactAlarms(appContext)
        val canUseFullScreen = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            notificationManager?.canUseFullScreenIntent() ?: true
        } else {
            true
        }
        val ignoringBattery = powerManager?.isIgnoringBatteryOptimizations(appContext.packageName) ?: true
        val recentlyHeldBack = AdhanAlarmLog.isRecentlyHeldBack(appContext)

        return AdhanReliabilityStatus(
            notificationsEnabled = notificationsEnabled,
            ringChannelBlocked = ringChannelBlocked,
            canScheduleExactAlarms = canScheduleExact,
            canUseFullScreenIntent = canUseFullScreen,
            ignoringBatteryOptimizations = ignoringBattery,
            recentlyHeldBack = recentlyHeldBack
        )
    }

    fun batteryOptimizationIntent(context: Context): Intent =
        Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
            data = Uri.parse("package:${context.packageName}")
        }

    fun appNotificationSettingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
        }

    fun adhanChannelSettingsIntent(context: Context): Intent =
        Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            putExtra(Settings.EXTRA_CHANNEL_ID, NotificationChannels.ADHAN_PLAYBACK)
        }

    fun fullScreenIntentSettingsIntent(context: Context): Intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Intent(Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        } else {
            appNotificationSettingsIntent(context)
        }

    fun exactAlarmSettingsIntent(context: Context): Intent =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
        } else {
            appDetailsIntent(context)
        }

    fun oemAutoStartIntent(context: Context): Intent {
        val candidates = listOf(
            ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity"),
            ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity"),
            ComponentName("com.oplus.safecenter", "com.oplus.safecenter.startupapp.StartupAppListActivity"),
            ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity"),
            ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity"),
            ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity"),
            ComponentName("com.samsung.android.lool", "com.samsung.android.sm.battery.ui.BatteryActivity")
        )
        val pm = context.packageManager
        for (component in candidates) {
            val intent = Intent().setComponent(component)
            if (pm.resolveActivity(intent, 0) != null) {
                return intent
            }
        }
        return appDetailsIntent(context)
    }

    private fun appDetailsIntent(context: Context): Intent =
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:${context.packageName}")
        }
}

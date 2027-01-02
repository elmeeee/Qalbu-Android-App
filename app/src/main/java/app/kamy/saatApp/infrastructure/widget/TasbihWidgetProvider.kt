package app.kamy.saatApp.infrastructure.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.RemoteViews
import app.kamy.saatApp.MainActivity
import app.kamy.saatApp.R
import app.kamy.saatApp.infrastructure.preferences.DhikrStore

class TasbihWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        update(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_TAP -> {
                val presetId = intent.getStringExtra(EXTRA_PRESET_ID) ?: DhikrStore.presets.first().id
                WidgetTapQueue.enqueueDhikrTap(context, presetId)
                WidgetTapQueue.reconcileIntoStores(context)
                update(context)
            }
            ACTION_NEXT_PRESET -> {
                val currentId = WidgetTapQueue.read(context).selectedDhikrId ?: DhikrStore.presets.first().id
                val presets = DhikrStore.presets
                val currentIdx = presets.indexOfFirst { it.id == currentId }.coerceAtLeast(0)
                val nextPreset = presets[(currentIdx + 1) % presets.size]
                WidgetTapQueue.selectDhikr(context, nextPreset.id)
                update(context)
            }
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetCoordinator.onWidgetsEnabled(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetCoordinator.onWidgetsDisabled(context)
    }

    companion object {
        const val ACTION_TAP = "app.kamy.saatApp.widget.ACTION_TASBIH_TAP"
        const val ACTION_NEXT_PRESET = "app.kamy.saatApp.widget.ACTION_TASBIH_NEXT"
        const val EXTRA_PRESET_ID = "preset_id"

        fun update(context: Context) {
            val app = context.applicationContext
            val manager = AppWidgetManager.getInstance(app)
            val ids = manager.getAppWidgetIds(ComponentName(app, TasbihWidgetProvider::class.java))
            if (ids.isEmpty()) return

            val selectedId = WidgetTapQueue.read(app).selectedDhikrId ?: DhikrStore.presets.first().id
            val preset = DhikrStore.presets.firstOrNull { it.id == selectedId } ?: DhikrStore.presets.first()
            val count = DhikrStore.sessionCount(app, preset.id)
            val label = when (preset.id) {
                "subhanallah" -> "Subhanallah"
                "alhamdulillah" -> "Alhamdulillah"
                "allahuakbar" -> "Allahu Akbar"
                "istighfar" -> "Astaghfirullah"
                "salawat" -> "Shalawat"
                else -> preset.id
            }

            val openApp = PendingIntent.getActivity(
                app,
                402,
                Intent(app, MainActivity::class.java).apply {
                    data = Uri.parse("saat://dhikr")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                },
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            ids.forEach { widgetId ->
                val tapPending = PendingIntent.getBroadcast(
                    app,
                    widgetId,
                    Intent(app, TasbihWidgetProvider::class.java).apply {
                        action = ACTION_TAP
                        putExtra(EXTRA_PRESET_ID, preset.id)
                        data = Uri.parse("saat://widget-tasbih-tap/$widgetId")
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val nextPending = PendingIntent.getBroadcast(
                    app,
                    widgetId + 10_000,
                    Intent(app, TasbihWidgetProvider::class.java).apply {
                        action = ACTION_NEXT_PRESET
                        data = Uri.parse("saat://widget-tasbih-next/$widgetId")
                    },
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val views = RemoteViews(app.packageName, R.layout.widget_tasbih).apply {
                    setTextViewText(R.id.widget_tasbih_label, label)
                    setTextViewText(R.id.widget_tasbih_count, "$count / ${preset.target}")
                    setOnClickPendingIntent(R.id.widget_tasbih_tap_area, tapPending)
                    setOnClickPendingIntent(R.id.widget_tasbih_next, nextPending)
                    setOnClickPendingIntent(R.id.widget_tasbih_label, openApp)
                }
                manager.updateAppWidget(widgetId, views)
            }
        }
    }
}

package com.example.oilchangenotice

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import java.time.LocalDate

/**
 * 1x1 Home Screen Widget Provider to check if today is oil change day.
 * - If oil change day: displays water drop icon with red cancel/stop mark (ic_widget_oil_filter_due).
 * - If not oil change day: displays silver strainer icon (ic_widget_oil_filter_ok).
 */
class OilFilterWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_UPDATE_WIDGET) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val componentName = ComponentName(context, OilFilterWidgetProvider::class.java)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(componentName)
            onUpdate(context, appWidgetManager, appWidgetIds)
        }
    }

    companion object {
        const val ACTION_UPDATE_WIDGET = "com.example.oilchangenotice.ACTION_UPDATE_WIDGET"

        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val baseDate = OilFilterUtils.loadBaseDate(context)
            val today = LocalDate.now()
            val isOilChangeDay = OilFilterUtils.isOilFilterDay(today, baseDate)

            val views = RemoteViews(context.packageName, R.layout.widget_oil_filter)

            if (isOilChangeDay) {
                // Oil Change Day: Water drop with Red Cancel Mark (stop sign)
                views.setImageViewResource(R.id.widget_icon, R.drawable.ic_widget_oil_filter_due)
                views.setTextViewText(R.id.widget_status_text, "DUE TODAY!")
                views.setTextColor(R.id.widget_status_text, android.graphics.Color.parseColor("#D32F2F"))
            } else {
                // Not Oil Change Day: Silver Strainer Icon
                views.setImageViewResource(R.id.widget_icon, R.drawable.ic_widget_oil_filter_ok)
                views.setTextViewText(R.id.widget_status_text, "OIL OK")
                views.setTextColor(R.id.widget_status_text, android.graphics.Color.parseColor("#388E3C"))
            }

            // Click pending intent to open MainActivity
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun sendUpdateBroadcast(context: Context) {
            val intent = Intent(context, OilFilterWidgetProvider::class.java).apply {
                action = ACTION_UPDATE_WIDGET
            }
            context.sendBroadcast(intent)
        }
    }
}

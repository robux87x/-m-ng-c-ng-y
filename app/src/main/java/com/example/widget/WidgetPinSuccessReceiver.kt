package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.model.WidgetPreferences

class WidgetPinSuccessReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_PIN_SUCCESS) return

        val appWidgetId = intent.getIntExtra(
            AppWidgetManager.EXTRA_APPWIDGET_ID,
            AppWidgetManager.INVALID_APPWIDGET_ID
        )
        val milestoneId = intent.getLongExtra(MilestoneWidgetUpdater.EXTRA_MILESTONE_ID, -1L)
        val styleName = intent.getStringExtra(MilestoneWidgetUpdater.EXTRA_WIDGET_STYLE)
        val style = WidgetSizeStyle.entries.firstOrNull { it.name == styleName }
            ?: WidgetSizeStyle.SMALL_2X2

        if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && milestoneId > 0L) {
            WidgetPreferences.bindWidget(context, appWidgetId, milestoneId)
            MilestoneWidgetUpdater.updateSingleWidget(context, appWidgetId, style)
        }
    }

    companion object {
        const val ACTION_PIN_SUCCESS = "com.example.ACTION_WIDGET_PIN_SUCCESS"
    }
}

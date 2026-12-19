package com.example.data.model

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.SharedPreferences
import com.example.widget.CountdownSmallWidgetProvider
import com.example.widget.CountdownWideWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Stores independent 1-to-1 mappings from home screen widget IDs (appWidgetId)
 * to milestone IDs, so every milestone can own one or more live widgets.
 */
object WidgetPreferences {
    private const val PREFS_NAME = "milestone_widget_bindings"
    private const val KEY_PREFIX = "widget_milestone_"

    private val _bindingVersion = MutableStateFlow(0L)
    val bindingVersion: StateFlow<Long> = _bindingVersion.asStateFlow()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun bindWidget(context: Context, appWidgetId: Int, milestoneId: Long) {
        prefs(context).edit().putLong("$KEY_PREFIX$appWidgetId", milestoneId).apply()
        _bindingVersion.value = System.currentTimeMillis()
    }

    fun getMilestoneIdForWidget(context: Context, appWidgetId: Int): Long? {
        val value = prefs(context).getLong("$KEY_PREFIX$appWidgetId", -1L)
        return if (value > 0L) value else null
    }

    fun removeWidget(context: Context, appWidgetId: Int) {
        prefs(context).edit().remove("$KEY_PREFIX$appWidgetId").apply()
        _bindingVersion.value = System.currentTimeMillis()
    }

    /** Returns active widget IDs on the launcher that currently show [milestoneId]. */
    fun getWidgetIdsForMilestone(context: Context, milestoneId: Long): List<Int> {
        val manager = AppWidgetManager.getInstance(context)
        val activeIds = (
            manager.getAppWidgetIds(ComponentName(context, CountdownSmallWidgetProvider::class.java)).toList() +
                manager.getAppWidgetIds(ComponentName(context, CountdownWideWidgetProvider::class.java)).toList()
            ).toSet()

        val p = prefs(context)
        return activeIds.filter { id ->
            p.getLong("$KEY_PREFIX$id", -1L) == milestoneId
        }
    }

    /** Returns a map of milestoneId -> number of active launcher widgets bound to it. */
    fun getActiveWidgetCounts(context: Context): Map<Long, Int> {
        val manager = AppWidgetManager.getInstance(context)
        val activeIds = (
            manager.getAppWidgetIds(ComponentName(context, CountdownSmallWidgetProvider::class.java)).toList() +
                manager.getAppWidgetIds(ComponentName(context, CountdownWideWidgetProvider::class.java)).toList()
            ).toSet()

        val p = prefs(context)
        val counts = mutableMapOf<Long, Int>()
        for (id in activeIds) {
            val milestoneId = p.getLong("$KEY_PREFIX$id", -1L)
            if (milestoneId > 0L) {
                counts[milestoneId] = (counts[milestoneId] ?: 0) + 1
            }
        }
        return counts
    }

    fun notifyBindingsChanged() {
        _bindingVersion.value = System.currentTimeMillis()
    }
}

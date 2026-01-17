package com.example.wellnessmate.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.wellnessmate.MainActivity
import com.example.wellnessmate.R
import com.example.wellnessmate.data.PreferencesStore

class HabitsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val prefs = PreferencesStore(context)
        val habits = prefs.getHabits()
        val completed = prefs.getCompletionForDate()
        
        val percentage = if (habits.isEmpty()) 0 else (completed.size * 100) / habits.size
        val completedCount = completed.size
        val totalCount = habits.size

        // Create an Intent to launch MainActivity when widget is clicked
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Construct the RemoteViews object
        val views = RemoteViews(context.packageName, R.layout.widget_habits)
        
        // Update widget content
        views.setTextViewText(R.id.widget_title, context.getString(R.string.app_name))
        views.setTextViewText(R.id.widget_percentage, "$percentage%")
        views.setTextViewText(R.id.widget_progress_text, "$completedCount / $totalCount habits completed")
        views.setProgressBar(R.id.widget_progress_bar, 100, percentage, false)
        
        // Set click handler
        views.setOnClickPendingIntent(R.id.widget_container, pendingIntent)

        // Instruct the widget manager to update the widget
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
    }
}

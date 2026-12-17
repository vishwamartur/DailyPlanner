package com.example.dailyplanner

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class PlannerWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { updateOne(context, manager, it) }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_TOGGLE_TASK) {
            val id = intent.getStringExtra("task_id") ?: return
            val items = PlannerStore.all(context)
            val index = items.indexOfFirst { it.id == id }
            if (index >= 0) {
                items[index] = items[index].copy(done = !items[index].done)
                PlannerStore.save(context, items)
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_TASK = "com.example.dailyplanner.ACTION_TOGGLE_TASK"
        fun refresh(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, PlannerWidgetProvider::class.java))
            ids.forEach { updateOne(context, manager, it) }
        }

        private fun updateOne(context: Context, manager: AppWidgetManager, id: Int) {
            val today = LocalDate.now()
            val items = PlannerStore.all(context)
            val todayTasks = items.filter { it.day == today.toString() && it.type == "TASK" }
            val followUps = items.filter { it.type == "FOLLOW_UP" && !it.done }
            val lines = todayTasks.take(5).joinToString("\n") {
                (if (it.done) "✓ " else "○ ") + it.title
            }.ifBlank { "No plans for today.\nTap to add a task." }
            val followText = if (followUps.isEmpty()) "Follow-ups: none" else
                "Follow-ups: " + followUps.take(2).joinToString(", ") { it.title }
            val views = RemoteViews(context.packageName, R.layout.planner_widget).apply {
                setTextViewText(R.id.widget_date, today.format(DateTimeFormatter.ofPattern("EEE, d MMM")) + " • " +
                    todayTasks.count { it.done } + "/" + todayTasks.size + " done")
                setTextViewText(R.id.widget_tasks, lines)
                setTextViewText(R.id.widget_followups, followText)
                val open = PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java),
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
                setOnClickPendingIntent(R.id.widget_root, open)
                setOnClickPendingIntent(R.id.widget_open, open)
            }
            manager.updateAppWidget(id, views)
        }
    }
}

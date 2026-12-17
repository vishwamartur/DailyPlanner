package com.example.dailyplanner

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

object PlannerStore {
    private const val PREFS = "daily_planner"
    private const val KEY = "items"
    private const val STOCK_KEY = "stock_notes"

    fun all(context: Context): MutableList<PlannerTask> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "[]") ?: "[]"
        val result = mutableListOf<PlannerTask>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                result += PlannerTask(
                    o.optString("id"), o.optString("title"), o.optString("day"),
                    o.optString("type", "TASK"), o.optBoolean("done"),
                    o.optString("priority", "NORMAL"), o.optLong("dueAt"),
                    o.optString("note")
                )
            }
        } catch (_: Exception) { }
        return result
    }

    fun save(context: Context, items: List<PlannerTask>) {
        val array = JSONArray()
        items.forEach { t ->
            array.put(JSONObject().apply {
                put("id", t.id); put("title", t.title); put("day", t.day)
                put("type", t.type); put("done", t.done); put("priority", t.priority)
                put("dueAt", t.dueAt); put("note", t.note)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, array.toString()).apply()
        PlannerWidgetProvider.refresh(context)
    }

    fun add(context: Context, title: String, day: LocalDate, type: String, priority: String, dueAt: Long, note: String) {
        val items = all(context)
        items += PlannerTask(UUID.randomUUID().toString(), title.trim(), day.toString(), type, false, priority, dueAt, note)
        save(context, items)
    }
}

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


    fun allStock(context: Context): MutableList<InventoryNote> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(STOCK_KEY, "[]") ?: "[]"
        val result = mutableListOf<InventoryNote>()
        try {
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val o = array.getJSONObject(i)
                result += InventoryNote(
                    id = o.optString("id"),
                    brand = o.optString("brand"),
                    product = o.optString("product"),
                    variant = o.optString("variant"),
                    quantityLeft = o.optString("quantityLeft"),
                    status = o.optString("status", "LOW_STOCK"),
                    orderQuantity = o.optString("orderQuantity"),
                    note = o.optString("note"),
                    updatedAt = o.optLong("updatedAt")
                )
            }
        } catch (_: Exception) { }
        return result
    }

    fun saveStock(context: Context, notes: List<InventoryNote>, syncCloud: Boolean = true) {
        val array = JSONArray()
        notes.forEach { n ->
            array.put(JSONObject().apply {
                put("id", n.id)
                put("brand", n.brand)
                put("product", n.product)
                put("variant", n.variant)
                put("quantityLeft", n.quantityLeft)
                put("status", n.status)
                put("orderQuantity", n.orderQuantity)
                put("note", n.note)
                put("updatedAt", n.updatedAt)
            })
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(STOCK_KEY, array.toString()).apply()
        if (syncCloud && com.google.firebase.FirebaseApp.getApps(context).isNotEmpty() &&
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null) {
            FirebaseCloudStore.replaceStock(notes)
        }
    }

    fun addStock(context: Context, note: InventoryNote) {
        val notes = allStock(context)
        notes.add(0, note)
        saveStock(context, notes)
    }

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

    fun save(context: Context, items: List<PlannerTask>, syncCloud: Boolean = true) {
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
        if (syncCloud && com.google.firebase.FirebaseApp.getApps(context).isNotEmpty() &&
            com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null) {
            FirebaseCloudStore.replaceTasks(items)
        }
    }

    fun add(context: Context, title: String, day: LocalDate, type: String, priority: String, dueAt: Long, note: String) {
        val items = all(context)
        items += PlannerTask(UUID.randomUUID().toString(), title.trim(), day.toString(), type, false, priority, dueAt, note)
        save(context, items)
    }
}

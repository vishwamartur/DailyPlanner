package com.example.dailyplanner

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

/**
 * UID-scoped Firestore sync for planner tasks and paint stock notes.
 * Local SharedPreferences remain the offline cache; cloud sync starts only after sign-in.
 */
object FirebaseCloudStore {
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private fun userId(): String? = FirebaseAuth.getInstance().currentUser?.uid
    private fun tasks() = db.collection("users").document(userId()!!).collection("tasks")
    private fun stock() = db.collection("users").document(userId()!!).collection("stockNotes")

    fun syncLocalData(context: Context, onComplete: (Result<Unit>) -> Unit) {
        if (userId() == null) {
            onComplete(Result.failure(IllegalStateException("A signed-in user is required for cloud sync.")))
            return
        }
        tasks().get()
            .addOnSuccessListener { taskSnapshot ->
                val cloudTasks = taskSnapshot.documents.mapNotNull { doc ->
                    val id = doc.getString("id") ?: doc.id
                    val title = doc.getString("title") ?: return@mapNotNull null
                    val day = doc.getString("day") ?: return@mapNotNull null
                    PlannerTask(
                        id = id,
                        title = title,
                        day = day,
                        type = doc.getString("type") ?: "TASK",
                        done = doc.getBoolean("done") ?: false,
                        priority = doc.getString("priority") ?: "NORMAL",
                        dueAt = doc.getLong("dueAt") ?: 0L,
                        note = doc.getString("note") ?: ""
                    )
                }
                if (cloudTasks.isEmpty()) replaceTasks(PlannerStore.all(context))
                else PlannerStore.save(context, cloudTasks, syncCloud = false)

                stock().get()
                    .addOnSuccessListener { stockSnapshot ->
                        val cloudStock = stockSnapshot.documents.mapNotNull { doc ->
                            val id = doc.getString("id") ?: doc.id
                            val product = doc.getString("product") ?: return@mapNotNull null
                            InventoryNote(
                                id = id,
                                brand = doc.getString("brand") ?: "Other",
                                product = product,
                                variant = doc.getString("variant") ?: "",
                                quantityLeft = doc.getString("quantityLeft") ?: "",
                                status = doc.getString("status") ?: "LOW_STOCK",
                                orderQuantity = doc.getString("orderQuantity") ?: "",
                                note = doc.getString("note") ?: "",
                                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
                            )
                        }
                        if (cloudStock.isEmpty()) replaceStock(PlannerStore.allStock(context))
                        else PlannerStore.saveStock(context, cloudStock, syncCloud = false)
                        onComplete(Result.success(Unit))
                    }
                    .addOnFailureListener { onComplete(Result.failure(it)) }
            }
            .addOnFailureListener { onComplete(Result.failure(it)) }
    }

    fun replaceTasks(items: List<PlannerTask>) {
        val uid = userId() ?: return
        val collection = db.collection("users").document(uid).collection("tasks")
        collection.get().addOnSuccessListener { snapshot ->
            val batch = db.batch()
            val ids = items.map { it.id }.toSet()
            snapshot.documents.filter { it.id !in ids }.forEach { batch.delete(it.reference) }
            items.forEach { item ->
                batch.set(collection.document(item.id), mapOf(
                    "id" to item.id,
                    "title" to item.title,
                    "day" to item.day,
                    "type" to item.type,
                    "done" to item.done,
                    "priority" to item.priority,
                    "dueAt" to item.dueAt,
                    "note" to item.note
                ))
            }
            batch.commit()
        }
    }

    fun replaceStock(items: List<InventoryNote>) {
        val uid = userId() ?: return
        val collection = db.collection("users").document(uid).collection("stockNotes")
        collection.get().addOnSuccessListener { snapshot ->
            val batch = db.batch()
            val ids = items.map { it.id }.toSet()
            snapshot.documents.filter { it.id !in ids }.forEach { batch.delete(it.reference) }
            items.forEach { item ->
                batch.set(collection.document(item.id), mapOf(
                    "id" to item.id,
                    "brand" to item.brand,
                    "product" to item.product,
                    "variant" to item.variant,
                    "quantityLeft" to item.quantityLeft,
                    "status" to item.status,
                    "orderQuantity" to item.orderQuantity,
                    "note" to item.note,
                    "updatedAt" to item.updatedAt
                ))
            }
            batch.commit()
        }
    }
}

package com.example.dailyplanner

data class InventoryNote(
    val id: String,
    val brand: String,
    val product: String,
    val variant: String = "",
    val quantityLeft: String = "",
    val status: String = "LOW_STOCK",
    val orderQuantity: String = "",
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isUrgent: Boolean
        get() = status == "OUT_OF_STOCK" || status == "LOW_STOCK"
}

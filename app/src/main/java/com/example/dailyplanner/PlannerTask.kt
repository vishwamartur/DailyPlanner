package com.example.dailyplanner

data class PlannerTask(
    val id: String,
    val title: String,
    val day: String, // YYYY-MM-DD
    val type: String = "TASK", // TASK or FOLLOW_UP
    val done: Boolean = false,
    val priority: String = "NORMAL",
    val dueAt: Long = 0L,
    val note: String = ""
)

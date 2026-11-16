package com.example.fokus_cuy.domain.model

data class TaskItem(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val isCompleted: Boolean = false,
    val quadrant: String = "Q1",
    val createdAt: Long = System.currentTimeMillis()
)

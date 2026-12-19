package com.example.automate

data class Notification(
    val id: String,
    val title: String,
    val message: String,
    val category: String,
    val date: String,
    val isRead: Boolean
)
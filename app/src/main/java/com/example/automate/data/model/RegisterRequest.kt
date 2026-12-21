package com.example.automate.data.model

// Nama field harus sama persis dengan RegisterDto di backend
data class RegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val phoneNumber: String
)

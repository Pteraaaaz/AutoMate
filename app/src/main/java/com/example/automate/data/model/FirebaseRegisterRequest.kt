package com.example.automate.data.model

data class FirebaseRegisterRequest(
    val name: String,
    val email: String,
    val password: String,
    val idToken: String
)
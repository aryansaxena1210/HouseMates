package com.example.androidexample.features.user.dto
data class UserLoginRequest(
    val email: String,
    val password_hash: String
)
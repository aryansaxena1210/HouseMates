package com.example.androidexample.user.dto
data class UserLoginRequest(
    val email: String,
    val password_hash: String
)
package com.example.androidexample.user.dto
data class UserSignupRequest(
    val name: String,
    val email: String,
    val password_hash: String
)
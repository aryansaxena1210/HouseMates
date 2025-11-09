package com.example.androidexample.features.user.dto

data class UserSignupRequest(
    val name: String,
    val email: String,
    val password_hash: String,
    val house_id: Long
)
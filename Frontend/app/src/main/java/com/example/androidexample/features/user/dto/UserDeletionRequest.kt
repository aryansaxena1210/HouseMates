package com.example.androidexample.features.user.dto
data class UserDeletionRequest(
    val name: String? = null,
    val email: String? = null,
    val password_hash: String? = null
)
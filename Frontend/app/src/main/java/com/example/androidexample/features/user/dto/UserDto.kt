package com.example.androidexample.features.user.dto
data class UserDto(
    val id: Long? = null,
    val name: String? = null,
    val email: String? = null,
    val password_hash: String? = null // not used client-side, ok if present
)
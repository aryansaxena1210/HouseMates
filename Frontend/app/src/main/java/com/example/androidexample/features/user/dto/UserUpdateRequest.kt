package com.example.androidexample.features.user.dto
data class UserUpdateRequest(
    val name: String? = null,
    val email: String? = null,
    val role: String? = null,
    val password_hash: String? = null,
    val paymentAmount: Double? = null,
    val paymentDueDate: String? = null,
    val paymentDone: Boolean? = null
)

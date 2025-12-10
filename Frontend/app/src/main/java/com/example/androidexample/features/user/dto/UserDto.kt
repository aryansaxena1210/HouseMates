package com.example.androidexample.features.user.dto

import com.example.androidexample.features.house.dto.HouseDto

data class UserDto(
    val id: Long? = null,
    val name: String? = null,
    val email: String? = null,
    val password_hash: String? = null,
    val house: HouseDto? = null,
    val role: String? = null,
    val paymentAmount: Double? = null,
    val paymentDueDate: String? = null,
    val paymentDone: Boolean? = null
)

package com.example.androidexample.features.house.dto

data class HouseDto(
    val id: Long? = null,
    val name: String? = null,
    val address: String? = null,
    val greek: Boolean? = null,
    val users: List<UserRef>? = null
) {
    data class UserRef(
        val id: Long?,
        val name: String?,
        val email: String?,
        val role: String?
    )
}
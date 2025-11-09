package com.example.androidexample.features.house.dto

data class HouseCreateRequest(
    val name: String,
    val address: String,
    val greek: Boolean
)
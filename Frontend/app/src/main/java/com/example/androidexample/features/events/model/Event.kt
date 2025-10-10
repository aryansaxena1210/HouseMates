package com.example.androidexample.features.events.model

import java.time.LocalDate
import java.time.LocalTime

data class Event(
    val id: String,
    val date: LocalDate,
    val title: String,
    val start: LocalTime?,
    val end: LocalTime?,
    val location: String?,
    val description: String?
)
package com.example.androidexample.events.data

import com.example.androidexample.events.data.net.*
import com.example.androidexample.events.model.Event
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class EventRepository(
    private val api: EventApi = NetworkModule.retrofit.create(EventApi::class.java)
) {
    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    suspend fun fetchAll(): List<Event> {
        val dtos = api.getAllEvents()
        return dtos.mapNotNull { dto ->
            val ldt = dto.dateTime?.let { LocalDateTime.parse(it, isoFormatter) } ?: return@mapNotNull null
            Event(
                id = (dto.id ?: 0L).toString(),
                date = ldt.toLocalDate(),
                title = dto.name ?: "(Untitled)",
                start = ldt.toLocalTime(),
                end = dto.duration?.let { ldt.plusMinutes(it.toLong()).toLocalTime() },
                location = dto.location,
                description = dto.description
            )
        }
    }

    suspend fun create(
        title: String,
        description: String?,
        location: String?,
        date: LocalDate,
        startHour: Int,
        startMinute: Int,
        durationMinutes: Int
    ): Event {
        val ldt = date.atTime(startHour, startMinute)
        val created = api.createEvent(
            EventCreateRequest(
                eventName = title,
                eventDescription = description,
                eventLocation = location,
                eventDateTime = ldt.format(isoFormatter),
                eventDuration = durationMinutes
            )
        )
        // map back to UI model
        val createdLdt = LocalDateTime.parse(created.dateTime, isoFormatter)
        return Event(
            id = (created.id ?: 0L).toString(),
            date = createdLdt.toLocalDate(),
            title = created.name ?: title,
            start = createdLdt.toLocalTime(),
            end = created.duration?.let { createdLdt.plusMinutes(it.toLong()).toLocalTime() },
            location = created.location,
            description = created.description
        )
    }
}
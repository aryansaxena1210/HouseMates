package com.example.androidexample.features.events.data

import com.example.androidexample.features.events.data.net.*
import com.example.androidexample.features.events.model.Event
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import com.example.androidexample.core.network.NetworkModule

class EventRepository(
    private val api: EventApi = NetworkModule.retrofit.create(EventApi::class.java)
) {
    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    private fun dtoToEvent(dto: EventDto): Event? {
        val ldt = dto.dateTime?.let { LocalDateTime.parse(it, isoFormatter) } ?: return null
        return Event(
            id = (dto.id ?: 0L).toString(),
            date = ldt.toLocalDate(),
            title = dto.name ?: "(Untitled)",
            start = ldt.toLocalTime(),
            end = dto.duration?.let { ldt.plusMinutes(it.toLong()).toLocalTime() },
            location = dto.location,
            description = dto.description
        )
    }

    suspend fun fetchAll(): List<Event> =
        api.getAllEvents().mapNotNull(::dtoToEvent)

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
        return dtoToEvent(created)!!
    }

    suspend fun getById(id: String): Event? =
        api.getEvent(id.toLong()).let(::dtoToEvent)

    suspend fun update(
        id: String,
        title: String,
        description: String?,
        location: String?,
        dateTime: LocalDateTime,
        durationMinutes: Int
    ): Event {
        val updated = api.updateEvent(
            id.toLong(),
            EventUpdateRequest(
                eventName = title,
                eventDescription = description,
                eventLocation = location,
                eventDateTime = dateTime.format(isoFormatter),
                eventDuration = durationMinutes
            )
        )
        return dtoToEvent(updated)!!
    }

    suspend fun delete(id: String) {
        api.deleteEvent(id.toLong())
    }
}
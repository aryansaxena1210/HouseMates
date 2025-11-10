package com.example.androidexample.core.navigation

sealed class Route(val path: String) {
    data object Events   : Route("events")
    data object Tasks    : Route("tasks")
    data object Messages : Route("messages")
    data object Profile  : Route("profile")
    data object Settings : Route("settings")

    data object Members  : Route("members")
    data object EventDetail : Route("event/{eventId}") {
        fun build(eventId: String) = "event/$eventId"
    }
}

package com.example.androidexample.nav

sealed class Route(val path: String) {
    data object Events   : Route("events")
    data object Tasks    : Route("tasks")
    data object Messages : Route("messages")
    data object Profile  : Route("profile")
    data object Settings : Route("settings")
}

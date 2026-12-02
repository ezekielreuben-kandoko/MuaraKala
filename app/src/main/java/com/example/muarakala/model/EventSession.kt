package com.example.muarakala.model

data class EventSession(
    val id: String,
    val eventId: String,
    val name: String,
    val startTime: String,
    val endTime: String
) {
    val formattedChipLabel: String
        get() = "$name • $startTime–$endTime"
}

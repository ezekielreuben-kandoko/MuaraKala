package com.example.muarakala.model

/**
 * Domain model representing a timed session slot from the PostgreSQL `event_sessions` table.
 */
data class EventSession(
    val id: String,
    val eventId: String,
    val name: String,
    val startTime: String, // Format: "HH:mm"
    val endTime: String    // Format: "HH:mm"
) {
    val formattedChipLabel: String
        get() = "$name • $startTime–$endTime"
}

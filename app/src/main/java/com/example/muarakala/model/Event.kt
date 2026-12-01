package com.example.muarakala.model

/**
 * Domain model representing an Event from the PostgreSQL `events` table,
 * including its relational `event_sessions` and `guests`.
 */
data class Event(
    val id: String,
    val name: String,
    val date: String,
    val qrCodeData: String,
    val isActive: Boolean,
    val createdAt: String = "",
    val sessions: List<EventSession> = emptyList(),
    val guests: List<Guest> = emptyList(),
    val photoCount: Int = 0
) {
    val statusBadge: String
        get() = if (isActive) "ACTIVE" else "ARCHIVED"
}

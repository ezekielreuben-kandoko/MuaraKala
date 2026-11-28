package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO mapping to the PostgreSQL `events` table:
 * (`id UUID PK`, `event_name VARCHAR`, `event_date VARCHAR`, `qr_code_token VARCHAR UNIQUE`, `status VARCHAR`, `created_at TIMESTAMP`)
 * bundled with relational `event_sessions` and `guests`.
 */
data class EventDto(
    @SerializedName("id") val id: String,
    @SerializedName("event_name") val eventName: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("qr_code_token") val qrCodeToken: String,
    @SerializedName("status") val status: String, // "ACTIVE" or "ARCHIVED"
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("sessions") val sessions: List<EventSessionDto> = emptyList(),
    @SerializedName("guests") val guests: List<GuestDto> = emptyList(),
    @SerializedName("photo_count") val photoCount: Int = 0
)

/**
 * Request body for `POST /api/events` (creates event + sessions + guest list in a single transaction)
 * and `PUT /api/events/{eventId}` (updates event details, sessions, and guest list).
 */
data class UpsertEventRequestDto(
    @SerializedName("event_name") val eventName: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("status") val status: String = "ACTIVE",
    @SerializedName("sessions") val sessions: List<EventSessionDto>,
    @SerializedName("guests") val guests: List<String>
)

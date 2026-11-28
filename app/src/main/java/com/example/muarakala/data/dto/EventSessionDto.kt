package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO mapping to the PostgreSQL `event_sessions` table:
 * (`id UUID PK`, `event_id UUID FK -> events.id ON DELETE CASCADE`, `session_name VARCHAR`, `start_time TIME`, `end_time TIME`)
 */
data class EventSessionDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("event_id") val eventId: String? = null,
    @SerializedName("session_name") val sessionName: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String
)

package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

data class EventDto(
    @SerializedName("id") val id: String,
    @SerializedName("event_name") val eventName: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("qr_code_token") val qrCodeToken: String,
    @SerializedName("status") val status: String,
    @SerializedName("created_at") val createdAt: String,
    @SerializedName("sessions") val sessions: List<EventSessionDto> = emptyList(),
    @SerializedName("guests") val guests: List<GuestDto> = emptyList(),
    @SerializedName("photo_count") val photoCount: Int = 0
)

data class UpsertEventRequestDto(
    @SerializedName("event_name") val eventName: String,
    @SerializedName("event_date") val eventDate: String,
    @SerializedName("status") val status: String = "ACTIVE",
    @SerializedName("sessions") val sessions: List<EventSessionDto>,
    @SerializedName("guests") val guests: List<String>
)

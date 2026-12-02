package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

data class EventSessionDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("event_id") val eventId: String? = null,
    @SerializedName("session_name") val sessionName: String,
    @SerializedName("start_time") val startTime: String,
    @SerializedName("end_time") val endTime: String
)

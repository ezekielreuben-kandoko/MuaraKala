package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

data class GuestDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("event_id") val eventId: String? = null,
    @SerializedName("full_name") val fullName: String
)

data class VerifyGuestRequestDto(
    @SerializedName("full_name") val fullName: String
)

data class VerifyGuestResponseDto(
    @SerializedName("verified") val verified: Boolean,
    @SerializedName("guest") val guest: GuestDto? = null,
    @SerializedName("message") val message: String
)

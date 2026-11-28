package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO mapping to the PostgreSQL `guests` table:
 * (`id UUID PK`, `event_id UUID FK -> events.id ON DELETE CASCADE`, `full_name VARCHAR`)
 */
data class GuestDto(
    @SerializedName("id") val id: String? = null,
    @SerializedName("event_id") val eventId: String? = null,
    @SerializedName("full_name") val fullName: String
)

/**
 * Request body for `POST /api/events/{eventId}/verify-guest`.
 */
data class VerifyGuestRequestDto(
    @SerializedName("full_name") val fullName: String
)

/**
 * Response body for `POST /api/events/{eventId}/verify-guest`.
 */
data class VerifyGuestResponseDto(
    @SerializedName("verified") val verified: Boolean,
    @SerializedName("guest") val guest: GuestDto? = null,
    @SerializedName("message") val message: String
)

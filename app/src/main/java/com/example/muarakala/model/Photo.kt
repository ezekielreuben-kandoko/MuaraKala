package com.example.muarakala.model

/**
 * Domain model representing an uploaded photo from the PostgreSQL `photos` table.
 */
data class Photo(
    val id: String,
    val eventId: String,
    val sessionId: String?,
    val guestName: String,
    val thumbUrl: String,
    val fullUrl: String,
    val createdAt: String,
    val aspectRatio: Float = 0.78f
) {
    val watermarkText: String
        get() = "MuaraKala | Taken By $guestName"
}

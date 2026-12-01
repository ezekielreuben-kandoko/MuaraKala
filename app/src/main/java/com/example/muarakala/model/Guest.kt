package com.example.muarakala.model

/**
 * Domain model representing an invited guest from the PostgreSQL `guests` table.
 */
data class Guest(
    val id: String,
    val eventId: String,
    val fullName: String
)

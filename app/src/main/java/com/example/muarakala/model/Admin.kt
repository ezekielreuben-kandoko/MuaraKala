package com.example.muarakala.model

/**
 * Domain model representing an authenticated administrator from the PostgreSQL `admins` table.
 */
data class Admin(
    val id: String,
    val email: String,
    val token: String,
    val createdAt: String
)

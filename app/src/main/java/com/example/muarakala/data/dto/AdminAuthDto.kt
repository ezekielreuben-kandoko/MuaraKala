package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Request DTO for `POST /api/admin/login` authenticating against PostgreSQL `admins` table.
 */
data class AdminLoginRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

/**
 * Response DTO returned from `POST /api/admin/login`.
 * Maps to PostgreSQL `admins` table (`id UUID PK`, `email VARCHAR UNIQUE`, `password_hash VARCHAR`, `created_at TIMESTAMP`).
 */
data class AdminLoginResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("created_at") val createdAt: String
)

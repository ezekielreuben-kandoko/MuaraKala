package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

data class AdminLoginRequestDto(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String
)

data class AdminLoginResponseDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("created_at") val createdAt: String
)

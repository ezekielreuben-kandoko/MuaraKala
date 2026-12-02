package com.example.muarakala.data.remote

import com.example.muarakala.data.dto.AdminLoginRequestDto
import com.example.muarakala.data.dto.AdminLoginResponseDto
import com.example.muarakala.data.dto.DeletePhotoResponseDto
import com.example.muarakala.data.dto.EventDto
import com.example.muarakala.data.dto.PaginatedPhotosResponseDto
import com.example.muarakala.data.dto.VerifyGuestRequestDto
import com.example.muarakala.data.dto.VerifyGuestResponseDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MuaraKalaApi {

    @POST("api/admin/login")
    suspend fun loginAdmin(
        @Body request: AdminLoginRequestDto
    ): Response<AdminLoginResponseDto>

    @GET("api/events/{qrToken}")
    suspend fun getEventByQrToken(
        @Path("qrToken") qrToken: String
    ): Response<EventDto>

    @POST("api/events/{eventId}/verify-guest")
    suspend fun verifyGuest(
        @Path("eventId") eventId: String,
        @Body request: VerifyGuestRequestDto
    ): Response<VerifyGuestResponseDto>

    @GET("api/events/{eventId}/photos")
    suspend fun getEventPhotos(
        @Path("eventId") eventId: String,
        @Query("guestName") guestName: String? = null,
        @Query("sessionId") sessionId: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 8
    ): Response<PaginatedPhotosResponseDto>

    @DELETE("api/admin/photos/{photoId}")
    suspend fun deletePhoto(
        @Path("photoId") photoId: String
    ): Response<DeletePhotoResponseDto>
}

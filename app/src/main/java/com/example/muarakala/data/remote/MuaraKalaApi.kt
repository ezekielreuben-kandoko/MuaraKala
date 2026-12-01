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

/**
 * Retrofit API contract for the 25% milestone endpoints.
 *
 * Tables:
 * 1. `admins` (`id UUID PK`, `email VARCHAR UNIQUE`, `password_hash VARCHAR`, `created_at TIMESTAMP`)
 * 2. `events` (`id UUID PK`, `event_name VARCHAR`, `event_date VARCHAR`, `qr_code_token VARCHAR UNIQUE`, `status VARCHAR`, `created_at TIMESTAMP`)
 * 3. `event_sessions` (`id UUID PK`, `event_id UUID FK -> events.id ON DELETE CASCADE`, `session_name VARCHAR`, `start_time TIME`, `end_time TIME`)
 * 4. `guests` (`id UUID PK`, `event_id UUID FK -> events.id ON DELETE CASCADE`, `full_name VARCHAR`)
 * 5. `photos` (`id UUID PK`, `event_id UUID FK -> events.id ON DELETE CASCADE`, `session_id UUID FK -> event_sessions.id NULLABLE`, `uploaded_by_guest VARCHAR`, `thumbnail_url TEXT`, `full_res_url TEXT`, `uploaded_at TIMESTAMP`)
 */
interface MuaraKalaApi {

    /**
     * Authenticates an admin against the PostgreSQL `admins` table.
     */
    @POST("api/admin/login")
    suspend fun loginAdmin(
        @Body request: AdminLoginRequestDto
    ): Response<AdminLoginResponseDto>

    /**
     * Fetches a single event by its unique `qr_code_token` (or event ID).
     */
    @GET("api/events/{qrToken}")
    suspend fun getEventByQrToken(
        @Path("qrToken") qrToken: String
    ): Response<EventDto>

    /**
     * Validates an invited guest's exact full name against the PostgreSQL `guests` table for the given event.
     */
    @POST("api/events/{eventId}/verify-guest")
    suspend fun verifyGuest(
        @Path("eventId") eventId: String,
        @Body request: VerifyGuestRequestDto
    ): Response<VerifyGuestResponseDto>

    /**
     * Queries watermarked event photos from the PostgreSQL `photos` table with optional guest name search,
     * time-based `session_id` filter, and page/limit pagination for lazy staggered grid loading.
     */
    @GET("api/events/{eventId}/photos")
    suspend fun getEventPhotos(
        @Path("eventId") eventId: String,
        @Query("guestName") guestName: String? = null,
        @Query("sessionId") sessionId: String? = null,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 8
    ): Response<PaginatedPhotosResponseDto>

    /**
     * Admin-only permanent deletion of a photo record from the PostgreSQL `photos` table.
     */
    @DELETE("api/admin/photos/{photoId}")
    suspend fun deletePhoto(
        @Path("photoId") photoId: String
    ): Response<DeletePhotoResponseDto>
}

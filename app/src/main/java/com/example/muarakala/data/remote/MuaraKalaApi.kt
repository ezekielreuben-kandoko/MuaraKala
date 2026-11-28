package com.example.muarakala.data.remote

import com.example.muarakala.data.dto.AdminLoginRequestDto
import com.example.muarakala.data.dto.AdminLoginResponseDto
import com.example.muarakala.data.dto.DeletePhotoResponseDto
import com.example.muarakala.data.dto.EventDto
import com.example.muarakala.data.dto.PaginatedPhotosResponseDto
import com.example.muarakala.data.dto.PhotoDto
import com.example.muarakala.data.dto.UpsertEventRequestDto
import com.example.muarakala.data.dto.VerifyGuestRequestDto
import com.example.muarakala.data.dto.VerifyGuestResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit API contract communicating with the PostgreSQL relational backend:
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
     * Fetches all events with their associated `event_sessions`, `guests`, and `photo_count` from PostgreSQL.
     */
    @GET("api/events")
    suspend fun getEvents(): Response<List<EventDto>>

    /**
     * Fetches a single event by its unique `qr_code_token` (or event ID).
     */
    @GET("api/events/{qrToken}")
    suspend fun getEventByQrToken(
        @Path("qrToken") qrToken: String
    ): Response<EventDto>

    /**
     * Creates a new event, its timed `event_sessions`, and its verified `guests` list in a single PostgreSQL transaction.
     */
    @POST("api/events")
    suspend fun createEvent(
        @Body request: UpsertEventRequestDto
    ): Response<EventDto>

    /**
     * Updates an existing event's details, `event_sessions`, and `guests` list in PostgreSQL.
     */
    @PUT("api/events/{eventId}")
    suspend fun updateEvent(
        @Path("eventId") eventId: String,
        @Body request: UpsertEventRequestDto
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
     * Multipart upload of watermarked high-resolution and low-resolution thumbnail images to the PostgreSQL backend,
     * automatically resolving `session_id` based on the capture timestamp against `event_sessions`.
     */
    @Multipart
    @POST("api/events/{eventId}/photos")
    suspend fun uploadPhoto(
        @Path("eventId") eventId: String,
        @Part("uploaded_by_guest") uploadedByGuest: RequestBody,
        @Part("captured_at_time") capturedAtTime: RequestBody,
        @Part thumbnail: MultipartBody.Part,
        @Part fullRes: MultipartBody.Part
    ): Response<PhotoDto>

    /**
     * Admin-only permanent deletion of a photo record from the PostgreSQL `photos` table.
     */
    @DELETE("api/admin/photos/{photoId}")
    suspend fun deletePhoto(
        @Path("photoId") photoId: String
    ): Response<DeletePhotoResponseDto>
}

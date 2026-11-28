package com.example.muarakala.data.repository

import com.example.muarakala.data.dto.AdminLoginRequestDto
import com.example.muarakala.data.dto.EventSessionDto
import com.example.muarakala.data.dto.UpsertEventRequestDto
import com.example.muarakala.data.dto.VerifyGuestRequestDto
import com.example.muarakala.data.remote.MuaraKalaApi
import com.example.muarakala.data.remote.ServiceLocator
import com.example.muarakala.model.Admin
import com.example.muarakala.model.Event
import com.example.muarakala.model.EventSession
import com.example.muarakala.model.Photo
import com.example.muarakala.util.Resource
import com.example.muarakala.util.safeApiCall
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Single Source of Truth repository wrapping all PostgreSQL REST API calls via [safeApiCall].
 */
class MuaraKalaRepository(
    private val api: MuaraKalaApi
) {

    /**
     * Paginated gallery result bundle for incremental lazy loading in `EventGalleryScreen` and `AdminGalleryScreen`.
     */
    data class PaginatedPhotos(
        val photos: List<Photo>,
        val page: Int,
        val totalCount: Int,
        val hasMore: Boolean
    )

    suspend fun loginAdmin(email: String, password: String): Resource<Admin> {
        val result = safeApiCall(
            apiCall = { api.loginAdmin(AdminLoginRequestDto(email = email, password = password)) },
            mapper = { it.toDomain() }
        )
        if (result is Resource.Success) {
            ServiceLocator.adminBearerToken = result.data.token
        }
        return result
    }

    fun logoutAdmin() {
        ServiceLocator.adminBearerToken = null
    }

    suspend fun getEvents(): Resource<List<Event>> = safeApiCall(
        apiCall = { api.getEvents() },
        mapper = { list -> list.map { it.toDomain() } }
    )

    suspend fun getEventByQrToken(qrToken: String): Resource<Event> = safeApiCall(
        apiCall = { api.getEventByQrToken(qrToken) },
        mapper = { it.toDomain() }
    )

    suspend fun createEvent(
        name: String,
        date: String,
        sessions: List<EventSession>,
        guestNames: List<String>
    ): Resource<Event> {
        val request = UpsertEventRequestDto(
            eventName = name,
            eventDate = date,
            status = "ACTIVE",
            sessions = sessions.map {
                EventSessionDto(
                    id = it.id.takeIf { id -> id.isNotBlank() },
                    sessionName = it.name,
                    startTime = it.startTime,
                    endTime = it.endTime
                )
            },
            guests = guestNames
        )
        return safeApiCall(
            apiCall = { api.createEvent(request) },
            mapper = { it.toDomain() }
        )
    }

    suspend fun updateEvent(
        eventId: String,
        name: String,
        date: String,
        isActive: Boolean,
        sessions: List<EventSession>,
        guestNames: List<String>
    ): Resource<Event> {
        val request = UpsertEventRequestDto(
            eventName = name,
            eventDate = date,
            status = if (isActive) "ACTIVE" else "ARCHIVED",
            sessions = sessions.map {
                EventSessionDto(
                    id = it.id.takeIf { id -> id.isNotBlank() },
                    eventId = eventId,
                    sessionName = it.name,
                    startTime = it.startTime,
                    endTime = it.endTime
                )
            },
            guests = guestNames
        )
        return safeApiCall(
            apiCall = { api.updateEvent(eventId, request) },
            mapper = { it.toDomain() }
        )
    }

    suspend fun verifyGuestName(eventId: String, fullName: String): Resource<String> = safeApiCall(
        apiCall = { api.verifyGuest(eventId, VerifyGuestRequestDto(fullName = fullName.trim())) },
        mapper = { response ->
            response.guest?.fullName ?: fullName.trim()
        }
    )

    suspend fun getEventPhotos(
        eventId: String,
        guestNameQuery: String? = null,
        sessionId: String? = null,
        page: Int = 1,
        limit: Int = 6
    ): Resource<PaginatedPhotos> = safeApiCall(
        apiCall = {
            api.getEventPhotos(
                eventId = eventId,
                guestName = guestNameQuery?.takeIf { it.isNotBlank() },
                sessionId = sessionId?.takeIf { it.isNotBlank() },
                page = page,
                limit = limit
            )
        },
        mapper = { dto ->
            PaginatedPhotos(
                photos = dto.photos.map { it.toDomain() },
                page = dto.page,
                totalCount = dto.totalCount,
                hasMore = dto.hasMore
            )
        }
    )

    suspend fun uploadWatermarkedPhoto(
        eventId: String,
        guestName: String,
        thumbnailFile: File,
        fullResFile: File
    ): Resource<Photo> {
        val textMediaType = "text/plain".toMediaTypeOrNull()
        val imageMediaType = "image/jpeg".toMediaTypeOrNull()

        val guestPart = guestName.toRequestBody(textMediaType)
        val timeString = SimpleDateFormat("HH:mm", Locale.US).format(Date())
        val timePart = timeString.toRequestBody(textMediaType)

        // Pass absolute path in filename so the embedded PostgreSQL bridge can also reference the local file URI directly
        val thumbPart = MultipartBody.Part.createFormData(
            "thumbnail",
            thumbnailFile.absolutePath,
            thumbnailFile.asRequestBody(imageMediaType)
        )
        val fullPart = MultipartBody.Part.createFormData(
            "full_res",
            fullResFile.absolutePath,
            fullResFile.asRequestBody(imageMediaType)
        )

        return safeApiCall(
            apiCall = {
                api.uploadPhoto(
                    eventId = eventId,
                    uploadedByGuest = guestPart,
                    capturedAtTime = timePart,
                    thumbnail = thumbPart,
                    fullRes = fullPart
                )
            },
            mapper = { dto ->
                ServiceLocator.registerUploadedLocalUri(dto.id, fullResFile.absolutePath)
                dto.toDomain()
            }
        )
    }

    suspend fun deletePhotoAsAdmin(photoId: String): Resource<String> = safeApiCall(
        apiCall = { api.deletePhoto(photoId) },
        mapper = { it.photoId }
    )
}

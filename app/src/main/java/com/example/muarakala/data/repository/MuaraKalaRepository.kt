package com.example.muarakala.data.repository

import com.example.muarakala.data.dto.AdminLoginRequestDto
import com.example.muarakala.data.dto.VerifyGuestRequestDto
import com.example.muarakala.data.remote.MuaraKalaApi
import com.example.muarakala.data.remote.ServiceLocator
import com.example.muarakala.model.Admin
import com.example.muarakala.model.Event
import com.example.muarakala.model.Photo
import com.example.muarakala.util.Resource
import com.example.muarakala.util.safeApiCall

/**
 * Single Source of Truth repository wrapping the 25% milestone REST API calls via [safeApiCall].
 */
class MuaraKalaRepository(
    private val api: MuaraKalaApi
) {

    /**
     * Paginated gallery result bundle for incremental lazy loading in `EventGalleryScreen`.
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

    suspend fun getEventByQrToken(qrToken: String): Resource<Event> = safeApiCall(
        apiCall = { api.getEventByQrToken(qrToken) },
        mapper = { it.toDomain() }
    )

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

    suspend fun deletePhotoAsAdmin(photoId: String): Resource<String> = safeApiCall(
        apiCall = { api.deletePhoto(photoId) },
        mapper = { it.photoId }
    )
}

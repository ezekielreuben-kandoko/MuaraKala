package com.example.muarakala.data.dto

import com.google.gson.annotations.SerializedName

data class PhotoDto(
    @SerializedName("id") val id: String,
    @SerializedName("event_id") val eventId: String,
    @SerializedName("session_id") val sessionId: String? = null,
    @SerializedName("uploaded_by_guest") val uploadedByGuest: String,
    @SerializedName("thumbnail_url") val thumbnailUrl: String,
    @SerializedName("full_res_url") val fullResUrl: String,
    @SerializedName("uploaded_at") val uploadedAt: String,
    @SerializedName("aspect_ratio") val aspectRatio: Float = 0.78f
)

data class PaginatedPhotosResponseDto(
    @SerializedName("photos") val photos: List<PhotoDto>,
    @SerializedName("page") val page: Int,
    @SerializedName("limit") val limit: Int,
    @SerializedName("total_count") val totalCount: Int,
    @SerializedName("has_more") val hasMore: Boolean
)

data class DeletePhotoResponseDto(
    @SerializedName("deleted") val deleted: Boolean,
    @SerializedName("photo_id") val photoId: String,
    @SerializedName("message") val message: String
)

package com.example.muarakala.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.muarakala.data.remote.ServiceLocator
import com.example.muarakala.data.repository.MuaraKalaRepository
import com.example.muarakala.model.EventSession
import com.example.muarakala.model.Photo
import com.example.muarakala.util.ImageProcessor
import com.example.muarakala.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * StateFlow ViewModel managing the 25% milestone gallery & camera preview flows:
 * - Lazy-loaded staggered gallery pagination (`page`, `limit`, `hasMore`)
 * - Guest name search bar filtering (`searchQuery`)
 * - Time-based session filter chips (`selectedSessionId` — null means "All Moments")
 * - CameraX watermark preview staging for the confirmation modal
 */
data class GalleryUiState(
    val eventId: String = "",
    val sessions: List<EventSession> = emptyList(),
    val selectedSessionId: String? = null, // null = "All Moments"
    val searchQuery: String = "",
    val photos: List<Photo> = emptyList(),
    val totalFrameCount: Int = 0,
    val currentPage: Int = 1,
    val hasMorePages: Boolean = false,
    val isInitialLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val errorMessage: String? = null,
    // Camera Preview State
    val pendingRawBitmap: Bitmap? = null,
    val pendingWatermarkedPreview: Bitmap? = null,
    // Full-screen Lightbox State
    val selectedLightboxPhoto: Photo? = null
)

class GalleryViewModel(
    private val repository: MuaraKalaRepository = ServiceLocator.repository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    private var searchDebounceJob: Job? = null
    private val pageSize = 6

    /**
     * Binds the active event and its time slots, then loads page 1 of photos.
     */
    fun bindEvent(eventId: String, sessions: List<EventSession>) {
        val current = _uiState.value
        val eventChanged = current.eventId != eventId || current.photos.isEmpty()
        _uiState.update {
            it.copy(
                eventId = eventId,
                sessions = sessions
            )
        }
        if (eventChanged) {
            refreshGallery(resetPage = true)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchDebounceJob?.cancel()
        searchDebounceJob = viewModelScope.launch {
            delay(220)
            refreshGallery(resetPage = true)
        }
    }

    /**
     * Selects a time-based session chip (`null` selects `"All Moments"`).
     */
    fun onSessionFilterSelected(sessionId: String?) {
        if (_uiState.value.selectedSessionId == sessionId) return
        _uiState.update { it.copy(selectedSessionId = sessionId) }
        refreshGallery(resetPage = true)
    }

    /**
     * Fetches page 1 of photos matching the current `searchQuery` and `selectedSessionId`.
     */
    fun refreshGallery(resetPage: Boolean = true) {
        val state = _uiState.value
        val targetPage = if (resetPage) 1 else state.currentPage

        _uiState.update {
            it.copy(
                isInitialLoading = resetPage,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            when (
                val result = repository.getEventPhotos(
                    eventId = state.eventId,
                    guestNameQuery = state.searchQuery,
                    sessionId = state.selectedSessionId,
                    page = targetPage,
                    limit = pageSize
                )
            ) {
                is Resource.Success -> {
                    val data = result.data
                    _uiState.update {
                        it.copy(
                            photos = data.photos,
                            totalFrameCount = data.totalCount,
                            currentPage = data.page,
                            hasMorePages = data.hasMore,
                            isInitialLoading = false,
                            isLoadingMore = false,
                            errorMessage = null
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            isLoadingMore = false,
                            errorMessage = result.message
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    /**
     * Incremental lazy loading triggered when the user scrolls near the bottom of `LazyVerticalStaggeredGrid`.
     */
    fun loadNextPageIfAvailable() {
        val state = _uiState.value
        if (state.isInitialLoading || state.isLoadingMore || !state.hasMorePages) return

        val nextPage = state.currentPage + 1
        _uiState.update { it.copy(isLoadingMore = true) }

        viewModelScope.launch {
            when (
                val result = repository.getEventPhotos(
                    eventId = state.eventId,
                    guestNameQuery = state.searchQuery,
                    sessionId = state.selectedSessionId,
                    page = nextPage,
                    limit = pageSize
                )
            ) {
                is Resource.Success -> {
                    val data = result.data
                    _uiState.update { current ->
                        val merged = (current.photos + data.photos).distinctBy { it.id }
                        current.copy(
                            photos = merged,
                            totalFrameCount = data.totalCount,
                            currentPage = data.page,
                            hasMorePages = data.hasMore,
                            isLoadingMore = false
                        )
                    }
                }
                is Resource.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingMore = false,
                            errorMessage = result.message
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    /**
     * Prepares a newly captured photo for the dark confirmation modal
     * with the permanent watermark `"MuaraKala | Taken By [Guest Name]"` rendered in the preview.
     */
    fun stageCapturedPhotoForConfirmation(rawBitmap: Bitmap, guestName: String) {
        val previewWatermarked = ImageProcessor.burnPermanentWatermark(rawBitmap, guestName)
        _uiState.update {
            it.copy(
                pendingRawBitmap = rawBitmap,
                pendingWatermarkedPreview = previewWatermarked
            )
        }
    }

    /**
     * Discards the temporary capture and keeps the user on the current screen.
     */
    fun discardStagedPhoto() {
        _uiState.update {
            it.copy(
                pendingRawBitmap = null,
                pendingWatermarkedPreview = null
            )
        }
    }

    fun selectPhotoForLightbox(photo: Photo) {
        _uiState.update {
            it.copy(selectedLightboxPhoto = photo)
        }
    }

    fun findPhotoById(photoId: String): Photo? {
        return _uiState.value.photos.find { it.id == photoId }
            ?: _uiState.value.selectedLightboxPhoto?.takeIf { it.id == photoId }
    }
}

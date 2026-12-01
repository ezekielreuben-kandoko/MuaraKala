package com.example.muarakala.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.example.muarakala.util.ImageProcessor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GalleryUiState(
    val pendingRawBitmap: Bitmap? = null,
    val pendingWatermarkedPreview: Bitmap? = null
)

class GalleryViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(GalleryUiState())
    val uiState: StateFlow<GalleryUiState> = _uiState.asStateFlow()

    fun stageCapturedPhotoForConfirmation(rawBitmap: Bitmap, guestName: String) {
        val watermarkedPreview = ImageProcessor.burnPermanentWatermark(rawBitmap, guestName)
        _uiState.update {
            it.copy(
                pendingRawBitmap = rawBitmap,
                pendingWatermarkedPreview = watermarkedPreview
            )
        }
    }

    fun discardStagedPhoto() {
        _uiState.update {
            it.copy(
                pendingRawBitmap = null,
                pendingWatermarkedPreview = null
            )
        }
    }
}

package com.example.muarakala.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.muarakala.model.Photo
import com.example.muarakala.ui.theme.BorderStrokeGray
import com.example.muarakala.ui.theme.CharcoalGray
import com.example.muarakala.ui.theme.InterFontFamily
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PureWhite
import com.example.muarakala.ui.widgets.MonochromeAlertBanner
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.ui.widgets.OutlineMonochromePillButton
import com.example.muarakala.ui.widgets.PermanentBottomWatermarkOverlay
import com.example.muarakala.ui.widgets.PhotoUploadConfirmationModal
import com.example.muarakala.ui.widgets.SolidWhitePillButton
import com.example.muarakala.util.Resource
import com.example.muarakala.viewmodel.GalleryViewModel

/**
 * Screen 6: Full-Screen Photo View / Lightbox (`FullScreenPhotoScreen.kt`)
 * - Top-left uniform borderless `← Back`; top-right `"Captured by [Username]"`.
 * - Loads the full original high-resolution image (`fullUrl`) with the permanent bottom watermark
 *   `MuaraKala | Taken By [Username]`.
 * - Bottom Dual-Button Stack:
 *   1. Top primary solid white pill button: `"Download Photo"` (downloads the high-res watermarked
 *      photo from any guest to the user's phone).
 *   2. Bottom secondary `1.dp` white/silver outline pill button directly underneath: `"Upload Photo"`
 *      (launches Android `ActivityResultContracts.PickVisualMedia` to pick an existing photo from the phone,
 *      previews it with the `MuaraKala | Taken By [Current Guest]` watermark, and uploads it to the
 *      PostgreSQL database upon confirmation).
 * - STRICTLY NO delete button.
 */
@Composable
fun FullScreenPhotoScreen(
    photoId: String,
    currentGuestName: String,
    galleryViewModel: GalleryViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val galleryState by galleryViewModel.uiState.collectAsStateWithLifecycle()
    val canonicalCurrentGuest = currentGuestName.ifBlank { "Elena Vance" }

    val activePhoto: Photo = galleryViewModel.findPhotoById(photoId)
        ?: galleryState.selectedLightboxPhoto
        ?: galleryState.photos.firstOrNull()
        ?: Photo(
            id = photoId,
            eventId = galleryState.eventId,
            sessionId = null,
            guestName = canonicalCurrentGuest,
            thumbUrl = "https://images.unsplash.com/photo-1519741497674-611481863552?auto=format&fit=crop&w=600&q=75",
            fullUrl = "https://images.unsplash.com/photo-1519741497674-611481863552?auto=format&fit=crop&w=1600&q=90",
            createdAt = "2026-11-27 10:18"
        )

    // PickVisualMedia launcher for the secondary "Upload Photo" outline button
    val pickVisualMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { pickedUri ->
        if (pickedUri != null) {
            galleryViewModel.stageDevicePickedUriForConfirmation(
                context = context,
                uri = pickedUri,
                guestName = canonicalCurrentGuest
            )
        }
    }

    val monochromeMatrix = ColorMatrix().apply { setToSaturation(0.18f) }

    MuaraKalaAmbientBackground(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Uniform borderless ← Back on left; "Captured by [Username]" on right
            MuaraKalaTopBar(
                onBack = {
                    galleryViewModel.clearStatusBanner()
                    onBack()
                },
                rightAction = {
                    Text(
                        text = "Captured by ${activePhoto.guestName}",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = MutedSilver
                    )
                }
            )

            // Center High-Resolution Watermarked Photo Frame
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CharcoalGray, RoundedCornerShape(14.dp))
                        .border(1.dp, BorderStrokeGray, RoundedCornerShape(14.dp))
                ) {
                    AsyncImage(
                        model = activePhoto.fullUrl,
                        contentDescription = activePhoto.watermarkText,
                        contentScale = ContentScale.Crop,
                        colorFilter = if (activePhoto.fullUrl.startsWith("http")) {
                            ColorFilter.colorMatrix(monochromeMatrix)
                        } else {
                            null
                        },
                        modifier = Modifier.fillMaxSize()
                    )

                    // Top-left exposure timestamp badge inside frame
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .background(ObsidianBlack.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                            .border(1.dp, BorderStrokeGray, RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "HIGH-RES • ${activePhoto.createdAt}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.2.sp,
                            color = PureWhite
                        )
                    }

                    // Permanent bottom watermark: "MuaraKala | Taken By [Username]"
                    PermanentBottomWatermarkOverlay(
                        guestName = activePhoto.guestName,
                        compact = false,
                        modifier = Modifier.align(Alignment.BottomCenter)
                    )
                }

                val statusMessage = galleryState.downloadStatusMessage
                if (!statusMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    MonochromeAlertBanner(
                        message = statusMessage,
                        isError = false
                    )
                }
            }

            // Bottom Dual-Button Stack (Strictly NO delete button)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                // 1. Top primary solid white pill button: "Download Photo"
                SolidWhitePillButton(
                    text = "Download Photo",
                    leadingIcon = Icons.Outlined.Download,
                    isLoading = galleryState.isDownloading,
                    onClick = {
                        galleryViewModel.downloadFullResPhotoToDevice(
                            context = context,
                            photo = activePhoto
                        )
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // 2. Bottom secondary 1.dp white/silver outline pill button directly underneath: "Upload Photo"
                OutlineMonochromePillButton(
                    text = "Upload Photo",
                    leadingIcon = Icons.Outlined.FileUpload,
                    onClick = {
                        galleryViewModel.clearStatusBanner()
                        pickVisualMediaLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                )
            }
        }

        // Confirmation Modal when an existing photo is picked from the device via "Upload Photo"
        val stagedPreview = galleryState.pendingWatermarkedPreview
        if (stagedPreview != null) {
            PhotoUploadConfirmationModal(
                watermarkedPreviewBitmap = stagedPreview,
                guestName = canonicalCurrentGuest,
                isUploading = galleryState.uploadState is Resource.Loading,
                promptMessage = "Upload this device photo to MuaraKala with watermark \"MuaraKala | Taken By $canonicalCurrentGuest\"?",
                confirmButtonText = "Yes, Upload & Save",
                discardButtonText = "Cancel",
                onConfirmUpload = {
                    galleryViewModel.confirmUploadAndSaveStagedPhoto(
                        context = context,
                        guestName = canonicalCurrentGuest,
                        saveToDeviceGallery = true,
                        onComplete = { uploadedPhoto ->
                            galleryViewModel.selectPhotoForLightbox(uploadedPhoto)
                        }
                    )
                },
                onDiscard = {
                    galleryViewModel.discardStagedPhoto()
                }
            )
        }
    }
}

package com.example.muarakala.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cameraswitch
import androidx.compose.material.icons.outlined.FlashAuto
import androidx.compose.material.icons.outlined.FlashOff
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.muarakala.ui.theme.BorderStrokeGray
import com.example.muarakala.ui.theme.CharcoalGray
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PureWhite
import com.example.muarakala.ui.theme.WaterLineSlate
import com.example.muarakala.ui.widgets.MonochromeAlertBanner
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.ui.widgets.PhotoUploadConfirmationModal
import com.example.muarakala.ui.widgets.TelemetryMicroBadge
import com.example.muarakala.ui.widgets.ViewfinderOverlayDecorations
import com.example.muarakala.util.CameraHelper
import com.example.muarakala.util.Resource
import com.example.muarakala.viewmodel.GalleryViewModel

/**
 * Screen 4: Take Photo & Confirmation Modal (`TakePhotoScreen.kt`)
 * - Full-screen CameraX live preview with rule-of-thirds grid, center `+` crosshair, `28mm` tag,
 *   flash toggle, camera flip, and shutter button.
 * - Exiting is ONLY possible via top-left uniform borderless `← Back`.
 * - Immediately after taking a photo, displays a dark overlay modal showing the captured photo preview
 *   with the bottom watermark `MuaraKala | Taken By [Guest Name]` already rendered, asking:
 *   `"Upload this photo to MuaraKala? It will also be saved to your device."`
 * - `"Yes, Upload & Save"`: Uses `ImageProcessor.kt` to burn the permanent watermark
 *   `"MuaraKala | Taken By [Guest Name]"` onto the bottom of the bitmap, saves it to the user's Android
 *   MediaStore gallery, uploads both thumbnail and full-res files to the PostgreSQL backend API,
 *   dismisses the modal, and keeps the user on `TakePhotoScreen`.
 * - `"Discard Photo"`: Discards the temporary capture and keeps the user on `TakePhotoScreen`.
 */
@Composable
fun TakePhotoScreen(
    guestName: String,
    galleryViewModel: GalleryViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val galleryState by galleryViewModel.uiState.collectAsStateWithLifecycle()
    val canonicalGuest = guestName.ifBlank { "Elena Vance" }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var imageCaptureRef by remember { mutableStateOf<ImageCapture?>(null) }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }

    // Rebind CameraX whenever lensFacing or flashMode changes
    LaunchedEffect(hasCameraPermission, lensFacing, flashMode, previewViewRef) {
        val pv = previewViewRef
        if (hasCameraPermission && pv != null) {
            CameraHelper.bindPhotoCaptureCamera(
                context = context,
                lifecycleOwner = lifecycleOwner,
                previewView = pv,
                lensFacing = lensFacing,
                flashMode = flashMode,
                onImageCaptureReady = { capture ->
                    imageCaptureRef = capture
                }
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        // 1. Full-screen CameraX Live Preview
        if (hasCameraPermission) {
            AndroidView(
                factory = { ctx ->
                    PreviewView(ctx).apply {
                        implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                        scaleType = PreviewView.ScaleType.FILL_CENTER
                        previewViewRef = this
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // 2. Rule-of-Thirds Grid & Viewfinder Corner Brackets + Center '+' Crosshair
        RuleOfThirdsAndViewfinderGrid(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 96.dp)
        )

        // 3. Top Header Bar: ONLY uniform borderless ← Back button
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .align(Alignment.TopCenter)
        ) {
            MuaraKalaTopBar(
                onBack = onBack
            )

            val statusMsg = galleryState.downloadStatusMessage
            if (!statusMsg.isNullOrBlank()) {
                MonochromeAlertBanner(
                    message = statusMsg,
                    isError = false,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }
        }

        // 4. Bottom Camera Controls: Flash Toggle, Shutter Button, Camera Flip, and Live Watermark Tag
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .align(Alignment.BottomCenter)
                .background(ObsidianBlack.copy(alpha = 0.76f))
                .padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WATERMARK STAMP: MuaraKala | Taken By $canonicalGuest",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.2.sp,
                color = MutedSilver
            )

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Flash toggle button
                IconButton(
                    onClick = {
                        flashMode = when (flashMode) {
                            ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_ON
                            ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_AUTO
                            else -> ImageCapture.FLASH_MODE_OFF
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CharcoalGray, CircleShape)
                        .border(1.dp, BorderStrokeGray, CircleShape)
                ) {
                    val flashIcon = when (flashMode) {
                        ImageCapture.FLASH_MODE_ON -> Icons.Outlined.FlashOn
                        ImageCapture.FLASH_MODE_AUTO -> Icons.Outlined.FlashAuto
                        else -> Icons.Outlined.FlashOff
                    }
                    Icon(
                        imageVector = flashIcon,
                        contentDescription = "Toggle Flash",
                        tint = PureWhite
                    )
                }

                // High-contrast monochrome Shutter Button
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .border(2.dp, PureWhite, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(PureWhite, CircleShape)
                        .clickable {
                            galleryViewModel.clearStatusBanner()
                            CameraHelper.capturePhotoBitmap(
                                context = context,
                                imageCapture = imageCaptureRef,
                                guestName = canonicalGuest,
                                onPhotoCaptured = { rawBitmap ->
                                    galleryViewModel.stageCapturedPhotoForConfirmation(
                                        rawBitmap = rawBitmap,
                                        guestName = canonicalGuest
                                    )
                                }
                            )
                        }
                )

                // Camera Flip (Front / Back) button
                IconButton(
                    onClick = {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                            CameraSelector.LENS_FACING_FRONT
                        } else {
                            CameraSelector.LENS_FACING_BACK
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(CharcoalGray, CircleShape)
                        .border(1.dp, BorderStrokeGray, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Cameraswitch,
                        contentDescription = "Flip Camera",
                        tint = PureWhite
                    )
                }
            }
        }

        // 5. Dark Overlay Confirmation Modal immediately after capturing a photo
        val stagedPreview = galleryState.pendingWatermarkedPreview
        if (stagedPreview != null) {
            PhotoUploadConfirmationModal(
                watermarkedPreviewBitmap = stagedPreview,
                guestName = canonicalGuest,
                isUploading = galleryState.uploadState is Resource.Loading,
                promptMessage = "Upload this photo to MuaraKala? It will also be saved to your device.",
                confirmButtonText = "Yes, Upload & Save",
                discardButtonText = "Discard Photo",
                onConfirmUpload = {
                    galleryViewModel.confirmUploadAndSaveStagedPhoto(
                        context = context,
                        guestName = canonicalGuest,
                        saveToDeviceGallery = true
                    )
                },
                onDiscard = {
                    galleryViewModel.discardStagedPhoto()
                }
            )
        }
    }
}

@Composable
private fun RuleOfThirdsAndViewfinderGrid(
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val stroke1Dp = 1.dp.toPx()
            val gridColor = PureWhite.copy(alpha = 0.22f)

            // Vertical rule-of-thirds lines
            drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), stroke1Dp)
            drawLine(gridColor, Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), stroke1Dp)

            // Horizontal rule-of-thirds lines
            drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), stroke1Dp)
            drawLine(gridColor, Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), stroke1Dp)
        }

        ViewfinderOverlayDecorations(
            modifier = Modifier.fillMaxSize(),
            bracketColor = PureWhite.copy(alpha = 0.85f),
            showRiverAndRings = false
        )
    }
}

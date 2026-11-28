package com.example.muarakala.ui.screen

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.muarakala.ui.theme.BorderStrokeGray
import com.example.muarakala.ui.theme.CharcoalGray
import com.example.muarakala.ui.theme.InterFontFamily
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PureWhite
import com.example.muarakala.ui.widgets.MonochromeAlertBanner
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaBrandLockup
import com.example.muarakala.ui.widgets.SolidWhitePillButton
import com.example.muarakala.ui.widgets.TelemetryMicroBadge
import com.example.muarakala.ui.widgets.ViewfinderOverlayDecorations
import com.example.muarakala.util.CameraHelper
import com.example.muarakala.util.Resource
import com.example.muarakala.viewmodel.GuestViewModel

/**
 * Screen 1: Homepage / QR Scanner (`ScanQrScreen.kt`)
 * - Top: STRICTLY NO back button. Top-right `35MM • F/1.4` monospace label. Centered MuaraKala logo + event subtitle.
 * - Center: Square QR viewfinder frame with crisp white corner brackets, center `+` crosshair,
 *   surrounded by sweeping river-flow lines and faint concentric lens rings.
 *   Tapping "Scan Event" activates CameraX + ML Kit Barcode Scanning to read the event QR code inside the frame.
 * - Bottom: Instruction "Align event QR code within the frame", solid white pill button "Scan Event",
 *   and underlined link "Organizing an event? Admin Portal" leading to `AdminLoginScreen`.
 */
@Composable
fun ScanQrScreen(
    guestViewModel: GuestViewModel,
    onEventScannedNavigateToVerification: () -> Unit,
    onNavigateToAdminPortal: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by guestViewModel.uiState.collectAsStateWithLifecycle()

    var isCameraScannerActive by remember { mutableStateOf(false) }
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
        isCameraScannerActive = granted
    }

    val activeEventSubtitle = uiState.activeEvent?.let {
        "${it.name} • ${it.date}"
    } ?: "Where Every Captured Stream Converges"

    MuaraKalaAmbientBackground(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Section: STRICTLY NO Back Button; Centered Logo & Subtitle
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                MuaraKalaBrandLockup(
                    subtitle = activeEventSubtitle
                )
            }

            // Center Section: Square QR Viewfinder Frame with corner brackets, '+' crosshair, river lines & lens rings
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.84f)
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CharcoalGray.copy(alpha = 0.72f))
                        .border(1.dp, BorderStrokeGray, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCameraScannerActive && hasCameraPermission) {
                        AndroidView(
                            factory = { ctx ->
                                PreviewView(ctx).apply {
                                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                                    scaleType = PreviewView.ScaleType.FILL_CENTER
                                    CameraHelper.bindQrScannerCamera(
                                        context = ctx,
                                        lifecycleOwner = lifecycleOwner,
                                        previewView = this,
                                        onQrDetected = { qrToken ->
                                            isCameraScannerActive = false
                                            guestViewModel.onQrTokenScanned(qrToken) {
                                                onEventScannedNavigateToVerification()
                                            }
                                        }
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Viewfinder overlay with crisp white corner brackets, center '+' crosshair, river lines & concentric lens rings
                    ViewfinderOverlayDecorations(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        showRiverAndRings = true
                    )

                    // Bottom-left telemetry inside viewfinder frame
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(22.dp)
                    ) {
                        Text(
                            text = if (isCameraScannerActive) "OPTICAL SCAN • LIVE" else "AF-S • STANDBY",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp,
                            color = PureWhite.copy(alpha = 0.8f)
                        )
                    }

                    // Top-right token badge inside viewfinder
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(22.dp)
                    ) {
                        Text(
                            text = "ISO 400",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp,
                            color = MutedSilver
                        )
                    }
                }

                val scanState = uiState.qrScanState
                if (scanState is Resource.Error) {
                    Spacer(modifier = Modifier.height(12.dp))
                    MonochromeAlertBanner(
                        message = scanState.message,
                        isError = true
                    )
                }
            }

            // Bottom Section: Instruction, "Scan Event" Solid White Pill Button, and Admin Portal Link
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Align event QR code within the frame",
                    fontFamily = InterFontFamily,
                    fontSize = 13.sp,
                    color = MutedSilver,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                SolidWhitePillButton(
                    text = "Scan Event",
                    leadingIcon = Icons.Outlined.QrCodeScanner,
                    isLoading = uiState.qrScanState is Resource.Loading,
                    onClick = {
                        guestViewModel.resetQrScanState()
                        if (!isCameraScannerActive) {
                            if (hasCameraPermission) {
                                isCameraScannerActive = true
                            } else {
                                permissionLauncher.launch(Manifest.permission.CAMERA)
                            }
                        } else {
                            // If a QR code is scanned or user taps Scan Event while camera is active, verify against PostgreSQL events
                            val targetQr = uiState.activeEvent?.qrCodeData.orEmpty()
                            guestViewModel.onQrTokenScanned(targetQr) {
                                onEventScannedNavigateToVerification()
                            }
                        }
                    }
                )

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = "Organizing an event? Admin Portal",
                    fontFamily = InterFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = PureWhite.copy(alpha = 0.88f),
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier
                        .clickable { onNavigateToAdminPortal() }
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                )
            }
        }
    }
}

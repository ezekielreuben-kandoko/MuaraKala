package com.example.muarakala.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.muarakala.ui.theme.BorderStrokeGray
import com.example.muarakala.ui.theme.CharcoalGray
import com.example.muarakala.ui.theme.InterFontFamily
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PlayfairDisplayFontFamily
import com.example.muarakala.ui.theme.PureWhite
import com.example.muarakala.ui.widgets.MonochromeAlertBanner
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.ui.widgets.MuaraKalaVectorEmblem
import com.example.muarakala.ui.widgets.OutlineMonochromePillButton
import com.example.muarakala.ui.widgets.SolidWhitePillButton
import com.example.muarakala.ui.widgets.TelemetryMicroBadge
import com.example.muarakala.util.ImageProcessor
import com.example.muarakala.viewmodel.AdminViewModel

/**
 * Screen 9B: Generated Event QR Code & Download (`QrGeneratedScreen.kt`)
 * - Top-left uniform borderless `← Back`.
 * - Shows the ZXing-generated QR code for the newly created PostgreSQL event with the
 *   MuaraKala water-aperture vector emblem in the center.
 * - Includes the `"Download QR Code"` button saving the QR image to Android MediaStore.
 */
@Composable
fun QrGeneratedScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit,
    onDoneNavigateToDashboard: () -> Unit
) {
    val context = LocalContext.current
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    val createdEvent = uiState.selectedEvent ?: uiState.allEvents.firstOrNull()

    val qrToken = createdEvent?.qrCodeData ?: "MK-KALA-SENJA-2026"
    val eventName = createdEvent?.name ?: "Kala Senja: Aria & Julian"
    val eventDate = createdEvent?.date ?: "2026-12-12"

    val qrBitmap = remember(qrToken) {
        ImageProcessor.generateEventQrCodeBitmap(qrContent = qrToken, sizePx = 760)
    }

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
            MuaraKalaTopBar(
                onBack = {
                    adminViewModel.clearAdminMessages()
                    onBack()
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Event Pass Ready",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = PureWhite
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "$eventName • $eventDate",
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    color = MutedSilver,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(22.dp))

                // QR Code Card with MuaraKala water-aperture emblem in the center
                Column(
                    modifier = Modifier
                        .fillMaxWidth(0.86f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CharcoalGray, RoundedCornerShape(16.dp))
                        .border(1.dp, BorderStrokeGray, RoundedCornerShape(16.dp))
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(PureWhite)
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            bitmap = qrBitmap.asImageBitmap(),
                            contentDescription = "Generated Event QR Code",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )

                        // Center MuaraKala water-aperture emblem badge
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(ObsidianBlack, CircleShape)
                                .border(2.dp, PureWhite, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            MuaraKalaVectorEmblem(
                                size = 44.dp,
                                primaryColor = PureWhite,
                                accentColor = MutedSilver
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "TOKEN: $qrToken",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        letterSpacing = 1.6.sp,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "${createdEvent?.sessions?.size ?: 2} Sessions • ${createdEvent?.guests?.size ?: 4} Verified Guests",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        color = MutedSilver
                    )
                }

                val downloadMsg = uiState.qrDownloadMessage
                if (!downloadMsg.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    MonochromeAlertBanner(
                        message = downloadMsg,
                        isError = false
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                SolidWhitePillButton(
                    text = "Download QR Code",
                    leadingIcon = Icons.Outlined.Download,
                    onClick = {
                        adminViewModel.saveQrCodeToDevice(
                            context = context,
                            qrBitmap = qrBitmap,
                            eventName = eventName
                        )
                    }
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlineMonochromePillButton(
                    text = "Return to Admin Dashboard",
                    onClick = {
                        adminViewModel.clearAdminMessages()
                        onDoneNavigateToDashboard()
                    }
                )
            }
        }
    }
}

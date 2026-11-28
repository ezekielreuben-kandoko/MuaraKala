package com.example.muarakala.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.GridOn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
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
import com.example.muarakala.ui.widgets.MonochromeHubFeatureCard
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.ui.widgets.TelemetryMicroBadge
import com.example.muarakala.viewmodel.GuestViewModel

/**
 * Screen 3: Event Hub (`EventHubScreen.kt`)
 * - Top-left uniform borderless `← Back`.
 * - Strictly NO "Switch Guest" button (session is locked).
 * - Displays `"Welcome, [Guest Name]"`, `+ GUEST PASS • ACTIVE` tag, and two large `1.dp`-bordered
 *   monochrome cards with water-flow & viewfinder corner accents:
 *   1. `"Take Photo"` (`VIEWFINDER 28MM`)
 *   2. `"View Gallery"` (`CONTACT SHEET`)
 */
@Composable
fun EventHubScreen(
    guestViewModel: GuestViewModel,
    onBack: () -> Unit,
    onNavigateToTakePhoto: () -> Unit,
    onNavigateToEventGallery: () -> Unit
) {
    val uiState by guestViewModel.uiState.collectAsStateWithLifecycle()
    val guestName = uiState.lockedGuestName.ifBlank { "Guest" }
    val activeEvent = uiState.activeEvent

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
        ) {
            // Top bar with uniform borderless ← Back button
            MuaraKalaTopBar(
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = activeEvent?.name?.uppercase() ?: "KALA SENJA ARCHIVE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.6.sp,
                        color = MutedSilver
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Welcome, $guestName",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        lineHeight = 38.sp,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Your watermark signature is locked to \"MuaraKala | Taken By $guestName\".",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MutedSilver
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Card 1: "Take Photo" (VIEWFINDER 28MM)
                    MonochromeHubFeatureCard(
                        title = "Take Photo",
                        subtitle = "Launch the 28mm live viewfinder, preview with your permanent watermark, and upload directly to the estuary archive.",
                        telemetryTag = "VIEWFINDER 28MM",
                        icon = Icons.Outlined.CameraAlt,
                        onClick = onNavigateToTakePhoto
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Card 2: "View Gallery" (CONTACT SHEET)
                    MonochromeHubFeatureCard(
                        title = "View Gallery",
                        subtitle = "Explore the shared lazy-loaded contact sheet, filter by event timeline sessions, and download full-resolution frames.",
                        telemetryTag = "CONTACT SHEET",
                        icon = Icons.Outlined.GridOn,
                        onClick = onNavigateToEventGallery
                    )
                }
            }
        }
    }
}

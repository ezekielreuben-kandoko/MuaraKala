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
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.example.muarakala.ui.widgets.EventStatusBadge
import com.example.muarakala.ui.widgets.MonochromeHubFeatureCard
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.viewmodel.AdminViewModel

/**
 * Screen 11: Selected Event Hub (`SelectedEventHubScreen.kt`)
 * - Top-left uniform borderless `← Back`.
 * - Event summary header (`ACTIVE` / `ARCHIVED`, date, QR token, sessions & guests count).
 * - Two submenu cards:
 *   1. `"Settings"` (`UPDATE CONFIG`)
 *   2. `"Gallery"` (`DELETE ONLY`)
 */
@Composable
fun SelectedEventHubScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit,
    onNavigateToEventSettings: () -> Unit,
    onNavigateToAdminGallery: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    val selectedEvent = uiState.selectedEvent ?: uiState.allEvents.firstOrNull()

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
            MuaraKalaTopBar(
                onBack = onBack,
                rightAction = {
                    EventStatusBadge(isActive = selectedEvent?.isActive ?: true)
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Event Summary Header Card
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CharcoalGray, RoundedCornerShape(12.dp))
                            .border(1.dp, BorderStrokeGray, RoundedCornerShape(12.dp))
                            .padding(18.dp)
                    ) {
                        Text(
                            text = "SELECTED EVENT • ${selectedEvent?.date ?: "2026-11-27"}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp,
                            color = MutedSilver
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = selectedEvent?.name ?: "Kala Senja: Aria & Julian",
                            fontFamily = PlayfairDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 26.sp,
                            color = PureWhite
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "QR TOKEN: ${selectedEvent?.qrCodeData ?: "MK-KALA-SENJA-2026"}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 1.2.sp,
                            color = PureWhite.copy(alpha = 0.85f)
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "${selectedEvent?.sessions?.size ?: 3} Timeline Sessions  •  ${selectedEvent?.guests?.size ?: 8} Verified Guests  •  ${selectedEvent?.photoCount ?: 10} Photos",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = MutedSilver
                        )
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Submenu Card 1: "Settings" (UPDATE CONFIG)
                    MonochromeHubFeatureCard(
                        title = "Settings",
                        subtitle = "Edit Event Name, Event Date, Timeline Session filter windows, and Verified Guest List in PostgreSQL.",
                        telemetryTag = "UPDATE CONFIG",
                        icon = Icons.Outlined.Tune,
                        onClick = {
                            adminViewModel.populateFormFromSelectedEvent(selectedEvent)
                            onNavigateToEventSettings()
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Submenu Card 2: "Gallery" (DELETE ONLY)
                    MonochromeHubFeatureCard(
                        title = "Gallery",
                        subtitle = "Open the admin moderation contact sheet to review uploaded guest photos and permanently delete inappropriate frames.",
                        telemetryTag = "DELETE ONLY",
                        icon = Icons.Outlined.Collections,
                        onClick = {
                            adminViewModel.loadModerationGalleryPhotos(selectedEvent?.id)
                            onNavigateToAdminGallery()
                        }
                    )
                }
            }
        }
    }
}

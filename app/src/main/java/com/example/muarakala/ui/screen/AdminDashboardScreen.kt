package com.example.muarakala.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.FolderCopy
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
import com.example.muarakala.ui.widgets.MonochromeHubFeatureCard
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.viewmodel.AdminViewModel

/**
 * Screen 8: Admin Dashboard (`AdminDashboardScreen.kt`)
 * - Top-left uniform borderless `← Back`, top-right `Log Out` button.
 * - Two large monochrome cards:
 *   1. `"Create New Event"`
 *   2. `"Manage Event"`
 */
@Composable
fun AdminDashboardScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit,
    onLogOut: () -> Unit,
    onNavigateToCreateEvent: () -> Unit,
    onNavigateToManageEvents: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    val adminEmail = uiState.authenticatedAdmin?.email ?: "admin@muarakala.id"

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
                    Text(
                        text = "Log Out",
                        fontFamily = InterFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = PureWhite,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .border(1.dp, BorderStrokeGray, RoundedCornerShape(50))
                            .background(CharcoalGray)
                            .clickable {
                                adminViewModel.logOutAdmin(onLoggedOut = onLogOut)
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "ADMIN CONSOLE • $adminEmail",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        color = MutedSilver
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Organizer Hub",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Provision new PostgreSQL event schemas with custom time-session filters or moderate existing event archives.",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MutedSilver
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    // Card 1: "Create New Event"
                    MonochromeHubFeatureCard(
                        title = "Create New Event",
                        subtitle = "Configure event details, timeline session filters, and verified invitation guest lists, then generate an event QR code.",
                        telemetryTag = "NEW SCHEMA • QR",
                        icon = Icons.Outlined.AddBox,
                        onClick = {
                            adminViewModel.resetCreateEventFormDefaults()
                            onNavigateToCreateEvent()
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Card 2: "Manage Event"
                    MonochromeHubFeatureCard(
                        title = "Manage Event",
                        subtitle = "Browse all active and archived events, update time-slot schedules & guest lists, or moderate uploaded photos.",
                        telemetryTag = "${uiState.allEvents.size} EVENTS • CRUD",
                        icon = Icons.Outlined.FolderCopy,
                        onClick = {
                            adminViewModel.loadAllEvents()
                            onNavigateToManageEvents()
                        }
                    )
                }
            }
        }
    }
}

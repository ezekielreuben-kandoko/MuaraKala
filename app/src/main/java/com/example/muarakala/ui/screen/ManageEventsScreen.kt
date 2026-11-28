package com.example.muarakala.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.muarakala.model.Event
import com.example.muarakala.ui.theme.BorderStrokeGray
import com.example.muarakala.ui.theme.CharcoalGray
import com.example.muarakala.ui.theme.InterFontFamily
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PlayfairDisplayFontFamily
import com.example.muarakala.ui.theme.PureWhite
import com.example.muarakala.ui.widgets.AdminEventRowCard
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTextField
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.util.Resource
import com.example.muarakala.viewmodel.AdminViewModel

/**
 * Screen 10: Manage Events List (`ManageEventsScreen.kt`)
 * - Top-left uniform borderless `← Back`, top-right `Log Out` button.
 * - Search bar (`"Search event name..."`).
 * - `LazyColumn` of all events fetched from PostgreSQL (`ACTIVE` / `ARCHIVED` badges, guest & photo counts).
 * - Strictly NO visible scrollbars.
 */
@Composable
fun ManageEventsScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit,
    onLogOut: () -> Unit,
    onEventSelected: (Event) -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        if (uiState.allEvents.isEmpty()) {
            adminViewModel.loadAllEvents()
        }
    }

    val filteredEvents = uiState.filteredEvents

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
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "ARCHIVE ROLL • ${uiState.allEvents.size} EVENTS",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    letterSpacing = 1.6.sp,
                    color = MutedSilver
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Manage Events",
                    fontFamily = PlayfairDisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp,
                    color = PureWhite
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Search bar ("Search event name...")
                MuaraKalaTextField(
                    value = uiState.eventSearchQuery,
                    onValueChange = adminViewModel::onEventSearchQueryChanged,
                    label = "",
                    placeholder = "Search event name...",
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Search Event",
                            tint = MutedSilver
                        )
                    },
                    trailingIcon = if (uiState.eventSearchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { adminViewModel.onEventSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = MutedSilver
                                )
                            }
                        }
                    } else {
                        null
                    }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (uiState.eventsLoadState is Resource.Loading && uiState.allEvents.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = PureWhite,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else if (filteredEvents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching events found in PostgreSQL.",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = MutedSilver,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // LazyColumn without scrollbars
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(
                        items = filteredEvents,
                        key = { it.id }
                    ) { event ->
                        AdminEventRowCard(
                            event = event,
                            onClick = {
                                adminViewModel.selectEventForManagement(event)
                                onEventSelected(event)
                            }
                        )
                    }
                }
            }
        }
    }
}

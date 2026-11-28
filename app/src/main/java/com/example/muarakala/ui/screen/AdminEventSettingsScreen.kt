package com.example.muarakala.ui.screen

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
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
import com.example.muarakala.ui.widgets.EventSessionTimeSlotCard
import com.example.muarakala.ui.widgets.FilmstripDivider
import com.example.muarakala.ui.widgets.MonochromeAlertBanner
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTextField
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.ui.widgets.SolidWhitePillButton
import com.example.muarakala.ui.widgets.TelemetryMicroBadge
import com.example.muarakala.ui.widgets.VerifiedGuestChipsFlow
import com.example.muarakala.util.Resource
import com.example.muarakala.viewmodel.AdminViewModel
import java.util.Locale

/**
 * Screen 12: Admin Event Settings (`AdminEventSettingsScreen.kt`)
 * - Top-left uniform borderless `← Back`.
 * - Pre-filled form of the selected event allowing the admin to edit:
 *   1. Event Name & Event Date (plus ACTIVE/ARCHIVED status toggle)
 *   2. Event Time Sessions (`event_sessions`)
 *   3. Verified Guest List (`guests`)
 * - Sticky `"Update Event"` button (`PUT /api/events/{eventId}`).
 * - Strictly NO visible scrollbars.
 */
@Composable
fun AdminEventSettingsScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.selectedEvent?.id) {
        if (uiState.formEventName.isBlank()) {
            adminViewModel.populateFormFromSelectedEvent()
        }
    }

    fun showDatePicker(currentDate: String, onDatePicked: (String) -> Unit) {
        val parts = currentDate.split("-").mapNotNull { it.toIntOrNull() }
        val year = parts.getOrNull(0) ?: 2026
        val month = ((parts.getOrNull(1) ?: 11) - 1).coerceIn(0, 11)
        val day = parts.getOrNull(2) ?: 27

        DatePickerDialog(
            context,
            { _, y, m, d ->
                val formatted = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                onDatePicked(formatted)
            },
            year,
            month,
            day
        ).show()
    }

    fun showTimePicker(currentTime: String, onTimePicked: (String) -> Unit) {
        val parts = currentTime.split(":").mapNotNull { it.toIntOrNull() }
        val hour = parts.getOrNull(0) ?: 10
        val minute = parts.getOrNull(1) ?: 0

        TimePickerDialog(
            context,
            { _, h, min ->
                val formatted = String.format(Locale.US, "%02d:%02d", h, min)
                onTimePicked(formatted)
            },
            hour,
            minute,
            true
        ).show()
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
                .navigationBarsPadding()
        ) {
            MuaraKalaTopBar(
                onBack = {
                    adminViewModel.clearAdminMessages()
                    onBack()
                }
            )

            // Scrollable pre-filled form (NO scrollbars)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Event Settings",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Update existing PostgreSQL configuration for ${uiState.selectedEvent?.qrCodeData ?: "MK-KALA-SENJA-2026"}.",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = MutedSilver
                    )

                    val statusMsg = uiState.statusMessage
                    if (!statusMsg.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        MonochromeAlertBanner(
                            message = statusMsg,
                            isError = false
                        )
                    }
                }

                // SECTION 1: EVENT DETAILS
                item {
                    FilmstripDivider(label = "EVENT DETAILS")

                    MuaraKalaTextField(
                        value = uiState.formEventName,
                        onValueChange = adminViewModel::onFormEventNameChanged,
                        label = "EVENT NAME",
                        placeholder = "Event Name"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "EVENT DATE",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.4.sp,
                        color = MutedSilver,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CharcoalGray, RoundedCornerShape(10.dp))
                            .border(1.dp, BorderStrokeGray, RoundedCornerShape(10.dp))
                            .clickable {
                                showDatePicker(uiState.formEventDate) { picked ->
                                    adminViewModel.onFormEventDateChanged(picked)
                                }
                            }
                            .padding(horizontal = 16.dp, vertical = 15.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.formEventDate,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 14.sp,
                            color = PureWhite
                        )
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Pick Event Date",
                            tint = MutedSilver,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Event Status Toggle (ACTIVE vs ARCHIVED)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(CharcoalGray, RoundedCornerShape(10.dp))
                            .border(1.dp, BorderStrokeGray, RoundedCornerShape(10.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "EVENT STATUS",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                letterSpacing = 1.4.sp,
                                color = MutedSilver
                            )
                            Text(
                                text = if (uiState.formIsActive) "ACTIVE (Accepting Guest Uploads)" else "ARCHIVED (Read-Only Roll)",
                                fontFamily = InterFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = PureWhite
                            )
                        }
                        Switch(
                            checked = uiState.formIsActive,
                            onCheckedChange = adminViewModel::onFormEventStatusToggled,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = ObsidianBlack,
                                checkedTrackColor = PureWhite,
                                uncheckedThumbColor = MutedSilver,
                                uncheckedTrackColor = ObsidianBlack
                            )
                        )
                    }
                }

                // SECTION 2: EVENT TIMELINE & FILTER SCHEDULE
                item {
                    FilmstripDivider(label = "TIMELINE")

                    Text(
                        text = "Event Timeline & Filter Schedule",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = PureWhite
                    )
                }

                itemsIndexed(
                    items = uiState.formSessions,
                    key = { _, session -> session.id }
                ) { index, session ->
                    EventSessionTimeSlotCard(
                        index = index,
                        session = session,
                        onNameChanged = { newName ->
                            adminViewModel.updateEventSessionSlot(
                                sessionId = session.id,
                                name = newName
                            )
                        },
                        onStartTimeClick = {
                            showTimePicker(session.startTime) { picked ->
                                adminViewModel.updateEventSessionSlot(
                                    sessionId = session.id,
                                    startTime = picked
                                )
                            }
                        },
                        onEndTimeClick = {
                            showTimePicker(session.endTime) { picked ->
                                adminViewModel.updateEventSessionSlot(
                                    sessionId = session.id,
                                    endTime = picked
                                )
                            }
                        },
                        onRemove = {
                            adminViewModel.removeEventSessionSlot(session.id)
                        }
                    )
                }

                item {
                    DashedAddSessionButton(
                        text = "+ Add Event Session",
                        onClick = adminViewModel::addEventSessionSlot
                    )
                }

                // SECTION 3: VERIFIED GUEST LIST
                item {
                    FilmstripDivider(label = "GUEST LIST")

                    Text(
                        text = "Guest Verification List",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MuaraKalaTextField(
                            value = uiState.newGuestInput,
                            onValueChange = adminViewModel::onNewGuestInputChanged,
                            label = "ADD INVITED GUEST",
                            placeholder = "Full Name",
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { adminViewModel.addVerifiedGuestChip() }
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        Box(
                            modifier = Modifier
                                .height(56.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PureWhite, RoundedCornerShape(10.dp))
                                .clickable { adminViewModel.addVerifiedGuestChip() }
                                .padding(horizontal = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Add Guest",
                                    tint = ObsidianBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Add",
                                    fontFamily = InterFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = ObsidianBlack
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    VerifiedGuestChipsFlow(
                        guests = uiState.formGuests,
                        onRemoveGuest = adminViewModel::removeVerifiedGuestChip
                    )

                    val upsertState = uiState.upsertEventState
                    if (upsertState is Resource.Error) {
                        Spacer(modifier = Modifier.height(14.dp))
                        MonochromeAlertBanner(
                            message = upsertState.message,
                            isError = true
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            // Sticky Bottom Solid White Button: "Update Event" (PUT /api/events/{eventId})
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianBlack)
                    .border(1.dp, BorderStrokeGray)
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                SolidWhitePillButton(
                    text = "Update Event",
                    isLoading = uiState.upsertEventState is Resource.Loading,
                    onClick = {
                        adminViewModel.submitUpdateSelectedEvent()
                    }
                )
            }
        }
    }
}

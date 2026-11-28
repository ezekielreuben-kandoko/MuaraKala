package com.example.muarakala.ui.screen

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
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
 * Screen 9A: Create New Event Database Form (`CreateEventScreen.kt`)
 * - Top-left uniform borderless `← Back`.
 * - Form separated by filmstrip dividers (`•••••••• TIMELINE ••••••••`):
 *   1. Event Details: Event Name & Event Date picker.
 *   2. Event Timeline & Filter Schedule: Dynamic list of time-slot cards (Session Name + Start Time
 *      & End Time pickers, remove `×` button, and `+ Add Event Session` dashed button).
 *   3. Guest Verification List: Input with inline `+ Add` button creating removable verified guest chips (`Elena Vance ×`, etc.).
 * - Sticky solid white button `"Create Event & Generate QR"` -> POSTs to PostgreSQL (`POST /api/events`)
 *   and navigates to `QrGeneratedScreen.kt`.
 * - Strictly NO visible scrollbars.
 */
@Composable
fun CreateEventScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit,
    onEventCreatedNavigateToQr: () -> Unit
) {
    val context = LocalContext.current
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()

    fun showDatePicker(currentDate: String, onDatePicked: (String) -> Unit) {
        val parts = currentDate.split("-").mapNotNull { it.toIntOrNull() }
        val year = parts.getOrNull(0) ?: 2026
        val month = ((parts.getOrNull(1) ?: 12) - 1).coerceIn(0, 11)
        val day = parts.getOrNull(2) ?: 12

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
                onBack = onBack
            )

            // Scrollable form content (NO scrollbars)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "Create New Event",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Define the event record, time-based gallery filter sessions, and verified invitation list.",
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        color = MutedSilver
                    )
                }

                // SECTION 1: EVENT DETAILS
                item {
                    FilmstripDivider(label = "EVENT DETAILS")

                    MuaraKalaTextField(
                        value = uiState.formEventName,
                        onValueChange = adminViewModel::onFormEventNameChanged,
                        label = "EVENT NAME",
                        placeholder = "e.g., Kala Senja: Aria & Julian"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Event Date Picker Box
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
                            text = uiState.formEventDate.ifBlank { "Select event date" },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 14.sp,
                            color = if (uiState.formEventDate.isBlank()) MutedSilver.copy(alpha = 0.65f) else PureWhite
                        )
                        Icon(
                            imageVector = Icons.Outlined.CalendarToday,
                            contentDescription = "Pick Event Date",
                            tint = MutedSilver,
                            modifier = Modifier.size(18.dp)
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
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Photos uploaded during each window are automatically tagged to these gallery filter chips.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = MutedSilver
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

                // "+ Add Event Session" Dashed Button
                item {
                    DashedAddSessionButton(
                        text = "+ Add Event Session",
                        onClick = adminViewModel::addEventSessionSlot
                    )
                }

                // SECTION 3: GUEST VERIFICATION LIST
                item {
                    FilmstripDivider(label = "GUEST LIST")

                    Text(
                        text = "Guest Verification List",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Only guests listed below can verify their invitation and lock a watermarked camera session.",
                        fontFamily = InterFontFamily,
                        fontSize = 12.sp,
                        color = MutedSilver
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Guest input with inline "+ Add" button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MuaraKalaTextField(
                            value = uiState.newGuestInput,
                            onValueChange = adminViewModel::onNewGuestInputChanged,
                            label = "INVITED GUEST FULL NAME",
                            placeholder = "e.g., Nadia Saraswati",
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

            // Sticky Bottom Solid White Button: "Create Event & Generate QR"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ObsidianBlack)
                    .border(1.dp, BorderStrokeGray)
                    .padding(horizontal = 24.dp, vertical = 14.dp)
            ) {
                SolidWhitePillButton(
                    text = "Create Event & Generate QR",
                    isLoading = uiState.upsertEventState is Resource.Loading,
                    onClick = {
                        adminViewModel.submitCreateEvent {
                            onEventCreatedNavigateToQr()
                        }
                    }
                )
            }
        }
    }
}

/**
 * Custom dashed border button (`+ Add Event Session`) for dynamic session creation.
 */
@Composable
fun DashedAddSessionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = MutedSilver.copy(alpha = 0.65f),
                cornerRadius = CornerRadius(10.dp.toPx(), 10.dp.toPx()),
                style = Stroke(
                    width = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                )
            )
        }
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = PureWhite
        )
    }
}

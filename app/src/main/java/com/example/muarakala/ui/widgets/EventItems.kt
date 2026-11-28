package com.example.muarakala.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.muarakala.model.Event
import com.example.muarakala.model.EventSession
import com.example.muarakala.ui.theme.BorderStrokeGray
import com.example.muarakala.ui.theme.CharcoalGray
import com.example.muarakala.ui.theme.DeepAshSurface
import com.example.muarakala.ui.theme.InterFontFamily
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PlayfairDisplayFontFamily
import com.example.muarakala.ui.theme.PureWhite

/**
 * Large `1.dp`-bordered monochrome action card with custom water-flow & viewfinder corner accents.
 * Used on:
 * - `EventHubScreen` ("Take Photo" / "View Gallery")
 * - `AdminDashboardScreen` ("Create New Event" / "Manage Event")
 * - `SelectedEventHubScreen` ("Settings" / "Gallery")
 */
@Composable
fun MonochromeHubFeatureCard(
    title: String,
    subtitle: String,
    telemetryTag: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CharcoalGray, shape)
            .border(1.dp, BorderStrokeGray, shape)
            .drawBehind {
                drawCardWaterAndLensCornerAccents()
            }
            .clickable(onClick = onClick)
            .padding(22.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .border(1.dp, BorderStrokeGray, RoundedCornerShape(8.dp))
                        .background(ObsidianBlack.copy(alpha = 0.65f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = PureWhite,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 22.sp,
                        color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = subtitle,
                        fontFamily = InterFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = MutedSilver
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/**
 * Event summary card for `ManageEventsScreen` displaying PostgreSQL event status (`ACTIVE` / `ARCHIVED`),
 * event date, QR token, guest count, and uploaded photo count.
 */
@Composable
fun AdminEventRowCard(
    event: Event,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(CharcoalGray, shape)
            .border(1.dp, BorderStrokeGray, shape)
            .drawBehind {
                drawCardWaterAndLensCornerAccents()
            }
            .clickable(onClick = onClick)
            .padding(18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = event.date,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = MutedSilver
                )
                EventStatusBadge(isActive = event.isActive)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = event.name,
                fontFamily = PlayfairDisplayFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = PureWhite
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "QR TOKEN: ${event.qrCodeData}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.2.sp,
                color = MutedSilver
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.VerifiedUser,
                            contentDescription = null,
                            tint = MutedSilver,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${event.guests.size} Guests",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = PureWhite
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = MutedSilver,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${event.photoCount} Photos",
                            fontFamily = InterFontFamily,
                            fontSize = 12.sp,
                            color = PureWhite
                        )
                    }
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Manage Event",
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun EventStatusBadge(
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(4.dp)
    val bgColor = if (isActive) PureWhite else ObsidianBlack
    val textColor = if (isActive) ObsidianBlack else MutedSilver
    val borderColor = if (isActive) PureWhite else BorderStrokeGray

    Box(
        modifier = modifier
            .background(bgColor, shape)
            .border(1.dp, borderColor, shape)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = if (isActive) "ACTIVE" else "ARCHIVED",
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            color = textColor
        )
    }
}

/**
 * Editable Time-Slot Card for `CreateEventScreen` & `AdminEventSettingsScreen`
 * allowing the admin to edit Session Name, Start Time, End Time, or remove `×` the slot.
 */
@Composable
fun EventSessionTimeSlotCard(
    index: Int,
    session: EventSession,
    onNameChanged: (String) -> Unit,
    onStartTimeClick: () -> Unit,
    onEndTimeClick: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CharcoalGray, shape)
            .border(1.dp, BorderStrokeGray, shape)
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SESSION SLOT 0${index + 1}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 10.sp,
                letterSpacing = 1.5.sp,
                color = MutedSilver
            )
            IconButton(
                onClick = onRemove,
                modifier = Modifier.size(26.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Remove Session",
                    tint = MutedSilver,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        MuaraKalaTextField(
            value = session.name,
            onValueChange = onNameChanged,
            label = "SESSION NAME",
            placeholder = "e.g., Pemberkatan or Resepsi"
        )

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TimePickerSelectorBox(
                label = "START TIME",
                timeText = session.startTime,
                onClick = onStartTimeClick,
                modifier = Modifier.weight(1f)
            )
            TimePickerSelectorBox(
                label = "END TIME",
                timeText = session.endTime,
                onClick = onEndTimeClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun TimePickerSelectorBox(
    label: String,
    timeText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 10.sp,
            letterSpacing = 1.2.sp,
            color = MutedSilver,
            modifier = Modifier.padding(bottom = 5.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(DeepAshSurface, RoundedCornerShape(8.dp))
                .border(1.dp, BorderStrokeGray, RoundedCornerShape(8.dp))
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = timeText,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 13.sp,
                color = PureWhite
            )
            Icon(
                imageVector = Icons.Default.AccessTime,
                contentDescription = label,
                tint = MutedSilver,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

/**
 * Removable Verified Guest Chips grid (`Elena Vance ×`, etc.) for `CreateEventScreen` and `AdminEventSettingsScreen`.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VerifiedGuestChipsFlow(
    guests: List<String>,
    onRemoveGuest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        guests.forEach { guestName ->
            VerifiedGuestChip(
                guestName = guestName,
                onRemove = { onRemoveGuest(guestName) }
            )
        }
    }
}

@Composable
fun VerifiedGuestChip(
    guestName: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .background(CharcoalGray, shape)
            .border(1.dp, BorderStrokeGray, shape)
            .padding(start = 14.dp, end = 8.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = guestName,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = PureWhite
        )
        Spacer(modifier = Modifier.width(6.dp))
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(shape)
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "×",
                fontFamily = InterFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = MutedSilver
            )
        }
    }
}

/**
 * Time-based session filter pill chip used in `EventGalleryScreen`'s `LazyRow`.
 */
@Composable
fun SessionFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(50)
    val bgColor = if (selected) PureWhite else CharcoalGray
    val textColor = if (selected) ObsidianBlack else MutedSilver
    val borderColor = if (selected) PureWhite else BorderStrokeGray

    Box(
        modifier = modifier
            .clip(shape)
            .background(bgColor, shape)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontFamily = InterFontFamily,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            fontSize = 13.sp,
            color = textColor
        )
    }
}

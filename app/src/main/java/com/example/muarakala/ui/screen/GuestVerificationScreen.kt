package com.example.muarakala.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import com.example.muarakala.ui.widgets.MonochromeAlertBanner
import com.example.muarakala.ui.widgets.MuaraKalaAmbientBackground
import com.example.muarakala.ui.widgets.MuaraKalaTextField
import com.example.muarakala.ui.widgets.MuaraKalaTopBar
import com.example.muarakala.ui.widgets.MuaraKalaVectorEmblem
import com.example.muarakala.ui.widgets.SolidWhitePillButton
import com.example.muarakala.ui.widgets.TelemetryMicroBadge
import com.example.muarakala.ui.widgets.drawCardWaterAndLensCornerAccents
import com.example.muarakala.util.Resource
import com.example.muarakala.viewmodel.GuestViewModel

/**
 * Screen 2: Guest Verification (`GuestVerificationScreen.kt`)
 * - Top-left uniform borderless `← Back`. Header `"Verify Your Invitation"`.
 * - Input field for `"FULL NAME / USERNAME"`. Calls repository to verify if the entered name
 *   exists in the PostgreSQL `guests` table for that event. Displays inline error if unmatched.
 *   Once verified, saves `guestName` in `GuestViewModel` and locks the session.
 */
@Composable
fun GuestVerificationScreen(
    guestViewModel: GuestViewModel,
    onBack: () -> Unit,
    onVerifiedNavigateToEventHub: () -> Unit
) {
    val uiState by guestViewModel.uiState.collectAsStateWithLifecycle()
    val activeEvent = uiState.activeEvent
    val verificationState = uiState.verificationState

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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MuaraKalaVectorEmblem(size = 44.dp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Verify Your Invitation",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = activeEvent?.let {
                            "Event: ${it.name} (${it.date})"
                        } ?: "Enter the exact name registered on the event guest list.",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        color = MutedSilver
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    // Verification card container (strictly no registered guest list autofill chips)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(CharcoalGray, RoundedCornerShape(14.dp))
                            .border(1.dp, BorderStrokeGray, RoundedCornerShape(14.dp))
                            .drawBehind {
                                drawCardWaterAndLensCornerAccents()
                            }
                            .padding(20.dp)
                    ) {
                        MuaraKalaTextField(
                            value = uiState.guestVerificationInput,
                            onValueChange = guestViewModel::updateGuestNameInput,
                            label = "FULL NAME / USERNAME",
                            placeholder = "Enter your full name",
                            isError = verificationState is Resource.Error,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    guestViewModel.verifyInvitationAndLockSession(
                                        onVerifiedNavigate = onVerifiedNavigateToEventHub
                                    )
                                }
                            )
                        )

                        if (verificationState is Resource.Error) {
                            Spacer(modifier = Modifier.height(14.dp))
                            MonochromeAlertBanner(
                                message = verificationState.message,
                                isError = true
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Once verified, your guest session will be locked for watermark attribution.",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 10.sp,
                        letterSpacing = 1.1.sp,
                        color = MutedSilver,
                        modifier = Modifier.padding(bottom = 14.dp)
                    )

                    SolidWhitePillButton(
                        text = "Verify & Enter Event",
                        isLoading = verificationState is Resource.Loading,
                        onClick = {
                            guestViewModel.verifyInvitationAndLockSession(
                                onVerifiedNavigate = onVerifiedNavigateToEventHub
                            )
                        }
                    )
                }
            }
        }
    }
}

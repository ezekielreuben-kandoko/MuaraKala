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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
import com.example.muarakala.viewmodel.AdminViewModel

/**
 * Screen 7: Admin Login (`AdminLoginScreen.kt`)
 * - Top-left uniform borderless `← Back`.
 * - `RESTRICTED ACCESS • ADMIN` badge.
 * - Email/ID & Password inputs (with visibility toggle).
 * - `"Sign In as Admin"` authenticating against PostgreSQL `admins` table (`POST /api/admin/login`).
 */
@Composable
fun AdminLoginScreen(
    adminViewModel: AdminViewModel,
    onBack: () -> Unit,
    onAuthenticatedNavigateToDashboard: () -> Unit
) {
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    var isPasswordVisible by remember { mutableStateOf(false) }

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
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    MuaraKalaVectorEmblem(size = 46.dp)

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Admin Portal",
                        fontFamily = PlayfairDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        color = PureWhite
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Authenticate against the PostgreSQL administrator directory to manage events, QR tokens, and moderation.",
                        fontFamily = InterFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MutedSilver
                    )

                    Spacer(modifier = Modifier.height(26.dp))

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
                            value = uiState.loginEmail,
                            onValueChange = adminViewModel::onLoginEmailChanged,
                            label = "ADMIN EMAIL / ID",
                            placeholder = "admin@muarakala.id",
                            isError = uiState.loginState is Resource.Error,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            )
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        MuaraKalaTextField(
                            value = uiState.loginPassword,
                            onValueChange = adminViewModel::onLoginPasswordChanged,
                            label = "PASSWORD",
                            placeholder = "••••••••••••",
                            isError = uiState.loginState is Resource.Error,
                            visualTransformation = if (isPasswordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    adminViewModel.signInAsAdmin(
                                        onSuccessNavigate = onAuthenticatedNavigateToDashboard
                                    )
                                }
                            ),
                            trailingIcon = {
                                IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                    Icon(
                                        imageVector = if (isPasswordVisible) {
                                            Icons.Outlined.VisibilityOff
                                        } else {
                                            Icons.Outlined.Visibility
                                        },
                                        contentDescription = "Toggle Password Visibility",
                                        tint = MutedSilver
                                    )
                                }
                            }
                        )

                        val loginState = uiState.loginState
                        if (loginState is Resource.Error) {
                            Spacer(modifier = Modifier.height(14.dp))
                            MonochromeAlertBanner(
                                message = loginState.message,
                                isError = true
                            )
                        }
                    }
                }

                SolidWhitePillButton(
                    text = "Sign In as Admin",
                    isLoading = uiState.loginState is Resource.Loading,
                    onClick = {
                        adminViewModel.signInAsAdmin(
                            onSuccessNavigate = onAuthenticatedNavigateToDashboard
                        )
                    },
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }
        }
    }
}

package com.example.muarakala.ui.widgets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.muarakala.ui.theme.BorderStrokeGray
import com.example.muarakala.ui.theme.CharcoalGray
import com.example.muarakala.ui.theme.DangerCrimson
import com.example.muarakala.ui.theme.DangerSurface
import com.example.muarakala.ui.theme.InterFontFamily
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PureWhite

/**
 * STRICT GLOBAL NAVIGATION RULE:
 * Uniform Borderless `← Back` Button used across every screen except Homepage (`ScanQrScreen.kt`).
 * Uses `Icons.AutoMirrored.Filled.ArrowBack` + `"Back"` text (`14.sp` Inter Medium in `MutedSilver`),
 * with NO pill outline, NO circular border, and NO background fill.
 */
@Composable
fun UniformBorderlessBackButton(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onBack
            )
            .padding(vertical = 8.dp, horizontal = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back",
            tint = MutedSilver,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Back",
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            color = MutedSilver
        )
    }
}

/**
 * Top navigation header bar combining the uniform borderless `← Back` button on the top-left,
 * an optional centered brand or section title, and an optional top-right telemetry label or action.
 */
@Composable
fun MuaraKalaTopBar(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    centerTitle: (@Composable () -> Unit)? = null,
    rightAction: (@Composable () -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        UniformBorderlessBackButton(
            onBack = onBack,
            modifier = Modifier.align(Alignment.CenterStart)
        )
        if (centerTitle != null) {
            Box(modifier = Modifier.align(Alignment.Center)) {
                centerTitle()
            }
        }
        if (rightAction != null) {
            Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                rightAction()
            }
        }
    }
}

/**
 * Camera telemetry monospace micro-label (e.g., `35MM • F/1.4`, `EXP 01`, `GUEST PASS • ACTIVE`).
 */
@Composable
fun TelemetryMicroBadge(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color = MutedSilver,
    showBorder: Boolean = false
) {
    val boxMod = if (showBorder) {
        modifier
            .border(1.dp, BorderStrokeGray, RoundedCornerShape(4.dp))
            .background(CharcoalGray.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp)
    } else {
        modifier
    }
    Box(modifier = boxMod) {
        Text(
            text = text.uppercase(),
            fontFamily = JetBrainsMonoFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 1.5.sp,
            color = textColor
        )
    }
}

/**
 * Primary Solid White Pill Button (`PureWhite` fill with `ObsidianBlack` text).
 */
@Composable
fun SolidWhitePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = PureWhite,
            contentColor = ObsidianBlack,
            disabledContainerColor = PureWhite.copy(alpha = 0.35f),
            disabledContentColor = ObsidianBlack.copy(alpha = 0.6f)
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 15.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color = ObsidianBlack,
                strokeWidth = 2.dp,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = ObsidianBlack,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            letterSpacing = 0.3.sp,
            color = ObsidianBlack
        )
    }
}

/**
 * Secondary `1.dp` White/Silver Outline Pill Button.
 */
@Composable
fun OutlineMonochromePillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    borderColor: Color = PureWhite.copy(alpha = 0.75f),
    textColor: Color = PureWhite,
    leadingIcon: ImageVector? = null
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, if (enabled) borderColor else BorderStrokeGray),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = textColor
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            fontFamily = InterFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            letterSpacing = 0.3.sp,
            color = textColor
        )
    }
}

/**
 * Standardized Monochrome Input TextField with `JetBrains Mono` micro-label header.
 */
@Composable
fun MuaraKalaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        if (label.isNotBlank()) {
            Text(
                text = label.uppercase(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                letterSpacing = 1.4.sp,
                color = if (isError) DangerCrimson else MutedSilver,
                modifier = Modifier.padding(bottom = 6.dp)
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontFamily = InterFontFamily,
                    fontSize = 14.sp,
                    color = MutedSilver.copy(alpha = 0.65f)
                )
            },
            singleLine = singleLine,
            isError = isError,
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = CharcoalGray,
                unfocusedContainerColor = CharcoalGray,
                errorContainerColor = CharcoalGray,
                focusedTextColor = PureWhite,
                unfocusedTextColor = PureWhite,
                focusedBorderColor = PureWhite,
                unfocusedBorderColor = BorderStrokeGray,
                errorBorderColor = DangerCrimson,
                cursorColor = PureWhite
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * Inline status / error notification banner in high-contrast monochrome style.
 */
@Composable
fun MonochromeAlertBanner(
    message: String,
    isError: Boolean = true,
    modifier: Modifier = Modifier
) {
    val borderCol = if (isError) DangerCrimson.copy(alpha = 0.7f) else PureWhite.copy(alpha = 0.5f)
    val bgCol = if (isError) DangerSurface else CharcoalGray
    val txtCol = if (isError) DangerCrimson else PureWhite

    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, borderCol, RoundedCornerShape(8.dp))
            .background(bgCol, RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 11.dp)
    ) {
        Text(
            text = message,
            fontFamily = InterFontFamily,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = txtCol
        )
    }
}

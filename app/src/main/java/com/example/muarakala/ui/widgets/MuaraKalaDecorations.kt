package com.example.muarakala.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.muarakala.ui.theme.JetBrainsMonoFontFamily
import com.example.muarakala.ui.theme.MutedSilver
import com.example.muarakala.ui.theme.ObsidianBlack
import com.example.muarakala.ui.theme.PlayfairDisplayFontFamily
import com.example.muarakala.ui.theme.PureWhite
import com.example.muarakala.ui.theme.WaterLineSlate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Custom Jetpack Compose Canvas Vector Logo for MuaraKala:
 * Three graceful S-curved river streams ("Muara") flow together and spiral seamlessly
 * into a 6-blade camera lens aperture ("Kala").
 */
@Composable
fun MuaraKalaVectorEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    primaryColor: Color = PureWhite,
    accentColor: Color = MutedSilver,
    backgroundColor: Color? = null
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)
        val outerRadius = w * 0.42f
        val innerRadius = w * 0.19f
        val strokePx = (w * 0.032f).coerceAtLeast(1.4.dp.toPx())

        if (backgroundColor != null) {
            drawCircle(
                color = backgroundColor,
                radius = w * 0.48f,
                center = center
            )
        }

        // 1. Outer lens ring with subtle calibration breaks
        for (i in 0 until 3) {
            drawArc(
                color = accentColor.copy(alpha = 0.65f),
                startAngle = i * 120f + 12f,
                sweepAngle = 96f,
                useCenter = false,
                topLeft = Offset(center.x - outerRadius, center.y - outerRadius),
                size = Size(outerRadius * 2f, outerRadius * 2f),
                style = Stroke(width = strokePx * 0.75f, cap = StrokeCap.Round)
            )
        }

        // 2. Three graceful S-curved river streams converging from bottom-left / outer rim into the aperture
        for (streamIdx in -1..1) {
            val offsetPhase = streamIdx * (w * 0.085f)
            val streamPath = Path().apply {
                moveTo(w * 0.10f, h * 0.84f + offsetPhase * 0.45f)
                cubicTo(
                    w * 0.28f, h * (0.94f + streamIdx * 0.05f),
                    w * 0.34f, h * (0.58f - streamIdx * 0.06f),
                    center.x - innerRadius * 0.6f, center.y + offsetPhase * 0.4f
                )
            }
            drawPath(
                path = streamPath,
                color = if (streamIdx == 0) primaryColor else accentColor.copy(alpha = 0.85f),
                style = Stroke(
                    width = if (streamIdx == 0) strokePx else strokePx * 0.8f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }

        // 3. 6-Blade Camera Lens Aperture spiral inside the estuary convergence
        drawCircle(
            color = primaryColor,
            radius = innerRadius * 1.38f,
            center = center,
            style = Stroke(width = strokePx)
        )

        val bladeCount = 6
        val bladeOuterR = innerRadius * 1.35f
        val bladeInnerR = innerRadius * 0.58f

        for (i in 0 until bladeCount) {
            val startAngleRad = (i * 60.0) * PI / 180.0
            val endAngleRad = ((i * 60.0) + 75.0) * PI / 180.0

            val startPt = Offset(
                x = center.x + (bladeOuterR * cos(startAngleRad)).toFloat(),
                y = center.y + (bladeOuterR * sin(startAngleRad)).toFloat()
            )
            val endPt = Offset(
                x = center.x + (bladeInnerR * cos(endAngleRad)).toFloat(),
                y = center.y + (bladeInnerR * sin(endAngleRad)).toFloat()
            )
            val ctrlPt = Offset(
                x = center.x + (bladeInnerR * 1.15f * cos(startAngleRad + 0.55)).toFloat(),
                y = center.y + (bladeInnerR * 1.15f * sin(startAngleRad + 0.55)).toFloat()
            )

            val bladePath = Path().apply {
                moveTo(startPt.x, startPt.y)
                quadraticTo(ctrlPt.x, ctrlPt.y, endPt.x, endPt.y)
            }
            drawPath(
                path = bladePath,
                color = primaryColor.copy(alpha = 0.92f),
                style = Stroke(width = strokePx * 0.85f, cap = StrokeCap.Round)
            )
        }

        // Center optical pupil dot
        drawCircle(
            color = primaryColor,
            radius = strokePx * 0.85f,
            center = center
        )
    }
}

/**
 * MuaraKala Brand Lockup combining the Custom Canvas Vector Logo with the
 * `"MuaraKala"` Playfair Display Serif wordmark and optional subtitle.
 */
@Composable
fun MuaraKalaBrandLockup(
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    compact: Boolean = false
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        MuaraKalaVectorEmblem(
            size = if (compact) 42.dp else 58.dp
        )
        Spacer(modifier = Modifier.height(if (compact) 6.dp else 10.dp))
        Text(
            text = "MuaraKala",
            fontFamily = PlayfairDisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = if (compact) 24.sp else 32.sp,
            letterSpacing = 0.5.sp,
            color = PureWhite
        )
        if (!subtitle.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontFamily = PlayfairDisplayFontFamily,
                fontStyle = FontStyle.Italic,
                fontSize = 14.sp,
                color = MutedSilver,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Dual Background Motif Canvas Layer:
 * Uncluttered `1.dp` line art drawn behind headers and screens combining:
 * 1. 3–5 parallel S-curved river stream lines (`WaterLineSlate`)
 * 2. Faint concentric camera lens/aperture arcs and subtle calibration ticks
 */
@Composable
fun MuaraKalaAmbientBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke1Dp = 1.dp.toPx()
            val w = size.width
            val h = size.height

            // 1. 4 Parallel S-curved river stream lines sweeping across top/middle background
            for (i in 0 until 4) {
                val yShift = i * 16.dp.toPx()
                val riverPath = Path().apply {
                    moveTo(-w * 0.05f, h * 0.16f + yShift)
                    cubicTo(
                        w * 0.28f, h * 0.08f + yShift,
                        w * 0.68f, h * 0.27f + yShift,
                        w * 1.05f, h * 0.18f + yShift
                    )
                }
                drawPath(
                    path = riverPath,
                    color = WaterLineSlate,
                    style = Stroke(width = stroke1Dp)
                )
            }

            // Secondary subtle bottom estuary wave lines
            for (i in 0 until 3) {
                val yShift = i * 14.dp.toPx()
                val lowerRiver = Path().apply {
                    moveTo(-w * 0.05f, h * 0.84f + yShift)
                    cubicTo(
                        w * 0.35f, h * 0.91f + yShift,
                        w * 0.72f, h * 0.77f + yShift,
                        w * 1.05f, h * 0.85f + yShift
                    )
                }
                drawPath(
                    path = lowerRiver,
                    color = WaterLineSlate.copy(alpha = 0.25f),
                    style = Stroke(width = stroke1Dp)
                )
            }

            // 2. Faint concentric camera lens & aperture rings around upper-center axis
            val lensCenter = Offset(w * 0.86f, h * 0.14f)
            val radii = listOf(58.dp.toPx(), 92.dp.toPx(), 128.dp.toPx())
            radii.forEachIndexed { idx, radius ->
                drawArc(
                    color = WaterLineSlate.copy(alpha = 0.32f - idx * 0.06f),
                    startAngle = 35f,
                    sweepAngle = 230f,
                    useCenter = false,
                    topLeft = Offset(lensCenter.x - radius, lensCenter.y - radius),
                    size = Size(radius * 2f, radius * 2f),
                    style = Stroke(width = stroke1Dp)
                )
            }
        }
        content()
    }
}

/**
 * Subtle decorative water-flow & lens-arc accent drawn inside card corners.
 */
fun DrawScope.drawCardWaterAndLensCornerAccents(
    lineColor: Color = WaterLineSlate,
    bracketColor: Color = MutedSilver.copy(alpha = 0.45f)
) {
    val strokePx = 1.dp.toPx()
    val w = size.width
    val h = size.height

    // 3 parallel S-curved river lines in bottom-right corner
    for (i in 0 until 3) {
        val offset = i * 9.dp.toPx()
        val path = Path().apply {
            moveTo(w * 0.48f, h + offset * 0.3f)
            cubicTo(
                w * 0.68f, h * 0.74f + offset,
                w * 0.85f, h * 0.88f - offset * 0.5f,
                w + 8f, h * 0.52f + offset
            )
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = strokePx)
        )
    }

    // Concentric camera lens arc in top-right corner
    val r1 = 36.dp.toPx()
    val r2 = 54.dp.toPx()
    drawArc(
        color = lineColor,
        startAngle = 95f,
        sweepAngle = 80f,
        useCenter = false,
        topLeft = Offset(w - r1, -r1),
        size = Size(r1 * 2f, r1 * 2f),
        style = Stroke(width = strokePx)
    )
    drawArc(
        color = lineColor,
        startAngle = 95f,
        sweepAngle = 80f,
        useCenter = false,
        topLeft = Offset(w - r2, -r2),
        size = Size(r2 * 2f, r2 * 2f),
        style = Stroke(width = strokePx)
    )

    // Viewfinder corner crop brackets (top-left & bottom-right)
    val pad = 8.dp.toPx()
    val len = 10.dp.toPx()
    // Top-left bracket
    drawLine(bracketColor, Offset(pad, pad), Offset(pad + len, pad), strokeWidth = strokePx)
    drawLine(bracketColor, Offset(pad, pad), Offset(pad, pad + len), strokeWidth = strokePx)
    // Bottom-right bracket
    drawLine(bracketColor, Offset(w - pad, h - pad), Offset(w - pad - len, h - pad), strokeWidth = strokePx)
    drawLine(bracketColor, Offset(w - pad, h - pad), Offset(w - pad, h - pad - len), strokeWidth = strokePx)
}

/**
 * Filmstrip Section Divider (`•••••••• TIMELINE ••••••••`) used in Admin Event creation/settings forms.
 */
@Composable
fun FilmstripDivider(
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = "••••••••  ${label.uppercase()}  ••••••••",
            fontFamily = JetBrainsMonoFontFamily,
            fontSize = 11.sp,
            letterSpacing = 2.2.sp,
            color = MutedSilver,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Draws a square QR / Camera Viewfinder frame with crisp white corner brackets,
 * center `+` crosshair, sweeping river-flow lines, and faint concentric lens rings.
 */
@Composable
fun ViewfinderOverlayDecorations(
    modifier: Modifier = Modifier,
    bracketColor: Color = PureWhite,
    showRiverAndRings: Boolean = true
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)
        val stroke1Dp = 1.dp.toPx()
        val bracketStroke = 2.dp.toPx()

        if (showRiverAndRings) {
            // Concentric lens rings
            listOf(w * 0.30f, w * 0.42f, w * 0.54f).forEachIndexed { idx, radius ->
                drawCircle(
                    color = WaterLineSlate.copy(alpha = 0.42f - idx * 0.08f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = stroke1Dp)
                )
            }

            // Sweeping river-flow lines across the viewfinder
            for (i in -1..1) {
                val shift = i * 18.dp.toPx()
                val path = Path().apply {
                    moveTo(0f, center.y + shift + 24.dp.toPx())
                    cubicTo(
                        w * 0.32f, center.y - 34.dp.toPx() + shift,
                        w * 0.68f, center.y + 38.dp.toPx() + shift,
                        w, center.y - 18.dp.toPx() + shift
                    )
                }
                drawPath(
                    path = path,
                    color = WaterLineSlate.copy(alpha = 0.55f),
                    style = Stroke(width = stroke1Dp)
                )
            }
        }

        // Crisp white corner crop brackets
        val inset = 2.dp.toPx()
        val cornerLen = 26.dp.toPx()

        // Top-Left
        drawLine(bracketColor, Offset(inset, inset), Offset(inset + cornerLen, inset), bracketStroke, StrokeCap.Square)
        drawLine(bracketColor, Offset(inset, inset), Offset(inset, inset + cornerLen), bracketStroke, StrokeCap.Square)

        // Top-Right
        drawLine(bracketColor, Offset(w - inset, inset), Offset(w - inset - cornerLen, inset), bracketStroke, StrokeCap.Square)
        drawLine(bracketColor, Offset(w - inset, inset), Offset(w - inset, inset + cornerLen), bracketStroke, StrokeCap.Square)

        // Bottom-Left
        drawLine(bracketColor, Offset(inset, h - inset), Offset(inset + cornerLen, h - inset), bracketStroke, StrokeCap.Square)
        drawLine(bracketColor, Offset(inset, h - inset), Offset(inset, h - inset - cornerLen), bracketStroke, StrokeCap.Square)

        // Bottom-Right
        drawLine(bracketColor, Offset(w - inset, h - inset), Offset(w - inset - cornerLen, h - inset), bracketStroke, StrokeCap.Square)
        drawLine(bracketColor, Offset(w - inset, h - inset), Offset(w - inset, h - inset - cornerLen), bracketStroke, StrokeCap.Square)

        // Center '+' crosshair
        val crossArm = 10.dp.toPx()
        drawLine(
            color = bracketColor.copy(alpha = 0.78f),
            start = Offset(center.x - crossArm, center.y),
            end = Offset(center.x + crossArm, center.y),
            strokeWidth = stroke1Dp
        )
        drawLine(
            color = bracketColor.copy(alpha = 0.78f),
            start = Offset(center.x, center.y - crossArm),
            end = Offset(center.x, center.y + crossArm),
            strokeWidth = stroke1Dp
        )
    }
}

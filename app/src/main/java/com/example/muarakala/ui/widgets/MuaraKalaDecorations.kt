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

        drawEmblemOuterRing(center, outerRadius, strokePx, accentColor)
        drawEmblemRiverStreams(center, innerRadius, w, h, strokePx, primaryColor, accentColor)
        drawEmblemAperture(center, innerRadius, strokePx, primaryColor)
    }
}

private fun DrawScope.drawEmblemOuterRing(
    center: Offset,
    radius: Float,
    strokeWidth: Float,
    accentColor: Color
) {
    for (segment in 0 until 3) {
        drawArc(
            color = accentColor.copy(alpha = 0.65f),
            startAngle = segment * 120f + 12f,
            sweepAngle = 96f,
            useCenter = false,
            topLeft = Offset(center.x - radius, center.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokeWidth * 0.75f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawEmblemRiverStreams(
    center: Offset,
    innerRadius: Float,
    canvasWidth: Float,
    canvasHeight: Float,
    strokeWidth: Float,
    primaryColor: Color,
    accentColor: Color
) {
    for (streamIndex in -1..1) {
        val offsetPhase = streamIndex * (canvasWidth * 0.085f)
        val streamPath = Path().apply {
            moveTo(canvasWidth * 0.10f, canvasHeight * 0.84f + offsetPhase * 0.45f)
            cubicTo(
                canvasWidth * 0.28f, canvasHeight * (0.94f + streamIndex * 0.05f),
                canvasWidth * 0.34f, canvasHeight * (0.58f - streamIndex * 0.06f),
                center.x - innerRadius * 0.6f, center.y + offsetPhase * 0.4f
            )
        }
        drawPath(
            path = streamPath,
            color = if (streamIndex == 0) primaryColor else accentColor.copy(alpha = 0.85f),
            style = Stroke(
                width = if (streamIndex == 0) strokeWidth else strokeWidth * 0.8f,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )
    }
}

private fun DrawScope.drawEmblemAperture(
    center: Offset,
    innerRadius: Float,
    strokeWidth: Float,
    color: Color
) {
    drawCircle(
        color = color,
        radius = innerRadius * 1.38f,
        center = center,
        style = Stroke(width = strokeWidth)
    )

    val bladeCount = 6
    val bladeOuterRadius = innerRadius * 1.35f
    val bladeInnerRadius = innerRadius * 0.58f

    for (bladeIndex in 0 until bladeCount) {
        val startAngleRad = (bladeIndex * 60.0) * PI / 180.0
        val endAngleRad = ((bladeIndex * 60.0) + 75.0) * PI / 180.0

        val startPoint = Offset(
            x = center.x + (bladeOuterRadius * cos(startAngleRad)).toFloat(),
            y = center.y + (bladeOuterRadius * sin(startAngleRad)).toFloat()
        )
        val endPoint = Offset(
            x = center.x + (bladeInnerRadius * cos(endAngleRad)).toFloat(),
            y = center.y + (bladeInnerRadius * sin(endAngleRad)).toFloat()
        )
        val controlPoint = Offset(
            x = center.x + (bladeInnerRadius * 1.15f * cos(startAngleRad + 0.55)).toFloat(),
            y = center.y + (bladeInnerRadius * 1.15f * sin(startAngleRad + 0.55)).toFloat()
        )

        val bladePath = Path().apply {
            moveTo(startPoint.x, startPoint.y)
            quadraticTo(controlPoint.x, controlPoint.y, endPoint.x, endPoint.y)
        }
        drawPath(
            path = bladePath,
            color = color.copy(alpha = 0.92f),
            style = Stroke(width = strokeWidth * 0.85f, cap = StrokeCap.Round)
        )
    }

    drawCircle(
        color = color,
        radius = strokeWidth * 0.85f,
        center = center
    )
}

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

            drawAmbientRiverLines(w, h, stroke1Dp)
            drawAmbientEstuaryLines(w, h, stroke1Dp)
            drawAmbientLensArcs(w, h, stroke1Dp)
        }
        content()
    }
}

private fun DrawScope.drawAmbientRiverLines(w: Float, h: Float, strokeWidth: Float) {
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
            style = Stroke(width = strokeWidth)
        )
    }
}

private fun DrawScope.drawAmbientEstuaryLines(w: Float, h: Float, strokeWidth: Float) {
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
            style = Stroke(width = strokeWidth)
        )
    }
}

private fun DrawScope.drawAmbientLensArcs(w: Float, h: Float, strokeWidth: Float) {
    val lensCenter = Offset(w * 0.86f, h * 0.14f)
    val radii = listOf(58.dp.toPx(), 92.dp.toPx(), 128.dp.toPx())
    radii.forEachIndexed { index, radius ->
        drawArc(
            color = WaterLineSlate.copy(alpha = 0.32f - index * 0.06f),
            startAngle = 35f,
            sweepAngle = 230f,
            useCenter = false,
            topLeft = Offset(lensCenter.x - radius, lensCenter.y - radius),
            size = Size(radius * 2f, radius * 2f),
            style = Stroke(width = strokeWidth)
        )
    }
}

fun DrawScope.drawCardWaterAndLensCornerAccents(
    lineColor: Color = WaterLineSlate,
    bracketColor: Color = MutedSilver.copy(alpha = 0.45f)
) {
    val strokePx = 1.dp.toPx()
    val w = size.width
    val h = size.height

    drawCardRiverCornerLines(w, h, strokePx, lineColor)
    drawCardLensCornerArcs(w, strokePx, lineColor)
    drawCardCropBrackets(w, h, strokePx, bracketColor)
}

private fun DrawScope.drawCardRiverCornerLines(
    w: Float,
    h: Float,
    strokeWidth: Float,
    color: Color
) {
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
            color = color,
            style = Stroke(width = strokeWidth)
        )
    }
}

private fun DrawScope.drawCardLensCornerArcs(
    w: Float,
    strokeWidth: Float,
    color: Color
) {
    val innerRadius = 36.dp.toPx()
    val outerRadius = 54.dp.toPx()
    drawArc(
        color = color,
        startAngle = 95f,
        sweepAngle = 80f,
        useCenter = false,
        topLeft = Offset(w - innerRadius, -innerRadius),
        size = Size(innerRadius * 2f, innerRadius * 2f),
        style = Stroke(width = strokeWidth)
    )
    drawArc(
        color = color,
        startAngle = 95f,
        sweepAngle = 80f,
        useCenter = false,
        topLeft = Offset(w - outerRadius, -outerRadius),
        size = Size(outerRadius * 2f, outerRadius * 2f),
        style = Stroke(width = strokeWidth)
    )
}

private fun DrawScope.drawCardCropBrackets(
    w: Float,
    h: Float,
    strokeWidth: Float,
    color: Color
) {
    val pad = 8.dp.toPx()
    val len = 10.dp.toPx()

    drawLine(color, Offset(pad, pad), Offset(pad + len, pad), strokeWidth = strokeWidth)
    drawLine(color, Offset(pad, pad), Offset(pad, pad + len), strokeWidth = strokeWidth)

    drawLine(color, Offset(w - pad, h - pad), Offset(w - pad - len, h - pad), strokeWidth = strokeWidth)
    drawLine(color, Offset(w - pad, h - pad), Offset(w - pad, h - pad - len), strokeWidth = strokeWidth)
}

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
            drawViewfinderLensRings(w, center, stroke1Dp)
            drawViewfinderRiverLines(w, center, stroke1Dp)
        }

        drawViewfinderCornerBrackets(w, h, bracketColor, bracketStroke)
        drawViewfinderCrosshair(center, bracketColor, stroke1Dp)
    }
}

private fun DrawScope.drawViewfinderLensRings(
    w: Float,
    center: Offset,
    strokeWidth: Float
) {
    listOf(w * 0.30f, w * 0.42f, w * 0.54f).forEachIndexed { index, radius ->
        drawCircle(
            color = WaterLineSlate.copy(alpha = 0.42f - index * 0.08f),
            radius = radius,
            center = center,
            style = Stroke(width = strokeWidth)
        )
    }
}

private fun DrawScope.drawViewfinderRiverLines(
    w: Float,
    center: Offset,
    strokeWidth: Float
) {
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
            style = Stroke(width = strokeWidth)
        )
    }
}

private fun DrawScope.drawViewfinderCornerBrackets(
    w: Float,
    h: Float,
    bracketColor: Color,
    bracketStroke: Float
) {
    val inset = 2.dp.toPx()
    val cornerLen = 26.dp.toPx()

    drawLine(bracketColor, Offset(inset, inset), Offset(inset + cornerLen, inset), bracketStroke, StrokeCap.Square)
    drawLine(bracketColor, Offset(inset, inset), Offset(inset, inset + cornerLen), bracketStroke, StrokeCap.Square)

    drawLine(bracketColor, Offset(w - inset, inset), Offset(w - inset - cornerLen, inset), bracketStroke, StrokeCap.Square)
    drawLine(bracketColor, Offset(w - inset, inset), Offset(w - inset, inset + cornerLen), bracketStroke, StrokeCap.Square)

    drawLine(bracketColor, Offset(inset, h - inset), Offset(inset + cornerLen, h - inset), bracketStroke, StrokeCap.Square)
    drawLine(bracketColor, Offset(inset, h - inset), Offset(inset, h - inset - cornerLen), bracketStroke, StrokeCap.Square)

    drawLine(bracketColor, Offset(w - inset, h - inset), Offset(w - inset - cornerLen, h - inset), bracketStroke, StrokeCap.Square)
    drawLine(bracketColor, Offset(w - inset, h - inset), Offset(w - inset, h - inset - cornerLen), bracketStroke, StrokeCap.Square)
}

private fun DrawScope.drawViewfinderCrosshair(
    center: Offset,
    color: Color,
    strokeWidth: Float
) {
    val crossArm = 10.dp.toPx()
    drawLine(
        color = color.copy(alpha = 0.78f),
        start = Offset(center.x - crossArm, center.y),
        end = Offset(center.x + crossArm, center.y),
        strokeWidth = strokeWidth
    )
    drawLine(
        color = color.copy(alpha = 0.78f),
        start = Offset(center.x, center.y - crossArm),
        end = Offset(center.x, center.y + crossArm),
        strokeWidth = strokeWidth
    )
}

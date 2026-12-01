package com.example.muarakala.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.Typeface
import androidx.exifinterface.media.ExifInterface
import java.io.File

/**
 * Bitmap manipulation utilities for the 25% milestone camera flow:
 * 1. Decodes captured bitmaps while respecting EXIF orientation.
 * 2. Embeds the permanent watermark "MuaraKala | Taken By [Username]" onto the bottom of captured bitmaps.
 * 3. Provides an offline editorial fallback frame for failed captures.
 */
object ImageProcessor {

    /**
     * Decodes a Bitmap from a local File path while respecting EXIF orientation.
     */
    fun decodeBitmapWithExif(file: File, maxDimension: Int = 2048): Bitmap? {
        if (!file.exists()) return null
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOptions)

        var sampleSize = 1
        while (boundsOptions.outWidth / sampleSize > maxDimension ||
            boundsOptions.outHeight / sampleSize > maxDimension
        ) {
            sampleSize *= 2
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val rawBitmap = BitmapFactory.decodeFile(file.absolutePath, decodeOptions) ?: return null

        return try {
            val exif = ExifInterface(file.absolutePath)
            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val rotationDegrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true)
            } else {
                rawBitmap
            }
        } catch (_: Exception) {
            rawBitmap
        }
    }

    /**
     * Burns the permanent bottom watermark `"MuaraKala | Taken By [Username]"` onto a mutable copy
     * of [sourceBitmap] with a dark bottom gradient bar and subtle water-flow line accent.
     */
    fun burnPermanentWatermark(sourceBitmap: Bitmap, guestName: String): Bitmap {
        val width = sourceBitmap.width.coerceAtLeast(100)
        val height = sourceBitmap.height.coerceAtLeast(100)
        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)

        // Draw original photo
        canvas.drawBitmap(sourceBitmap, 0f, 0f, null)

        // Draw bottom dark gradient backdrop for high-contrast watermark legibility
        val gradientHeight = (height * 0.14f).coerceAtLeast(72f)
        val gradientTop = height - gradientHeight
        val gradientPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                gradientTop,
                0f,
                height.toFloat(),
                intArrayOf(
                    Color.argb(0, 10, 10, 10),
                    Color.argb(185, 10, 10, 10),
                    Color.argb(235, 10, 10, 10)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, gradientTop, width.toFloat(), height.toFloat(), gradientPaint)

        // Draw subtle top rule line above watermark bar
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 255, 255, 255)
            strokeWidth = (width * 0.0018f).coerceAtLeast(1.5f)
        }
        val horizontalPadding = width * 0.045f
        val barBaselineY = height - (height * 0.036f).coerceAtLeast(24f)

        // Configure watermark typography: "MuaraKala | Taken By [Username]"
        val watermarkText = "MuaraKala | Taken By ${guestName.ifBlank { "Guest" }}"
        val textSizePx = (width * 0.031f).coerceIn(22f, 64f)
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            setShadowLayer(6f, 0f, 2f, Color.argb(200, 0, 0, 0))
            letterSpacing = 0.04f
        }

        val textBounds = Rect()
        textPaint.getTextBounds(watermarkText, 0, watermarkText.length, textBounds)

        // Draw decorative thin line above the watermark text
        val ruleY = barBaselineY - textBounds.height() - (textSizePx * 0.45f)
        canvas.drawLine(horizontalPadding, ruleY, width - horizontalPadding, ruleY, linePaint)

        // Draw main watermark text aligned left
        canvas.drawText(watermarkText, horizontalPadding, barBaselineY, textPaint)

        // Draw camera telemetry micro-label on the right
        val telemetryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 200, 200, 205)
            textSize = (textSizePx * 0.62f).coerceAtLeast(14f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            letterSpacing = 0.1f
        }
        val telemetryText = "35MM • ARCHIVE"
        val telemetryWidth = telemetryPaint.measureText(telemetryText)
        if (horizontalPadding + textBounds.width() + 24f < width - horizontalPadding - telemetryWidth) {
            canvas.drawText(
                telemetryText,
                width - horizontalPadding - telemetryWidth,
                barBaselineY,
                telemetryPaint
            )
        }

        return result
    }

    /**
     * Creates a stylized monochrome darkroom frame if the device fails to capture a photo.
     */
    fun createFallbackEditorialBitmap(guestName: String, width: Int = 1080, height: Int = 1350): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.rgb(22, 22, 24))

        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(width / 2f, height / 2f, width * 0.28f, strokePaint)
        canvas.drawCircle(width / 2f, height / 2f, width * 0.18f, strokePaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("MuaraKala Archive Frame", width / 2f, height / 2f, titlePaint)
        return burnPermanentWatermark(bmp, guestName)
    }
}

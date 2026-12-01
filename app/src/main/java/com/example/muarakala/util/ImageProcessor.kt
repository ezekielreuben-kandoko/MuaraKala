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

object ImageProcessor {

    private const val DEFAULT_MAX_DIMENSION = 2048

    private const val MIN_WATERMARK_DIMENSION = 100

    private const val FALLBACK_GUEST_NAME = "Guest"

    private const val WATERMARK_PREFIX = "MuaraKala | Taken By "

    private const val TELEMETRY_TEXT = "35MM • ARCHIVE"

    private const val FALLBACK_FRAME_TITLE = "MuaraKala Archive Frame"

    fun decodeBitmapWithExif(file: File, maxDimension: Int = DEFAULT_MAX_DIMENSION): Bitmap? {
        if (!file.exists()) return null

        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, boundsOptions)

        val sampleSize = calculateSampleSize(
            width = boundsOptions.outWidth,
            height = boundsOptions.outHeight,
            maxDimension = maxDimension
        )

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOptions) ?: return null

        return rotateAccordingToExif(file, decoded)
    }

    private fun calculateSampleSize(width: Int, height: Int, maxDimension: Int): Int {
        var sampleSize = 1
        while (width / sampleSize > maxDimension || height / sampleSize > maxDimension) {
            sampleSize *= 2
        }
        return sampleSize
    }

    private fun rotateAccordingToExif(file: File, bitmap: Bitmap): Bitmap {
        return try {
            val orientation = ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
            val rotationDegrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (rotationDegrees == 0f) {
                bitmap
            } else {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            }
        } catch (_: Exception) {
            bitmap
        }
    }

    fun burnPermanentWatermark(sourceBitmap: Bitmap, guestName: String): Bitmap {
        val width = sourceBitmap.width.coerceAtLeast(MIN_WATERMARK_DIMENSION)
        val height = sourceBitmap.height.coerceAtLeast(MIN_WATERMARK_DIMENSION)

        val result = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        canvas.drawBitmap(sourceBitmap, 0f, 0f, null)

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

        val horizontalPadding = width * 0.045f
        val barBaselineY = height - (height * 0.036f).coerceAtLeast(24f)
        val textSizePx = (width * 0.031f).coerceIn(22f, 64f)
        val watermarkText = WATERMARK_PREFIX + guestName.ifBlank { FALLBACK_GUEST_NAME }

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 255, 255, 255)
            strokeWidth = (width * 0.0018f).coerceAtLeast(1.5f)
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = textSizePx
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            setShadowLayer(6f, 0f, 2f, Color.argb(200, 0, 0, 0))
            letterSpacing = 0.04f
        }
        val textBounds = Rect()
        textPaint.getTextBounds(watermarkText, 0, watermarkText.length, textBounds)

        val ruleY = barBaselineY - textBounds.height() - (textSizePx * 0.45f)
        canvas.drawLine(horizontalPadding, ruleY, width - horizontalPadding, ruleY, linePaint)
        canvas.drawText(watermarkText, horizontalPadding, barBaselineY, textPaint)

        val telemetryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(180, 200, 200, 205)
            textSize = (textSizePx * 0.62f).coerceAtLeast(14f)
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            letterSpacing = 0.1f
        }
        val telemetryWidth = telemetryPaint.measureText(TELEMETRY_TEXT)
        val telemetryFits = horizontalPadding + textBounds.width() + 24f <
            width - horizontalPadding - telemetryWidth
        if (telemetryFits) {
            canvas.drawText(
                TELEMETRY_TEXT,
                width - horizontalPadding - telemetryWidth,
                barBaselineY,
                telemetryPaint
            )
        }

        return result
    }

    fun createFallbackEditorialBitmap(
        guestName: String,
        width: Int = 1080,
        height: Int = 1350
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.rgb(22, 22, 24))

        val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(90, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        canvas.drawCircle(width / 2f, height / 2f, width * 0.28f, ringPaint)
        canvas.drawCircle(width / 2f, height / 2f, width * 0.18f, ringPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(FALLBACK_FRAME_TITLE, width / 2f, height / 2f, titlePaint)

        return burnPermanentWatermark(bitmap, guestName)
    }
}

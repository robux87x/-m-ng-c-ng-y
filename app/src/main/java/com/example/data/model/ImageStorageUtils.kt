package com.example.data.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.min

/**
 * Copies user-picked Photo Picker images into app-private storage (zero storage permissions needed),
 * honors EXIF orientation, and generates rounded-corner bitmaps safely sized for Android RemoteViews.
 */
object ImageStorageUtils {
    private const val DIR_NAME = "widget_backgrounds"
    private const val MAX_STORED_SIDE = 1080

    private fun backgroundDir(context: Context): File {
        return File(context.applicationContext.filesDir, DIR_NAME).apply {
            if (!exists()) mkdirs()
        }
    }

    /** Copies and optimizes an image selected via the zero-permission Photo Picker into app storage. */
    suspend fun copyPickedImageToInternal(context: Context, sourceUri: Uri): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val resolver = context.contentResolver
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, bounds)
                } ?: return@withContext null

                val srcW = bounds.outWidth
                val srcH = bounds.outHeight
                if (srcW <= 0 || srcH <= 0) return@withContext null

                var sampleSize = 1
                while ((srcW / sampleSize) > MAX_STORED_SIDE * 2 || (srcH / sampleSize) > MAX_STORED_SIDE * 2) {
                    sampleSize *= 2
                }

                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val decoded = resolver.openInputStream(sourceUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, decodeOpts)
                } ?: return@withContext null

                val orientation = runCatching {
                    resolver.openInputStream(sourceUri)?.use { input ->
                        ExifInterface(input).getAttributeInt(
                            ExifInterface.TAG_ORIENTATION,
                            ExifInterface.ORIENTATION_NORMAL
                        )
                    } ?: ExifInterface.ORIENTATION_NORMAL
                }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

                val rotated = applyExifOrientation(decoded, orientation)
                if (rotated !== decoded) decoded.recycle()

                val scaled = scaleDownIfNeeded(rotated, MAX_STORED_SIDE)
                if (scaled !== rotated) rotated.recycle()

                val targetFile = File(backgroundDir(context), "bg_${UUID.randomUUID()}.jpg")
                FileOutputStream(targetFile).use { out ->
                    scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
                }
                scaled.recycle()
                targetFile.absolutePath
            }.getOrNull()
        }

    fun deleteFileIfExists(path: String?) {
        if (path.isNullOrBlank()) return
        runCatching {
            val file = File(path)
            if (file.exists()) file.delete()
        }
    }

    /** Decodes a stored photo safely for Jetpack Compose previews. */
    fun decodePreviewBitmap(path: String?, maxSidePx: Int = 640): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            val maxDim = max(bounds.outWidth, bounds.outHeight)
            var sample = 1
            while (maxDim / sample > maxSidePx * 2) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(path, opts)
        }.getOrNull()
    }

    /**
     * Renders a crisp rounded-corner gradient bitmap for custom 16M RGB widget colors.
     * Sized conservatively so RemoteViews stays well below Android's 1MB Binder IPC cap.
     */
    fun createRoundedColorBitmap(
        startColor: Int,
        endColor: Int,
        widthPx: Int,
        heightPx: Int,
        cornerRadiusPx: Float,
        horizontal: Boolean
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rect = RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                if (horizontal) widthPx.toFloat() else widthPx.toFloat(),
                if (horizontal) 0f else heightPx.toFloat(),
                startColor,
                endColor,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(rect, cornerRadiusPx, cornerRadiusPx, paint)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = if (WidgetColorUtils.isLightColor(startColor)) {
                Color.argb(38, 0, 0, 0)
            } else {
                Color.argb(56, 255, 255, 255)
            }
        }
        val inset = 1f
        canvas.drawRoundRect(
            RectF(inset, inset, widthPx - inset, heightPx - inset),
            cornerRadiusPx,
            cornerRadiusPx,
            borderPaint
        )
        return bitmap
    }

    /**
     * Renders a center-cropped rounded photo bitmap with a subtle dark scrim for widget legibility.
     */
    fun createRoundedPhotoBitmap(
        path: String,
        widthPx: Int,
        heightPx: Int,
        cornerRadiusPx: Float
    ): Bitmap? {
        val source = decodePreviewBitmap(path, maxSidePx = max(widthPx, heightPx)) ?: return null
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val rect = RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
        val clipPath = Path().apply {
            addRoundRect(rect, cornerRadiusPx, cornerRadiusPx, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // Center crop
        val scale = max(
            widthPx.toFloat() / source.width.toFloat(),
            heightPx.toFloat() / source.height.toFloat()
        )
        val dx = (widthPx - source.width * scale) / 2f
        val dy = (heightPx - source.height * scale) / 2f
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, matrix, bitmapPaint)
        source.recycle()

        // Smooth dark readability scrim so white countdown numbers always pop
        val scrimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                heightPx.toFloat(),
                intArrayOf(
                    Color.argb(120, 15, 12, 10),
                    Color.argb(95, 15, 12, 10),
                    Color.argb(155, 15, 12, 10)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, scrimPaint)
        canvas.restore()

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.argb(64, 255, 255, 255)
        }
        val inset = 1f
        canvas.drawRoundRect(
            RectF(inset, inset, widthPx - inset, heightPx - inset),
            cornerRadiusPx,
            cornerRadiusPx,
            borderPaint
        )
        return bitmap
    }

    private fun applyExifOrientation(bitmap: Bitmap, orientation: Int): Bitmap {
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxSide: Int): Bitmap {
        val w = bitmap.width
        val h = bitmap.height
        val longest = max(w, h)
        if (longest <= maxSide) return bitmap
        val ratio = maxSide.toFloat() / longest.toFloat()
        val newW = min(maxSide, (w * ratio).toInt().coerceAtLeast(1))
        val newH = min(maxSide, (h * ratio).toInt().coerceAtLeast(1))
        return Bitmap.createScaledBitmap(bitmap, newW, newH, true)
    }

    @Suppress("unused")
    private fun supportsModernStorage(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
}

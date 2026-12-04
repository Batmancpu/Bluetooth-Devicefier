package io.github.batmancpu.watchcompanion

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import java.io.OutputStream

data class FaceSource(val width: Int, val height: Int)
data class FaceCrop(val zoom: Float = 1f, val x: Float = 0f, val y: Float = 0f)
data class CropRect(val left: Float, val top: Float, val width: Float, val height: Float)

/** Shared crop geometry used by both preview and PNG export; no BLE dependencies. */
object FaceLab {
    const val PREVIEW_WIDTH = 240
    const val PREVIEW_HEIGHT = 286

    fun inspect(resolver: ContentResolver, uri: Uri): FaceSource {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        val stream = resolver.openInputStream(uri) ?: error("Could not open image")
        stream.use { BitmapFactory.decodeStream(it, null, options) }
        // Bounds-only decode deliberately returns null; validate the populated dimensions instead.
        require(options.outWidth in 1..16384 && options.outHeight in 1..16384) {
            "Image dimensions invalid or too large"
        }
        return FaceSource(options.outWidth, options.outHeight)
    }

    fun decode(resolver: ContentResolver, uri: Uri): Bitmap {
        if (Build.VERSION.SDK_INT >= 28) {
            return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                val w = info.size.width
                val h = info.size.height
                require(w in 1..16384 && h in 1..16384) { "Image dimensions invalid or too large" }
                val scale = minOf(1f, 1600f / maxOf(w, h))
                decoder.setTargetSize((w * scale).toInt().coerceAtLeast(1), (h * scale).toInt().coerceAtLeast(1))
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }
        val metadata = inspect(resolver, uri)
        var sample = 1
        while (metadata.width / sample > 1600 || metadata.height / sample > 1600) sample *= 2
        return resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: error("Could not decode selected image")
    }

    fun supportedSize(width: Int, height: Int): Boolean =
        width in 64..640 && height in 64..640 && width.toLong() * height <= 409600L

    fun cropRect(sourceW: Int, sourceH: Int, width: Float, height: Float, crop: FaceCrop): CropRect {
        require(sourceW > 0 && sourceH > 0 && width > 0 && height > 0)
        val scale = maxOf(width / sourceW, height / sourceH) * crop.zoom.coerceIn(1f, 5f)
        val w = sourceW * scale
        val h = sourceH * scale
        return CropRect((width - w) * (1f - crop.x.coerceIn(-1f, 1f)) / 2f,
            (height - h) * (1f - crop.y.coerceIn(-1f, 1f)) / 2f, w, h)
    }

    fun draw(canvas: Canvas, bitmap: Bitmap, width: Float, height: Float, crop: FaceCrop) {
        val r = cropRect(bitmap.width, bitmap.height, width, height, crop)
        canvas.drawColor(android.graphics.Color.BLACK)
        canvas.drawBitmap(bitmap, null, RectF(r.left, r.top, r.left + r.width, r.top + r.height),
            Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
    }

    fun renderPng(bitmap: Bitmap, output: OutputStream, width: Int, height: Int, crop: FaceCrop) {
        require(supportedSize(width, height))
        val image = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        try {
            draw(Canvas(image), bitmap, width.toFloat(), height.toFloat(), crop)
            check(image.compress(Bitmap.CompressFormat.PNG, 100, output)) { "PNG export failed" }
            output.flush()
        } finally { image.recycle() }
    }
}

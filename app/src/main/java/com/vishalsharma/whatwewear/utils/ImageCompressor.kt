package com.vishalsharma.whatwewear.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.util.Base64
import android.util.Log
import androidx.core.graphics.scale
import java.io.ByteArrayOutputStream

object ImageCompressor {

    // A photo saved in the database may not be longer than this many characters (about 120 KB).
    // Photos under it are left exactly as they are. Only bigger ones are shrunk.
    const val MAX_STORED_CHARS = 120_000

    // We never shrink a photo below this size on its longest side
    private const val SMALLEST_SIDE = 320

    // Shrinks a photo to ~800px and returns it as a data URI string.
    // maxChars: leave it out for pictures that are only read (like the one sent to the AI).
    // For a picture that will be saved, pass ImageCompressor.MAX_STORED_CHARS.
    fun toDataUri(
        context: Context,
        uri: Uri,
        maxSize: Int = 1000,
        quality: Int = 80,
        maxChars: Int = Int.MAX_VALUE
    ): String {
        val resolver = context.contentResolver

        // 1. Read only the size, so huge photos don't crash the app
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }

        var sample = 1
        while (bounds.outWidth / sample > maxSize * 2 || bounds.outHeight / sample > maxSize * 2) sample *= 2

        // 2. Decode a smaller version
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        var bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
            ?: throw IllegalStateException("Could not read image")

        // 3. Fix rotation (camera photos are often sideways)
        val rotation = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        // 4. Scale down and rotate
        val scale = minOf(1f, maxSize.toFloat() / maxOf(bitmap.width, bitmap.height))
        val matrix = Matrix().apply { postScale(scale, scale); postRotate(rotation) }
        bitmap = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)

        // 5. Compress to JPEG, then Base64
        return jpegDataUri(bitmap, quality, maxChars)
    }

    // For a picture that will be saved. A see-through picture becomes WebP, other pictures JPEG.
    fun bitmapToDataUri(
        bitmap: Bitmap,
        maxSize: Int = 1000,
        quality: Int = 88,
        maxChars: Int = MAX_STORED_CHARS
    ): String {
        if (bitmap.hasAlpha()) return bitmapToWebpDataUri(bitmap, maxSize, quality, maxChars)

        val scale = minOf(1f, maxSize.toFloat() / maxOf(bitmap.width, bitmap.height))
        val scaled = if (scale < 1f)
            Bitmap.createScaledBitmap(bitmap, (bitmap.width * scale).toInt(), (bitmap.height * scale).toInt(), true)
        else bitmap
        return jpegDataUri(scaled, quality, maxChars)
    }

    // JPEG. If the text is longer than maxChars, the picture is made a little smaller and tried again.
    private fun jpegDataUri(source: Bitmap, quality: Int, maxChars: Int): String {
        var current = source
        while (true) {
            val out = ByteArrayOutputStream()
            current.compress(Bitmap.CompressFormat.JPEG, quality, out)
            val uri = "data:image/jpeg;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            val longest = maxOf(current.width, current.height)
            if (uri.length <= maxChars || longest <= SMALLEST_SIDE) {
                logSize("jpeg", uri, maxChars)
                return uri
            }
            current = current.scale(
                (current.width * 0.8f).toInt().coerceAtLeast(1),
                (current.height * 0.8f).toInt().coerceAtLeast(1)
            )
        }
    }

    // Transparent pictures: WebP keeps the see-through background and stays small
    private fun bitmapToWebpDataUri(bitmap: Bitmap, maxSize: Int, quality: Int, maxChars: Int): String {
        var size = maxSize
        while (true) {
            val scale = minOf(1f, size.toFloat() / maxOf(bitmap.width, bitmap.height))
            val scaled = if (scale < 1f)
                bitmap.scale(
                    (bitmap.width * scale).toInt().coerceAtLeast(1),
                    (bitmap.height * scale).toInt().coerceAtLeast(1)
                )
            else bitmap
            val format = if (Build.VERSION.SDK_INT >= 30) Bitmap.CompressFormat.WEBP_LOSSY
            else Bitmap.CompressFormat.WEBP
            val out = ByteArrayOutputStream()
            scaled.compress(format, quality, out)
            val uri = "data:image/webp;base64," + Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (uri.length <= maxChars || size <= SMALLEST_SIDE) {
                logSize("webp", uri, maxChars)
                return uri
            }
            size = (size * 0.8f).toInt()
        }
    }

    // Look for "PhotoSize" in Logcat to see how big each saved photo is
    private fun logSize(kind: String, uri: String, maxChars: Int) {
        if (maxChars == Int.MAX_VALUE) return
        Log.d("PhotoSize", "Saved photo ($kind): ${uri.length / 1024} KB, ${uri.length} characters")
    }

    // Turns a photo address (phone file or saved text image) into a Bitmap, correctly rotated
    fun toBitmap(context: Context, source: String, maxSize: Int = 1600): Bitmap {
        val dataUri = if (source.startsWith("data:image")) source
        else toDataUri(context, Uri.parse(source), maxSize = maxSize, quality = 90)
        val bytes = Base64.decode(dataUri.substringAfter("base64,"), Base64.DEFAULT)
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }
}
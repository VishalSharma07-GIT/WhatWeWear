package com.vishalsharma.whatwewear.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.vishalsharma.whatwewear.utils.ImageCompressor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

// Every field is empty when the photo did not show it. Nothing is guessed.
data class AiClothingResult(
    val name: String = "",
    val category: String = "",
    val type: String = "",
    val color: String = "",
    val brand: String = "",
    val season: String = "",
    val occasion: String = "",
    val isClothing: Boolean = true,
    val box: List<Int> = emptyList()   // [ymin, xmin, ymax, xmax] in 0..1000
)

class UnreadablePhotoException : Exception("Could not open the photo")

fun Throwable.isNetworkError(): Boolean = generateSequence(this) { it.cause }.any {
    it is UnknownHostException || it is ConnectException || it is SocketTimeoutException
}

// The shared AI allowance is used up. Asking again only makes it worse.
fun Throwable.isQuotaError(): Boolean {
    val text = generateSequence(this) { it.cause }
        .joinToString(" ") { it.message.orEmpty() }
        .lowercase()
    return listOf("429", "quota", "exhausted", "rate limit", "rate_limit").any { it in text }
}

class AiClothingAnalyzer @Inject constructor(
    @param:ApplicationContext private val context: Context
) {
    private val modelNames = listOf(
        "gemini-3.5-flash-lite"
    )

    private fun buildModel(name: String): GenerativeModel =
        Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel(
                modelName = name,
                generationConfig = generationConfig { responseMimeType = "application/json" }
            )

    private val prompt = """
        You are a wardrobe assistant. The photo may show a person wearing clothes, a background, or other objects.
        Pick the ONE most prominent clothing item or accessory in the photo and describe ONLY that item.
        Return ONLY JSON:
        {
          "is_clothing": true if the photo shows a piece of clothing, a pair of shoes or an accessory, otherwise false,
          "name": "short descriptive name, e.g. Black acid-wash graphic t-shirt, or empty string",
          "category": one of "Tops","Bottoms","Dresses","Outerwear","Shoes","Accessories", or empty string,
          "type": "specific type, e.g. t-shirt, jeans, sneakers, watch, or empty string",
          "color": one of "Black","White","Blue","Grey","Brown","Green","Red","Other", or empty string,
          "brand": "brand ONLY if clearly visible, otherwise empty string",
          "box_2d": [ymin, xmin, ymax, xmax]
        }
        box_2d is a tight bounding box around ONLY that item (not the person, not the background),
        as integers from 0 to 1000 relative to the image size.
        If you are not sure about a field, return an empty string for it. Do not guess.
        Never guess the brand.
    """.trimIndent()

    private fun JSONObject.text(key: String): String =
        optString(key).trim().let { if (it.equals("null", ignoreCase = true)) "" else it }

    suspend fun analyze(bitmap: Bitmap): AiClothingResult = withContext(Dispatchers.IO) {
        var lastError: Exception? = null

        for (name in modelNames) {
            for (attempt in 1..2) {
                try {
                    val response = buildModel(name).generateContent(
                        content {
                            image(bitmap)
                            text(prompt)
                        }
                    )
                    val json = JSONObject(response.text.orEmpty().trim())
                    val boxArray = json.optJSONArray("box_2d")
                    val box = if (boxArray != null && boxArray.length() == 4)
                        List(4) { boxArray.optInt(it) } else emptyList()
                    Log.d("AiAnalyzer", "Success with model $name, box=$box")
                    return@withContext AiClothingResult(
                        name = json.text("name"),
                        category = json.text("category"),
                        type = json.text("type"),
                        color = json.text("color"),
                        brand = json.text("brand"),
                        isClothing = json.optBoolean("is_clothing", true),
                        box = box
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    lastError = e
                    Log.w("AiAnalyzer", "Model $name attempt $attempt failed: ${e.message}")
                    // No internet: retrying will not help, so say so at once.
                    // Allowance used up (429): retrying would use even more of it, so stop at once.
                    if (e.isNetworkError() || e.isQuotaError()) throw e
                    delay(1500)
                }
            }
        }
        throw lastError ?: IllegalStateException("AI analysis failed")
    }

    // A copy of the photo in memory. It is only read, never saved, so it is not shrunk further.
    // The AI gets the default 1024 px copy. The cut-out uses a bigger one so it stays sharp.
    fun loadBitmap(uri: Uri, maxSize: Int = 1024, quality: Int = 80): Bitmap {
        val bitmap = try {
            val dataUri = ImageCompressor.toDataUri(context, uri, maxSize = maxSize, quality = quality)
            val bytes = Base64.decode(dataUri.substringAfter("base64,"), Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (e: Exception) {
            throw UnreadablePhotoException()
        }
        return bitmap ?: throw UnreadablePhotoException()
    }
}
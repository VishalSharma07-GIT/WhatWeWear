package com.vishalsharma.whatwewear.data.weather

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import java.net.HttpURLConnection
import java.net.URL
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject

data class WeatherInfo(
    val tempC: Int,
    val label: String
)

// Approximate location -> temperature and a one-word description.
// Weather comes from Open-Meteo, which needs no key. It is free for non-commercial use.
@Singleton
class WeatherRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("weather", Context.MODE_PRIVATE)
    private var cache: Pair<Long, WeatherInfo>? = null

    fun hasLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    var askedForPermission: Boolean
        get() = prefs.getBoolean("asked", false)
        set(value) = prefs.edit().putBoolean("asked", value).apply()

    suspend fun current(): WeatherInfo? = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        cache?.let { (time, info) ->
            if (now - time < 30 * 60_000L) return@withContext info
        }
        if (!hasLocationPermission()) return@withContext null
        val location = findLocation() ?: return@withContext null
        val info = fetch(location.latitude, location.longitude) ?: return@withContext null
        cache = now to info
        info
    }

    // A recent known position is enough for weather. If there is none, ask for a fresh one.
    @SuppressLint("MissingPermission")
    private suspend fun findLocation(): Location? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null

        val last = manager.getProviders(true)
            .mapNotNull { provider -> runCatching { manager.getLastKnownLocation(provider) }.getOrNull() }
            .maxByOrNull { it.time }
        if (last != null && System.currentTimeMillis() - last.time < 3 * 60 * 60 * 1000L) {
            return last
        }

        val networkOn = runCatching {
            manager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        }.getOrDefault(false)
        if (!networkOn) return last

        val fresh = withTimeoutOrNull(10_000L) {
            requestFresh(manager, LocationManager.NETWORK_PROVIDER)
        }
        return fresh ?: last
    }

    @SuppressLint("MissingPermission")
    private suspend fun requestFresh(manager: LocationManager, provider: String): Location? =
        suspendCancellableCoroutine<Location?> { cont ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                manager.getCurrentLocation(
                    provider,
                    signal,
                    ContextCompat.getMainExecutor(context)
                ) { location ->
                    if (cont.isActive) cont.resume(location)
                }
            } else {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        manager.removeUpdates(this)
                        if (cont.isActive) cont.resume(location)
                    }
                }
                cont.invokeOnCancellation { manager.removeUpdates(listener) }
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }
        }

    private fun fetch(lat: Double, lon: Double): WeatherInfo? = try {
        val url = URL(
            "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,weather_code,is_day&timezone=auto"
        )
        val connection = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 8000
            readTimeout = 8000
        }
        connection.inputStream.bufferedReader().use { reader ->
            val current = JSONObject(reader.readText()).getJSONObject("current")
            WeatherInfo(
                tempC = current.getDouble("temperature_2m").roundToInt(),
                label = describe(current.getInt("weather_code"), current.optInt("is_day", 1) == 1)
            )
        }
    } catch (e: Exception) {
        null
    }

    private fun describe(code: Int, isDay: Boolean): String = when (code) {
        0 -> if (isDay) "sunny" else "clear"
        1 -> if (isDay) "mostly sunny" else "mostly clear"
        2 -> "partly cloudy"
        3 -> "cloudy"
        45, 48 -> "foggy"
        in 51..57 -> "drizzle"
        in 61..67 -> "rainy"
        in 71..77 -> "snowy"
        in 80..82 -> "showers"
        in 85..86 -> "snow showers"
        in 95..99 -> "stormy"
        else -> "fair"
    }
}
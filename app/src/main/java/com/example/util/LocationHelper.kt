package com.example.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.util.Log
import com.example.data.repository.MosqueRepository
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.abs

data class ResolvedGpsPoint(
    val latitude: Double,
    val longitude: Double,
    val source: String,
    val accuracyMeters: Float? = null,
    val fixTimeMs: Long = System.currentTimeMillis(),
    val isFreshFix: Boolean = false
)

object LocationHelper {
    private const val TAG = "LocationHelper"
    private const val FRESH_FIX_MAX_AGE_MS = 5 * 60 * 1000L
    private const val HIGH_ACCURACY_FRESH_AGE_MS = 45 * 1000L
    private const val HIGH_ACCURACY_MAX_METERS = 50f
    private const val HIGH_ACCURACY_GPS_TIMEOUT_MS = 6_500L
    private const val LIVE_GPS_TIMEOUT_MS = 4_500L

    // Center between Dhaka and Narayanganj for offline bundled fallback gating
    private const val DHAKA_NGJ_CENTER_LAT = 23.6950
    private const val DHAKA_NGJ_CENTER_LON = 90.4550
    private const val DHAKA_NGJ_FALLBACK_MAX_KM = 65.0

    fun isValidCoordinate(lat: Double, lon: Double): Boolean {
        if (lat.isNaN() || lon.isNaN()) return false
        if (lat < -90.0 || lat > 90.0 || lon < -180.0 || lon > 180.0) return false
        // Reject Null Island (0.0, 0.0) which happens when an uninitialized GPS Location is returned
        if (abs(lat) < 0.0001 && abs(lon) < 0.0001) return false
        return true
    }

    /**
     * Returns true ONLY when the user is near Dhaka / Narayanganj (within 65 km),
     * so offline bundled Dhaka/Narayanganj places are NEVER mistakenly shown abroad
     * (e.g., in London, New York, Riyadh, or Kuala Lumpur).
     */
    fun isNearDhakaNarayanganj(lat: Double, lon: Double): Boolean {
        if (!isValidCoordinate(lat, lon)) return false
        return MosqueRepository.haversineKm(lat, lon, DHAKA_NGJ_CENTER_LAT, DHAKA_NGJ_CENTER_LON) <=
            DHAKA_NGJ_FALLBACK_MAX_KM
    }

    /**
     * High-accuracy GPS resolver for Mosque & Halal Finders where a 25 m–50 m nearest mosque matters:
     * 1. If a very fresh (< 45 s) AND accurate (<= 50 m) fix is already cached (and !forceFresh), use it immediately.
     * 2. Otherwise actively request a fresh PRIORITY_HIGH_ACCURACY GPS fix (bounded at 4.5s).
     * 3. Fall back to the most accurate recent LocationManager / Fused fix, then app fallback,
     *    always reporting real [accuracyMeters] so the UI can warn the user if accuracy > ±100 m.
     */
    @SuppressLint("MissingPermission")
    suspend fun resolveHighAccuracyLocation(
        context: Context,
        fallbackLat: Double? = null,
        fallbackLon: Double? = null,
        forceFresh: Boolean = false
    ): ResolvedGpsPoint? {
        val nowMs = System.currentTimeMillis()
        var bestCached: Location? = null

        try {
            val client = LocationServices.getFusedLocationProviderClient(context)

            val fusedLast = withTimeoutOrNull(1_200L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    client.lastLocation
                        .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
            }
            if (fusedLast != null && isValidCoordinate(fusedLast.latitude, fusedLast.longitude)) {
                bestCached = fusedLast
                val ageMs = abs(nowMs - fusedLast.time)
                val acc = if (fusedLast.hasAccuracy()) fusedLast.accuracy else Float.MAX_VALUE
                if (!forceFresh && fusedLast.time > 0L && ageMs <= HIGH_ACCURACY_FRESH_AGE_MS && acc <= HIGH_ACCURACY_MAX_METERS) {
                    runCatching {
                        Log.d(TAG, "High-accuracy cached fused fix (${acc}m, ${ageMs}ms): ${fusedLast.latitude}, ${fusedLast.longitude}")
                    }
                    return fusedLast.toResolvedPoint("fused_high_cached", isFresh = true)
                }
            }

            val lmBest = getBestLocationManagerLastKnown(context)
            if (lmBest != null && isValidCoordinate(lmBest.latitude, lmBest.longitude)) {
                bestCached = pickBetterFix(bestCached, lmBest, nowMs)
                val ageMs = abs(nowMs - lmBest.time)
                val acc = if (lmBest.hasAccuracy()) lmBest.accuracy else Float.MAX_VALUE
                if (!forceFresh && lmBest.time > 0L && ageMs <= HIGH_ACCURACY_FRESH_AGE_MS && acc <= HIGH_ACCURACY_MAX_METERS) {
                    runCatching {
                        Log.d(TAG, "High-accuracy cached LM fix (${acc}m, ${ageMs}ms): ${lmBest.latitude}, ${lmBest.longitude}")
                    }
                    return lmBest.toResolvedPoint("gps_cached", isFresh = true)
                }
            }

            // Request a fresh PRIORITY_HIGH_ACCURACY fix (6.5s bounded timeout for indoor GPS lock)
            val cts = CancellationTokenSource()
            val freshHigh = withTimeoutOrNull(HIGH_ACCURACY_GPS_TIMEOUT_MS) {
                suspendCancellableCoroutine<Location?> { cont ->
                    cont.invokeOnCancellation { cts.cancel() }
                    client.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.token)
                        .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
            }
            if (freshHigh == null) {
                cts.cancel()
            } else if (isValidCoordinate(freshHigh.latitude, freshHigh.longitude)) {
                val chosen = if (bestCached != null && !forceFresh) {
                    val bestAge = abs(nowMs - bestCached.time)
                    val bestAcc = if (bestCached.hasAccuracy()) bestCached.accuracy else Float.MAX_VALUE
                    val freshAcc = if (freshHigh.hasAccuracy()) freshHigh.accuracy else Float.MAX_VALUE
                    if (bestAge <= 60_000L && bestAcc + 25f < freshAcc) bestCached else freshHigh
                } else {
                    freshHigh
                }
                runCatching {
                    Log.d(TAG, "Fresh high-accuracy GPS fix (${chosen.accuracy}m): ${chosen.latitude}, ${chosen.longitude}")
                }
                return chosen.toResolvedPoint("gps_high_accuracy", isFresh = true)
            }
        } catch (se: SecurityException) {
            runCatching { Log.w(TAG, "Location permission missing while resolving high-accuracy GPS", se) }
            return null
        } catch (e: Exception) {
            runCatching { Log.w(TAG, "Error resolving high-accuracy GPS: ${e.message}") }
        }

        if (bestCached != null && isValidCoordinate(bestCached.latitude, bestCached.longitude)) {
            return bestCached.toResolvedPoint("cached_fix", isFresh = false)
        }

        if (fallbackLat != null && fallbackLon != null && isValidCoordinate(fallbackLat, fallbackLon)) {
            return ResolvedGpsPoint(
                latitude = fallbackLat,
                longitude = fallbackLon,
                source = "app_fallback",
                accuracyMeters = null,
                fixTimeMs = nowMs,
                isFreshFix = false
            )
        }

        return null
    }

    /**
     * Fast, bounded GPS coordinate resolver (used for Prayer Times / Home Screen auto-detect).
     */
    @SuppressLint("MissingPermission")
    suspend fun resolveLocationFast(
        context: Context,
        fallbackLat: Double? = null,
        fallbackLon: Double? = null
    ): ResolvedGpsPoint? {
        val nowMs = System.currentTimeMillis()
        var bestCached: Location? = null

        try {
            val client = LocationServices.getFusedLocationProviderClient(context)

            val fusedLast = withTimeoutOrNull(1_500L) {
                suspendCancellableCoroutine<Location?> { cont ->
                    client.lastLocation
                        .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
            }
            if (fusedLast != null && isValidCoordinate(fusedLast.latitude, fusedLast.longitude)) {
                bestCached = fusedLast
                val ageMs = abs(nowMs - fusedLast.time)
                if (fusedLast.time > 0L && ageMs <= FRESH_FIX_MAX_AGE_MS) {
                    return fusedLast.toResolvedPoint("fused_last", isFresh = ageMs <= HIGH_ACCURACY_FRESH_AGE_MS)
                }
            }

            val lmBest = getBestLocationManagerLastKnown(context)
            if (lmBest != null && isValidCoordinate(lmBest.latitude, lmBest.longitude)) {
                bestCached = pickBetterFix(bestCached, lmBest, nowMs)
                val ageMs = abs(nowMs - lmBest.time)
                if (lmBest.time > 0L && ageMs <= FRESH_FIX_MAX_AGE_MS) {
                    return lmBest.toResolvedPoint("location_manager", isFresh = ageMs <= HIGH_ACCURACY_FRESH_AGE_MS)
                }
            }

            val cts = CancellationTokenSource()
            val fresh = withTimeoutOrNull(LIVE_GPS_TIMEOUT_MS) {
                suspendCancellableCoroutine<Location?> { cont ->
                    cont.invokeOnCancellation { cts.cancel() }
                    client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                        .addOnSuccessListener { loc -> if (cont.isActive) cont.resume(loc) }
                        .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                }
            }
            if (fresh == null) {
                cts.cancel()
            } else if (isValidCoordinate(fresh.latitude, fresh.longitude)) {
                return fresh.toResolvedPoint("fused_current", isFresh = true)
            }
        } catch (se: SecurityException) {
            runCatching { Log.w(TAG, "Location permission missing while resolving GPS", se) }
            return null
        } catch (e: Exception) {
            runCatching { Log.w(TAG, "Error resolving GPS location: ${e.message}") }
        }

        if (bestCached != null && isValidCoordinate(bestCached.latitude, bestCached.longitude)) {
            return bestCached.toResolvedPoint("cached_fix", isFresh = false)
        }

        if (fallbackLat != null && fallbackLon != null && isValidCoordinate(fallbackLat, fallbackLon)) {
            return ResolvedGpsPoint(
                latitude = fallbackLat,
                longitude = fallbackLon,
                source = "app_fallback",
                accuracyMeters = null,
                fixTimeMs = nowMs,
                isFreshFix = false
            )
        }

        return null
    }

    private fun Location.toResolvedPoint(source: String, isFresh: Boolean): ResolvedGpsPoint {
        val acc = if (hasAccuracy() && accuracy > 0f && !accuracy.isNaN()) accuracy else null
        return ResolvedGpsPoint(
            latitude = latitude,
            longitude = longitude,
            source = source,
            accuracyMeters = acc,
            fixTimeMs = if (time > 0L) time else System.currentTimeMillis(),
            isFreshFix = isFresh
        )
    }

    private fun pickBetterFix(current: Location?, candidate: Location, nowMs: Long): Location {
        if (current == null) return candidate
        val currentAge = abs(nowMs - current.time)
        val candAge = abs(nowMs - candidate.time)
        // Prefer significantly fresher fix (> 60s newer)
        if (candAge + 60_000L < currentAge) return candidate
        if (currentAge + 60_000L < candAge) return current
        // Otherwise prefer tighter accuracy
        val curAcc = if (current.hasAccuracy()) current.accuracy else Float.MAX_VALUE
        val candAcc = if (candidate.hasAccuracy()) candidate.accuracy else Float.MAX_VALUE
        return if (candAcc < curAcc) candidate else current
    }

    @SuppressLint("MissingPermission")
    private fun getBestLocationManagerLastKnown(context: Context): Location? {
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            val nowMs = System.currentTimeMillis()
            var best: Location? = null
            for (provider in providers) {
                val loc = try {
                    lm.getLastKnownLocation(provider)
                } catch (_: Exception) {
                    null
                }
                if (loc != null && isValidCoordinate(loc.latitude, loc.longitude)) {
                    best = pickBetterFix(best, loc, nowMs)
                }
            }
            best
        } catch (_: Exception) {
            null
        }
    }

    fun fetchCurrentGpsLocation(
        context: Context,
        scope: CoroutineScope,
        isEnglish: Boolean,
        showToast: Boolean,
        onResolved: (Double, Double, String?, Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        fetchCurrentGpsLocation(
            context = context,
            scope = scope,
            languageCode = if (isEnglish) LANG_EN else LANG_BN,
            showToast = showToast,
            onResolved = onResolved,
            onError = onError
        )
    }

    fun fetchCurrentGpsLocation(
        context: Context,
        scope: CoroutineScope,
        languageCode: String,
        showToast: Boolean,
        onResolved: (Double, Double, String?, Boolean) -> Unit,
        onError: (String) -> Unit
    ) {
        scope.launch {
            val resolved = resolveLocationFast(context)
            if (resolved != null) {
                val place = reverseGeocodeCityCountry(
                    context = context,
                    lat = resolved.latitude,
                    lon = resolved.longitude,
                    languageCode = languageCode
                )
                onResolved(resolved.latitude, resolved.longitude, place, showToast)
            } else {
                onError(
                    tr(
                        languageCode,
                        "জিপিএস লোকেশন পাওয়া যায়নি; অনুগ্রহ করে লোকেশন চালু করে আবার চেষ্টা করুন।",
                        "GPS location unavailable; please ensure Location is ON and try again."
                    )
                )
            }
        }
    }

    suspend fun reverseGeocodeCityCountry(
        context: Context,
        lat: Double,
        lon: Double,
        isEnglish: Boolean = false
    ): String? = reverseGeocodeCityCountry(
        context = context,
        lat = lat,
        lon = lon,
        languageCode = if (isEnglish) LANG_EN else LANG_BN
    )

    suspend fun reverseGeocodeCityCountry(
        context: Context,
        lat: Double,
        lon: Double,
        languageCode: String
    ): String? = withContext(Dispatchers.IO) {
        try {
            if (!Geocoder.isPresent()) return@withContext null
            val locales = when (normalizeLanguageCode(languageCode)) {
                LANG_BN -> listOf(Locale.forLanguageTag("bn-BD"), Locale.ENGLISH)
                LANG_HI -> listOf(Locale.forLanguageTag("hi-IN"), Locale.ENGLISH)
                else -> listOf(Locale.ENGLISH, Locale.forLanguageTag("bn-BD"))
            }
            for (locale in locales) {
                val geocoder = Geocoder(context, locale)
                val first: Address? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    withTimeoutOrNull(3_000L) {
                        suspendCancellableCoroutine { cont ->
                            geocoder.getFromLocation(lat, lon, 1, object : Geocoder.GeocodeListener {
                                override fun onGeocode(addresses: MutableList<Address>) {
                                    if (cont.isActive) cont.resume(addresses.firstOrNull())
                                }

                                override fun onError(errorMessage: String?) {
                                    if (cont.isActive) cont.resume(null)
                                }
                            })
                        }
                    }
                } else {
                    @Suppress("DEPRECATION")
                    geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
                }
                if (first != null) {
                    val city = first.locality ?: first.subAdminArea ?: first.adminArea
                    val country = first.countryName
                    val joined = listOfNotNull(city, country)
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .distinct()
                        .joinToString(", ")
                    if (joined.isNotBlank()) return@withContext joined
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }
}

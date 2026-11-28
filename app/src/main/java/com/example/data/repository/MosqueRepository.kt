package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.example.data.local.BundledPlacesCatalog
import com.example.util.BanglaUtils
import com.example.util.LANG_BN
import com.example.util.LANG_EN
import com.example.util.LocationHelper
import com.example.util.PrayerTimeCalculator
import com.example.util.isBanglaLang
import com.example.util.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

data class NearbyMosque(
    val id: String,
    val nameBn: String,
    val nameEn: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val distanceKm: Double,
    val bearingFromUserDeg: Float,
    val qiblaBearingDeg: Float
) {
    fun displayName(lang: String): String =
        if (isBanglaLang(lang)) nameBn.ifBlank { nameEn } else nameEn.ifBlank { nameBn }

    fun displayName(isEnglish: Boolean): String =
        displayName(if (isEnglish) LANG_EN else LANG_BN)
}

sealed class MosqueSearchResult {
    data object Offline : MosqueSearchResult()

    data class Success(
        val mosques: List<NearbyMosque>,
        val requestedRadiusMeters: Int = 5000,
        val effectiveRadiusMeters: Int = requestedRadiusMeters,
        val answeredMirror: String = "",
        val fromCache: Boolean = false,
        val cachedAtMs: Long? = null,
        val diagnostics: List<SourceAttemptDiagnostic> = emptyList()
    ) : MosqueSearchResult() {
        val wasExpanded: Boolean
            get() = effectiveRadiusMeters > requestedRadiusMeters
    }

    /**
     * Returned ONLY when user is near Dhaka / Narayanganj AND every online Overpass mirror +
     * Nominatim failed. Abroad, [Error] is returned instead — never Dhaka mosques!
     */
    data class FallbackBundled(
        val mosques: List<NearbyMosque>,
        val diagnostics: List<SourceAttemptDiagnostic>,
        val timedOutOverall: Boolean = false
    ) : MosqueSearchResult()

    data class Error(
        val messageBn: String,
        val messageEn: String,
        val diagnostics: List<SourceAttemptDiagnostic> = emptyList()
    ) : MosqueSearchResult()
}

/**
 * 100% FREE worldwide nearby mosque discovery using OpenStreetMap Overpass API (5 mirrors)
 * + Nominatim fallback + Dhaka/Narayanganj offline fallback (ONLY near Dhaka/Narayanganj).
 *
 * v1.10 Nearest-First Guarantees:
 * - Never truncates Overpass responses with `out center 50;` (which dropped nearby 25 m mosques).
 * - Queries `amenity=place_of_worship + religion=muslim` (node/way/relation) AND `building=mosque`.
 * - Searches 500 m first, expanding 500 m -> 1 km -> 2 km -> 5 km -> 10 km -> 20 km; merges any
 *   500 m immediate hits with the requested radius so the closest mosque (~25 m) is ALWAYS #1.
 * - Sorts strictly by Haversine straight-line distance ASCENDING from the phone's current GPS,
 *   keeping up to 100 nearest mosques (dropping only the farthest).
 * - Always tries live servers first; only uses cache on live failure and reports exact cache age.
 */
class MosqueRepository(private val context: Context) {

    fun isOnline(): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: Exception) {
            false
        }
    }

    suspend fun findNearbyMosques(
        userLat: Double,
        userLon: Double,
        radiusMeters: Int = 5000,
        forceRefresh: Boolean = false
    ): MosqueSearchResult = withContext(Dispatchers.IO) {
        if (!LocationHelper.isValidCoordinate(userLat, userLon)) {
            return@withContext MosqueSearchResult.Error(
                messageBn = "সঠিক জিপিএস লোকেশন পাওয়া যায়নি। লোকেশন চালু করে আবার চেষ্টা করুন।",
                messageEn = "Valid GPS location unavailable. Please enable Location and retry."
            )
        }

        val cacheKey = buildCacheKey(userLat, userLon, radiusMeters)

        if (!isOnline()) {
            if (!forceRefresh) {
                getCachedEntry(cacheKey)?.let { cached ->
                    return@withContext cached.result.copy(
                        fromCache = true,
                        cachedAtMs = cached.savedAtMs
                    )
                }
            }
            return@withContext MosqueSearchResult.Offline
        }

        // Always fetch LIVE first so freshly added/nearby mosques are never hidden by stale cache.
        // Start with 500 m first so a mosque 25-30 m away is found immediately and never truncated!
        val radiusLadder = buildSearchSteps(radiusMeters)
        val startedAllMs = System.currentTimeMillis()
        var anyOnlineAnswered = false
        var lastAnsweredMirror = ""
        var lastDiagnostics: List<SourceAttemptDiagnostic> = emptyList()
        var timedOutOverall = false
        val accumulated = ArrayList<NearbyMosque>()
        var effectiveFoundRadius = radiusMeters

        for (stepRadius in radiusLadder) {
            currentCoroutineContext().ensureActive()
            val remainingMs = FreePlacesNetworkEngine.TOTAL_SEARCH_DEADLINE_MS - (System.currentTimeMillis() - startedAllMs)
            if (remainingMs < 1_000L) {
                timedOutOverall = true
                break
            }

            val query = buildOverpassQuery(userLat, userLon, stepRadius)
            val outcome = FreePlacesNetworkEngine.fetchOverpassThenNominatim(
                overpassQuery = query,
                nominatimQuery = "mosque",
                lat = userLat,
                lon = userLon,
                radiusMeters = stepRadius,
                totalDeadlineMs = remainingMs
            )

            when (outcome) {
                is FreePlacesFetchOutcome.OverpassSuccess -> {
                    anyOnlineAnswered = true
                    lastAnsweredMirror = outcome.mirrorHost
                    val maxKm = stepRadius / 1000.0
                    val mosques = parseOverpassResponse(outcome.body, userLat, userLon)
                        .filter { it.distanceKm <= maxKm + 0.2 }
                    runCatching {
                        Log.i(TAG, "Mosque Overpass [${outcome.mirrorHost}] radius=${stepRadius}m -> ${mosques.size} results")
                    }
                    if (mosques.isNotEmpty()) {
                        accumulated.addAll(mosques)
                        effectiveFoundRadius = stepRadius
                    }
                    val merged = mergeWithNearbyVerifiedCatalog(
                        liveMosques = accumulated,
                        userLat = userLat,
                        userLon = userLon,
                        maxRadiusMeters = stepRadius
                    )
                    if (merged.isNotEmpty() && (stepRadius >= radiusMeters || merged.size >= 8)) {
                        val success = MosqueSearchResult.Success(
                            mosques = merged,
                            requestedRadiusMeters = radiusMeters,
                            effectiveRadiusMeters = if (mosques.isNotEmpty()) effectiveFoundRadius else stepRadius,
                            answeredMirror = outcome.mirrorHost,
                            fromCache = false,
                            cachedAtMs = null,
                            diagnostics = outcome.diagnostics
                        )
                        putCachedResult(cacheKey, success)
                        return@withContext success
                    }
                }

                is FreePlacesFetchOutcome.NominatimSuccess -> {
                    anyOnlineAnswered = true
                    if (lastAnsweredMirror.isBlank()) {
                        lastAnsweredMirror = "nominatim.openstreetmap.org"
                    }
                    val maxKm = stepRadius / 1000.0
                    val mosques = parseNominatimResponse(outcome.body, userLat, userLon, maxDistanceKm = maxKm + 0.5)
                    if (mosques.isNotEmpty()) {
                        accumulated.addAll(mosques)
                        effectiveFoundRadius = stepRadius
                    }
                    val merged = mergeWithNearbyVerifiedCatalog(
                        liveMosques = accumulated,
                        userLat = userLat,
                        userLon = userLon,
                        maxRadiusMeters = stepRadius
                    )
                    if (merged.isNotEmpty() && (stepRadius >= radiusMeters || merged.size >= 8)) {
                        val success = MosqueSearchResult.Success(
                            mosques = merged,
                            requestedRadiusMeters = radiusMeters,
                            effectiveRadiusMeters = if (mosques.isNotEmpty()) effectiveFoundRadius else stepRadius,
                            answeredMirror = lastAnsweredMirror,
                            fromCache = false,
                            cachedAtMs = null,
                            diagnostics = outcome.diagnostics
                        )
                        putCachedResult(cacheKey, success)
                        return@withContext success
                    }
                }

                is FreePlacesFetchOutcome.AllFailed -> {
                    lastDiagnostics = outcome.diagnostics
                    timedOutOverall = outcome.timedOutOverall
                    // If we already collected nearby 500 m results before a larger radius failed, return them!
                    if (accumulated.isNotEmpty()) {
                        val merged = mergeWithNearbyVerifiedCatalog(
                            liveMosques = accumulated,
                            userLat = userLat,
                            userLon = userLon,
                            maxRadiusMeters = effectiveFoundRadius
                        )
                        val success = MosqueSearchResult.Success(
                            mosques = merged,
                            requestedRadiusMeters = radiusMeters,
                            effectiveRadiusMeters = effectiveFoundRadius,
                            answeredMirror = lastAnsweredMirror,
                            fromCache = false,
                            cachedAtMs = null,
                            diagnostics = lastDiagnostics
                        )
                        putCachedResult(cacheKey, success)
                        return@withContext success
                    }
                    break
                }
            }
        }

        if (accumulated.isNotEmpty()) {
            val merged = mergeWithNearbyVerifiedCatalog(
                liveMosques = accumulated,
                userLat = userLat,
                userLon = userLon,
                maxRadiusMeters = effectiveFoundRadius
            )
            val success = MosqueSearchResult.Success(
                mosques = merged,
                requestedRadiusMeters = radiusMeters,
                effectiveRadiusMeters = effectiveFoundRadius,
                answeredMirror = lastAnsweredMirror,
                fromCache = false,
                cachedAtMs = null
            )
            putCachedResult(cacheKey, success)
            return@withContext success
        }

        if (anyOnlineAnswered) {
            val catalogWithinRadius = mergeWithNearbyVerifiedCatalog(
                liveMosques = emptyList(),
                userLat = userLat,
                userLon = userLon,
                maxRadiusMeters = radiusLadder.last()
            )
            return@withContext MosqueSearchResult.Success(
                mosques = catalogWithinRadius,
                requestedRadiusMeters = radiusMeters,
                effectiveRadiusMeters = radiusLadder.last(),
                answeredMirror = lastAnsweredMirror,
                diagnostics = lastDiagnostics
            )
        }

        // Live fetch failed — fall back to valid recent cache WITH explicit cache age timestamp
        getCachedEntry(cacheKey)?.let { cached ->
            return@withContext cached.result.copy(
                fromCache = true,
                cachedAtMs = cached.savedAtMs,
                diagnostics = lastDiagnostics
            )
        }

        if (!isOnline()) {
            return@withContext MosqueSearchResult.Offline
        }

        // Worldwide accuracy rule: ONLY serve bundled Dhaka/Narayanganj list if user is actually near Dhaka/Narayanganj
        if (LocationHelper.isNearDhakaNarayanganj(userLat, userLon)) {
            return@withContext MosqueSearchResult.FallbackBundled(
                mosques = BundledPlacesCatalog.mosquesSortedByDistance(userLat, userLon),
                diagnostics = lastDiagnostics,
                timedOutOverall = timedOutOverall
            )
        }

        MosqueSearchResult.Error(
            messageBn = "ওপেনস্ট্রিটম্যাপ সার্ভার ব্যস্ত থাকায় এই মুহূর্তে লাইভ মসজিদ তালিকা আনা যায়নি। আবার চেষ্টা করুন অথবা Google Maps খুলুন।",
            messageEn = "OpenStreetMap servers did not respond in time for your area. Please retry or open Google Maps.",
            diagnostics = lastDiagnostics
        )
    }

    internal sealed class OverpassCallOutcome {
        data class Success(val body: String, val mirrorHost: String, val elapsedMs: Long) : OverpassCallOutcome()
        data class AllMirrorsFailed(
            val lastException: Exception?,
            val diagnostics: List<SourceAttemptDiagnostic> = emptyList()
        ) : OverpassCallOutcome()
    }

    internal suspend fun executeOverpassAcrossMirrors(
        query: String,
        lat: Double = 23.6238,
        lon: Double = 90.5000,
        radiusMeters: Int = 5000
    ): OverpassCallOutcome {
        return when (
            val outcome = FreePlacesNetworkEngine.fetchOverpassThenNominatim(
                overpassQuery = query,
                nominatimQuery = "mosque",
                lat = lat,
                lon = lon,
                radiusMeters = radiusMeters
            )
        ) {
            is FreePlacesFetchOutcome.OverpassSuccess -> OverpassCallOutcome.Success(
                body = outcome.body,
                mirrorHost = outcome.mirrorHost,
                elapsedMs = outcome.elapsedMs
            )
            is FreePlacesFetchOutcome.NominatimSuccess -> OverpassCallOutcome.Success(
                body = outcome.body,
                mirrorHost = "nominatim.openstreetmap.org",
                elapsedMs = outcome.elapsedMs
            )
            is FreePlacesFetchOutcome.AllFailed -> OverpassCallOutcome.AllMirrorsFailed(
                lastException = outcome.lastException,
                diagnostics = outcome.diagnostics
            )
        }
    }

    internal data class CacheEntry(
        val savedAtMs: Long,
        val result: MosqueSearchResult.Success
    )

    companion object {
        private const val TAG = "MosqueRepository"
        const val CACHE_TTL_MS = 10 * 60 * 1000L
        const val MAX_RESULTS_RETURNED = 100

        // Expanding radius ladder starting small (500 m) so the closest mosque (~25 m) is never missed
        val RADIUS_STEPS_METERS = listOf(500, 1000, 2000, 5000, 10000, 20000)

        // Five FREE Overpass mirrors tried in priority order
        val OVERPASS_MIRRORS: List<String> = FreePlacesNetworkEngine.OVERPASS_MIRRORS

        private val resultCache = ConcurrentHashMap<String, CacheEntry>()

        internal fun validateOverpassJsonBody(body: String) =
            FreePlacesNetworkEngine.validateOverpassJsonBody(body)

        internal fun buildCacheKey(lat: Double, lon: Double, radiusMeters: Int): String {
            val latGrid = (lat * 1000).toInt() // ~110 m grid so walking down the street refreshes nearby mosques
            val lonGrid = (lon * 1000).toInt()
            return "m_${latGrid}_${lonGrid}_$radiusMeters"
        }

        internal fun getCachedEntry(key: String, nowMs: Long = System.currentTimeMillis()): CacheEntry? {
            val entry = resultCache[key] ?: return null
            if (nowMs - entry.savedAtMs > CACHE_TTL_MS) {
                resultCache.remove(key)
                return null
            }
            return entry
        }

        internal fun getCachedResult(key: String, nowMs: Long = System.currentTimeMillis()): MosqueSearchResult.Success? {
            return getCachedEntry(key, nowMs)?.result
        }

        internal fun putCachedResult(key: String, result: MosqueSearchResult.Success, nowMs: Long = System.currentTimeMillis()) {
            resultCache[key] = CacheEntry(savedAtMs = nowMs, result = result)
        }

        fun clearCache() {
            resultCache.clear()
        }

        /**
         * Standard radius expansion ladder starting at [requestedRadiusMeters] and stepping up to 20 km.
         */
        fun buildRadiusLadder(requestedRadiusMeters: Int): List<Int> {
            val sanitized = requestedRadiusMeters.coerceIn(500, 20000)
            return (listOf(sanitized) + RADIUS_STEPS_METERS.filter { it > sanitized }).distinct()
        }

        /**
         * Small-first search plan: always probes 500 m first when the user selects a larger radius
         * (e.g. 5 km) so a mosque 25 m away is guaranteed to be captured before merging the wider area.
         */
        internal fun buildSearchSteps(requestedRadiusMeters: Int): List<Int> {
            val ladder = buildRadiusLadder(requestedRadiusMeters)
            return if (requestedRadiusMeters > 500) {
                (listOf(500) + ladder).distinct()
            } else {
                ladder
            }
        }

        /**
         * Builds an Overpass query that:
         * - Includes `amenity=place_of_worship` + `religion=muslim` on nodes, ways, AND relations
         * - Also includes `building=mosque` on nodes and ways
         * - Also includes `amenity=place_of_worship` whose `name` contains masjid/mosque/মসজিদ/मस्जिद/jame
         *   (catches real neighbourhood mosques mapped on OSM without the `religion=muslim` tag!)
         * - NEVER uses `out center 50;` (which arbitrarily truncated by OSM ID and dropped nearest mosques!)
         */
        fun buildOverpassQuery(lat: Double, lon: Double, radiusMeters: Int): String {
            val latStr = String.format(Locale.US, "%.5f", lat)
            val lonStr = String.format(Locale.US, "%.5f", lon)
            val safeRadius = radiusMeters.coerceIn(500, 20000)
            val outClause = if (safeRadius <= 5000) "out center;" else "out center 400;"
            return "[out:json][timeout:25]; (" +
                "node[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$safeRadius,$latStr,$lonStr);" +
                "way[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$safeRadius,$latStr,$lonStr);" +
                "relation[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"](around:$safeRadius,$latStr,$lonStr);" +
                "node[\"building\"=\"mosque\"](around:$safeRadius,$latStr,$lonStr);" +
                "way[\"building\"=\"mosque\"](around:$safeRadius,$latStr,$lonStr);" +
                "relation[\"building\"=\"mosque\"](around:$safeRadius,$latStr,$lonStr);" +
                "node[\"amenity\"=\"place_of_worship\"][\"name\"~\"masjid|mosque|মসজিদ|मस्जिद|jame|jama|jaame|jami\",i](around:$safeRadius,$latStr,$lonStr);" +
                "way[\"amenity\"=\"place_of_worship\"][\"name\"~\"masjid|mosque|মসজিদ|मस्जिद|jame|jama|jaame|jami\",i](around:$safeRadius,$latStr,$lonStr);" +
                "relation[\"amenity\"=\"place_of_worship\"][\"name\"~\"masjid|mosque|মসজিদ|मस्जिद|jame|jama|jaame|jami\",i](around:$safeRadius,$latStr,$lonStr);" +
                "); $outClause"
        }

        fun parseOverpassResponse(
            jsonText: String,
            userLat: Double,
            userLon: Double
        ): List<NearbyMosque> {
            val root = JSONObject(jsonText)
            val elements = root.optJSONArray("elements") ?: return emptyList()
            val results = ArrayList<NearbyMosque>(elements.length())

            for (i in 0 until elements.length()) {
                val el = elements.optJSONObject(i) ?: continue
                val center = el.optJSONObject("center")
                val lat = if (el.has("lat")) el.optDouble("lat", Double.NaN)
                else center?.optDouble("lat", Double.NaN) ?: Double.NaN
                val lon = if (el.has("lon")) el.optDouble("lon", Double.NaN)
                else center?.optDouble("lon", Double.NaN) ?: Double.NaN
                if (lat.isNaN() || lon.isNaN()) continue

                val tags = el.optJSONObject("tags")
                val rawName = tags?.optString("name", "").orEmpty().trim()
                val nameBn = tags?.optString("name:bn", "").orEmpty().trim()
                    .ifBlank { rawName }
                    .ifBlank { "জামে মসজিদ" }
                val nameEn = tags?.optString("name:en", "").orEmpty().trim()
                    .ifBlank { rawName }
                    .ifBlank { "Masjid / Mosque" }

                val addressParts = listOfNotNull(
                    tags?.optString("addr:full", "")?.takeIf { it.isNotBlank() },
                    tags?.optString("addr:street", "")?.takeIf { it.isNotBlank() },
                    tags?.optString("addr:suburb", "")?.takeIf { it.isNotBlank() },
                    tags?.optString("addr:neighbourhood", "")?.takeIf { it.isNotBlank() },
                    tags?.optString("addr:city", "")?.takeIf { it.isNotBlank() }
                ).distinct()
                val address = addressParts.joinToString(", ")

                results.add(
                    NearbyMosque(
                        id = "${el.optString("type", "n")}_${el.optLong("id", i.toLong())}",
                        nameBn = nameBn,
                        nameEn = nameEn,
                        address = address,
                        latitude = lat,
                        longitude = lon,
                        distanceKm = haversineKm(userLat, userLon, lat, lon),
                        bearingFromUserDeg = bearingDegrees(userLat, userLon, lat, lon),
                        qiblaBearingDeg = PrayerTimeCalculator.calculateQiblaBearing(lat, lon)
                    )
                )
            }

            return deduplicateAndSort(results)
        }

        fun parseNominatimResponse(
            jsonText: String,
            userLat: Double,
            userLon: Double,
            maxDistanceKm: Double
        ): List<NearbyMosque> {
            val array = JSONArray(jsonText)
            val results = ArrayList<NearbyMosque>(array.length())

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val category = item.optString("category", "").lowercase()
                val type = item.optString("type", "").lowercase()
                if (category in EXCLUDED_OSM_CATEGORIES || type in EXCLUDED_OSM_TYPES) continue

                val lat = item.optString("lat", "").toDoubleOrNull() ?: continue
                val lon = item.optString("lon", "").toDoubleOrNull() ?: continue
                val distKm = haversineKm(userLat, userLon, lat, lon)
                if (distKm > maxDistanceKm) continue

                val rawName = item.optString("name", "").trim()
                val displayName = item.optString("display_name", "").trim()
                val fallbackName = displayName.substringBefore(",").trim()
                val name = rawName.ifBlank { fallbackName }.ifBlank { "Jame Mosque" }

                val addrObj = item.optJSONObject("address")
                val address = buildShortNominatimAddress(addrObj, displayName, name)

                results.add(
                    NearbyMosque(
                        id = "nom_${item.optLong("osm_id", item.optLong("place_id", i.toLong()))}",
                        nameBn = name,
                        nameEn = name,
                        address = address,
                        latitude = lat,
                        longitude = lon,
                        distanceKm = distKm,
                        bearingFromUserDeg = bearingDegrees(userLat, userLon, lat, lon),
                        qiblaBearingDeg = PrayerTimeCalculator.calculateQiblaBearing(lat, lon)
                    )
                )
            }

            return deduplicateAndSort(results)
        }

        private fun buildShortNominatimAddress(
            addrObj: JSONObject?,
            displayName: String,
            placeName: String
        ): String {
            if (addrObj != null) {
                val parts = listOfNotNull(
                    addrObj.optString("road", "").takeIf { it.isNotBlank() },
                    addrObj.optString("neighbourhood", "").takeIf { it.isNotBlank() },
                    addrObj.optString("suburb", "").takeIf { it.isNotBlank() },
                    addrObj.optString("city_district", "").takeIf { it.isNotBlank() },
                    addrObj.optString("town", "").takeIf { it.isNotBlank() },
                    addrObj.optString("city", "").takeIf { it.isNotBlank() },
                    addrObj.optString("state_district", "").takeIf { it.isNotBlank() }
                ).distinct().filterNot { it.equals(placeName, ignoreCase = true) }
                if (parts.isNotEmpty()) return parts.take(3).joinToString(", ")
            }
            return displayName
                .split(",")
                .map { it.trim() }
                .filter { it.isNotBlank() && !it.equals(placeName, ignoreCase = true) }
                .take(3)
                .joinToString(", ")
        }

        /**
         * Merges live Overpass/Nominatim mosques with any offline catalog entries that strictly
         * fall inside [maxRadiusMeters] (ONLY when near Dhaka / Narayanganj — never abroad).
         * Live results are NEVER overridden: if a live mosque already exists within ~55 m (or with
         * a matching name within ~120 m), the offline duplicate is skipped. Everything is then
         * deduplicated and sorted strictly by Haversine straight-line distance ASCENDING.
         */
        fun mergeWithNearbyVerifiedCatalog(
            liveMosques: List<NearbyMosque>,
            userLat: Double,
            userLon: Double,
            maxRadiusMeters: Int
        ): List<NearbyMosque> {
            val baseSorted = deduplicateAndSort(liveMosques)
            if (!LocationHelper.isNearDhakaNarayanganj(userLat, userLon)) {
                return baseSorted
            }
            val maxKm = maxRadiusMeters / 1000.0
            val nearbyCatalog = BundledPlacesCatalog.mosquesSortedByDistance(userLat, userLon)
                .filter { it.distanceKm <= maxKm }
                .filter { candidate ->
                    val candKey = candidate.nameEn.lowercase().replace(Regex("[^a-z0-9]"), "")
                    baseSorted.none { live ->
                        val distBetween = haversineKm(candidate.latitude, candidate.longitude, live.latitude, live.longitude)
                        val liveKey = live.nameEn.lowercase().replace(Regex("[^a-z0-9]"), "")
                        distBetween < 0.055 || (distBetween < 0.120 && candKey.isNotEmpty() && (liveKey.contains(candKey) || candKey.contains(liveKey)))
                    }
                }
            if (nearbyCatalog.isEmpty()) return baseSorted
            return deduplicateAndSort(baseSorted + nearbyCatalog)
        }

        /**
         * Sorts strictly nearest-first by Haversine straight-line distance ASCENDING,
         * deduplicates overlapping OSM node+way entries for the same mosque, and caps at
         * [MAX_RESULTS_RETURNED] by dropping ONLY the farthest results.
         */
        fun deduplicateAndSort(mosques: List<NearbyMosque>): List<NearbyMosque> {
            val seenIds = HashSet<String>()
            val seenCoords = HashSet<String>()
            val unique = ArrayList<NearbyMosque>(mosques.size.coerceAtMost(MAX_RESULTS_RETURNED))
            for (m in mosques.sortedBy { it.distanceKm }) {
                if (!seenIds.add(m.id)) continue
                val coordKey = "${m.nameEn.lowercase()}_${(m.latitude * 1000).toInt()}_${(m.longitude * 1000).toInt()}"
                if (seenCoords.add(coordKey)) {
                    unique.add(m)
                    if (unique.size >= MAX_RESULTS_RETURNED) break
                }
            }
            return unique
        }

        private val EXCLUDED_OSM_CATEGORIES = setOf("highway", "boundary", "waterway", "railway", "landuse")
        private val EXCLUDED_OSM_TYPES = setOf("residential", "secondary", "tertiary", "primary", "unclassified", "bus_stop", "road", "path")

        fun filterMosques(mosques: List<NearbyMosque>, query: String): List<NearbyMosque> {
            val q = query.trim().lowercase()
            if (q.isEmpty()) return mosques
            return mosques.filter { m ->
                m.nameBn.lowercase().contains(q) ||
                    m.nameEn.lowercase().contains(q) ||
                    m.address.lowercase().contains(q)
            }
        }

        /**
         * Formats distance in metres when < 1 km (e.g. "৩০ মি" / "30 m" / "३० मी") and in km when >= 1 km
         * (e.g. "২.৪ কিমি" / "2.4 km" / "२.४ किमी").
         */
        fun formatDistanceMetersOrKm(distanceKm: Double, lang: String): String {
            return if (distanceKm < 1.0) {
                val meters = (distanceKm * 1000.0).roundToInt().coerceAtLeast(1)
                val num = BanglaUtils.formatNumber(meters, lang)
                tr(lang, "$num মি", "$num m", "$num मी")
            } else {
                val raw = String.format(Locale.US, "%.1f", distanceKm)
                val num = BanglaUtils.formatDigits(raw, lang)
                tr(lang, "$num কিমি", "$num km", "$num किमी")
            }
        }

        fun formatDistanceMetersOrKm(distanceKm: Double, isEnglish: Boolean): String =
            formatDistanceMetersOrKm(distanceKm, if (isEnglish) LANG_EN else LANG_BN)

        fun formatRadiusLabel(radiusMeters: Int, lang: String): String {
            return if (radiusMeters < 1000) {
                val num = BanglaUtils.formatNumber(radiusMeters, lang)
                tr(lang, "$num মি", "$num m", "$num मी")
            } else {
                val km = radiusMeters / 1000
                val num = BanglaUtils.formatNumber(km, lang)
                tr(lang, "$num কিমি", "$num km", "$num किमी")
            }
        }

        fun formatRadiusLabel(radiusMeters: Int, isEnglish: Boolean): String =
            formatRadiusLabel(radiusMeters, if (isEnglish) LANG_EN else LANG_BN)

        fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val r = 6371.0
            val dLat = Math.toRadians(lat2 - lat1)
            val dLon = Math.toRadians(lon2 - lon1)
            val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
            val c = 2 * atan2(sqrt(a), sqrt(1 - a))
            return r * c
        }

        fun bearingDegrees(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
            val phi1 = Math.toRadians(lat1)
            val phi2 = Math.toRadians(lat2)
            val dLon = Math.toRadians(lon2 - lon1)
            val y = sin(dLon) * cos(phi2)
            val x = cos(phi1) * sin(phi2) - sin(phi1) * cos(phi2) * cos(dLon)
            return ((Math.toDegrees(atan2(y, x)) + 360.0) % 360.0).toFloat()
        }

        fun cardinalLabel(bearingDeg: Float, lang: String): String {
            val norm = ((bearingDeg % 360f) + 360f) % 360f
            return when {
                norm < 22.5f || norm >= 337.5f -> tr(lang, "উত্তর", "North", "उत्तर")
                norm < 67.5f -> tr(lang, "উত্তর-পূর্ব", "North-East", "उत्तर-पूर्व")
                norm < 112.5f -> tr(lang, "পূর্ব", "East", "पूर्व")
                norm < 157.5f -> tr(lang, "দক্ষিণ-পূর্ব", "South-East", "दक्षिण-पूर्व")
                norm < 202.5f -> tr(lang, "দক্ষিণ", "South", "दक्षिण")
                norm < 247.5f -> tr(lang, "দক্ষিণ-পশ্চিম", "South-West", "दक्षिण-पश्चिम")
                norm < 292.5f -> tr(lang, "পশ্চিম", "West", "पश्चिम")
                else -> tr(lang, "উত্তর-পশ্চিম", "North-West", "उत्तर-पश्चिम")
            }
        }

        fun cardinalLabel(bearingDeg: Float, isEnglish: Boolean): String =
            cardinalLabel(bearingDeg, if (isEnglish) LANG_EN else LANG_BN)
    }
}

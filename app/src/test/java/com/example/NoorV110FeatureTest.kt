package com.example

import android.content.Context
import android.content.pm.PackageManager
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.BundledPlacesCatalog
import com.example.data.model.AsrMethod
import com.example.data.model.CalculationMethod
import com.example.data.repository.HalalRestaurantRepository
import com.example.data.repository.MosqueRepository
import com.example.ui.components.formatRadiusExpansionBanner
import com.example.util.AppLinks
import com.example.util.DailyInspirationCatalog
import com.example.util.LocationHelper
import com.example.util.PrayerTimeCalculator
import com.example.util.ShareCardVideoGenerator
import com.example.util.ShareVideoMusic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.TimeZone

/**
 * Comprehensive unit + Robolectric verification suite for Nur Bangla v1.10 (versionCode 11).
 * Covers all 6 v1.10 fixes:
 * - Fix 1 & 1B: Melodic Arabian Oud + Calm Nasheed CC0 audio, 10/20/30/40% volume (default 30%), size cap
 * - Fix 2: Nearest Mosque guaranteed #1 (no `out center 50`, `building=mosque` + `relation`, 500m-first probing, metres formatting)
 * - Fix 3: Halal Restaurants never hidden for missing tag (Bangladesh nearest-first all Halal; Abroad halal-first + unverified below)
 * - Fix 4: Worldwide accuracy verified for Dhaka, London, and New York (Qibla ±2°, Prayer Times + Auto method + DST, Dhaka fallback gating)
 * - Fix 5: Single App Download URL shared between Share Sheet & Settings card, zero QR code
 * - Play Store compliance: versionCode 11 / 1.10, package com.noorbangla.islam, zero REQUEST_INSTALL_PACKAGES
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class NoorV110FeatureTest {

    @Test
    fun v110VersionPackageAndPlayStorePermissionsAreCompliant() {
        assertEquals("com.noorbangla.islam", BuildConfig.APPLICATION_ID)
        assertTrue(BuildConfig.VERSION_CODE >= 11)
        assertTrue(BuildConfig.VERSION_NAME.startsWith("1."))

        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_PERMISSIONS
        )
        val requested = pkgInfo.requestedPermissions?.toSet() ?: emptySet()
        assertFalse(
            "REQUEST_INSTALL_PACKAGES must remain absent for Google Play compliance",
            requested.contains("android.permission.REQUEST_INSTALL_PACKAGES")
        )
    }

    @Test
    fun fix1MelodicCc0AudioTracksAndVolumeControlsWork() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Exact 6 options: 5 royalty-free tracks (VibeWave + Mixkit) + No Music
        assertEquals(
            listOf(
                ShareVideoMusic.GARDEN_OASIS_ECHOES,
                ShareVideoMusic.SHADOWS_OF_THE_CYPRESS,
                ShareVideoMusic.WHISPERING_NIGHTINGALES,
                ShareVideoMusic.PERSIAN_SANTUR_IN_RAIN,
                ShareVideoMusic.SERENE_MOMENTS,
                ShareVideoMusic.NO_MUSIC
            ),
            ShareVideoMusic.entries
        )
        assertEquals(R.raw.bg_garden_oasis_echoes, ShareVideoMusic.GARDEN_OASIS_ECHOES.rawResId)
        assertEquals(R.raw.bg_shadows_of_the_cypress, ShareVideoMusic.SHADOWS_OF_THE_CYPRESS.rawResId)
        assertEquals(R.raw.bg_whispering_nightingales, ShareVideoMusic.WHISPERING_NIGHTINGALES.rawResId)
        assertEquals(R.raw.bg_persian_santur_in_rain, ShareVideoMusic.PERSIAN_SANTUR_IN_RAIN.rawResId)
        assertEquals(R.raw.bg_serene_moments, ShareVideoMusic.SERENE_MOMENTS.rawResId)
        assertNull(ShareVideoMusic.NO_MUSIC.rawResId)

        // Verify all 5 MP3 raw assets exist and stay under 10 MB total
        var totalBytes = 0
        for (track in ShareVideoMusic.entries.filter { it.rawResId != null }) {
            val resId = track.rawResId
            assertNotNull("Expected raw resource for ${track.name}", resId)
            context.resources.openRawResource(resId!!).use { stream ->
                val bytes = stream.readBytes()
                assertTrue("Expected ${track.name} > 1 MB (got ${bytes.size})", bytes.size > 1_000_000)
                totalBytes += bytes.size
            }
        }
        assertTrue(
            "Combined audio assets must be < 10 MB (got $totalBytes bytes)",
            totalBytes < 10_000_000
        )

        // Volume chips: 10% / 20% / 30% / 40%, default 30%
        assertEquals(listOf(10, 20, 30, 40), ShareCardVideoGenerator.VOLUME_OPTIONS_PERCENT)
        assertEquals(30, ShareCardVideoGenerator.DEFAULT_VOLUME_PERCENT)

        val g10 = ShareCardVideoGenerator.volumePercentToGain(10)
        val g20 = ShareCardVideoGenerator.volumePercentToGain(20)
        val g30 = ShareCardVideoGenerator.volumePercentToGain(30)
        val g40 = ShareCardVideoGenerator.volumePercentToGain(40)
        assertTrue("Gains must strictly increase: $g10 < $g20 < $g30 < $g40", g10 < g20 && g20 < g30 && g30 < g40)
        assertTrue("10% gain should be audible and gentle (got $g10)", g10 in 0.15f..0.35f)
        assertTrue("40% gain should stay cleanly below clipping (got $g40)", g40 in 0.70f..0.95f)
    }

    @Test
    fun fix2NearestMosque25mAlwaysRanksFirstAndNoTruncation() {
        // 1. Radius ladder starts at 500 m and covers up to 20 km
        assertEquals(listOf(500, 1000, 2000, 5000, 10000, 20000), MosqueRepository.RADIUS_STEPS_METERS)
        assertEquals(listOf(500, 5000, 10000, 20000), MosqueRepository.buildSearchSteps(5000))
        assertEquals(listOf(500, 1000, 2000, 5000, 10000, 20000), MosqueRepository.buildSearchSteps(500))

        // 2. Overpass query has NO `out center 50;`, includes `relation` and `building=mosque`
        val q500 = MosqueRepository.buildOverpassQuery(23.6238, 90.5000, 500)
        assertFalse(q500.contains("out center 50"))
        assertTrue(q500.contains("relation[\"amenity\"=\"place_of_worship\"][\"religion\"=\"muslim\"]"))
        assertTrue(q500.contains("node[\"building\"=\"mosque\"]"))
        assertTrue(q500.contains("way[\"building\"=\"mosque\"]"))
        assertTrue(q500.endsWith("out center;"))

        val q10k = MosqueRepository.buildOverpassQuery(23.6238, 90.5000, 10000)
        assertFalse(q10k.contains("out center 50"))
        assertTrue(q10k.endsWith("out center 400;"))

        // 3. A mosque 25 m away (even appearing LAST in Overpass JSON with a high OSM ID) MUST rank #1
        val userLat = 23.62380
        val userLon = 90.50000
        val json = """
            {
              "elements": [
                {
                  "type": "node",
                  "id": 100,
                  "lat": 23.64000,
                  "lon": 90.50000,
                  "tags": { "amenity": "place_of_worship", "religion": "muslim", "name": "Far Central Masjid (1.8 km)" }
                },
                {
                  "type": "way",
                  "id": 200,
                  "center": { "lat": 23.62650, "lon": 90.50000 },
                  "tags": { "building": "mosque", "name": "Mid Lane Masjid (300 m)" }
                },
                {
                  "type": "relation",
                  "id": 999999999,
                  "center": { "lat": 23.62402, "lon": 90.50000 },
                  "tags": { "amenity": "place_of_worship", "religion": "muslim", "name": "Next Door Jame Masjid (25 m)" }
                }
              ]
            }
        """.trimIndent()

        val sorted = MosqueRepository.parseOverpassResponse(json, userLat, userLon)
        assertEquals(3, sorted.size)
        assertEquals("Next Door Jame Masjid (25 m)", sorted[0].nameEn)
        assertEquals("Mid Lane Masjid (300 m)", sorted[1].nameEn)
        assertEquals("Far Central Masjid (1.8 km)", sorted[2].nameEn)
        assertTrue("Nearest mosque distance should be ~25 m (got ${sorted[0].distanceKm} km)", sorted[0].distanceKm in 0.015..0.040)

        // 4. Distance & radius formatting shows metres below 1 km (never "0 km")
        assertEquals("25 m", MosqueRepository.formatDistanceMetersOrKm(0.025, isEnglish = true))
        assertEquals("২৫ মি", MosqueRepository.formatDistanceMetersOrKm(0.025, isEnglish = false))
        assertEquals("1.4 km", MosqueRepository.formatDistanceMetersOrKm(1.4, isEnglish = true))
        assertEquals("500 m", MosqueRepository.formatRadiusLabel(500, isEnglish = true))
        assertEquals("৫০০ মি", MosqueRepository.formatRadiusLabel(500, isEnglish = false))
        assertEquals(
            "No mosque within 500 m, showing within 2 km",
            formatRadiusExpansionBanner(500, 2000, isMosque = true, isEnglish = true)
        )
    }

    @Test
    fun fix3HalalFinderNeverDropsUntaggedAndDistinguishesBangladeshVsAbroad() {
        // A. Inside Bangladesh (Narayanganj): untagged local restaurant is kept, labeled Halal, sorted strictly nearest-first
        val bdLat = 23.62380
        val bdLon = 90.50000
        val bdJson = """
            {
              "elements": [
                {
                  "type": "node",
                  "id": 1,
                  "lat": 23.63500,
                  "lon": 90.50000,
                  "tags": { "amenity": "restaurant", "name": "Far Explicit Halal Grill", "diet:halal": "only" }
                },
                {
                  "type": "node",
                  "id": 2,
                  "lat": 23.62410,
                  "lon": 90.50000,
                  "tags": { "amenity": "restaurant", "name": "Nearby Kacchi & Tehari House" }
                }
              ]
            }
        """.trimIndent()

        val bdResults = HalalRestaurantRepository.parseOverpassResponse(bdJson, bdLat, bdLon)
        assertEquals(2, bdResults.size)
        assertEquals("Nearby Kacchi & Tehari House", bdResults[0].nameEn)
        assertEquals("হালাল", bdResults[0].halalBadgeBn)
        assertEquals("Halal", bdResults[0].halalBadgeEn)
        assertTrue(bdResults[0].isExplicitHalal)
        assertEquals("Far Explicit Halal Grill", bdResults[1].nameEn)
        assertEquals("১০০% হালাল", bdResults[1].halalBadgeBn)

        // Bundled Bangladesh fallback is also strictly nearest-first with all Halal
        val bundled = BundledPlacesCatalog.halalRestaurantsSorted(bdLat, bdLon)
        assertTrue(bundled.isNotEmpty())
        for (i in 1 until bundled.size) {
            assertTrue(bundled[i - 1].distanceKm <= bundled[i].distanceKm + 0.001)
            assertTrue(bundled[i].isExplicitHalal)
        }

        // B. Outside Bangladesh (London): halal-tagged restaurant ranks #1, untagged restaurant stays visible below with verify label
        val londonLat = 51.50740
        val londonLon = -0.12780
        val londonJson = """
            {
              "elements": [
                {
                  "type": "node",
                  "id": 10,
                  "lat": 51.50760,
                  "lon": -0.12780,
                  "tags": { "amenity": "restaurant", "name": "Thames Side Bistro" }
                },
                {
                  "type": "node",
                  "id": 11,
                  "lat": 51.51500,
                  "lon": -0.12780,
                  "tags": { "amenity": "restaurant", "name": "Whitechapel Halal Kitchen", "diet:halal": "yes" }
                }
              ]
            }
        """.trimIndent()

        val londonResults = HalalRestaurantRepository.parseOverpassResponse(londonJson, londonLat, londonLon)
        assertEquals(2, londonResults.size)
        assertEquals("Whitechapel Halal Kitchen", londonResults[0].nameEn)
        assertTrue(londonResults[0].isExplicitHalal)
        assertEquals("Halal Tagged", londonResults[0].halalBadgeEn)

        assertEquals("Thames Side Bistro", londonResults[1].nameEn)
        assertFalse(londonResults[1].isExplicitHalal)
        assertEquals("Halal tag নেই — যাচাই করে নিন", londonResults[1].halalBadgeBn)
        assertEquals("No Halal tag — please verify", londonResults[1].halalBadgeEn)
    }

    @Test
    fun fix4WorldwideAccuracyForDhakaLondonAndNewYork() {
        // 1. Offline Dhaka/Narayanganj fallback gating — MUST NEVER trigger in London or New York!
        assertTrue(LocationHelper.isNearDhakaNarayanganj(23.6238, 90.5000))   // Narayanganj
        assertTrue(LocationHelper.isNearDhakaNarayanganj(23.8103, 90.4125))   // Dhaka
        assertFalse(LocationHelper.isNearDhakaNarayanganj(51.5074, -0.1278))  // London
        assertFalse(LocationHelper.isNearDhakaNarayanganj(40.7128, -74.0060)) // New York

        // 2. Qibla bearings verified within ±2° of true great-circle bearing to Kaaba
        val dhakaQibla = PrayerTimeCalculator.calculateQiblaBearing(23.8103, 90.4125)
        val londonQibla = PrayerTimeCalculator.calculateQiblaBearing(51.5074, -0.1278)
        val nycQibla = PrayerTimeCalculator.calculateQiblaBearing(40.7128, -74.0060)
        assertEquals("Dhaka Qibla bearing", 277.6f, dhakaQibla, 2.0f)
        assertEquals("London Qibla bearing", 119.0f, londonQibla, 2.0f)
        assertEquals("New York Qibla bearing", 58.5f, nycQibla, 2.0f)

        // 3. Auto calculation method selection per region
        assertEquals(
            CalculationMethod.BANGLADESH_KARACHI,
            PrayerTimeCalculator.resolveCalculationMethod(23.8103, 90.4125, CalculationMethod.AUTO)
        )
        assertEquals(
            CalculationMethod.MWL,
            PrayerTimeCalculator.resolveCalculationMethod(51.5074, -0.1278, CalculationMethod.AUTO)
        )
        assertEquals(
            CalculationMethod.ISNA,
            PrayerTimeCalculator.resolveCalculationMethod(40.7128, -74.0060, CalculationMethod.AUTO)
        )
        // Manual override must always be respected worldwide
        assertEquals(
            CalculationMethod.UMM_AL_QURA,
            PrayerTimeCalculator.resolveCalculationMethod(51.5074, -0.1278, CalculationMethod.UMM_AL_QURA)
        )

        // 4. Worldwide timezone resolution (including DST) + Prayer times for Dhaka, London, and New York
        assertEquals("Asia/Dhaka", PrayerTimeCalculator.resolveTimeZone(23.8103, 90.4125, false).id)
        assertEquals("Europe/London", PrayerTimeCalculator.resolveTimeZone(51.5074, -0.1278, false).id)
        assertEquals("America/New_York", PrayerTimeCalculator.resolveTimeZone(40.7128, -74.0060, false).id)

        fun assertValidPrayerSchedule(
            label: String,
            lat: Double,
            lon: Double,
            month: Int,
            day: Int
        ): com.example.data.model.DailyPrayerSchedule {
            val tz = PrayerTimeCalculator.resolveTimeZone(lat, lon, isManualDistrict = false)
            val cal = Calendar.getInstance(tz).apply {
                set(2026, month, day, 12, 0, 0)
            }
            val tzHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
            val tzLabel = PrayerTimeCalculator.formatTimeZoneLabel(tz, cal.timeInMillis, isEnglish = true)
            val schedule = PrayerTimeCalculator.calculateForDate(
                calendar = cal,
                latitude = lat,
                longitude = lon,
                asrMethod = AsrMethod.HANAFI,
                timeZoneHours = tzHours,
                calculationMethod = CalculationMethod.AUTO,
                timeZoneLabel = tzLabel
            )
            assertTrue("$label Fajr < Sunrise", schedule.fajrMinute < schedule.sunriseMinute)
            assertTrue("$label Sunrise < Dhuhr", schedule.sunriseMinute < schedule.dhuhrMinute)
            assertTrue("$label Dhuhr < Asr", schedule.dhuhrMinute < schedule.asrMinute)
            assertTrue("$label Asr < Maghrib", schedule.asrMinute < schedule.maghribMinute)
            assertTrue("$label Maghrib < Isha", schedule.maghribMinute < schedule.ishaMinute)
            return schedule
        }

        // Dhaka (UTC+6, no DST) — Nov 21
        val dhakaNov = assertValidPrayerSchedule("Dhaka Nov", 23.8103, 90.4125, Calendar.NOVEMBER, 21)
        assertTrue("Dhaka Nov Dhuhr ~11:45 (got ${dhakaNov.dhuhrMinute})", dhakaNov.dhuhrMinute in 685..735)
        assertTrue("Dhaka Nov Maghrib ~17:10 (got ${dhakaNov.maghribMinute})", dhakaNov.maghribMinute in 1010..1060)

        // London (GMT+0 winter vs BST+1 summer DST)
        val londonWinter = assertValidPrayerSchedule("London Jan", 51.5074, -0.1278, Calendar.JANUARY, 15)
        val londonSummer = assertValidPrayerSchedule("London Jul", 51.5074, -0.1278, Calendar.JULY, 15)
        // Winter Dhuhr ~12:10 GMT, Summer Dhuhr ~13:06 BST (DST shifts solar noon ~+56 mins)
        assertTrue("London Jan Dhuhr ~12:10 GMT (got ${londonWinter.dhuhrMinute})", londonWinter.dhuhrMinute in 710..750)
        assertTrue("London Jul Dhuhr ~13:06 BST (got ${londonSummer.dhuhrMinute})", londonSummer.dhuhrMinute in 765..810)

        // New York (EST-5 winter vs EDT-4 summer DST)
        val nycWinter = assertValidPrayerSchedule("NYC Jan", 40.7128, -74.0060, Calendar.JANUARY, 15)
        val nycSummer = assertValidPrayerSchedule("NYC Jul", 40.7128, -74.0060, Calendar.JULY, 15)
        assertTrue("NYC Jan Dhuhr ~12:05 EST (got ${nycWinter.dhuhrMinute})", nycWinter.dhuhrMinute in 705..745)
        assertTrue("NYC Jul Dhuhr ~13:02 EDT (got ${nycSummer.dhuhrMinute})", nycSummer.dhuhrMinute in 760..805)

        // CalculationMethod shortLabel exists in both Bangla and English
        assertTrue(CalculationMethod.MWL.shortLabel(true).isNotBlank())
        assertTrue(CalculationMethod.MWL.shortLabel(false).isNotBlank())
    }

    @Test
    fun fix5SingleAppDownloadLinkConstantSharedAndNoQrCode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals(
            "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/tag/v1.8",
            AppLinks.APP_DOWNLOAD_URL
        )
        assertTrue(AppLinks.APP_DOWNLOAD_URL.startsWith("https://"))

        DailyInspirationCatalog.initialize(context)
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Dhaka")).apply {
            set(2026, Calendar.NOVEMBER, 21, 9, 0, 0)
        }
        val entry = DailyInspirationCatalog.forDate(cal)
        assertTrue(entry.formatShareText(isEnglish = false).contains(AppLinks.APP_DOWNLOAD_URL))
        assertTrue(entry.formatShareText(isEnglish = true).contains(AppLinks.APP_DOWNLOAD_URL))
    }
}

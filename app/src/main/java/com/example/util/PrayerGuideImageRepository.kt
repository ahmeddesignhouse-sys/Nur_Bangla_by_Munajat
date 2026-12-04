package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

sealed class PrayerGuideImageResult {
    data class Success(val file: File, val fromCache: Boolean) : PrayerGuideImageResult()
    data class Failure(val httpStatusCode: Int? = null, val detail: String = "") : PrayerGuideImageResult()
}

/**
 * Download-and-cache repository for the 14 hosted Prayer Guide posture illustrations.
 *
 * Uses the exact same cache pattern as [HadithAudioRepository]:
 * - Base URL: https://ahmeddesignhouse-sys.github.io/nur-bangla-web/images/prayer-steps/
 * - First load downloads over HTTPS and writes atomically to `context.cacheDir/prayer_guide_images/<slug>-<gender>.jpg`.
 * - Subsequent loads (including offline) reuse the cached local file with ZERO network calls.
 * - Reloads from URL only if the cached file is missing or corrupted.
 */
object PrayerGuideImageRepository {

    const val BASE_URL: String =
        "https://ahmeddesignhouse-sys.github.io/nur-bangla-web/images/prayer-steps"

    const val CACHE_SUBDIR: String = "prayer_guide_images"
    private const val MIN_VALID_IMAGE_BYTES: Long = 128L

    fun fileNameFor(posture: PrayerPostureImage, gender: PrayerGuideGender): String =
        "${posture.slug}-${gender.key}.jpg"

    fun urlFor(
        posture: PrayerPostureImage,
        gender: PrayerGuideGender,
        baseUrl: String = BASE_URL
    ): String {
        val trimmed = baseUrl.trimEnd('/')
        return "$trimmed/${fileNameFor(posture, gender)}"
    }

    /**
     * Returns all 14 exact hosted illustration URLs (7 postures × 2 genders).
     */
    fun allImageUrls(baseUrl: String = BASE_URL): List<String> =
        PrayerPostureImage.entries.flatMap { posture ->
            PrayerGuideGender.entries.map { gender ->
                urlFor(posture, gender, baseUrl)
            }
        }

    fun cacheDir(context: Context): File =
        File(context.cacheDir, CACHE_SUBDIR).apply { mkdirs() }

    fun cacheFileFor(
        context: Context,
        posture: PrayerPostureImage,
        gender: PrayerGuideGender
    ): File = File(cacheDir(context), fileNameFor(posture, gender))

    fun isCached(
        context: Context,
        posture: PrayerPostureImage,
        gender: PrayerGuideGender
    ): Boolean {
        val f = cacheFileFor(context, posture, gender)
        return f.exists() && f.isFile && f.length() >= MIN_VALID_IMAGE_BYTES
    }

    /**
     * Fetches the posture illustration for [posture] and [gender]:
     * 1. Returns cached local file immediately if present (works completely offline).
     * 2. Otherwise downloads from [urlFor] and saves atomically to `cacheDir/prayer_guide_images/`.
     * 3. Supports injectable [networkFetcher] for deterministic unit/Robolectric testing.
     */
    fun fetchOrGetCachedImage(
        context: Context,
        posture: PrayerPostureImage,
        gender: PrayerGuideGender,
        baseUrl: String = BASE_URL,
        networkFetcher: ((String) -> Pair<Int, ByteArray?>)? = null
    ): PrayerGuideImageResult {
        val target = cacheFileFor(context, posture, gender)
        if (target.exists() && target.isFile && target.length() >= MIN_VALID_IMAGE_BYTES) {
            return PrayerGuideImageResult.Success(file = target, fromCache = true)
        }

        val urlStr = urlFor(posture, gender, baseUrl)
        return try {
            if (networkFetcher != null) {
                val (code, bytes) = networkFetcher(urlStr)
                if (code == HttpURLConnection.HTTP_OK &&
                    bytes != null &&
                    bytes.size.toLong() >= MIN_VALID_IMAGE_BYTES
                ) {
                    writeAtomically(target, bytes)
                    PrayerGuideImageResult.Success(file = target, fromCache = false)
                } else {
                    PrayerGuideImageResult.Failure(httpStatusCode = code, detail = "HTTP $code")
                }
            } else {
                downloadImageFromUrl(urlStr, target)
            }
        } catch (e: Exception) {
            PrayerGuideImageResult.Failure(detail = e.message ?: "Network error")
        }
    }

    suspend fun loadOrFetchBitmap(
        context: Context,
        posture: PrayerPostureImage,
        gender: PrayerGuideGender,
        baseUrl: String = BASE_URL,
        networkFetcher: ((String) -> Pair<Int, ByteArray?>)? = null
    ): Pair<Bitmap?, PrayerGuideImageResult> = withContext(Dispatchers.IO) {
        val result = fetchOrGetCachedImage(
            context = context,
            posture = posture,
            gender = gender,
            baseUrl = baseUrl,
            networkFetcher = networkFetcher
        )
        val bitmap = if (result is PrayerGuideImageResult.Success) {
            decodeCachedBitmap(result.file)
        } else {
            null
        }
        bitmap to result
    }

    fun decodeCachedBitmap(file: File): Bitmap? {
        if (!file.exists() || !file.isFile || file.length() < MIN_VALID_IMAGE_BYTES) return null
        return try {
            BitmapFactory.decodeFile(file.absolutePath)
        } catch (_: Throwable) {
            null
        }
    }

    private fun downloadImageFromUrl(urlStr: String, target: File): PrayerGuideImageResult {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "NoorBangla-Android/1.23")
            setRequestProperty("Accept", "image/jpeg,image/*,*/*")
        }
        return try {
            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                return PrayerGuideImageResult.Failure(httpStatusCode = code, detail = "HTTP $code")
            }
            val bytes = conn.inputStream.use { it.readBytes() }
            if (bytes.size.toLong() < MIN_VALID_IMAGE_BYTES) {
                return PrayerGuideImageResult.Failure(httpStatusCode = code, detail = "Empty payload")
            }
            writeAtomically(target, bytes)
            PrayerGuideImageResult.Success(file = target, fromCache = false)
        } finally {
            conn.disconnect()
        }
    }

    private fun writeAtomically(target: File, bytes: ByteArray) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, "${target.name}.tmp")
        FileOutputStream(tmp).use { out ->
            out.write(bytes)
            out.flush()
        }
        if (target.exists()) {
            target.delete()
        }
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
    }
}

package com.example.util

import android.content.Context
import android.util.JsonReader
import android.util.JsonToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.withContext
import java.io.BufferedInputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class BukhariCatalogDownloadPayload(
    val inputStream: InputStream,
    val contentLengthBytes: Long = -1L
)

/**
 * Download-on-demand repository for the full Sahih al-Bukhari catalog (7,563 hadiths)
 * hosted on GitHub Releases (never bundled inside the APK).
 *
 * Behavior:
 * - Downloads `bukhari_catalog.json` ONCE on first open of the Bukhari Book Reader,
 *   saves it atomically to `context.filesDir/hadith_catalogs/bukhari_catalog.json`,
 *   and parses it via streaming [JsonReader] to keep heap usage low on phones.
 * - Subsequent opens read straight from the local cached file with ZERO internet calls.
 * - Handles the 34 no-Bangla hadith numbers cleanly (`bangla = "text নেই"`, `hasAudio = false`).
 * - Preserves `intro` headings when present, and falls back to English where Hindi is absent.
 */
object BukhariFullCatalogRepository {

    const val BUKHARI_CATALOG_URL: String =
        "https://github.com/ahmeddesignhouse-sys/nur-bangla-updates/releases/download/hadith-audio-bukhari-1/bukhari_catalog.json"

    const val CATALOG_CACHE_SUBDIR: String = "hadith_catalogs"
    const val CATALOG_FILE_NAME: String = "bukhari_catalog.json"
    const val EXPECTED_FULL_COUNT: Int = 7563

    @Volatile
    private var memoryCache: List<DailyHadithItem>? = null

    fun cacheDir(context: Context): File {
        return File(context.filesDir, CATALOG_CACHE_SUBDIR).apply { mkdirs() }
    }

    fun cacheFile(context: Context): File {
        return File(cacheDir(context), CATALOG_FILE_NAME)
    }

    fun isCached(context: Context): Boolean {
        val file = cacheFile(context)
        return file.exists() && file.isFile && file.length() > 64L
    }

    fun clearMemoryCache() {
        memoryCache = null
    }

    /**
     * Loads the full Sahih al-Bukhari catalog from memory cache, local disk cache, or
     * downloads it once from [catalogUrl] and caches it locally for offline use.
     */
    suspend fun loadOrDownloadFullBukhari(
        context: Context,
        onProgress: (Float) -> Unit = {},
        catalogUrl: String = BUKHARI_CATALOG_URL,
        networkFetcher: ((String) -> BukhariCatalogDownloadPayload?)? = null
    ): Result<List<DailyHadithItem>> = withContext(Dispatchers.IO) {
        val ioContext = currentCoroutineContext()
        ioContext.ensureActive()

        memoryCache?.let { cached ->
            if (cached.isNotEmpty()) {
                onProgress(1f)
                return@withContext Result.success(cached)
            }
        }

        val target = cacheFile(context)
        if (target.exists() && target.isFile && target.length() > 64L) {
            val parsedFromDisk = runCatching {
                BufferedInputStream(FileInputStream(target), 64 * 1024).use { stream ->
                    parseBukhariCatalogStream(stream)
                }
            }.getOrNull()
            if (!parsedFromDisk.isNullOrEmpty()) {
                ioContext.ensureActive()
                memoryCache = parsedFromDisk
                onProgress(1f)
                return@withContext Result.success(parsedFromDisk)
            }
            // Corrupt/partial cache file — delete and re-download
            runCatching { target.delete() }
        }

        val tmpFile = File(target.parentFile, "$CATALOG_FILE_NAME.tmp")
        try {
            val isCancelled: () -> Boolean = { !ioContext.isActive }
            val downloaded = if (networkFetcher != null) {
                ioContext.ensureActive()
                val payload = networkFetcher(catalogUrl)
                    ?: error("Failed to download Bukhari catalog")
                writeStreamToTempFile(
                    input = payload.inputStream,
                    totalBytes = payload.contentLengthBytes,
                    tmpFile = tmpFile,
                    onProgress = onProgress,
                    isCancelled = isCancelled
                )
            } else {
                downloadHttpToTempFile(
                    urlStr = catalogUrl,
                    tmpFile = tmpFile,
                    onProgress = onProgress,
                    ioContext = ioContext
                )
            }
            ioContext.ensureActive()
            if (!downloaded || !tmpFile.exists() || tmpFile.length() <= 64L) {
                runCatching { tmpFile.delete() }
                error("Downloaded Bukhari catalog was empty")
            }

            // Validate by streaming-parsing BEFORE committing to final cache path
            val parsed = BufferedInputStream(FileInputStream(tmpFile), 64 * 1024).use { stream ->
                parseBukhariCatalogStream(stream)
            }
            ioContext.ensureActive()
            if (parsed.isEmpty()) {
                runCatching { tmpFile.delete() }
                error("Bukhari catalog contained no hadith entries")
            }

            if (target.exists()) {
                target.delete()
            }
            if (!tmpFile.renameTo(target)) {
                tmpFile.copyTo(target, overwrite = true)
                tmpFile.delete()
            }
            memoryCache = parsed
            onProgress(1f)
            Result.success(parsed)
        } catch (ce: CancellationException) {
            runCatching { tmpFile.delete() }
            throw ce
        } catch (t: Throwable) {
            runCatching { tmpFile.delete() }
            Result.failure(t)
        }
    }

    private fun downloadHttpToTempFile(
        urlStr: String,
        tmpFile: File,
        onProgress: (Float) -> Unit,
        ioContext: kotlin.coroutines.CoroutineContext
    ): Boolean {
        if (!ioContext.isActive) return false
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 45_000
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("User-Agent", "NurBangla-Android")
        }
        val cancelHandle = ioContext.job.invokeOnCompletion { cause ->
            if (cause != null) {
                runCatching { conn.disconnect() }
            }
        }
        return try {
            if (!ioContext.isActive) return false
            val code = conn.responseCode
            if (code !in 200..299 || !ioContext.isActive) return false
            val totalBytes = conn.contentLengthLong
            conn.inputStream.use { input ->
                writeStreamToTempFile(
                    input = input,
                    totalBytes = totalBytes,
                    tmpFile = tmpFile,
                    onProgress = onProgress,
                    isCancelled = { !ioContext.isActive }
                )
            }
        } finally {
            cancelHandle.dispose()
            conn.disconnect()
        }
    }

    private fun writeStreamToTempFile(
        input: InputStream,
        totalBytes: Long,
        tmpFile: File,
        onProgress: (Float) -> Unit,
        isCancelled: () -> Boolean = { false }
    ): Boolean {
        val buf = ByteArray(32 * 1024)
        var written = 0L
        var lastReported = -1f
        FileOutputStream(tmpFile).use { out ->
            while (true) {
                if (isCancelled()) return false
                val read = input.read(buf)
                if (read <= 0) break
                if (isCancelled()) return false
                out.write(buf, 0, read)
                written += read
                if (totalBytes > 0L) {
                    val fraction = (written.toFloat() / totalBytes.toFloat()).coerceIn(0.02f, 0.92f)
                    if (fraction - lastReported >= 0.03f) {
                        lastReported = fraction
                        onProgress(fraction)
                    }
                }
            }
            out.flush()
        }
        return written > 0L && !isCancelled()
    }

    /**
     * Streaming [JsonReader] parser for `bukhari_catalog.json` (~25.6 MB, 7,563 entries).
     * Accepts either a top-level JSON array `[...]` or a wrapper object `{"hadiths": [...]}`.
     */
    internal fun parseBukhariCatalogStream(input: InputStream): List<DailyHadithItem> {
        val items = ArrayList<DailyHadithItem>(7600)
        JsonReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
            reader.isLenient = true
            when (reader.peek()) {
                JsonToken.BEGIN_ARRAY -> {
                    readHadithArray(reader, items)
                }
                JsonToken.BEGIN_OBJECT -> {
                    reader.beginObject()
                    while (reader.hasNext()) {
                        val key = reader.nextName()
                        if ((key == "hadiths" || key == "items" || key == "data" || key == "entries") &&
                            reader.peek() == JsonToken.BEGIN_ARRAY
                        ) {
                            readHadithArray(reader, items)
                        } else {
                            reader.skipValue()
                        }
                    }
                    reader.endObject()
                }
                else -> reader.skipValue()
            }
        }
        items.sortBy { it.bukhariNumber ?: Int.MAX_VALUE }
        return items
    }

    private fun readHadithArray(reader: JsonReader, out: MutableList<DailyHadithItem>) {
        reader.beginArray()
        var seq = 1
        while (reader.hasNext()) {
            if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                readHadithObject(reader, fallbackNumber = seq)?.let { out.add(it) }
                seq += 1
            } else {
                reader.skipValue()
            }
        }
        reader.endArray()
    }

    private fun readHadithObject(reader: JsonReader, fallbackNumber: Int): DailyHadithItem? {
        var rawId = ""
        var number: Int? = null
        var arabic = ""
        var bangla = ""
        var english = ""
        var hindi = ""
        var sourceBn = ""
        var sourceEn = ""
        var sourceHi = ""
        var narratorBn = ""
        var narratorEn = ""
        var narratorHi = ""
        var introGeneric = ""
        var introBn = ""
        var introEn = ""
        var introHi = ""
        var hasAudioHint: Boolean? = null

        reader.beginObject()
        while (reader.hasNext()) {
            val name = reader.nextName()
            if (reader.peek() == JsonToken.NULL) {
                reader.nextNull()
                continue
            }
            when (name) {
                "id" -> rawId = readSafeString(reader)
                "number", "hadithNumber", "hadith_number", "bukhariNumber", "bukhari_number", "n" -> {
                    number = readSafeInt(reader)
                }
                "arabic", "ar", "textAr", "text_ar", "arabicText" -> arabic = readSafeString(reader)
                "bangla", "bn", "textBn", "text_bn", "banglaText" -> bangla = readSafeString(reader)
                "english", "en", "textEn", "text_en", "englishText" -> english = readSafeString(reader)
                "hindi", "hi", "textHi", "text_hi", "hindiText" -> hindi = readSafeString(reader)
                "sourceBn", "source_bn" -> sourceBn = readSafeString(reader)
                "sourceEn", "source_en" -> sourceEn = readSafeString(reader)
                "sourceHi", "source_hi" -> sourceHi = readSafeString(reader)
                "narratorBn", "narrator_bn" -> narratorBn = readSafeString(reader)
                "narratorEn", "narrator_en" -> narratorEn = readSafeString(reader)
                "narratorHi", "narrator_hi" -> narratorHi = readSafeString(reader)
                "introBn", "intro_bn" -> introBn = readSafeString(reader)
                "introEn", "intro_en" -> introEn = readSafeString(reader)
                "introHi", "intro_hi" -> introHi = readSafeString(reader)
                "intro" -> {
                    if (reader.peek() == JsonToken.BEGIN_OBJECT) {
                        reader.beginObject()
                        while (reader.hasNext()) {
                            val subKey = reader.nextName()
                            if (reader.peek() == JsonToken.NULL) {
                                reader.nextNull()
                                continue
                            }
                            when (subKey) {
                                "bn", "bangla" -> introBn = readSafeString(reader)
                                "en", "english" -> introEn = readSafeString(reader)
                                "hi", "hindi" -> introHi = readSafeString(reader)
                                else -> reader.skipValue()
                            }
                        }
                        reader.endObject()
                    } else {
                        introGeneric = readSafeString(reader)
                    }
                }
                "hasAudio", "has_audio", "hasBangla", "has_bangla" -> {
                    hasAudioHint = readSafeBoolean(reader)
                }
                else -> reader.skipValue()
            }
        }
        reader.endObject()

        val resolvedNumber = number
            ?: HadithAudioRepository.parseBukhariHadithNumber(rawId)
            ?: extractLeadingInt(rawId)
            ?: fallbackNumber

        val isNoBangla = HadithAudioRepository.isBukhariNoBanglaNumber(resolvedNumber)
        val cleanBangla = bangla.trim()
        val finalBangla = if (isNoBangla || cleanBangla.isEmpty()) {
            HadithAudioRepository.BUKHARI_NO_BANGLA_TEXT
        } else {
            cleanBangla
        }
        val finalHasAudio = !isNoBangla &&
            cleanBangla.isNotEmpty() &&
            cleanBangla != HadithAudioRepository.BUKHARI_NO_BANGLA_TEXT &&
            (hasAudioHint != false)

        // Distribute generic `intro` string into the matching language slot(s) cleanly
        val cleanIntroGeneric = introGeneric.trim()
        if (cleanIntroGeneric.isNotEmpty()) {
            val hasBengali = cleanIntroGeneric.any { it in '\u0980'..'\u09FF' }
            val hasDevanagari = cleanIntroGeneric.any { it in '\u0900'..'\u097F' }
            val hasLatin = cleanIntroGeneric.any { it in 'A'..'Z' || it in 'a'..'z' }
            if (hasBengali && introBn.isBlank()) {
                introBn = cleanIntroGeneric
            } else if (hasDevanagari && introHi.isBlank()) {
                introHi = cleanIntroGeneric
            } else if (hasLatin && introEn.isBlank()) {
                introEn = cleanIntroGeneric
            } else if (introBn.isBlank() && introEn.isBlank() && introHi.isBlank()) {
                introBn = cleanIntroGeneric
                introEn = cleanIntroGeneric
            }
        }

        val resolvedSourceBn = sourceBn.trim().ifBlank {
            "সহিহ বুখারী ${BanglaUtils.toBanglaNumber(resolvedNumber)}"
        }
        val resolvedSourceEn = sourceEn.trim().ifBlank {
            "Sahih al-Bukhari $resolvedNumber"
        }
        val resolvedSourceHi = sourceHi.trim().ifBlank {
            "सहीह अल-बुख़ारी ${BanglaUtils.toHindiNumber(resolvedNumber)}"
        }

        return DailyHadithItem(
            id = HadithAudioRepository.bukhariHadithId(resolvedNumber),
            arabic = arabic.trim(),
            bangla = finalBangla,
            english = english.trim(),
            hindi = hindi.trim(),
            sourceBn = resolvedSourceBn,
            sourceEn = resolvedSourceEn,
            sourceHi = resolvedSourceHi,
            narratorBn = narratorBn.trim(),
            narratorEn = narratorEn.trim(),
            narratorHi = narratorHi.trim(),
            introBn = introBn.trim(),
            introEn = introEn.trim(),
            introHi = introHi.trim(),
            bukhariNumber = resolvedNumber,
            hasAudio = finalHasAudio
        )
    }

    private fun readSafeString(reader: JsonReader): String {
        return when (reader.peek()) {
            JsonToken.STRING -> reader.nextString()
            JsonToken.NUMBER -> reader.nextString()
            JsonToken.BOOLEAN -> reader.nextBoolean().toString()
            JsonToken.NULL -> {
                reader.nextNull()
                ""
            }
            else -> {
                reader.skipValue()
                ""
            }
        }
    }

    private fun readSafeInt(reader: JsonReader): Int? {
        return when (reader.peek()) {
            JsonToken.NUMBER -> runCatching { reader.nextInt() }.getOrNull()
            JsonToken.STRING -> reader.nextString().trim().toIntOrNull()
            else -> {
                reader.skipValue()
                null
            }
        }
    }

    private fun readSafeBoolean(reader: JsonReader): Boolean? {
        return when (reader.peek()) {
            JsonToken.BOOLEAN -> reader.nextBoolean()
            JsonToken.STRING -> reader.nextString().trim().lowercase().toBooleanStrictOrNull()
            JsonToken.NUMBER -> runCatching { reader.nextInt() != 0 }.getOrNull()
            else -> {
                reader.skipValue()
                null
            }
        }
    }

    private fun extractLeadingInt(raw: String): Int? {
        val digits = raw.filter { it.isDigit() }
        return digits.toIntOrNull()?.takeIf { it in 1..EXPECTED_FULL_COUNT }
    }
}

package com.example.data.repository

import android.content.Context
import com.example.data.model.Ayah
import com.example.data.model.QuranSearchHit
import com.example.data.model.Surah
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

class QuranRepository(private val context: Context) {
    @Volatile
    private var cachedSurahs: List<Surah>? = null

    suspend fun loadSurahs(): List<Surah> = withContext(Dispatchers.IO) {
        cachedSurahs?.let { return@withContext it }

        val englishBySurah = loadEnglishLookup()

        val jsonText = context.applicationContext.assets.open("quran_bangla.json")
            .bufferedReader()
            .use { it.readText() }
        val root = JSONObject(jsonText)
        val surahArray = root.getJSONArray("surahs")
        val list = ArrayList<Surah>(surahArray.length())
        for (i in 0 until surahArray.length()) {
            val obj = surahArray.getJSONObject(i)
            val surahNum = obj.getInt("number")
            val enSurah = englishBySurah[surahNum]
            val ayahArr = obj.getJSONArray("ayahs")
            val ayahs = ArrayList<Ayah>(ayahArr.length())
            for (j in 0 until ayahArr.length()) {
                val aObj = ayahArr.getJSONObject(j)
                val ayahNum = aObj.getInt("number")
                ayahs.add(
                    Ayah(
                        number = ayahNum,
                        arabic = aObj.getString("arabic"),
                        bangla = aObj.getString("bangla"),
                        english = enSurah?.ayahs?.get(ayahNum) ?: "",
                        juz = aObj.optInt("juz", 1),
                        page = aObj.optInt("page", 1)
                    )
                )
            }
            list.add(
                Surah(
                    number = surahNum,
                    nameArabic = obj.getString("nameArabic"),
                    nameBangla = obj.getString("nameBangla"),
                    nameEnglish = enSurah?.nameEnglish ?: obj.getString("nameBangla"),
                    revelationTypeBn = obj.getString("revelationTypeBn"),
                    revelationTypeEn = enSurah?.revelationTypeEn ?: "Meccan",
                    totalAyahs = obj.getInt("totalAyahs"),
                    ayahs = ayahs
                )
            )
        }
        cachedSurahs = list
        list
    }

    private data class EnglishSurahEntry(
        val nameEnglish: String,
        val revelationTypeEn: String,
        val ayahs: Map<Int, String>
    )

    private fun loadEnglishLookup(): Map<Int, EnglishSurahEntry> {
        return try {
            val jsonText = context.applicationContext.assets.open("quran_english.json")
                .bufferedReader()
                .use { it.readText() }
            val root = JSONObject(jsonText)
            val surahArray = root.getJSONArray("surahs")
            val map = HashMap<Int, EnglishSurahEntry>(surahArray.length())
            for (i in 0 until surahArray.length()) {
                val obj = surahArray.getJSONObject(i)
                val num = obj.getInt("number")
                val ayahArr = obj.getJSONArray("ayahs")
                val ayahMap = HashMap<Int, String>(ayahArr.length())
                for (j in 0 until ayahArr.length()) {
                    val aObj = ayahArr.getJSONObject(j)
                    ayahMap[aObj.getInt("number")] = aObj.getString("english")
                }
                map[num] = EnglishSurahEntry(
                    nameEnglish = obj.getString("nameEnglish"),
                    revelationTypeEn = obj.getString("revelationTypeEn"),
                    ayahs = ayahMap
                )
            }
            map
        } catch (_: Exception) {
            emptyMap()
        }
    }

    suspend fun searchVerses(query: String, maxResults: Int = 120): List<QuranSearchHit> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return emptyList()
        val surahs = loadSurahs()
        val hits = mutableListOf<QuranSearchHit>()
        for (surah in surahs) {
            val surahMatches = surah.nameBangla.contains(trimmed, ignoreCase = true) ||
                surah.nameEnglish.contains(trimmed, ignoreCase = true) ||
                surah.nameArabic.contains(trimmed) ||
                surah.number.toString() == trimmed
            for (ayah in surah.ayahs) {
                if (surahMatches ||
                    ayah.bangla.contains(trimmed, ignoreCase = true) ||
                    ayah.english.contains(trimmed, ignoreCase = true) ||
                    ayah.arabic.contains(trimmed)
                ) {
                    hits.add(QuranSearchHit(surah = surah, ayah = ayah))
                    if (hits.size >= maxResults) return hits
                }
            }
        }
        return hits
    }
}

data class HafeziMushafAyahEntry(
    val surah: Surah,
    val ayah: Ayah
)

data class HafeziMushafPage(
    val pageNumber: Int,
    val juzNumber: Int,
    val entries: List<HafeziMushafAyahEntry>
)

/**
 * Feature 12 — Hafezi Quran Mushaf pagination engine over the bundled 114-Surah, 604-page, 30-Juz text.
 */
object HafeziMushafIndex {
    const val MIN_PAGE = 1
    const val MAX_PAGE = 604
    const val TOTAL_JUZ = 30

    fun buildPage(surahs: List<Surah>, pageNumber: Int): HafeziMushafPage {
        val clamped = pageNumber.coerceIn(MIN_PAGE, MAX_PAGE)
        val entries = mutableListOf<HafeziMushafAyahEntry>()
        for (surah in surahs) {
            for (ayah in surah.ayahs) {
                if (ayah.page == clamped) {
                    entries.add(HafeziMushafAyahEntry(surah, ayah))
                }
            }
        }
        val juz = entries.firstOrNull()?.ayah?.juz ?: 1
        return HafeziMushafPage(
            pageNumber = clamped,
            juzNumber = juz,
            entries = entries
        )
    }

    fun firstPageOfJuz(surahs: List<Surah>, juzNumber: Int): Int {
        val clampedJuz = juzNumber.coerceIn(1, TOTAL_JUZ)
        for (surah in surahs) {
            for (ayah in surah.ayahs) {
                if (ayah.juz == clampedJuz) {
                    return ayah.page.coerceIn(MIN_PAGE, MAX_PAGE)
                }
            }
        }
        return MIN_PAGE
    }

    fun availablePageNumbers(surahs: List<Surah>): Set<Int> {
        val set = HashSet<Int>(MAX_PAGE)
        for (surah in surahs) {
            for (ayah in surah.ayahs) {
                if (ayah.page in MIN_PAGE..MAX_PAGE) set.add(ayah.page)
            }
        }
        return set
    }
}

package com.example.data.model

import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.isBanglaLang
import com.example.util.normalizeLanguageCode

data class Ayah(
    val number: Int,
    val arabic: String,
    val bangla: String,
    val english: String = "",
    val juz: Int = 1,
    val page: Int = 1
) {
    fun translation(isEnglish: Boolean): String =
        if (isEnglish && english.isNotBlank()) english else bangla

    fun translation(lang: String): String =
        if (isBanglaLang(lang)) bangla else english.ifBlank { bangla }
}

data class Surah(
    val number: Int,
    val nameArabic: String,
    val nameBangla: String,
    val nameEnglish: String = "",
    val revelationTypeBn: String,
    val revelationTypeEn: String = "",
    val totalAyahs: Int,
    val ayahs: List<Ayah>
) {
    fun displayName(isEnglish: Boolean): String =
        if (isEnglish && nameEnglish.isNotBlank()) nameEnglish else nameBangla

    fun displayName(lang: String): String =
        if (isBanglaLang(lang)) nameBangla else nameEnglish.ifBlank { nameBangla }

    fun revelationType(isEnglish: Boolean): String =
        if (isEnglish && revelationTypeEn.isNotBlank()) revelationTypeEn else revelationTypeBn

    fun revelationType(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> revelationTypeBn
        LANG_HI -> if (revelationTypeEn.equals("Meccan", ignoreCase = true) || revelationTypeBn.contains("মক্কী")) "मक्की" else "मदनी"
        else -> revelationTypeEn.ifBlank { revelationTypeBn }
    }
}

data class QuranSearchHit(
    val surah: Surah,
    val ayah: Ayah
)

data class DhikrItem(
    val id: String,
    val arabic: String,
    val banglaTitle: String,
    val englishTitle: String,
    val banglaMeaning: String,
    val englishMeaning: String,
    val recommendedCount: Int
) {
    fun title(isEnglish: Boolean): String = if (isEnglish) englishTitle else banglaTitle
    fun meaning(isEnglish: Boolean): String = if (isEnglish) englishMeaning else banglaMeaning

    fun title(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> banglaTitle
        LANG_HI -> when (id) {
            "subhanallah" -> "सुब्हानल्लाह"
            "alhamdulillah" -> "अल्हम्दुलिल्लाह"
            "allahuakbar" -> "अल्लाहु अकबर"
            "lailahaillallah" -> "ला इलाहा इल्लल्लाह"
            "astaghfirullah" -> "अस्तग़फ़िरुल्लाह"
            "durood" -> "दरूद शरीफ़"
            else -> englishTitle
        }
        else -> englishTitle
    }

    fun meaning(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> banglaMeaning
        LANG_HI -> when (id) {
            "subhanallah" -> "अल्लाह पाक और महान है"
            "alhamdulillah" -> "सारी तारीफ़ अल्लाह के लिए है"
            "allahuakbar" -> "अल्लाह सबसे बड़ा है"
            "lailahaillallah" -> "अल्लाह के सिवा कोई इबादत के लायक़ नहीं"
            "astaghfirullah" -> "मैं अल्लाह से माफ़ी माँगता हूँ"
            "durood" -> "ऐ अल्लाह! मुहम्मद (स.अ.व.) पर रहमत नाज़िल फ़रमा"
            else -> englishMeaning
        }
        else -> englishMeaning
    }
}

object BanglaDhikrCatalog {
    val ALL: List<DhikrItem> = listOf(
        DhikrItem(
            id = "subhanallah",
            arabic = "سُبْحَانَ اللَّهِ",
            banglaTitle = "সুবহানাল্লাহ",
            englishTitle = "SubhanAllah",
            banglaMeaning = "আল্লাহ পবিত্র ও মহিমান্বিত",
            englishMeaning = "Glory be to Allah",
            recommendedCount = 33
        ),
        DhikrItem(
            id = "alhamdulillah",
            arabic = "الْحَمْدُ لِلَّهِ",
            banglaTitle = "আলহামদুলিল্লাহ",
            englishTitle = "Alhamdulillah",
            banglaMeaning = "সমস্ত প্রশংসা একমাত্র আল্লাহর জন্য",
            englishMeaning = "All praise is due to Allah",
            recommendedCount = 33
        ),
        DhikrItem(
            id = "allahuakbar",
            arabic = "اللَّهُ أَكْبَرُ",
            banglaTitle = "আল্লাহু আকবার",
            englishTitle = "Allahu Akbar",
            banglaMeaning = "আল্লাহ সর্বশ্রেষ্ঠ",
            englishMeaning = "Allah is the Greatest",
            recommendedCount = 34
        ),
        DhikrItem(
            id = "lailahaillallah",
            arabic = "لَا إِلَٰهَ إِلَّا اللَّهُ",
            banglaTitle = "লা ইলাহা ইল্লাল্লাহ",
            englishTitle = "La ilaha illallah",
            banglaMeaning = "আল্লাহ ছাড়া কোনো ইলাহ (উপাস্য) নেই",
            englishMeaning = "There is no deity worthy of worship except Allah",
            recommendedCount = 100
        ),
        DhikrItem(
            id = "astaghfirullah",
            arabic = "أَسْتَغْفِرُ اللَّهَ",
            banglaTitle = "আস্তাগফিরুল্লাহ",
            englishTitle = "Astaghfirullah",
            banglaMeaning = "আমি আল্লাহর নিকট ক্ষমা প্রার্থনা করছি",
            englishMeaning = "I seek forgiveness from Allah",
            recommendedCount = 100
        ),
        DhikrItem(
            id = "durood",
            arabic = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ",
            banglaTitle = "দরুদ শরিফ",
            englishTitle = "Durood Sharif",
            banglaMeaning = "হে আল্লাহ! মুহাম্মদ (সা.)-এর ওপর রহমত বর্ষণ করুন",
            englishMeaning = "O Allah, send blessings upon Prophet Muhammad (PBUH)",
            recommendedCount = 33
        )
    )
}

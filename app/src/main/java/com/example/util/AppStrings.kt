package com.example.util

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import java.util.Locale

const val LANG_EN = "en"
const val LANG_BN = "bn"
const val LANG_HI = "hi"
const val DEFAULT_LANGUAGE_CODE = LANG_EN

enum class AppLanguage(
    val code: String,
    val nativeLabel: String,
    val englishName: String,
    val subtitle: String
) {
    ENGLISH(
        code = LANG_EN,
        nativeLabel = "English",
        englishName = "English",
        subtitle = "International default"
    ),
    BANGLA(
        code = LANG_BN,
        nativeLabel = "বাংলা",
        englishName = "Bangla",
        subtitle = "বাংলা ভাষা"
    ),
    HINDI(
        code = LANG_HI,
        nativeLabel = "हिन्दी",
        englishName = "Hindi",
        subtitle = "हिन्दी भाषा"
    );

    fun toLocale(): Locale = when (this) {
        ENGLISH -> Locale.ENGLISH
        BANGLA -> Locale.forLanguageTag("bn-BD")
        HINDI -> Locale.forLanguageTag("hi-IN")
    }

    companion object {
        fun fromCode(code: String?): AppLanguage = when (code?.lowercase(Locale.US)?.trim()) {
            LANG_BN -> BANGLA
            LANG_HI -> HINDI
            else -> ENGLISH
        }
    }
}

/**
 * Current app language code ("en" = English default, "bn" = Bangla, "hi" = Hindi).
 * Updating this CompositionLocal recomposes the entire Compose tree immediately with zero restart.
 */
val LocalAppLanguage = staticCompositionLocalOf { DEFAULT_LANGUAGE_CODE }

fun normalizeLanguageCode(code: String?): String = AppLanguage.fromCode(code).code

/**
 * Auto-detects preferred initial selection for the first-run language picker:
 * Bangla ("bn") if phone language is Bangla, Hindi ("hi") if Hindi, otherwise English ("en").
 */
fun detectSystemPreferredLanguage(locale: Locale = Locale.getDefault()): String {
    return when (locale.language.lowercase(Locale.US)) {
        "bn" -> LANG_BN
        "hi" -> LANG_HI
        else -> LANG_EN
    }
}

fun isEnglishLang(code: String): Boolean = normalizeLanguageCode(code) == LANG_EN
fun isBanglaLang(code: String): Boolean = normalizeLanguageCode(code) == LANG_BN
fun isHindiLang(code: String): Boolean = normalizeLanguageCode(code) == LANG_HI

@Composable
fun currentAppLanguage(): AppLanguage = AppLanguage.fromCode(LocalAppLanguage.current)

/**
 * Primary 3-language picker (Bangla / English / Hindi) for UI strings across all screens.
 */
fun tr(lang: String, bn: String, en: String, hi: String): String = when (normalizeLanguageCode(lang)) {
    LANG_BN -> bn
    LANG_HI -> hi
    else -> en
}

/**
 * 3-language picker backed by the verified [HindiUiStrings] dictionary when an explicit Hindi
 * string is not passed inline, guaranteeing zero untranslated Bangla/English text in Hindi mode.
 */
fun tr(lang: String, bn: String, en: String): String = when (normalizeLanguageCode(lang)) {
    LANG_BN -> bn
    LANG_HI -> HindiUiStrings.translate(en)
    else -> en
}

/**
 * Legacy bilingual picker kept for backward compatibility with older unit tests & helpers.
 */
fun tr(isEnglish: Boolean, bn: String, en: String): String = if (isEnglish) en else bn

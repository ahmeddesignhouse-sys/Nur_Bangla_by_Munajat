package com.example.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.DuaItem
import java.io.File
import java.io.FileOutputStream
import kotlin.math.ceil

enum class ShareCardFormat(
    val widthPx: Int,
    val heightPx: Int,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    STORY(
        widthPx = 1080,
        heightPx = 1920,
        labelBn = "স্টোরি (৯:১৬)",
        labelEn = "Story (9:16)",
        labelHi = "स्टोरी (९:१६)"
    ),
    FEED(
        widthPx = 1080,
        heightPx = 1080,
        labelBn = "পোস্ট (১:১)",
        labelEn = "Post (1:1)",
        labelHi = "पोस्ट (१:१)"
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn
}

enum class MosqueSilhouetteStyle {
    CLASSIC_GRAND,
    OTTOMAN_TRIPLE,
    CRESCENT_ARCH,
    NABAWI_LANTERN
}

/**
 * 12 curated Islamic Share Card color themes.
 */
enum class ShareCardTheme(
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val previewBgArgb: Long,
    val previewAccentArgb: Long,
    val silhouetteStyle: MosqueSilhouetteStyle
) {
    DARK_MOSQUE(
        labelBn = "ডার্ক গোল্ড",
        labelEn = "Dark Gold",
        labelHi = "डार्क गोल्ड",
        previewBgArgb = 0xFF0A2A1E,
        previewAccentArgb = 0xFFE8C468,
        silhouetteStyle = MosqueSilhouetteStyle.CLASSIC_GRAND
    ),
    LIGHT_IVORY(
        labelBn = "লাইট আইভরি",
        labelEn = "Light Ivory",
        labelHi = "लाइट आइवरी",
        previewBgArgb = 0xFFFAF4E6,
        previewAccentArgb = 0xFF5A3B1E,
        silhouetteStyle = MosqueSilhouetteStyle.CRESCENT_ARCH
    ),
    EMERALD_MOSQUE(
        labelBn = "এমেরাল্ড মসজিদ",
        labelEn = "Emerald Mosque",
        labelHi = "एमरल्ड मस्जिद",
        previewBgArgb = 0xFF05383B,
        previewAccentArgb = 0xFFF2CF72,
        silhouetteStyle = MosqueSilhouetteStyle.NABAWI_LANTERN
    ),
    MIDNIGHT_BLUE(
        labelBn = "মিডনাইট ব্লু",
        labelEn = "Midnight Blue",
        labelHi = "मिडनाइट ब्लू",
        previewBgArgb = 0xFF091833,
        previewAccentArgb = 0xFFEBC86E,
        silhouetteStyle = MosqueSilhouetteStyle.OTTOMAN_TRIPLE
    ),
    SUNSET_ROSE_GOLD(
        labelBn = "সানসেট রোজ গোল্ড",
        labelEn = "Sunset Rose Gold",
        labelHi = "सनसेट रोज़ गोल्ड",
        previewBgArgb = 0xFF3E182A,
        previewAccentArgb = 0xFFF3B7A2,
        silhouetteStyle = MosqueSilhouetteStyle.CRESCENT_ARCH
    ),
    TEAL_DAWN(
        labelBn = "টিল ডন",
        labelEn = "Teal Dawn",
        labelHi = "टील डॉन",
        previewBgArgb = 0xFF0B3F4A,
        previewAccentArgb = 0xFF9BE7DC,
        silhouetteStyle = MosqueSilhouetteStyle.OTTOMAN_TRIPLE
    ),
    ROYAL_PURPLE(
        labelBn = "রয়্যাল পার্পল",
        labelEn = "Royal Purple",
        labelHi = "रॉयल पर्पल",
        previewBgArgb = 0xFF251242,
        previewAccentArgb = 0xFFE8C77B,
        silhouetteStyle = MosqueSilhouetteStyle.CLASSIC_GRAND
    ),
    DESERT_SAND(
        labelBn = "ডেজার্ট স্যান্ড",
        labelEn = "Desert Sand",
        labelHi = "डेज़र्ट सैंड",
        previewBgArgb = 0xFFF3E2C6,
        previewAccentArgb = 0xFF7D4E1D,
        silhouetteStyle = MosqueSilhouetteStyle.CRESCENT_ARCH
    ),
    DEEP_FOREST(
        labelBn = "ডিপ ফরেস্ট",
        labelEn = "Deep Forest",
        labelHi = "डीप फ़ॉरेस्ट",
        previewBgArgb = 0xFF0B2415,
        previewAccentArgb = 0xFFD9C074,
        silhouetteStyle = MosqueSilhouetteStyle.NABAWI_LANTERN
    ),
    CRIMSON_DAWN(
        labelBn = "ক্রিমসন ডন",
        labelEn = "Crimson Dawn",
        labelHi = "क्रिमसन डॉन",
        previewBgArgb = 0xFF42101A,
        previewAccentArgb = 0xFFF4CE7B,
        silhouetteStyle = MosqueSilhouetteStyle.OTTOMAN_TRIPLE
    ),
    OCEAN_BLUE(
        labelBn = "ওশান ব্লু",
        labelEn = "Ocean Blue",
        labelHi = "ओशन ब्लू",
        previewBgArgb = 0xFF082747,
        previewAccentArgb = 0xFF8CD5F7,
        silhouetteStyle = MosqueSilhouetteStyle.CLASSIC_GRAND
    ),
    AMBER_HERITAGE(
        labelBn = "অ্যাম্বার হেরিটেজ",
        labelEn = "Amber Heritage",
        labelHi = "अंबर हेरिटेज",
        previewBgArgb = 0xFF3A230D,
        previewAccentArgb = 0xFFF7C96B,
        silhouetteStyle = MosqueSilhouetteStyle.NABAWI_LANTERN
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn
}

enum class ShareCardFontSize(
    val scaleMultiplier: Float,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    SMALL(0.90f, "ছোট", "Small", "छोटा"),
    MEDIUM(1.00f, "মাঝারি", "Medium", "मध्यम"),
    LARGE(1.12f, "বড়", "Large", "बड़ा"),
    EXTRA_LARGE(1.28f, "আরও বড়", "Extra Large", "अति बड़ा"),
    XXL(1.45f, "অতি বড় (XXL)", "XXL", "बड़ा (XXL)"),
    XXXL(1.62f, "বিশাল (XXXL)", "XXXL", "विशाल (XXXL)"),
    XXXXL(1.80f, "সবচেয়ে বড় (XXXXL)", "XXXXL", "अति विशाल (XXXXL)");

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn

    companion object {
        val DEFAULT: ShareCardFontSize = XXL
    }
}

enum class DirectShareTarget(
    val candidatePackages: List<String>,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val badgeColorArgb: Long,
    val storyAction: String? = null
) {
    FACEBOOK_STORY(
        candidatePackages = listOf("com.facebook.katana"),
        labelBn = "ফেসবুক স্টোরি",
        labelEn = "FB Story",
        labelHi = "FB स्टोरी",
        badgeColorArgb = 0xFF1877F2,
        storyAction = "com.facebook.stories.ADD_TO_STORY"
    ),
    FACEBOOK_POST(
        candidatePackages = listOf("com.facebook.katana"),
        labelBn = "ফেসবুক পোস্ট",
        labelEn = "FB Post",
        labelHi = "FB पोस्ट",
        badgeColorArgb = 0xFF1877F2
    ),
    WHATSAPP_STATUS(
        candidatePackages = listOf("com.whatsapp", "com.whatsapp.w4b"),
        labelBn = "হোয়াটসঅ্যাপ স্ট্যাটাস",
        labelEn = "WA Status",
        labelHi = "WA स्टेटस",
        badgeColorArgb = 0xFF25D366
    ),
    WHATSAPP_CHAT(
        candidatePackages = listOf("com.whatsapp", "com.whatsapp.w4b"),
        labelBn = "হোয়াটসঅ্যাপ চ্যাট",
        labelEn = "WA Chat",
        labelHi = "WA चैट",
        badgeColorArgb = 0xFF128C7E
    ),
    TELEGRAM(
        candidatePackages = listOf("org.telegram.messenger", "org.telegram.messenger.web"),
        labelBn = "টেলিগ্রাম",
        labelEn = "Telegram",
        labelHi = "टेलीग्राम",
        badgeColorArgb = 0xFF0088CC
    ),
    INSTAGRAM_STORY(
        candidatePackages = listOf("com.instagram.android"),
        labelBn = "ইনস্টাগ্রাম স্টোরি",
        labelEn = "IG Story",
        labelHi = "IG स्टोरी",
        badgeColorArgb = 0xFFE1306C,
        storyAction = "com.instagram.share.ADD_TO_STORY"
    ),
    INSTAGRAM_POST(
        candidatePackages = listOf("com.instagram.android"),
        labelBn = "ইনস্টাগ্রাম পোস্ট",
        labelEn = "IG Post",
        labelHi = "IG पोस्ट",
        badgeColorArgb = 0xFFC13584
    ),
    MESSENGER(
        candidatePackages = listOf("com.facebook.orca"),
        labelBn = "মেসেঞ্জার",
        labelEn = "Messenger",
        labelHi = "मैसेंजर",
        badgeColorArgb = 0xFF00B2FF
    ),
    X_TWITTER(
        candidatePackages = listOf("com.twitter.android"),
        labelBn = "এক্স (X)",
        labelEn = "X (Twitter)",
        labelHi = "एक्स (X)",
        badgeColorArgb = 0xFF14171A
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun label(isEnglish: Boolean): String = if (isEnglish) labelEn else labelBn
}

/**
 * Per-platform social share targets shown in the Daily Share Sheet (v1.16).
 * Uses standard Android ACTION_SEND + EXTRA_TEXT + FileProvider Uri (zero social SDKs).
 * [YOUTUBE] is available for ALL video shares (both Ayah and Hadith videos; never shown for image cards).
 */
enum class SocialSharePlatform(
    val id: String,
    val candidatePackages: List<String>,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val badgeColorArgb: Long,
    val supportsImage: Boolean,
    val supportsVideo: Boolean
) {
    WHATSAPP(
        id = "whatsapp",
        candidatePackages = listOf("com.whatsapp", "com.whatsapp.w4b"),
        labelBn = "WhatsApp",
        labelEn = "WhatsApp",
        labelHi = "WhatsApp",
        badgeColorArgb = 0xFF25D366,
        supportsImage = true,
        supportsVideo = true
    ),
    FACEBOOK(
        id = "facebook",
        candidatePackages = listOf("com.facebook.katana"),
        labelBn = "Facebook",
        labelEn = "Facebook",
        labelHi = "Facebook",
        badgeColorArgb = 0xFF1877F2,
        supportsImage = true,
        supportsVideo = true
    ),
    MESSENGER(
        id = "messenger",
        candidatePackages = listOf("com.facebook.orca"),
        labelBn = "Messenger",
        labelEn = "Messenger",
        labelHi = "Messenger",
        badgeColorArgb = 0xFF0084FF,
        supportsImage = true,
        supportsVideo = true
    ),
    INSTAGRAM(
        id = "instagram",
        candidatePackages = listOf("com.instagram.android"),
        labelBn = "Instagram",
        labelEn = "Instagram",
        labelHi = "Instagram",
        badgeColorArgb = 0xFFE1306C,
        supportsImage = true,
        supportsVideo = true
    ),
    X(
        id = "x",
        candidatePackages = listOf("com.twitter.android"),
        labelBn = "X",
        labelEn = "X",
        labelHi = "X",
        badgeColorArgb = 0xFF14171A,
        supportsImage = true,
        supportsVideo = true
    ),
    TELEGRAM(
        id = "telegram",
        candidatePackages = listOf("org.telegram.messenger", "org.telegram.messenger.web"),
        labelBn = "Telegram",
        labelEn = "Telegram",
        labelHi = "Telegram",
        badgeColorArgb = 0xFF0088CC,
        supportsImage = true,
        supportsVideo = true
    ),
    YOUTUBE(
        id = "youtube",
        candidatePackages = listOf("com.google.android.youtube"),
        labelBn = "YouTube",
        labelEn = "YouTube",
        labelHi = "YouTube",
        badgeColorArgb = 0xFFFF0000,
        supportsImage = false,
        supportsVideo = true
    );

    fun label(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> labelBn
        LANG_HI -> labelHi
        else -> labelEn
    }

    fun notInstalledMessage(lang: String): String = when (normalizeLanguageCode(lang)) {
        LANG_BN -> "$labelEn ইনস্টল করা নেই — সাধারণ শেয়ার মেনু খোলা হচ্ছে"
        LANG_HI -> "$labelEn इंस्टॉल नहीं है — सामान्य शेयर मेन्यू खोला जा रहा है"
        else -> "$labelEn is not installed — opening generic share"
    }

    fun toCaptionFormat(isVideo: Boolean): ShareCaptionFormat = when (this) {
        WHATSAPP -> ShareCaptionFormat.WHATSAPP
        FACEBOOK -> if (isVideo) ShareCaptionFormat.FACEBOOK_REEL else ShareCaptionFormat.FACEBOOK_POST
        MESSENGER -> ShareCaptionFormat.MESSENGER
        INSTAGRAM -> ShareCaptionFormat.INSTAGRAM
        X -> ShareCaptionFormat.X
        TELEGRAM -> ShareCaptionFormat.TELEGRAM
        YOUTUBE -> ShareCaptionFormat.YOUTUBE
    }

    companion object {
        fun availableFor(
            isVideo: Boolean,
            itemType: ShareCardItemType
        ): List<SocialSharePlatform> {
            return entries.filter { platform ->
                if (isVideo) platform.supportsVideo else platform.supportsImage
            }
        }
    }
}

sealed class SocialShareOutcome {
    data class Launched(val platform: SocialSharePlatform, val packageName: String) : SocialShareOutcome()
    data class NotInstalledFallbackOpened(val platform: SocialSharePlatform, val message: String) : SocialShareOutcome()
    data class Failed(val message: String) : SocialShareOutcome()
}

data class RenderedShareCard(
    val bitmap: Bitmap,
    val scaleFactorUsed: Float,
    val isClipped: Boolean,
    val itemType: ShareCardItemType = ShareCardItemType.HADITH,
    val arabicPx: Float = 0f,
    val bodyPx: Float = 0f,
    val hadithBodyPx: Float = 0f,
    val ayahArabicPx: Float = 0f,
    val ayahTranslationPx: Float = 0f,
    val includesArabic: Boolean = false,
    val renderedArabicText: String = "",
    val renderedBodyText: String = "",
    val meaningTopY: Float = 0f,
    val arabicTopY: Float = 0f,
    val shortenedPassageNote: String? = null,
    val ayahCountIndicator: String? = null
)

/**
 * Generates high-resolution, zero-clipping single-item PNG share cards (Hadith OR Ayah — never both)
 * across:
 *   40 Distinct Islamic Card Designs (30 classic + 10 v1.14 international-standard layouts)
 *   × 12 Themes × 7 Font Sizes (Small..XXXXL, default XXL) × 2 Formats × 3 Languages (EN/BN/HI).
 *
 * Longer texts dynamically expand PNG card height when [allowTallerCard] is true so the complete
 * Arabic + translation + source stays large, readable, and never clipped or truncated.
 * For 1080x1920 MP4 video rendering, [allowTallerCard] is false (and Ayah videos use
 * [AyahScrollingVideoRenderer] so large XXXL/XXXXL text scrolls smoothly instead of shrinking tiny).
 *
 * NOTE: Zero QR codes anywhere per user request.
 */
object DailyShareCardGenerator {

    private data class CardPalette(
        val bgTop: Int,
        val bgBottom: Int,
        val panelFill: Int,
        val panelStroke: Int,
        val ornateGold: Int,
        val silhouetteFill: Int,
        val badgeBg: Int,
        val badgeText: Int,
        val titleText: Int,
        val arabicText: Int,
        val bodyText: Int,
        val sourceText: Int,
        val dividerColor: Int
    )

    private fun paletteFor(theme: ShareCardTheme): CardPalette = when (theme) {
        ShareCardTheme.DARK_MOSQUE -> CardPalette(
            bgTop = Color.parseColor("#072219"),
            bgBottom = Color.parseColor("#0F3D2D"),
            panelFill = Color.parseColor("#123629"),
            panelStroke = Color.parseColor("#8A6E35"),
            ornateGold = Color.parseColor("#E8C468"),
            silhouetteFill = Color.parseColor("#33E8C468"),
            badgeBg = Color.parseColor("#1D4E3D"),
            badgeText = Color.parseColor("#FFE494"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFFDF5"),
            bodyText = Color.parseColor("#F5F8F6"),
            sourceText = Color.parseColor("#D4E7DD"),
            dividerColor = Color.parseColor("#54856E")
        )
        ShareCardTheme.LIGHT_IVORY -> CardPalette(
            bgTop = Color.parseColor("#FBF5E8"),
            bgBottom = Color.parseColor("#EFE2C6"),
            panelFill = Color.parseColor("#FFFDF8"),
            panelStroke = Color.parseColor("#C29E56"),
            ornateGold = Color.parseColor("#9C7327"),
            silhouetteFill = Color.parseColor("#2B8B6520"),
            badgeBg = Color.parseColor("#F3E5C5"),
            badgeText = Color.parseColor("#4A2F14"),
            titleText = Color.parseColor("#2B1B12"),
            arabicText = Color.parseColor("#25160D"),
            bodyText = Color.parseColor("#2B1B12"),
            sourceText = Color.parseColor("#5F442E"),
            dividerColor = Color.parseColor("#CFAF6E")
        )
        ShareCardTheme.EMERALD_MOSQUE -> CardPalette(
            bgTop = Color.parseColor("#043437"),
            bgBottom = Color.parseColor("#074F52"),
            panelFill = Color.parseColor("#084144"),
            panelStroke = Color.parseColor("#C9A54A"),
            ornateGold = Color.parseColor("#F2CF72"),
            silhouetteFill = Color.parseColor("#38F2CF72"),
            badgeBg = Color.parseColor("#0C5B5E"),
            badgeText = Color.parseColor("#FFEA9F"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFFFFF"),
            bodyText = Color.parseColor("#F2FAFA"),
            sourceText = Color.parseColor("#C8E7E8"),
            dividerColor = Color.parseColor("#2F7E80")
        )
        ShareCardTheme.MIDNIGHT_BLUE -> CardPalette(
            bgTop = Color.parseColor("#07142B"),
            bgBottom = Color.parseColor("#10274D"),
            panelFill = Color.parseColor("#112344"),
            panelStroke = Color.parseColor("#9E8040"),
            ornateGold = Color.parseColor("#EBC86E"),
            silhouetteFill = Color.parseColor("#33EBC86E"),
            badgeBg = Color.parseColor("#1C3663"),
            badgeText = Color.parseColor("#FFE494"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFFDF7"),
            bodyText = Color.parseColor("#F1F5FC"),
            sourceText = Color.parseColor("#C5D5EE"),
            dividerColor = Color.parseColor("#355282")
        )
        ShareCardTheme.SUNSET_ROSE_GOLD -> CardPalette(
            bgTop = Color.parseColor("#351324"),
            bgBottom = Color.parseColor("#5E2339"),
            panelFill = Color.parseColor("#471A2D"),
            panelStroke = Color.parseColor("#D49583"),
            ornateGold = Color.parseColor("#F6C0AE"),
            silhouetteFill = Color.parseColor("#38F6C0AE"),
            badgeBg = Color.parseColor("#682841"),
            badgeText = Color.parseColor("#FFE1D5"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFF9F6"),
            bodyText = Color.parseColor("#FDF1EE"),
            sourceText = Color.parseColor("#F0CEC4"),
            dividerColor = Color.parseColor("#8A475C")
        )
        ShareCardTheme.TEAL_DAWN -> CardPalette(
            bgTop = Color.parseColor("#08333D"),
            bgBottom = Color.parseColor("#115966"),
            panelFill = Color.parseColor("#0D4652"),
            panelStroke = Color.parseColor("#73C9BE"),
            ornateGold = Color.parseColor("#A5EFE4"),
            silhouetteFill = Color.parseColor("#36A5EFE4"),
            badgeBg = Color.parseColor("#166370"),
            badgeText = Color.parseColor("#DCFFF9"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFFFFF"),
            bodyText = Color.parseColor("#EFFBFB"),
            sourceText = Color.parseColor("#C4E9EA"),
            dividerColor = Color.parseColor("#3B8C94")
        )
        ShareCardTheme.ROYAL_PURPLE -> CardPalette(
            bgTop = Color.parseColor("#1E0D38"),
            bgBottom = Color.parseColor("#391D63"),
            panelFill = Color.parseColor("#2B154D"),
            panelStroke = Color.parseColor("#C4A05A"),
            ornateGold = Color.parseColor("#F0CF82"),
            silhouetteFill = Color.parseColor("#36F0CF82"),
            badgeBg = Color.parseColor("#442473"),
            badgeText = Color.parseColor("#FFE8AC"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFFDF7"),
            bodyText = Color.parseColor("#F7F3FC"),
            sourceText = Color.parseColor("#DACDEC"),
            dividerColor = Color.parseColor("#6D4A9E")
        )
        ShareCardTheme.DESERT_SAND -> CardPalette(
            bgTop = Color.parseColor("#F5E6CD"),
            bgBottom = Color.parseColor("#E6CCA4"),
            panelFill = Color.parseColor("#FCF5E8"),
            panelStroke = Color.parseColor("#B68544"),
            ornateGold = Color.parseColor("#87531A"),
            silhouetteFill = Color.parseColor("#2E87531A"),
            badgeBg = Color.parseColor("#EAD2AE"),
            badgeText = Color.parseColor("#47290D"),
            titleText = Color.parseColor("#2D1908"),
            arabicText = Color.parseColor("#261406"),
            bodyText = Color.parseColor("#2F1B0B"),
            sourceText = Color.parseColor("#613E1E"),
            dividerColor = Color.parseColor("#C29559")
        )
        ShareCardTheme.DEEP_FOREST -> CardPalette(
            bgTop = Color.parseColor("#081D11"),
            bgBottom = Color.parseColor("#143822"),
            panelFill = Color.parseColor("#0F2B1A"),
            panelStroke = Color.parseColor("#9B8646"),
            ornateGold = Color.parseColor("#E3CB7F"),
            silhouetteFill = Color.parseColor("#33E3CB7F"),
            badgeBg = Color.parseColor("#1B472D"),
            badgeText = Color.parseColor("#F7E6A8"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FCFDF7"),
            bodyText = Color.parseColor("#F1F7F2"),
            sourceText = Color.parseColor("#CBE0CF"),
            dividerColor = Color.parseColor("#3B6E4E")
        )
        ShareCardTheme.CRIMSON_DAWN -> CardPalette(
            bgTop = Color.parseColor("#3A0D16"),
            bgBottom = Color.parseColor("#631926"),
            panelFill = Color.parseColor("#4B131E"),
            panelStroke = Color.parseColor("#D4A955"),
            ornateGold = Color.parseColor("#F7D482"),
            silhouetteFill = Color.parseColor("#36F7D482"),
            badgeBg = Color.parseColor("#6E202E"),
            badgeText = Color.parseColor("#FFE8AC"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFFDF7"),
            bodyText = Color.parseColor("#FDF2F3"),
            sourceText = Color.parseColor("#F0CCD1"),
            dividerColor = Color.parseColor("#8C3A48")
        )
        ShareCardTheme.OCEAN_BLUE -> CardPalette(
            bgTop = Color.parseColor("#06203B"),
            bgBottom = Color.parseColor("#0E3E6B"),
            panelFill = Color.parseColor("#0B2E52"),
            panelStroke = Color.parseColor("#6FB8E0"),
            ornateGold = Color.parseColor("#9ADDFB"),
            silhouetteFill = Color.parseColor("#369ADDFB"),
            badgeBg = Color.parseColor("#14497A"),
            badgeText = Color.parseColor("#DEF4FF"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFFFFF"),
            bodyText = Color.parseColor("#F0F7FC"),
            sourceText = Color.parseColor("#C7E1F5"),
            dividerColor = Color.parseColor("#3572A6")
        )
        ShareCardTheme.AMBER_HERITAGE -> CardPalette(
            bgTop = Color.parseColor("#301D0A"),
            bgBottom = Color.parseColor("#543412"),
            panelFill = Color.parseColor("#3E260E"),
            panelStroke = Color.parseColor("#D6A249"),
            ornateGold = Color.parseColor("#F9D076"),
            silhouetteFill = Color.parseColor("#38F9D076"),
            badgeBg = Color.parseColor("#5C3915"),
            badgeText = Color.parseColor("#FFE8AE"),
            titleText = Color.parseColor("#FFFFFF"),
            arabicText = Color.parseColor("#FFFBF0"),
            bodyText = Color.parseColor("#FCF5E8"),
            sourceText = Color.parseColor("#EAD4AE"),
            dividerColor = Color.parseColor("#875D27")
        )
    }

    internal fun resolvePaletteFor(theme: ShareCardTheme, design: ShareCardDesign): ResolvedCardPalette {
        val base = paletteFor(theme)
        if (!ShareCardPremiumDesigns.isPremium(design)) {
            return ShareCardCatalogSpec.resolvePalette(
                design = design,
                theme = theme,
                themeBgTop = base.bgTop,
                themeBgBottom = base.bgBottom,
                themeOrnateGold = base.ornateGold
            )
        }
        val baseResolved = ResolvedCardPalette(
            bgTop = base.bgTop,
            bgBottom = base.bgBottom,
            panelFill = base.panelFill,
            panelStroke = base.panelStroke,
            ornateGold = base.ornateGold,
            silhouetteFill = base.silhouetteFill,
            badgeBg = base.badgeBg,
            badgeText = base.badgeText,
            titleText = base.titleText,
            arabicText = base.arabicText,
            bodyText = base.bodyText,
            sourceText = base.sourceText,
            dividerColor = base.dividerColor,
            isLightSurface = false
        )
        return ShareCardPremiumDesigns.resolveSignaturePalette(design, baseResolved, theme)
    }

    internal data class CardTypefaces(
        val body: Typeface,
        val bodyBold: Typeface,
        val arabic: Typeface
    )

    internal fun loadTypefaces(context: Context, lang: String): CardTypefaces {
        val bodyTypeface = if (lang == LANG_HI) {
            Typeface.SANS_SERIF
        } else {
            loadTypefaceSafely(context, R.font.hind_siliguri, Typeface.SANS_SERIF)
        }
        val bodyBold = Typeface.create(bodyTypeface, Typeface.BOLD)
        val arabicTypeface = loadTypefaceSafely(context, R.font.amiri, Typeface.SERIF)
        return CardTypefaces(body = bodyTypeface, bodyBold = bodyBold, arabic = arabicTypeface)
    }

    private fun loadTypefaceSafely(context: Context, fontRes: Int, fallback: Typeface): Typeface {
        return try {
            ResourcesCompat.getFont(context, fontRes) ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }

    private const val MAX_TALLER_CARD_HEIGHT_PX = 6400

    /**
     * Backward-compatible overload accepting [isEnglish].
     */
    fun renderDailyCard(
        context: Context,
        entry: DailyInspirationEntry,
        isEnglish: Boolean,
        format: ShareCardFormat,
        theme: ShareCardTheme,
        fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
        design: ShareCardDesign = ShareCardDesign.DEFAULT,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        allowTallerCard: Boolean = true,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        duaItem: DuaItem? = null
    ): RenderedShareCard = renderDailyCard(
        context = context,
        entry = entry,
        languageCode = if (isEnglish) LANG_EN else LANG_BN,
        format = format,
        theme = theme,
        fontSize = fontSize,
        design = design,
        itemType = itemType,
        allowTallerCard = allowTallerCard,
        reciterCreditLine = reciterCreditLine,
        ayahPassageOverride = ayahPassageOverride,
        ayahPassageLength = ayahPassageLength,
        duaItem = duaItem
    )

    /**
     * Primary v1.16 + v1.20 single-item card renderer supporting Hadith, Ayah passage, OR Dua
     * (never two items together), all 3 languages (EN/BN/HI), all 40 visibly distinct
     * [ShareCardDesign]s, all 12 [ShareCardTheme]s, both [ShareCardFormat]s (Story 9:16 & Post 1:1),
     * and all 7 [ShareCardFontSize]s (Small..XXXXL, default XXL), with calligraphic Arabic styling.
     */
    fun renderDailyCard(
        context: Context,
        entry: DailyInspirationEntry,
        languageCode: String,
        format: ShareCardFormat,
        theme: ShareCardTheme,
        fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
        design: ShareCardDesign = ShareCardDesign.DEFAULT,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        allowTallerCard: Boolean = true,
        reciterCreditLine: String? = null,
        ayahPassageOverride: DailyAyahPassage? = null,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        duaItem: DuaItem? = null
    ): RenderedShareCard {
        val lang = normalizeLanguageCode(languageCode)
        val width = format.widthPx
        val baseHeight = format.heightPx
        val palette = resolvePaletteFor(theme, design)
        val typefaces = loadTypefaces(context, lang)
        val bodyTypeface = typefaces.body
        val bodyBold = typefaces.bodyBold
        val arabicTypeface = typefaces.arabic

        val isStory = format == ShareCardFormat.STORY
        val specialLabel = entry.specialDayLabel(lang)
        val hasReciterCredit = !reciterCreditLine.isNullOrBlank()
        val isPremium = ShareCardPremiumDesigns.isPremium(design)

        val metrics = ShareCardCatalogSpec.metricsForDesign(
            design = design,
            width = width,
            isStory = isStory,
            hasSpecialDay = specialLabel != null,
            hasReciterCredit = hasReciterCredit
        )
        val outerPadTop = 0f
        val outerPadBottom = 0f
        val outerLeft = metrics.outerLeft
        val outerRight = metrics.outerRight
        val innerPad = metrics.innerPadX
        val headerHeight = metrics.headerHeight
        val footerHeight = metrics.footerHeight
        val baseAvailableBodyHeight = (baseHeight - outerPadTop - outerPadBottom - headerHeight - footerHeight).coerceAtLeast(320f)
        val contentWidth = (outerRight - outerLeft - innerPad * 2f).toInt().coerceAtLeast(300)

        // Single-item content ONLY — Hadith OR full contiguous Ayah passage, NEVER both in the same card
        val itemHeader: String
        val itemArabic: String
        val itemBody: String
        val itemSource: String
        var shortenedPassageNote: String? = null
        var ayahCountIndicator: String? = null
        when (itemType) {
            ShareCardItemType.HADITH -> {
                itemHeader = when (lang) {
                    LANG_BN -> "আজকের হাদিস"
                    LANG_HI -> "आज की हदीस"
                    else -> "HADITH OF THE DAY"
                }
                // v1.16: Hadith share card shows ONLY selected-language text (NO Arabic matn).
                // Ayah share cards below keep full Quran Arabic (placed below translation per v1.18).
                itemArabic = ""
                itemBody = entry.hadith.meaning(lang)
                val fallbackNote = if (entry.hadith.isHindiFallbackToEnglish(lang)) {
                    "  •  ${DailyInspirationCatalog.HINDI_FALLBACK_NOTE}"
                } else {
                    ""
                }
                itemSource = "— ${entry.hadith.source(lang)}$fallbackNote"
            }
            ShareCardItemType.AYAH -> {
                val passage = ayahPassageOverride ?: DailyInspirationCatalog.buildAyahPassage(entry.ayah, ayahPassageLength)
                itemHeader = when (lang) {
                    LANG_BN -> "আজকের আয়াত"
                    LANG_HI -> "आज की आयत"
                    else -> "DAILY AYAH"
                }
                itemArabic = passage.combinedArabic()
                itemBody = passage.combinedMeaning(lang)
                val fallbackNote = if (passage.isHindiFallbackToEnglish(lang)) {
                    "  •  ${DailyInspirationCatalog.HINDI_FALLBACK_NOTE}"
                } else {
                    ""
                }
                val countIndicator = passage.ayahCountIndicator(lang)
                ayahCountIndicator = countIndicator
                val shortNote = passage.shortenedNotice(lang)
                shortenedPassageNote = shortNote
                itemSource = buildString {
                    append("— ${passage.formattedSource(lang)}$fallbackNote")
                    append("\n")
                    append(countIndicator)
                    if (!shortNote.isNullOrBlank()) {
                        append("  •  ")
                        append(shortNote)
                    }
                }
            }
            ShareCardItemType.DUA -> {
                val dua = duaItem
                itemHeader = dua?.title(lang)?.takeIf { it.isNotBlank() }
                    ?: when (lang) {
                        LANG_BN -> "দোয়া ও আজকার"
                        LANG_HI -> "दुआ और अज़कार"
                        else -> "DUA & AZKAR"
                    }
                // v1.20 Dua order on share cards:
                // Heading (badge) -> Benefit (ফজিলত) -> Translation (অনুবাদ) -> Transliteration (উচ্চারণ)
                // -> Arabic (আরবি, drawn below body) -> When/How -> Reference (source)
                itemBody = if (dua != null) {
                    buildString {
                        val benefitText = dua.benefit(lang)
                        if (benefitText.isNotBlank()) {
                            appendLine("${tr(lang, "ফজিলত", "Benefit", "फ़ज़ीलत")}: $benefitText")
                            appendLine()
                        }
                        appendLine(dua.meaning(lang))
                        val translit = dua.transliteration(lang)
                        if (translit.isNotBlank()) {
                            appendLine()
                            append("${tr(lang, "উচ্চারণ", "Transliteration", "उच्चारण")}: $translit")
                        }
                    }.trim()
                } else {
                    ""
                }
                itemArabic = dua?.arabic?.trim().orEmpty()
                itemSource = if (dua != null) {
                    buildString {
                        val whenText = dua.whenToRead(lang)
                        val howText = dua.howToDo(lang)
                        if (whenText.isNotBlank()) {
                            appendLine("${tr(lang, "কখন পড়বেন", "When", "कब पढ़ें")}: $whenText")
                        }
                        if (howText.isNotBlank()) {
                            appendLine("${tr(lang, "কীভাবে আমল করবেন", "How", "कैसे अमल करें")}: $howText")
                        }
                        val ref = dua.reference(lang)
                        if (ref.isNotBlank()) {
                            append("— $ref")
                        }
                    }.trim()
                } else {
                    ""
                }
            }
        }

        // Large single-item showcase typography (default XXL = 1.45x; XXXL = 1.62x; XXXXL = 1.80x)
        val userMul = fontSize.scaleMultiplier
        val baseArabicSize = (if (isStory) 56f else 44f) * userMul
        val baseBodySize = (if (isStory) 46f else 36f) * userMul
        val baseSourceSize = (if (isStory) 30f else 24f) * userMul
        val baseBadgeSize = (if (isStory) 29f else 23f) * userMul

        val preferredScales = floatArrayOf(1.00f, 0.94f, 0.88f, 0.82f, 0.76f, 0.72f)
        val compactFallbackScales = floatArrayOf(
            0.68f, 0.64f, 0.60f, 0.56f, 0.52f, 0.48f, 0.44f, 0.40f, 0.36f, 0.32f, 0.28f, 0.25f, 0.22f
        )

        var chosenScale = 1.0f
        var chosenLayouts: MeasuredSingleItemLayout? = null
        var fittedInBaseHeight = false

        for (scale in preferredScales) {
            val measured = measureSingleItemLayout(
                contentWidth = contentWidth,
                isStory = isStory,
                scale = scale,
                baseArabicSize = baseArabicSize,
                baseBodySize = baseBodySize,
                baseSourceSize = baseSourceSize,
                baseBadgeSize = baseBadgeSize,
                itemHeader = itemHeader,
                itemArabic = itemArabic,
                itemBody = itemBody,
                itemSource = itemSource,
                bodyTypeface = bodyTypeface,
                bodyBold = bodyBold,
                arabicTypeface = arabicTypeface,
                palette = palette,
                arabicAlignment = metrics.arabicAlignment,
                bodyAlignment = metrics.bodyAlignment,
                sourceAlignment = metrics.sourceAlignment
            )
            chosenScale = scale
            chosenLayouts = measured
            if (measured.cardHeight <= baseAvailableBodyHeight) {
                fittedInBaseHeight = true
                break
            }
        }

        var finalHeight = baseHeight
        if (!fittedInBaseHeight) {
            if (allowTallerCard) {
                // Expand PNG height cleanly to preserve large readable XXXL/XXXXL text with zero clipping
                val preferredMeasured = chosenLayouts!!
                val rawNeededHeight = ceil(
                    outerPadTop + outerPadBottom + headerHeight + footerHeight + preferredMeasured.cardHeight + 36f
                ).toInt()
                val evenNeededHeight = if (rawNeededHeight % 2 == 0) rawNeededHeight else rawNeededHeight + 1
                if (evenNeededHeight <= MAX_TALLER_CARD_HEIGHT_PX) {
                    finalHeight = evenNeededHeight.coerceAtLeast(baseHeight)
                } else {
                    finalHeight = MAX_TALLER_CARD_HEIGHT_PX
                    val maxAvailableHeight = (finalHeight - outerPadTop - outerPadBottom - headerHeight - footerHeight).coerceAtLeast(320f)
                    for (scale in compactFallbackScales) {
                        val measured = measureSingleItemLayout(
                            contentWidth = contentWidth,
                            isStory = isStory,
                            scale = scale,
                            baseArabicSize = baseArabicSize,
                            baseBodySize = baseBodySize,
                            baseSourceSize = baseSourceSize,
                            baseBadgeSize = baseBadgeSize,
                            itemHeader = itemHeader,
                            itemArabic = itemArabic,
                            itemBody = itemBody,
                            itemSource = itemSource,
                            bodyTypeface = bodyTypeface,
                            bodyBold = bodyBold,
                            arabicTypeface = arabicTypeface,
                            palette = palette,
                            arabicAlignment = metrics.arabicAlignment,
                            bodyAlignment = metrics.bodyAlignment,
                            sourceAlignment = metrics.sourceAlignment
                        )
                        chosenScale = scale
                        chosenLayouts = measured
                        if (measured.cardHeight <= maxAvailableHeight) {
                            break
                        }
                    }
                }
            } else {
                // Fixed height (e.g. 1080x1920 static video frame): smoothly auto-fit inside baseHeight with zero clipping
                for (scale in compactFallbackScales) {
                    val measured = measureSingleItemLayout(
                        contentWidth = contentWidth,
                        isStory = isStory,
                        scale = scale,
                        baseArabicSize = baseArabicSize,
                        baseBodySize = baseBodySize,
                        baseSourceSize = baseSourceSize,
                        baseBadgeSize = baseBadgeSize,
                        itemHeader = itemHeader,
                        itemArabic = itemArabic,
                        itemBody = itemBody,
                        itemSource = itemSource,
                        bodyTypeface = bodyTypeface,
                        bodyBold = bodyBold,
                        arabicTypeface = arabicTypeface,
                        palette = palette,
                        arabicAlignment = metrics.arabicAlignment,
                        bodyAlignment = metrics.bodyAlignment,
                        sourceAlignment = metrics.sourceAlignment
                    )
                    chosenScale = scale
                    chosenLayouts = measured
                    if (measured.cardHeight <= baseAvailableBodyHeight) {
                        break
                    }
                }
            }
        }

        val layouts = chosenLayouts!!
        val finalAvailableBodyHeight = (finalHeight - outerPadTop - outerPadBottom - headerHeight - footerHeight).coerceAtLeast(320f)
        val isClipped = layouts.cardHeight > finalAvailableBodyHeight + 2f

        val bitmap = Bitmap.createBitmap(width, finalHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val brandTitle = when (lang) {
            LANG_BN -> "নূর বাংলা"
            LANG_HI -> "नूर बांग्ला"
            else -> "Nur Bangla"
        }
        val dateLine = "${entry.gregorianDate(lang)}  •  ${entry.hijriDate(lang)}"
        val footerLabel = when (lang) {
            LANG_BN -> "নূর বাংলা • ডাউনলোড করুন"
            LANG_HI -> "नूर बांग्ला • डाउनलोड करें"
            else -> "Nur Bangla • Download"
        }

        // 1-3 & 5. Backdrop, Header Masthead, and Footer Chrome (classic 30 vs new 10 designs)
        drawCardBackdropHeaderAndFooter(
            canvas = canvas,
            width = width.toFloat(),
            height = finalHeight.toFloat(),
            design = design,
            palette = palette,
            isStory = isStory,
            outerPadTop = outerPadTop,
            outerPadBottom = outerPadBottom,
            outerLeft = outerLeft,
            outerRight = outerRight,
            headerHeight = headerHeight,
            brandTitle = brandTitle,
            dateLine = dateLine,
            specialLabel = specialLabel,
            bodyTypeface = bodyTypeface,
            bodyBold = bodyBold,
            reciterCreditLine = reciterCreditLine,
            footerLabel = footerLabel
        )

        // 4. Single large showcase panel (Hadith OR Ayah only)
        val bodyTopBase = outerPadTop + headerHeight
        val extraSpace = (finalAvailableBodyHeight - layouts.cardHeight).coerceAtLeast(0f)
        val panelTop = bodyTopBase + (extraSpace * 0.46f)

        val badgeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.badgeBg
            style = Paint.Style.FILL
        }

        val showcaseRect = RectF(
            outerLeft,
            panelTop,
            outerRight,
            panelTop + layouts.cardHeight
        )
        if (isPremium) {
            if (metrics.drawShowcasePanel) {
                ShareCardPremiumDesigns.drawPremiumPanel(canvas, showcaseRect, design, palette)
            }
        } else {
            ShareCardDesignRenderer.drawDesignPanel(canvas, showcaseRect, design, palette)
        }

        val panelCenterX = (outerLeft + outerRight) * 0.5f
        var y = panelTop + layouts.cardVerticalPad
        if (metrics.badgeCentered) {
            drawCenteredBadgePill(canvas, panelCenterX, y, layouts.badgeLayout, badgeFillPaint, palette.ornateGold)
        } else {
            drawLeftAlignedBadgePill(canvas, outerLeft + innerPad, y, layouts.badgeLayout, badgeFillPaint, palette.ornateGold)
        }
        y += layouts.badgeLayout.height + 16f + layouts.badgeBottomGap

        val arabicLayout = layouts.arabicLayout
        val drawnMeaningTopY: Float
        val drawnArabicTopY: Float
        if (arabicLayout != null) {
            // v1.18 Fix 2: Ayah IMAGE cards place Bangla/selected-language translation FIRST (top),
            // ornamental divider in between, and Quran Arabic SECOND (below).
            // Video frames (AyahScrollingVideoRenderer) are unaffected and keep Arabic on top.
            drawnMeaningTopY = y
            drawLayoutAt(canvas, layouts.bodyLayout, outerLeft + innerPad, y)
            y += layouts.bodyLayout.height + (layouts.arabicToBodyGap * 0.5f)
            if (isPremium) {
                ShareCardPremiumDesigns.drawPremiumDivider(
                    canvas = canvas,
                    startX = outerLeft + innerPad,
                    endX = outerRight - innerPad,
                    y = y,
                    design = design,
                    palette = palette
                )
            } else {
                drawOrnamentalDivider(
                    canvas,
                    outerLeft + innerPad + 80f,
                    outerRight - innerPad - 80f,
                    y,
                    palette.ornateGold
                )
            }
            y += (layouts.arabicToBodyGap * 0.5f)
            drawnArabicTopY = y
            drawLayoutAt(canvas, arabicLayout, outerLeft + innerPad, y)
            y += arabicLayout.height + layouts.bodyToSourceGap
        } else {
            // Subtle divider below the Hadith header badge when rendering selected-language text only
            val divY = y - (layouts.badgeBottomGap * 0.35f)
            if (isPremium) {
                ShareCardPremiumDesigns.drawPremiumDivider(
                    canvas = canvas,
                    startX = outerLeft + innerPad,
                    endX = outerRight - innerPad,
                    y = divY,
                    design = design,
                    palette = palette
                )
            } else {
                drawOrnamentalDivider(
                    canvas,
                    outerLeft + innerPad + 80f,
                    outerRight - innerPad - 80f,
                    divY,
                    palette.ornateGold
                )
            }
            y += layouts.arabicToBodyGap
            drawnMeaningTopY = y
            drawnArabicTopY = 0f
            drawLayoutAt(canvas, layouts.bodyLayout, outerLeft + innerPad, y)
            y += layouts.bodyLayout.height + layouts.bodyToSourceGap
        }

        drawLayoutAt(canvas, layouts.sourceLayout, outerLeft + innerPad, y)

        val hasArabicRendered = arabicLayout != null
        return RenderedShareCard(
            bitmap = bitmap,
            scaleFactorUsed = chosenScale,
            isClipped = isClipped,
            itemType = itemType,
            arabicPx = if (hasArabicRendered) layouts.arabicSizePx else 0f,
            bodyPx = layouts.bodySizePx,
            hadithBodyPx = layouts.bodySizePx,
            ayahArabicPx = if (hasArabicRendered) layouts.arabicSizePx else 0f,
            ayahTranslationPx = layouts.bodySizePx,
            includesArabic = hasArabicRendered,
            renderedArabicText = if (hasArabicRendered) itemArabic else "",
            renderedBodyText = itemBody,
            meaningTopY = drawnMeaningTopY,
            arabicTopY = drawnArabicTopY,
            shortenedPassageNote = shortenedPassageNote,
            ayahCountIndicator = ayahCountIndicator
        )
    }

    /**
     * Draws the full card backdrop, header masthead, and footer branding for ANY of the 40 designs.
     * Shared by both static PNG rendering and [AyahScrollingVideoRenderer] so scrolling Ayah videos
     * maintain 100% design fidelity across all 40 designs.
     */
    internal fun drawCardBackdropHeaderAndFooter(
        canvas: Canvas,
        width: Float,
        height: Float,
        design: ShareCardDesign,
        palette: ResolvedCardPalette,
        isStory: Boolean,
        outerPadTop: Float,
        outerPadBottom: Float,
        outerLeft: Float,
        outerRight: Float,
        headerHeight: Float,
        brandTitle: String,
        dateLine: String,
        specialLabel: String?,
        bodyTypeface: Typeface,
        bodyBold: Typeface,
        reciterCreditLine: String?,
        footerLabel: String
    ) {
        if (ShareCardPremiumDesigns.isPremium(design)) {
            ShareCardPremiumDesigns.drawPremiumBackdropAndChrome(
                canvas = canvas,
                width = width,
                height = height,
                design = design,
                palette = palette,
                isStory = isStory,
                brandTitle = brandTitle,
                dateLine = dateLine,
                specialLabel = specialLabel,
                bodyTypeface = bodyTypeface,
                bodyBold = bodyBold,
                reciterCreditLine = reciterCreditLine,
                footerLabel = footerLabel
            )
            return
        }

        // Designs #1–#30 use the bespoke v1.15 ShareCardArtRenderer
        ShareCardArtRenderer.drawBackdropAndChrome(
            canvas = canvas,
            width = width,
            height = height,
            design = design,
            palette = palette,
            isStory = isStory,
            outerLeft = outerLeft,
            outerRight = outerRight,
            headerHeight = headerHeight,
            brandTitle = brandTitle,
            dateLine = dateLine,
            specialLabel = specialLabel,
            bodyTypeface = bodyTypeface,
            bodyBold = bodyBold,
            reciterCreditLine = reciterCreditLine,
            footerLabel = footerLabel
        )
    }

    internal fun drawOrnamentalDivider(
        canvas: Canvas,
        startX: Float,
        endX: Float,
        y: Float,
        goldColor: Int
    ) {
        ShareCardVectorMotifs.drawCalligraphicDivider(canvas, startX, endX, y, goldColor, scale = 1.0f)
    }

    private data class MeasuredSingleItemLayout(
        val cardVerticalPad: Float,
        val badgeBottomGap: Float,
        val arabicToBodyGap: Float,
        val bodyToSourceGap: Float,
        val arabicSizePx: Float,
        val bodySizePx: Float,
        val badgeLayout: StaticLayout,
        val arabicLayout: StaticLayout?,
        val bodyLayout: StaticLayout,
        val sourceLayout: StaticLayout,
        val cardHeight: Float
    )

    private fun measureSingleItemLayout(
        contentWidth: Int,
        isStory: Boolean,
        scale: Float,
        baseArabicSize: Float,
        baseBodySize: Float,
        baseSourceSize: Float,
        baseBadgeSize: Float,
        itemHeader: String,
        itemArabic: String,
        itemBody: String,
        itemSource: String,
        bodyTypeface: Typeface,
        bodyBold: Typeface,
        arabicTypeface: Typeface,
        palette: ResolvedCardPalette,
        arabicAlignment: Layout.Alignment = Layout.Alignment.ALIGN_CENTER,
        bodyAlignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
        sourceAlignment: Layout.Alignment = Layout.Alignment.ALIGN_OPPOSITE
    ): MeasuredSingleItemLayout {
        val hasArabic = itemArabic.isNotBlank()
        val badgeSize = (baseBadgeSize * scale).coerceAtLeast(16f)
        val arabicSize = if (hasArabic) (baseArabicSize * scale).coerceAtLeast(22f) else 0f
        val bodySize = (baseBodySize * scale).coerceAtLeast(18f)
        val sourceSize = (baseSourceSize * scale).coerceAtLeast(15f)

        val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.badgeText
            typeface = bodyBold
            textSize = badgeSize
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.bodyText
            typeface = bodyTypeface
            textSize = bodySize
        }
        val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette.sourceText
            typeface = bodyBold
            textSize = sourceSize
        }

        val lineMultAr = if (scale < 0.65f) 1.22f else 1.34f
        val lineMultBody = if (scale < 0.65f) 1.16f else 1.24f

        val badgeLayout = buildStaticLayout(itemHeader, badgePaint, contentWidth, Layout.Alignment.ALIGN_NORMAL, 1.0f)
        val arabicLayout = if (hasArabic) {
            val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = palette.arabicText
                typeface = Typeface.create(arabicTypeface, Typeface.BOLD)
                textSize = arabicSize
                isSubpixelText = true
                setShadowLayer(2.2f, 0f, 1.4f, palette.arabicShadowColor)
            }
            buildStaticLayout(itemArabic, arabicPaint, contentWidth, arabicAlignment, lineMultAr)
        } else {
            null
        }
        val bodyLayout = buildStaticLayout(itemBody, bodyPaint, contentWidth, bodyAlignment, lineMultBody)
        val sourceLayout = buildStaticLayout(itemSource, sourcePaint, contentWidth, sourceAlignment, 1.10f)

        val spacingScale = scale.coerceIn(0.48f, 1.0f)
        val cardVerticalPad = (if (isStory) 48f else 32f) * spacingScale
        val badgeBottomGap = (if (isStory) 30f else 18f) * spacingScale
        val arabicToBodyGap = if (hasArabic) {
            (if (isStory) 42f else 26f) * spacingScale
        } else {
            (if (isStory) 16f else 10f) * spacingScale
        }
        val bodyToSourceGap = (if (isStory) 30f else 18f) * spacingScale

        val arabicBlockHeight = if (arabicLayout != null) {
            arabicLayout.height + arabicToBodyGap
        } else {
            arabicToBodyGap
        }
        val cardHeight = cardVerticalPad * 2f +
            badgeLayout.height + 16f + badgeBottomGap +
            arabicBlockHeight +
            bodyLayout.height + bodyToSourceGap +
            sourceLayout.height

        return MeasuredSingleItemLayout(
            cardVerticalPad = cardVerticalPad,
            badgeBottomGap = badgeBottomGap,
            arabicToBodyGap = arabicToBodyGap,
            bodyToSourceGap = bodyToSourceGap,
            arabicSizePx = arabicSize,
            bodySizePx = bodySize,
            badgeLayout = badgeLayout,
            arabicLayout = arabicLayout,
            bodyLayout = bodyLayout,
            sourceLayout = sourceLayout,
            cardHeight = cardHeight
        )
    }

    internal fun buildStaticLayout(
        text: String,
        paint: TextPaint,
        widthPx: Int,
        alignment: Layout.Alignment,
        lineSpacingMult: Float
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx)
            .setAlignment(alignment)
            .setLineSpacing(0f, lineSpacingMult)
            .setIncludePad(false)
            .build()
    }

    internal fun drawCenteredBadgePill(
        canvas: Canvas,
        centerX: Float,
        y: Float,
        layout: StaticLayout,
        pillPaint: Paint,
        borderGold: Int
    ) {
        val textWidth = if (layout.lineCount > 0) layout.getLineWidth(0) else 140f
        val pillWidth = textWidth + 44f
        val x = centerX - (pillWidth / 2f)
        val pillRect = RectF(
            x,
            y,
            x + pillWidth,
            y + layout.height + 16f
        )
        canvas.drawRoundRect(pillRect, 16f, 16f, pillPaint)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
            color = borderGold
            alpha = 160
        }
        canvas.drawRoundRect(pillRect, 16f, 16f, borderPaint)
        drawLayoutAt(canvas, layout, x + 22f, y + 8f)
    }

    internal fun drawLeftAlignedBadgePill(
        canvas: Canvas,
        leftX: Float,
        y: Float,
        layout: StaticLayout,
        pillPaint: Paint,
        borderGold: Int
    ) {
        val textWidth = if (layout.lineCount > 0) layout.getLineWidth(0) else 140f
        val pillWidth = textWidth + 44f
        val pillRect = RectF(
            leftX,
            y,
            leftX + pillWidth,
            y + layout.height + 16f
        )
        canvas.drawRoundRect(pillRect, 16f, 16f, pillPaint)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.8f
            color = borderGold
            alpha = 160
        }
        canvas.drawRoundRect(pillRect, 16f, 16f, borderPaint)
        drawLayoutAt(canvas, layout, leftX + 22f, y + 8f)
    }

    private fun drawLayoutAt(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    fun isPackageInstalled(context: Context, packageName: String): Boolean {
        return try {
            val pm = context.packageManager
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(0))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, 0)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    fun getInstalledShareTargets(context: Context): List<DirectShareTarget> {
        return DirectShareTarget.entries.filter { target ->
            resolveInstalledPackage(context, target) != null
        }
    }

    fun resolveInstalledPackage(context: Context, target: DirectShareTarget): String? {
        return target.candidatePackages.firstOrNull { pkg -> isPackageInstalled(context, pkg) }
    }

    fun resolveInstalledPackage(context: Context, platform: SocialSharePlatform): String? {
        return platform.candidatePackages.firstOrNull { pkg -> isPackageInstalled(context, pkg) }
    }

    fun saveCardToCacheAndGetUri(
        context: Context,
        bitmap: Bitmap,
        dateKey: String,
        format: ShareCardFormat,
        itemType: ShareCardItemType = ShareCardItemType.HADITH
    ): Uri {
        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        dir.listFiles()?.forEach { old ->
            if (old.isFile && System.currentTimeMillis() - old.lastModified() > 24 * 60 * 60 * 1000L) {
                old.delete()
            }
        }
        val file = File(dir, "nur_bangla_${dateKey}_${itemType.name.lowercase()}_${format.name.lowercase()}.png")
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.flush()
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun saveCardPngToGallery(
        context: Context,
        bitmap: Bitmap,
        dateKey: String,
        format: ShareCardFormat,
        itemType: ShareCardItemType = ShareCardItemType.HADITH
    ): Result<Uri> {
        return runCatching {
            val fileName = "NurBangla_${dateKey}_${itemType.name.lowercase()}_${format.name.lowercase()}_${System.currentTimeMillis() % 10000}.png"
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "${Environment.DIRECTORY_PICTURES}/NurBangla"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("Could not create MediaStore entry for share card")
            resolver.openOutputStream(uri)?.use { stream ->
                val ok = bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
                stream.flush()
                if (!ok) error("PNG compression failed")
            } ?: error("Could not open MediaStore output stream")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val doneValues = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                resolver.update(uri, doneValues, null, null)
            }
            uri
        }
    }

    fun saveCardAndCopyCaption(
        context: Context,
        bitmap: Bitmap,
        entry: DailyInspirationEntry,
        languageCode: String,
        format: ShareCardFormat,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null,
        ayahPassageOverride: DailyAyahPassage? = null
    ): Result<Uri> {
        val saveRes = saveCardPngToGallery(context, bitmap, entry.dateKey, format, itemType)
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(
            ClipData.newPlainText(
                "Nur Bangla Share Caption",
                entry.formatShareText(
                    itemType = itemType,
                    lang = languageCode,
                    reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                    ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                    ayahPassageLength = ayahPassageLength,
                    duaItem = duaItem
                )
            )
        )
        return saveRes
    }

    fun saveCardAndCopyCaption(
        context: Context,
        bitmap: Bitmap,
        entry: DailyInspirationEntry,
        isEnglish: Boolean,
        format: ShareCardFormat,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null
    ): Result<Uri> = saveCardAndCopyCaption(
        context = context,
        bitmap = bitmap,
        entry = entry,
        languageCode = if (isEnglish) LANG_EN else LANG_BN,
        format = format,
        itemType = itemType,
        ayahPassageLength = ayahPassageLength,
        reciterCreditLine = reciterCreditLine,
        duaItem = duaItem
    )

    fun openFacebookAppToSwitchAccount(context: Context): Boolean {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage("com.facebook.katana")?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        if (launchIntent != null) {
            return runCatching {
                context.startActivity(launchIntent)
                true
            }.getOrDefault(false)
        }
        return runCatching {
            val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.facebook.com")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
            true
        }.getOrDefault(false)
    }

    fun shareCardImage(
        context: Context,
        entry: DailyInspirationEntry,
        languageCode: String,
        format: ShareCardFormat,
        theme: ShareCardTheme,
        fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
        design: ShareCardDesign = ShareCardDesign.DEFAULT,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null,
        ayahPassageOverride: DailyAyahPassage? = null
    ): Result<Unit> {
        return runCatching {
            val rendered = renderDailyCard(
                context = context,
                entry = entry,
                languageCode = languageCode,
                format = format,
                theme = theme,
                fontSize = fontSize,
                design = design,
                itemType = itemType,
                allowTallerCard = true,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            val uri = saveCardToCacheAndGetUri(context, rendered.bitmap, entry.dateKey, format, itemType)
            val caption = entry.formatShareText(
                itemType = itemType,
                lang = languageCode,
                reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Card", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooserTitle = when (itemType) {
                ShareCardItemType.HADITH -> tr(
                    languageCode,
                    "হাদিস কার্ড শেয়ার করুন",
                    "Share Hadith Card",
                    "हदीस कार्ड शेयर करें"
                )
                ShareCardItemType.AYAH -> tr(
                    languageCode,
                    "আয়াত কার্ড শেয়ার করুন",
                    "Share Ayah Card",
                    "आयत कार्ड शेयर करें"
                )
                ShareCardItemType.DUA -> tr(
                    languageCode,
                    "দোয়া কার্ড শেয়ার করুন",
                    "Share Dua Card",
                    "दुआ कार्ड शेयर करें"
                )
            }
            val chooser = Intent.createChooser(shareIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        }
    }

    fun shareCardImage(
        context: Context,
        entry: DailyInspirationEntry,
        isEnglish: Boolean,
        format: ShareCardFormat,
        theme: ShareCardTheme,
        fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
        design: ShareCardDesign = ShareCardDesign.DEFAULT,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null
    ): Result<Unit> = shareCardImage(
        context = context,
        entry = entry,
        languageCode = if (isEnglish) LANG_EN else LANG_BN,
        format = format,
        theme = theme,
        fontSize = fontSize,
        design = design,
        itemType = itemType,
        ayahPassageLength = ayahPassageLength,
        reciterCreditLine = reciterCreditLine,
        duaItem = duaItem
    )

    /**
     * Shares a rendered card image directly to [platform] via Android ACTION_SEND + EXTRA_TEXT +
     * FileProvider Uri. If [platform] is NOT installed on the device, does NOT crash: returns
     * [SocialShareOutcome.NotInstalledFallbackOpened] with a localized message and opens the
     * generic Share chooser so the user can still share effortlessly.
     */
    fun shareImageToSocialPlatform(
        context: Context,
        platform: SocialSharePlatform,
        entry: DailyInspirationEntry,
        languageCode: String,
        format: ShareCardFormat,
        theme: ShareCardTheme,
        fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
        design: ShareCardDesign = ShareCardDesign.DEFAULT,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null,
        ayahPassageOverride: DailyAyahPassage? = null
    ): SocialShareOutcome {
        if (!platform.supportsImage) {
            return SocialShareOutcome.Failed(
                tr(
                    languageCode,
                    "${platform.labelEn} শুধুমাত্র ভিডিও শেয়ারের জন্য",
                    "${platform.labelEn} supports video share only",
                    "${platform.labelEn} केवल वीडियो शेयर के लिए है"
                )
            )
        }
        return try {
            val rendered = renderDailyCard(
                context = context,
                entry = entry,
                languageCode = languageCode,
                format = format,
                theme = theme,
                fontSize = fontSize,
                design = design,
                itemType = itemType,
                allowTallerCard = true,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            val uri = saveCardToCacheAndGetUri(context, rendered.bitmap, entry.dateKey, format, itemType)
            val caption = entry.formatPlatformShareText(
                platform = platform.toCaptionFormat(isVideo = false),
                itemType = itemType,
                lang = languageCode,
                reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            val pm = context.packageManager
            val targetPackage = resolveInstalledPackage(context, platform)
            if (targetPackage != null) {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    setPackage(targetPackage)
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_TEXT, caption)
                    clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Card", uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (sendIntent.resolveActivity(pm) != null) {
                    context.startActivity(sendIntent)
                    return SocialShareOutcome.Launched(platform, targetPackage)
                }
            }

            // Target app is not installed (or has no image share handler) — never crash, offer generic Share chooser
            val genericIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Card", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(
                genericIntent,
                tr(languageCode, "কার্ড শেয়ার করুন", "Share Card", "कार्ड शेयर करें")
            ).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            runCatching { context.startActivity(chooser) }
            SocialShareOutcome.NotInstalledFallbackOpened(
                platform = platform,
                message = platform.notInstalledMessage(languageCode)
            )
        } catch (t: Throwable) {
            SocialShareOutcome.Failed(t.message ?: "Share failed")
        }
    }

    fun shareCardToDirectTarget(
        context: Context,
        target: DirectShareTarget,
        entry: DailyInspirationEntry,
        languageCode: String,
        format: ShareCardFormat,
        theme: ShareCardTheme,
        fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
        design: ShareCardDesign = ShareCardDesign.DEFAULT,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null,
        ayahPassageOverride: DailyAyahPassage? = null
    ): Result<Unit> {
        return runCatching {
            val targetPackage = resolveInstalledPackage(context, target)
                ?: error("${target.labelEn} is not installed")
            val isStoryTarget = target.storyAction != null
            val effectiveFormat = if (isStoryTarget) ShareCardFormat.STORY else format
            val rendered = renderDailyCard(
                context = context,
                entry = entry,
                languageCode = languageCode,
                format = effectiveFormat,
                theme = theme,
                fontSize = fontSize,
                design = design,
                itemType = itemType,
                allowTallerCard = !isStoryTarget,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )
            val uri = saveCardToCacheAndGetUri(context, rendered.bitmap, entry.dateKey, effectiveFormat, itemType)
            val caption = entry.formatShareText(
                itemType = itemType,
                lang = languageCode,
                reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                ayahPassageLength = ayahPassageLength,
                duaItem = duaItem
            )

            val pm = context.packageManager

            if (target.storyAction != null) {
                context.grantUriPermission(targetPackage, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                val storyIntent = Intent(target.storyAction).apply {
                    setPackage(targetPackage)
                    setDataAndType(uri, "image/png")
                    putExtra("interactive_asset_uri", uri)
                    putExtra("source_application", context.packageName)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                if (storyIntent.resolveActivity(pm) != null) {
                    context.startActivity(storyIntent)
                    return@runCatching
                }
            }

            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                setPackage(targetPackage)
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, caption)
                clipData = ClipData.newUri(context.contentResolver, "Nur Bangla Share Card", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (sendIntent.resolveActivity(pm) != null) {
                context.startActivity(sendIntent)
            } else {
                shareCardImage(
                    context = context,
                    entry = entry,
                    languageCode = languageCode,
                    format = effectiveFormat,
                    theme = theme,
                    fontSize = fontSize,
                    design = design,
                    itemType = itemType,
                    ayahPassageLength = ayahPassageLength,
                    reciterCreditLine = reciterCreditLine,
                    duaItem = duaItem,
                    ayahPassageOverride = ayahPassageOverride
                ).getOrThrow()
            }
        }
    }

    fun shareCardToDirectTarget(
        context: Context,
        target: DirectShareTarget,
        entry: DailyInspirationEntry,
        isEnglish: Boolean,
        format: ShareCardFormat,
        theme: ShareCardTheme,
        fontSize: ShareCardFontSize = ShareCardFontSize.DEFAULT,
        design: ShareCardDesign = ShareCardDesign.DEFAULT,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null
    ): Result<Unit> = shareCardToDirectTarget(
        context = context,
        target = target,
        entry = entry,
        languageCode = if (isEnglish) LANG_EN else LANG_BN,
        format = format,
        theme = theme,
        fontSize = fontSize,
        design = design,
        itemType = itemType,
        ayahPassageLength = ayahPassageLength,
        reciterCreditLine = reciterCreditLine,
        duaItem = duaItem
    )

    fun sharePlainText(
        context: Context,
        entry: DailyInspirationEntry,
        languageCode: String,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null,
        ayahPassageOverride: DailyAyahPassage? = null
    ): Result<Unit> {
        return runCatching {
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(
                    Intent.EXTRA_TEXT,
                    entry.formatShareText(
                        itemType = itemType,
                        lang = languageCode,
                        reciterCreditLine = if (itemType == ShareCardItemType.AYAH) reciterCreditLine else null,
                        ayahPassageOverride = if (itemType == ShareCardItemType.AYAH) ayahPassageOverride else null,
                        ayahPassageLength = ayahPassageLength,
                        duaItem = duaItem
                    )
                )
            }
            val chooserTitle = when (itemType) {
                ShareCardItemType.HADITH -> tr(
                    languageCode,
                    "হাদিস টেক্সট শেয়ার করুন",
                    "Share Hadith Text",
                    "हदीस पाठ शेयर करें"
                )
                ShareCardItemType.AYAH -> tr(
                    languageCode,
                    "আয়াত টেক্সট শেয়ার করুন",
                    "Share Ayah Text",
                    "आयत पाठ शेयर करें"
                )
                ShareCardItemType.DUA -> tr(
                    languageCode,
                    "দোয়া টেক্সট শেয়ার করুন",
                    "Share Dua Text",
                    "दुआ पाठ शेयर करें"
                )
            }
            val chooser = Intent.createChooser(sendIntent, chooserTitle)
            context.startActivity(chooser)
        }
    }

    fun sharePlainText(
        context: Context,
        entry: DailyInspirationEntry,
        isEnglish: Boolean,
        itemType: ShareCardItemType = ShareCardItemType.HADITH,
        ayahPassageLength: AyahPassageLength = AyahPassageLength.DEFAULT,
        reciterCreditLine: String? = null,
        duaItem: DuaItem? = null
    ): Result<Unit> = sharePlainText(
        context = context,
        entry = entry,
        languageCode = if (isEnglish) LANG_EN else LANG_BN,
        itemType = itemType,
        ayahPassageLength = ayahPassageLength,
        reciterCreditLine = reciterCreditLine,
        duaItem = duaItem
    )
}

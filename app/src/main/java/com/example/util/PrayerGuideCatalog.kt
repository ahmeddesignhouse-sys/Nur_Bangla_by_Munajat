package com.example.util

import com.example.data.model.WaqtType

/**
 * Gender selection for posture illustrations & posture guidance in the step-by-step Prayer Guide.
 */
enum class PrayerGuideGender(
    val key: String,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String
) {
    MAN("man", "পুরুষ", "Man", "पुरुष"),
    WOMAN("woman", "মহিলা", "Woman", "महिला");

    fun label(lang: String): String = tr(lang, labelBn, labelEn, labelHi)

    companion object {
        fun fromKey(raw: String?): PrayerGuideGender =
            if (raw.equals("woman", ignoreCase = true)) WOMAN else MAN
    }
}

/**
 * The 7 prayer postures, each having 2 hosted coloured illustrations (man & woman) = 14 images total.
 * Hosted at: https://ahmeddesignhouse-sys.github.io/nur-bangla-web/images/prayer-steps/{slug}-{gender}.jpg
 */
enum class PrayerPostureImage(
    val slug: String,
    val captionManBn: String,
    val captionManEn: String,
    val captionManHi: String,
    val captionWomanBn: String,
    val captionWomanEn: String,
    val captionWomanHi: String
) {
    TAKBIR(
        slug = "takbir",
        captionManBn = "তাকবীরে তাহরীমা — দুই হাত কানের লতি পর্যন্ত উঠানো",
        captionManEn = "Takbir — hands raised to the earlobes",
        captionManHi = "तकबीर-ए-तहरीमा — दोनों हाथ कानों की लौ तक उठाएं",
        captionWomanBn = "তাকবীরে তাহরীমা — দুই হাত কাঁধ পর্যন্ত উঠানো",
        captionWomanEn = "Takbir — hands raised to shoulder height",
        captionWomanHi = "तकबीर-ए-तहरीमा — दोनों हाथ कंधों तक उठाएं"
    ),
    QIYAM(
        slug = "qiyam",
        captionManBn = "কিয়াম — নাভির নিচে ডান হাত বাম হাতের উপর বাঁধা",
        captionManEn = "Qiyam — standing with hands folded below the navel",
        captionManHi = "क़ियाम — नाभि के नीचे दाहिना हाथ बाएं हाथ पर बांधें",
        captionWomanBn = "কিয়াম — বুকের উপর ডান হাত বাম হাতের উপর রাখা",
        captionWomanEn = "Qiyam — standing with hands placed gently on the chest",
        captionWomanHi = "क़ियाम — सीने पर दाहिना हाथ बाएं हाथ पर रखें"
    ),
    RUKU(
        slug = "ruku",
        captionManBn = "রুকু — পিঠ সম্পূর্ণ সোজা, হাত হাঁটুতে আঙুল ফাঁক করে ধরা",
        captionManEn = "Ruku — bowing with back straight and hands gripping knees",
        captionManHi = "रुकू — पीठ बिल्कुल सीधी, हाथ घुटनों पर रखें",
        captionWomanBn = "রুকু — সামান্য ঝুঁকে হাত হাঁটুতে ও বাহু শরীরের কাছে রাখা",
        captionWomanEn = "Ruku — bending slightly with fingers together on knees and arms close",
        captionWomanHi = "रुकू — थोड़ा झुककर हाथ घुटनों पर और बांहें शरीर के पास रखें"
    ),
    QAWMAH(
        slug = "qawmah",
        captionManBn = "ক্বাওমাহ — রুকু থেকে সোজা হয়ে দাঁড়ানো, হাত স্বাভাবিক ছাড়া",
        captionManEn = "Qawmah — standing fully upright from Ruku, arms relaxed",
        captionManHi = "क़ौमा — रुकू से सीधे खड़े हों, हाथ सहज छोड़ें",
        captionWomanBn = "ক্বাওমাহ — রুকু থেকে সোজা হয়ে দাঁড়ানো, হাত স্বাভাবিক ছাড়া",
        captionWomanEn = "Qawmah — standing upright from Ruku with arms relaxed",
        captionWomanHi = "क़ौमा — रुकू से सीधे खड़े हों, हाथ सहज छोड़ें"
    ),
    SUJUD(
        slug = "sujud",
        captionManBn = "সিজদা — কপাল, নাক, দুই হাত, দুই হাঁটু ও পায়ের আঙুল জমিনে লাগানো",
        captionManEn = "Sujud — prostration with forehead, nose, palms, knees, and toes grounded",
        captionManHi = "सजदा — माथा, नाक, हथेलियां, घुटने और पैरों की उंगलियां ज़मीन पर",
        captionWomanBn = "সিজদা — শরীর গুটিয়ে নিচু হয়ে ও কনুই জমিনে লাগিয়ে সিজদা করা",
        captionWomanEn = "Sujud — prostrating low and compact with elbows tucked close",
        captionWomanHi = "सजदा — शरीर को समेटकर और कोहनियां पास रखकर सजदा करें"
    ),
    JALSA(
        slug = "jalsa",
        captionManBn = "জালসা — দুই সিজদার মাঝে বাম পায়ের উপর শান্ত হয়ে বসা",
        captionManEn = "Jalsa — sitting calmly between the two Sujud",
        captionManHi = "जलसा — दोनों सजदों के बीच शांत होकर बैठना",
        captionWomanBn = "জালসা — দুই পা ডান দিকে বের করে শান্ত হয়ে বসা",
        captionWomanEn = "Jalsa — sitting calmly with both legs folded to the right",
        captionWomanHi = "जलसा — दोनों पैर दाईं ओर निकालकर शांत होकर बैठना"
    ),
    TASHAHHUD(
        slug = "tashahhud",
        captionManBn = "তাশাহহুদ — বসে শাহাদাত আঙুল উঁচু করে তাশাহহুদ পড়া",
        captionManEn = "Tashahhud — sitting with right index finger raised at Shahadah",
        captionManHi = "तशह्हुद — बैठकर दाईं तर्जनी उंगली उठाकर तशह्हुद पढ़ना",
        captionWomanBn = "তাশাহহুদ — দুই পা ডান দিকে রেখে বসে শাহাদাত আঙুল উঁচু করা",
        captionWomanEn = "Tashahhud — sitting with legs to the right, right index finger raised",
        captionWomanHi = "तशह्हुद — दोनों पैर दाईं ओर रखकर तर्जनी उंगली उठाएं"
    );

    fun caption(gender: PrayerGuideGender, lang: String): String = when (gender) {
        PrayerGuideGender.MAN -> tr(lang, captionManBn, captionManEn, captionManHi)
        PrayerGuideGender.WOMAN -> tr(lang, captionWomanBn, captionWomanEn, captionWomanHi)
    }
}

data class WuduStep(
    val number: Int,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val detailBn: String,
    val detailEn: String,
    val detailHi: String
) {
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun detail(lang: String): String = tr(lang, detailBn, detailEn, detailHi)
}

data class RakatPart(
    val count: Int,
    val labelBn: String,
    val labelEn: String,
    val labelHi: String,
    val isFardOrWajib: Boolean = false
) {
    fun label(lang: String): String = tr(lang, labelBn, labelEn, labelHi)
}

data class PrayerWaqtGuideInfo(
    val waqt: WaqtType,
    val rakatParts: List<RakatPart>,
    val totalRakats: Int,
    val noteBn: String,
    val noteEn: String,
    val noteHi: String,
    val niyyahExampleBn: String,
    val niyyahExampleEn: String,
    val niyyahExampleHi: String
) {
    fun note(lang: String): String = tr(lang, noteBn, noteEn, noteHi)
    fun niyyahExample(lang: String): String = tr(lang, niyyahExampleBn, niyyahExampleEn, niyyahExampleHi)
}

data class PrayerLessonStep(
    val number: Int,
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val bodyBn: String,
    val bodyEn: String,
    val bodyHi: String,
    val postureManNoteBn: String,
    val postureManNoteEn: String,
    val postureManNoteHi: String,
    val postureWomanNoteBn: String,
    val postureWomanNoteEn: String,
    val postureWomanNoteHi: String,
    val postureImage: PrayerPostureImage
) {
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun body(lang: String): String = tr(lang, bodyBn, bodyEn, bodyHi)
    fun postureNote(gender: PrayerGuideGender, lang: String): String = when (gender) {
        PrayerGuideGender.MAN -> tr(lang, postureManNoteBn, postureManNoteEn, postureManNoteHi)
        PrayerGuideGender.WOMAN -> tr(lang, postureWomanNoteBn, postureWomanNoteEn, postureWomanNoteHi)
    }
}

data class PrayerRecitationItem(
    val id: String,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val whenRecitedBn: String,
    val whenRecitedEn: String,
    val whenRecitedHi: String,
    val arabic: String,
    val transliteration: String,
    val meaningBn: String,
    val meaningEn: String,
    val meaningHi: String,
    val onlyInIsha: Boolean = false
) {
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun whenRecited(lang: String): String = tr(lang, whenRecitedBn, whenRecitedEn, whenRecitedHi)
    fun meaning(lang: String): String = tr(lang, meaningBn, meaningEn, meaningHi)
}

data class RakatDifferenceItem(
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val detailBn: String,
    val detailEn: String,
    val detailHi: String
) {
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun detail(lang: String): String = tr(lang, detailBn, detailEn, detailHi)
}

data class CommonPrayerMistake(
    val number: Int,
    val titleBn: String,
    val titleEn: String,
    val titleHi: String,
    val fixBn: String,
    val fixEn: String,
    val fixHi: String
) {
    fun title(lang: String): String = tr(lang, titleBn, titleEn, titleHi)
    fun fix(lang: String): String = tr(lang, fixBn, fixEn, fixHi)
}

/**
 * Verified beginner-friendly Prayer Guide catalog for all 5 daily prayers (Hanafi structure)
 * in Bangla, English, and Hindi.
 *
 * All Quranic verses and Sunnah recitations are verified from authentic sources (Al-Quran,
 * Sahih al-Bukhari, Sahih Muslim, Sunan Abi Dawud, and Musannaf Ibn Abi Shaybah).
 */
object PrayerGuideCatalog {

    val wuduSteps: List<WuduStep> = listOf(
        WuduStep(
            number = 1,
            titleBn = "নিয়ত, বিসমিল্লাহ ও দুই হাত কব্জি পর্যন্ত ধোয়া",
            titleEn = "Intention, Bismillah & Wash Both Hands",
            titleHi = "नीयत, बिस्मिल्लाह और दोनों हाथ कलाई तक धोना",
            detailBn = "অযুর নিয়ত করে 'বিসমিল্লাহ' বলুন এবং উভয় হাত কব্জি পর্যন্ত ভালোভাবে ধুয়ে নিন (৩ বার সুন্নত, ১ বার ফরয আদায়ের জন্য যথেষ্ট)।",
            detailEn = "Make intention for Wudu, say 'Bismillah', and wash both hands up to the wrists (3 times is Sunnah; washing thoroughly once suffices).",
            detailHi = "वुज़ू की नीयत करके 'बिस्मिल्लाह' कहें और दोनों हाथ कलाई तक अच्छी तरह धोएं (३ बार सुन्नत है, १ बार अच्छे से धोना पर्याप्त है)।"
        ),
        WuduStep(
            number = 2,
            titleBn = "কুলি করা ও নাকে পানি দেওয়া",
            titleEn = "Rinse the Mouth & Nose",
            titleHi = "कुल्ली करना और नाक में पानी डालना",
            detailBn = "ডান হাতে পানি নিয়ে ভালোভাবে কুলি করুন (৩ বার), এরপর নাকে পানি টেনে বাম হাত দিয়ে নাক পরিষ্কার করুন (৩ বার)।",
            detailEn = "Rinse the mouth thoroughly with the right hand (3 times), then sniff water gently into the nostrils and blow it out with the left hand (3 times).",
            detailHi = "दाहिने हाथ से अच्छी तरह कुल्ली करें (३ बार), फिर नाक में पानी डालकर बाएं हाथ से साफ़ करें (३ बार)।"
        ),
        WuduStep(
            number = 3,
            titleBn = "সমস্ত মুখমণ্ডল ধোয়া",
            titleEn = "Wash the Entire Face",
            titleHi = "पूरा चेहरा धोना",
            detailBn = "কপালের চুলের গোড়া থেকে থুতনির নিচ পর্যন্ত এবং এক কানের লতি থেকে অন্য কানের লতি পর্যন্ত পুরো মুখ ধুয়ে নিন (৩ বার; ১ বার ধোয়া ফরয)।",
            detailEn = "Wash the full face from the hairline to under the chin and from earlobe to earlobe (3 times; once thoroughly is Fard).",
            detailHi = "माथे के बालों की जड़ से ठुड्डी के नीचे तक और एक कान से दूसरे कान तक पूरा चेहरा धोएं (३ बार; १ बार धोना फ़र्ज़ है)।"
        ),
        WuduStep(
            number = 4,
            titleBn = "দুই হাত কনুইসহ ধোয়া",
            titleEn = "Wash Both Arms Including Elbows",
            titleHi = "दोनों हाथ कोहनियों समेत धोना",
            detailBn = "প্রথমে ডান হাত, তারপর বাম হাত আঙুলের অগ্রভাগ থেকে কনুইসহ ভালোভাবে ধুয়ে নিন (৩ বার; ১ বার ফরয)।",
            detailEn = "Wash the right arm and then the left arm from the fingertips up to and including the elbows (3 times; once thoroughly is Fard).",
            detailHi = "पहले दाहिना हाथ, फिर बायां हाथ उंगलियों से कोहनियों समेत धोएं (३ बार; १ बार फ़र्ज़ है)।"
        ),
        WuduStep(
            number = 5,
            titleBn = "মাথা ও কান মাসাহ করা",
            titleEn = "Wipe the Head & Ears (Masah)",
            titleHi = "सिर और कानों का मसह करना",
            detailBn = "ভেজা হাত দিয়ে মাথা মাসাহ করুন (কমপক্ষে এক-চতুর্থাংশ ফরয, পুরো মাথা সুন্নত) এবং আঙুল দিয়ে কানের ভেতর ও পেছন মাসাহ করুন (১ বার)।",
            detailEn = "Wipe over the head once with wet hands (at least a quarter is Fard; the whole head is Sunnah), then wipe inside and behind the ears once.",
            detailHi = "गीले हाथों से सिर का मसह करें (कम से कम चौथाई फ़र्ज़, पूरा सिर सुन्नत) और कानों के अंदर व पीछे मसह करें (१ बार)।"
        ),
        WuduStep(
            number = 6,
            titleBn = "দুই পা টাখনুসহ ধোয়া",
            titleEn = "Wash Both Feet Including Ankles",
            titleHi = "दोनों पैर टखनों समेत धोना",
            detailBn = "প্রথমে ডান পা, এরপর বাম পা গোড়ালি ও টাখনুসহ ভালোভাবে ধুয়ে নিন এবং আঙুলের ফাঁক খিলাল করুন (৩ বার; ১ বার ফরয)।",
            detailEn = "Wash the right foot and then the left foot up to and including the ankles, passing water between the toes and over the heels (3 times; once thoroughly is Fard).",
            detailHi = "पहले दाहिना पैर, फिर बायां पैर एड़ी और टखनों समेत अच्छी तरह धोएं और उंगलियों के बीच खिलाल करें (३ बार; १ बार फ़र्ज़ है)।"
        )
    )

    fun wuduTip(lang: String): String = tr(
        lang,
        "মনে রাখুন: প্রতিটি অঙ্গ ৩ বার ধোয়া সুন্নত, তবে ভালোভাবে ১ বার ধুলেও অযু সম্পূর্ণ হয়। মুখ ধোয়া, কনুইসহ হাত ধোয়া, মাথার এক-চতুর্থাংশ মাসাহ ও টাখনুসহ পা ধোয়া — এই ৪টি অযুর ফরয।",
        "Tip: Washing each limb 3 times is Sunnah, while washing thoroughly once suffices. Washing the face, arms with elbows, wiping a quarter of the head, and washing feet with ankles are the 4 Fard acts of Wudu.",
        "ध्यान दें: प्रत्येक अंग ३ बार धोना सुन्नत है, पर अच्छी तरह १ बार धोने से भी वुज़ू हो जाता है। चेहरा, कोहनियों समेत हाथ, चौथाई सिर का मसह और टखनों समेत पैर धोना वुज़ू के ४ फ़र्ज़ हैं।"
    )

    fun niyyahExplanation(lang: String): String = tr(
        lang,
        "নিয়ত অর্থ অন্তরের দৃঢ় সংকল্প। কিবলামুখী হয়ে মনে মনে ঠিক করুন আপনি কোন ওয়াক্তের কত রাকাত নামাজ (ফরয/সুন্নত/বিতর) আল্লাহর সন্তুষ্টির জন্য পড়ছেন। মুখে উচ্চারণ করা জরুরি নয় — অন্তরের সংকল্পই যথেষ্ট।",
        "Niyyah means sincere intention in the heart. Face the Qibla and resolve in your heart which prayer and how many rakats (Fard/Sunnah/Witr) you are praying for Allah's sake. Spoken words are not required — heart intention is enough.",
        "नीयत का अर्थ दिल का पक्का इरादा है। क़िबले की ओर मुंह करके दिल में तय करें कि आप किस वक़्त की कितनी रकात नमाज़ (फ़र्ज़/सुन्नत/वित्र) अल्लाह के लिए पढ़ रहे हैं। ज़बान से कहना ज़रूरी नहीं — दिल की नीयत ही काफ़ी है।"
    )

    fun guideInfoFor(waqt: WaqtType): PrayerWaqtGuideInfo = when (waqt) {
        WaqtType.FAJR -> PrayerWaqtGuideInfo(
            waqt = WaqtType.FAJR,
            rakatParts = listOf(
                RakatPart(2, "২ সুন্নত", "2 Sunnah", "२ सुन्नत", isFardOrWajib = false),
                RakatPart(2, "২ ফরয", "2 Fard", "२ फ़र्ज़", isFardOrWajib = true)
            ),
            totalRakats = 4,
            noteBn = "ফজরে ২ রাকাত সুন্নতে মুয়াক্কাদাহ অত্যন্ত গুরুত্বপূর্ণ — তারপর ২ রাকাত ফরয (জামাতে ইমাম উচ্চস্বরে কিরাত পড়েন)। ফজরের পর সূর্যোদয় পর্যন্ত কোনো নফল নামাজ নেই।",
            noteEn = "Fajr has 2 emphasized Sunnah (Mu'akkadah) followed by 2 Fard (recited aloud by the Imam in congregation). Do not pray Nafl after Fajr until after sunrise.",
            noteHi = "फ़ज्र में २ रकात सुन्नत-ए-मुअक्कदा और फिर २ रकात फ़र्ज़ हैं (जमात में इमाम ज़ोर से क़िरात करते हैं)। फ़ज्र के बाद सूर्योदय तक नफ़्ल नमाज़ न पढ़ें।" ,
            niyyahExampleBn = "উদাহরণ: 'আমি কিবলামুখী হয়ে আল্লাহর সন্তুষ্টির জন্য ফজরের ২ রাকাত ফরয (বা ২ রাকাত সুন্নত) নামাজের নিয়ত করছি।'",
            niyyahExampleEn = "Example: 'I intend in my heart to pray 2 rakats Fard (or 2 rakats Sunnah) of Fajr prayer facing the Qibla for the sake of Allah.'",
            niyyahExampleHi = "उदाहरण: 'मैं क़िबले की ओर मुंह करके अल्लाह की रज़ा के लिए फ़ज्र की २ रकात फ़र्ज़ (या २ रकात सुन्नत) नमाज़ की नीयत करता/करती हूँ।'"
        )
        WaqtType.DHUHR -> PrayerWaqtGuideInfo(
            waqt = WaqtType.DHUHR,
            rakatParts = listOf(
                RakatPart(4, "৪ সুন্নত", "4 Sunnah", "४ सुन्नत", isFardOrWajib = false),
                RakatPart(4, "৪ ফরয", "4 Fard", "४ फ़र्ज़", isFardOrWajib = true),
                RakatPart(2, "২ সুন্নত", "2 Sunnah", "२ सुन्नत", isFardOrWajib = false),
                RakatPart(2, "২ নফল", "2 Nafl", "२ नफ़्ल", isFardOrWajib = false)
            ),
            totalRakats = 12,
            noteBn = "যোহরের সব রাকাত নীরবে পড়া হয়। ৪ রাকাত ফরযের ৩য় ও ৪র্থ রাকাতে শুধু সূরা ফাতিহা পড়তে হয় (অতিরিক্ত সূরা নয়)। শুক্রবারে পুরুষদের জন্য যোহরের পরিবর্তে জুমার নামাজ ফরয।",
            noteEn = "All rakats of Dhuhr are recited silently. In the 3rd and 4th Fard rakats, recite Al-Fatiha only (no extra surah). On Fridays, Jumu'ah replaces Dhuhr for men.",
            noteHi = "ज़ुहर की सभी रकातें खामोशी से पढ़ी जाती हैं। ४ फ़र्ज़ की तीसरी और चौथी रकात में केवल सूरह फ़ातिहा पढ़ें। शुक्रवार को पुरुषों के लिए ज़ुहर के स्थान पर जुमा फ़र्ज़ है।",
            niyyahExampleBn = "উদাহরণ: 'আমি কিবলামুখী হয়ে আল্লাহর সন্তুষ্টির জন্য যোহরের ৪ রাকাত ফরয (বা ৪/২ রাকাত সুন্নত) নামাজের নিয়ত করছি।'",
            niyyahExampleEn = "Example: 'I intend in my heart to pray 4 rakats Fard (or 4/2 rakats Sunnah) of Dhuhr prayer facing the Qibla for the sake of Allah.'",
            niyyahExampleHi = "उदाहरण: 'मैं क़िबले की ओर मुंह करके अल्लाह की रज़ा के लिए ज़ुहर की ४ रकात फ़र्ज़ (या ४/२ रकात सुन्नत) नमाज़ की नीयत करता/करती हूँ।'"
        )
        WaqtType.ASR -> PrayerWaqtGuideInfo(
            waqt = WaqtType.ASR,
            rakatParts = listOf(
                RakatPart(4, "৪ সুন্নত", "4 Sunnah", "४ सुन्नत", isFardOrWajib = false),
                RakatPart(4, "৪ ফরয", "4 Fard", "४ फ़र्ज़", isFardOrWajib = true)
            ),
            totalRakats = 8,
            noteBn = "আসরের পূর্বে ৪ রাকাত সুন্নতে গাইরে মুয়াক্কাদাহ (পড়লে বড় সওয়াব) এবং ৪ রাকাত ফরয নীরবে পড়তে হয়। ফরযের ৩য় ও ৪র্থ রাকাতে শুধু সূরা ফাতিহা পড়ুন। আসরের পর মাগরিবের আগে নফল নামাজ মাকরূহ।",
            noteEn = "Asr has 4 optional Sunnah (Ghair Mu'akkadah) before the 4 Fard, all recited silently. In the 3rd and 4th Fard rakats, recite Al-Fatiha only. Avoid Nafl after Asr until Maghrib.",
            noteHi = "अस्र में ४ रकात सुन्नत (ग़ैर मुअक्कदा) और फिर ४ रकात फ़र्ज़ खामोशी से पढ़ी जाती हैं। फ़र्ज़ की तीसरी और चौथी रकात में केवल सूरह फ़ातिहा पढ़ें। अस्र के बाद मग़रिब से पहले नफ़्ल न पढ़ें।",
            niyyahExampleBn = "উদাহরণ: 'আমি কিবলামুখী হয়ে আল্লাহর সন্তুষ্টির জন্য আসরের ৪ রাকাত ফরয (বা ৪ রাকাত সুন্নত) নামাজের নিয়ত করছি।'",
            niyyahExampleEn = "Example: 'I intend in my heart to pray 4 rakats Fard (or 4 rakats Sunnah) of Asr prayer facing the Qibla for the sake of Allah.'",
            niyyahExampleHi = "उदाहरण: 'मैं क़िबले की ओर मुंह करके अल्लाह की रज़ा के लिए अस्र की ४ रकात फ़र्ज़ (या ४ रकात सुन्नत) नमाज़ की नीयत करता/करती हूँ।'"
        )
        WaqtType.MAGHRIB -> PrayerWaqtGuideInfo(
            waqt = WaqtType.MAGHRIB,
            rakatParts = listOf(
                RakatPart(3, "৩ ফরয", "3 Fard", "३ फ़र्ज़", isFardOrWajib = true),
                RakatPart(2, "২ সুন্নত", "2 Sunnah", "२ सुन्नत", isFardOrWajib = false),
                RakatPart(2, "২ নফল", "2 Nafl", "२ नफ़्ल", isFardOrWajib = false)
            ),
            totalRakats = 7,
            noteBn = "মাগরিবের ৩ রাকাত ফরয সূর্যাস্তের পরপরই পড়া উত্তম। প্রথম ২ রাকাতে (জামাতে উচ্চস্বরে) সূরা ফাতিহা ও অন্য সূরা পড়া হয়; ২য় রাকাতের পর মধ্যম বৈঠকে শুধু তাশাহহুদ পড়ে দাঁড়াতে হয়; ৩য় রাকাতে শুধু সূরা ফাতিহা পড়তে হয়।",
            noteEn = "Pray Maghrib's 3 Fard promptly after sunset. First 2 rakats include Al-Fatiha + a surah (aloud in congregation); sit after the 2nd rakat for Tashahhud only; 3rd Fard rakat has Al-Fatiha only.",
            noteHi = "मग़रिब की ३ रकात फ़र्ज़ सूर्यास्त के तुरंत बाद पढ़ें। पहली २ रकात में सूरह फ़ातिहा + एक सूरह (जमात में ज़ोर से); दूसरी रकात के बाद केवल तशह्हुद पढ़कर उठें; तीसरी फ़र्ज़ रकात में केवल सूरह फ़ातिहा पढ़ें।",
            niyyahExampleBn = "উদাহরণ: 'আমি কিবলামুখী হয়ে আল্লাহর সন্তুষ্টির জন্য মাগরিবের ৩ রাকাত ফরয (বা ২ রাকাত সুন্নত) নামাজের নিয়ত করছি।'",
            niyyahExampleEn = "Example: 'I intend in my heart to pray 3 rakats Fard (or 2 rakats Sunnah) of Maghrib prayer facing the Qibla for the sake of Allah.'",
            niyyahExampleHi = "उदाहरण: 'मैं क़िबले की ओर मुंह करके अल्लाह की रज़ा के लिए मग़रिब की ३ रकात फ़र्ज़ (या २ रकात सुन्नत) नमाज़ की नीयत करता/करती हूँ।'"
        )
        WaqtType.ISHA -> PrayerWaqtGuideInfo(
            waqt = WaqtType.ISHA,
            rakatParts = listOf(
                RakatPart(4, "৪ সুন্নত", "4 Sunnah", "४ सुन्नत", isFardOrWajib = false),
                RakatPart(4, "৪ ফরয", "4 Fard", "४ फ़र्ज़", isFardOrWajib = true),
                RakatPart(2, "২ সুন্নত", "2 Sunnah", "२ सुन्नत", isFardOrWajib = false),
                RakatPart(2, "২ নফল", "2 Nafl", "२ नफ़्ल", isFardOrWajib = false),
                RakatPart(3, "৩ বিতর", "3 Witr", "३ वित्र", isFardOrWajib = true)
            ),
            totalRakats = 15,
            noteBn = "এশায় ৪ ফরয (প্রথম ২ রাকাত জামাতে উচ্চস্বরে, ৩য় ও ৪র্থ রাকাতে শুধু ফাতিহা), ২ সুন্নত, ২ নফল এবং শেষে ৩ রাকাত ওয়াজিব বিতর নামাজ রয়েছে। বিতরের ৩য় রাকাতে সূরা ফাতিহা ও অন্য সূরার পর 'আল্লাহু আকবার' বলে হাত তুলে আবার বেঁধে দোয়া কুনূত পড়তে হয়।",
            noteEn = "Isha includes 4 optional Sunnah, 4 Fard (first 2 aloud in congregation; 3rd & 4th Al-Fatiha only), 2 Sunnah, 2 Nafl, and 3 Wajib Witr at the end. In Witr's 3rd rakat, after Al-Fatiha + a surah, say 'Allahu Akbar' raising hands, fold them again, and recite Dua Qunut before Ruku.",
            noteHi = "इशा में ४ सुन्नत, ४ फ़र्ज़ (पहली २ जमात में ज़ोर से; तीसरी व चौथी में केवल फ़ातिहा), २ सुन्नत, २ नफ़्ल और अंत में ३ रकात वाजिब वित्र हैं। वित्र की तीसरी रकात में सूरह फ़ातिहा व सूरह के बाद 'अल्लाहु अकबर' कहकर हाथ उठाकर बांधें और दुआ क़ुनूत पढ़ें।",
            niyyahExampleBn = "উদাহরণ: 'আমি কিবলামুখী হয়ে আল্লাহর সন্তুষ্টির জন্য এশার ৪ রাকাত ফরয (বা ৩ রাকাত ওয়াজিব বিতর) নামাজের নিয়ত করছি।'",
            niyyahExampleEn = "Example: 'I intend in my heart to pray 4 rakats Fard (or 3 rakats Wajib Witr) of Isha prayer facing the Qibla for the sake of Allah.'",
            niyyahExampleHi = "उदाहरण: 'मैं क़िबले की ओर मुंह करके अल्लाह की रज़ा के लिए इशा की ४ रकात फ़र्ज़ (या ३ रकात वाजिब वित्र) नमाज़ की नीयत करता/करती हूँ।'"
        )
    }

    /**
     * 10 numbered beginner lesson steps covering every rakat from Takbir to Salam.
     */
    val lessonSteps: List<PrayerLessonStep> = listOf(
        PrayerLessonStep(
            number = 1,
            id = "step_1_takbir",
            titleBn = "তাকবীরে তাহরীমা (হাত তুলে নামাজ শুরু)",
            titleEn = "Takbir-e-Tahrima (Opening Takbir)",
            titleHi = "तकबीर-ए-तहरीमा (हाथ उठाकर नमाज़ शुरू)",
            bodyBn = "কিবলামুখী হয়ে সোজা দাঁড়ান, দৃষ্টি সিজদার স্থানে রাখুন। দুই হাত উঠিয়ে 'আল্লাহু আকবার' (اللَّهُ أَكْبَرُ) বলে নামাজ শুরু করুন এবং হাত বেঁধে নিন।",
            bodyEn = "Stand straight facing the Qibla with your gaze toward the spot of Sujud. Raise your hands, say 'Allahu Akbar', and fold your hands calmly.",
            bodyHi = "क़िबले की ओर सीधे खड़े हों और नज़र सजदे की जगह रखें। दोनों हाथ उठाकर 'अल्लाहु अकबर' कहें और हाथ बांध लें।",
            postureManNoteBn = "পুরুষ: দুই হাত কানের লতি বরাবর তুলুন (তালু কিবলামুখী), তারপর নাভির নিচে ডান হাত বাম হাতের উপর বাঁধুন।",
            postureManNoteEn = "Men: Raise hands up to the earlobes with palms facing Qibla, then fold the right hand over the left below the navel.",
            postureManNoteHi = "पुरुष: दोनों हाथ कानों की लौ तक उठाएं (हथेलियां क़िबले की ओर), फिर नाभि के नीचे दाहिना हाथ बाएं पर बांधें।",
            postureWomanNoteBn = "মহিলা: দুই হাত কাঁধ বরাবর তুলুন (হাত ওড়নার ভেতরে থাকবে), তারপর বুকের উপর ডান হাতের তালু বাম হাতের পিঠের উপর রাখুন।",
            postureWomanNoteEn = "Women: Raise hands to shoulder level (covered modestly), then place the right palm gently over the back of the left hand on the chest.",
            postureWomanNoteHi = "महिला: दोनों हाथ कंधों तक उठाएं, फिर सीने पर दाहिनी हथेली बाएं हाथ के ऊपर रखें।",
            postureImage = PrayerPostureImage.TAKBIR
        ),
        PrayerLessonStep(
            number = 2,
            id = "step_2_sana",
            titleBn = "কিয়ামে দাঁড়িয়ে সানা পড়া",
            titleEn = "Recite Sana (Opening Praise) in Qiyam",
            titleHi = "क़ियाम में खड़े होकर सना पढ़ना",
            bodyBn = "হাত বাঁধা অবস্থায় মনে মনে (নীরবে) সানা ('সুবহানাকাল্লাহুম্মা...') পড়ুন। এরপর 'আউযুবিল্লাহি মিনাশ শাইতানির রাজীম' ও 'বিসমিল্লাহির রাহমানির রাহীম' পড়ুন।",
            bodyEn = "While standing calmly with hands folded, silently recite Sana ('Subhanakallahumma...'), followed by Ta'awwudh ('A'udhu billahi...') and 'Bismillahir-Rahmanir-Rahim'.",
            bodyHi = "हाथ बांधकर खामोशी से सना ('सुबहानकल्लाहुम्मा...') पढ़ें। इसके बाद 'अऊज़ु बिल्लाहि...' और 'बिस्मिल्लाहिर्रहमानिर्रहीम' पढ़ें।",
            postureManNoteBn = "পুরুষ: দুই পায়ের মাঝে প্রায় চার আঙুল ফাঁক রেখে সোজা দাঁড়ান ও ডান হাতের কনিষ্ঠা-বৃদ্ধাঙ্গুলি দিয়ে বাম কব্জি ধরুন।",
            postureManNoteEn = "Men: Stand comfortably with feet about four fingers apart and right hand clasping the left wrist below the navel.",
            postureManNoteHi = "पुरुष: दोनों पैरों के बीच लगभग चार उंगलियों का फ़ासला रखें और नाभि के नीचे हाथ बांधें।",
            postureWomanNoteBn = "মহিলা: দুই পা কাছাকাছি রেখে ও বুকের উপর হাত রেখে শান্তভাবে দাঁড়ান।",
            postureWomanNoteEn = "Women: Stand calmly with feet close together and hands resting gently on the chest.",
            postureWomanNoteHi = "महिला: दोनों पैर पास रखकर और सीने पर हाथ रखकर शांत खड़े रहें।",
            postureImage = PrayerPostureImage.QIYAM
        ),
        PrayerLessonStep(
            number = 3,
            id = "step_3_qiraat",
            titleBn = "সূরা ফাতিহা ও একটি ছোট সূরা পড়া",
            titleEn = "Recite Surah Al-Fatiha + a Short Surah",
            titleHi = "सूरह फ़ातिहा और एक छोटी सूरह पढ़ना",
            bodyBn = "পূর্ণ সূরা আল-ফাতিহা (৭ আয়াত) ধীরে ধীরে পড়ুন এবং শেষে নীরবে 'আমীন' বলুন। এরপর কুরআনের যেকোনো একটি ছোট সূরা (যেমন সূরা আল-ইখলাস) পড়ুন।",
            bodyEn = "Recite Surah Al-Fatiha (all 7 ayahs) calmly and say 'Ameen' silently at the end. Then recite any short surah from the Quran, such as Surah Al-Ikhlas.",
            bodyHi = "पूरी सूरह अल-फ़ातिहा (७ आयतें) आराम से पढ़ें और अंत में धीरे से 'आमीन' कहें। फिर कोई छोटी सूरह (जैसे सूरह अल-इख़लास) पढ़ें।",
            postureManNoteBn = "পুরুষ: একাকী ফজর, মাগরিব ও এশার প্রথম ২ রাকাতে অনুচ্চ বা মধ্যম স্বরে এবং যোহর-আসরে নীরবে পড়ুন।",
            postureManNoteEn = "Men: When praying alone, recite softly; in congregation, listen silently when the Imam recites aloud.",
            postureManNoteHi = "पुरुष: अकेले पढ़ते समय धीरे पढ़ें; जमात में इमाम के पीछे खामोशी से सुनें।",
            postureWomanNoteBn = "মহিলা: সব ওয়াক্তের কিরাত নীরবে (নিজে শুনতে পাওয়ার মতো স্বরে) পড়ুন।",
            postureWomanNoteEn = "Women: Recite softly (audible to yourself) in all prayers.",
            postureWomanNoteHi = "महिला: सभी नमाज़ों में क़िरात धीरे (केवल अपने सुनने लायक़) पढ़ें।",
            postureImage = PrayerPostureImage.QIYAM
        ),
        PrayerLessonStep(
            number = 4,
            id = "step_4_ruku",
            titleBn = "রুকু (হাঁটুতে হাত রেখে ঝুঁকে পড়া)",
            titleEn = "Ruku (Bowing with Calmness)",
            titleHi = "रुकू (घुटनों पर हाथ रखकर झुकना)",
            bodyBn = "'আল্লাহু আকবার' বলে রুকুতে যান। শান্ত হয়ে কমপক্ষে ৩ বার 'সুবহানা রাব্বিয়াল আযীম' (سُبْحَانَ رَبِّيَ الْعَظِيمِ) পড়ুন।",
            bodyEn = "Say 'Allahu Akbar' and bow into Ruku. Pause calmly and recite 'Subhana Rabbiyal-Azim' at least 3 times.",
            bodyHi = "'अल्लाहु अकबर' कहकर रुकू में जाएं। इत्मीनान से कम से कम ३ बार 'सुबहाना रब्बियल अज़ीम' पढ़ें।",
            postureManNoteBn = "পুরুষ: পিঠ ও মাথা একদম সমান্তরাল সোজা রাখুন, আঙুল ফাঁক করে দুই হাঁটু শক্ত করে ধরুন এবং বাহু শরীর থেকে আলাদা রাখুন।",
            postureManNoteEn = "Men: Keep back and head flat and level, grip the knees firmly with spread fingers, and keep elbows away from the sides.",
            postureManNoteHi = "पुरुष: पीठ और सिर बिल्कुल सीधा रखें, उंगलियां फैलाकर घुटने पकड़ें और बांहें शरीर से अलग रखें।",
            postureWomanNoteBn = "মহিলা: শুধু হাঁটুতে হাত পৌঁছানো পর্যন্ত সামান্য ঝুঁকুন, আঙুল মিলিয়ে হাঁটুতে রাখুন এবং কনুই পাঁজরের সাথে লাগিয়ে রাখুন।",
            postureWomanNoteEn = "Women: Bend slightly just until hands reach the knees, keep fingers together on knees, and keep arms close to the body.",
            postureWomanNoteHi = "महिला: केवल घुटनों तक हाथ पहुंचने भर थोड़ा झुकें, उंगलियां मिलाकर रखें और बांहें शरीर से सटाकर रखें।",
            postureImage = PrayerPostureImage.RUKU
        ),
        PrayerLessonStep(
            number = 5,
            id = "step_5_qawmah",
            titleBn = "ক্বাওমাহ (রুকু থেকে সোজা হয়ে দাঁড়ানো)",
            titleEn = "Qawmah (Rising Upright from Ruku)",
            titleHi = "क़ौमा (रुकू से सीधे खड़े होना)",
            bodyBn = "'সামিআল্লাহু লিমান হামিদাহ' বলতে বলতে রুকু থেকে সোজা হয়ে দাঁড়ান। দুই হাত স্বাভাবিক ছেড়ে দিয়ে শান্তভাবে দাঁড়িয়ে বলুন: 'রাব্বানা ওয়া লাকাল হামদ'।",
            bodyEn = "Rise fully upright while saying 'Sami'Allahu liman hamidah'. Stand still for a moment with arms relaxed at your sides and say 'Rabbana wa lakal-hamd'.",
            bodyHi = "'समिअल्लाहु लिमन हमिदह' कहते हुए सीधे खड़े हो जाएं। हाथ सहज छोड़कर रुकें और 'रब्बना व लकल हम्द' कहें।",
            postureManNoteBn = "পুরুষ: একদম সোজা দাঁড়িয়ে এক মুহূর্ত স্থির হোন — তাড়াহুড়ো করে সরাসরি সিজদায় যাবেন না।",
            postureManNoteEn = "Men: Stand completely straight and pause briefly before moving down to Sujud.",
            postureManNoteHi = "पुरुष: बिल्कुल सीधे खड़े होकर क्षण भर ठहरें — जल्दी में तुरंत सजदे में न जाएं।",
            postureWomanNoteBn = "মহিলা: সোজা দাঁড়িয়ে দুই হাত স্বাভাবিক পাশে ছেড়ে দিয়ে শান্তভাবে এক মুহূর্ত স্থির হোন।",
            postureWomanNoteEn = "Women: Stand upright with arms relaxed at your sides and pause briefly before Sujud.",
            postureWomanNoteHi = "महिला: सीधे खड़े होकर हाथ सहज छोड़ें और क्षण भर ठहरें।",
            postureImage = PrayerPostureImage.QAWMAH
        ),
        PrayerLessonStep(
            number = 6,
            id = "step_6_sujud",
            titleBn = "প্রথম সিজদা (জমিনে লুটিয়ে পড়া)",
            titleEn = "First Sujud (Prostration)",
            titleHi = "पहला सजदा",
            bodyBn = "'আল্লাহু আকবার' বলে প্রথমে হাঁটু, তারপর হাত, তারপর নাক ও কপাল জমিনে রাখুন। শান্ত হয়ে কমপক্ষে ৩ বার 'সুবহানা রাব্বিয়াল আ'লা' (سُبْحَانَ رَبِّيَ الْأَعْلَى) পড়ুন।",
            bodyEn = "Say 'Allahu Akbar' and go down: knees first, then palms, then nose and forehead on the ground. Pause calmly and recite 'Subhana Rabbiyal-A'la' at least 3 times.",
            bodyHi = "'अल्लाहु अकबर' कहकर पहले घुटने, फिर हथेलियां, फिर नाक व माथा ज़मीन पर रखें। कम से कम ३ बार 'सुबहाना रब्बियल आला' पढ़ें।",
            postureManNoteBn = "পুরুষ: কপাল ও নাক উভয়ই জমিনে লাগান, পেট উরু থেকে এবং কনুই মাটি ও পাঁজর থেকে উপরে রাখুন; পায়ের আঙুল কিবলামুখী রাখুন।",
            postureManNoteEn = "Men: Keep both forehead and nose grounded, keep stomach off thighs and elbows raised off the floor, with toes pointing toward Qibla.",
            postureManNoteHi = "पुरुष: माथा और नाक दोनों ज़मीन पर टिकें, पेट जांघों से और कोहनियां ज़मीन से ऊपर रखें; पैरों की उंगलियां क़िबले की ओर हों।",
            postureWomanNoteBn = "মহিলা: শরীর গুটিয়ে নিচু হয়ে সিজদা করুন — পেট উরুর সাথে, বাহু পাঁজরের সাথে এবং কনুই জমিনের সাথে লাগিয়ে রাখুন।",
            postureWomanNoteEn = "Women: Prostrate low and compact — keep torso close to thighs, arms tucked close to sides, and forearms resting on the ground.",
            postureWomanNoteHi = "महिला: शरीर समेटकर नीचा सजदा करें — पेट जांघों से, बांहें पसलियों से और कोहनियां ज़मीन से मिलाकर रखें।",
            postureImage = PrayerPostureImage.SUJUD
        ),
        PrayerLessonStep(
            number = 7,
            id = "step_7_jalsa_sujud2",
            titleBn = "জালসা (মাঝে বসা) ও দ্বিতীয় সিজদা",
            titleEn = "Jalsa (Sitting Between Sujud) & Second Sujud",
            titleHi = "जलसा (बीच में बैठना) और दूसरा सजदा",
            bodyBn = "'আল্লাহু আকবার' বলে শান্ত হয়ে বসুন, হাত উরুর উপর রেখে 'রাব্বিগফির লী, রাব্বিগফির লী' পড়ুন। এরপর আবার 'আল্লাহু আকবার' বলে দ্বিতীয় সিজদা করুন এবং ৩ বার 'সুবহানা রাব্বিয়াল আ'লা' পড়ুন। এখানে প্রথম রাকাত শেষ।",
            bodyEn = "Say 'Allahu Akbar' and sit upright calmly with hands on thighs, saying 'Rabbighfir li, Rabbighfir li'. Then say 'Allahu Akbar' and perform the second Sujud reciting 'Subhana Rabbiyal-A'la' 3 times. This completes the 1st rakat.",
            bodyHi = "'अल्लाहु अकबर' कहकर शांत बैठें, हाथ जांघों पर रखकर 'रब्बिग़फ़िर ली, रब्बिग़फ़िर ली' कहें। फिर 'अल्लाहु अकबर' कहकर दूसरा सजदा करें और ३ बार 'सुबहाना रब्बियल आला' पढ़ें। पहली रकात पूरी हुई।",
            postureManNoteBn = "পুরুষ: বাম পা বিছিয়ে তার উপর বসুন এবং ডান পা খাড়া রেখে আঙুলগুলো কিবলামুখী রাখুন।",
            postureManNoteEn = "Men: Sit on your flat left foot while keeping the right foot upright with toes pointing toward Qibla.",
            postureManNoteHi = "पुरुष: बायां पैर बिछाकर उस पर बैठें और दाहिना पैर खड़ा रखकर उंगलियां क़िबले की ओर रखें।",
            postureWomanNoteBn = "মহিলা: নিতম্বের উপর বসে দুই পা ডান দিকে বের করে রাখুন ও দুই হাত উরুর উপর রাখুন।",
            postureWomanNoteEn = "Women: Sit on the floor with both legs folded comfortably to the right side and hands resting on the thighs.",
            postureWomanNoteHi = "महिला: ज़मीन पर बैठकर दोनों पैर दाईं ओर निकाल लें और हाथ जांघों पर रखें।",
            postureImage = PrayerPostureImage.JALSA
        ),
        PrayerLessonStep(
            number = 8,
            id = "step_8_second_rakat",
            titleBn = "দ্বিতীয় রাকাত ও মধ্যম বৈঠক (ক্বাদাহ উলা)",
            titleEn = "Second Rakat & Middle Sitting",
            titleHi = "दूसरी रकात और दरमियानी बैठक",
            bodyBn = "'আল্লাহু আকবার' বলে সোজা দাঁড়ান এবং হাত বাঁধুন। এবার সানা ছাড়াই 'বিসমিল্লাহ' + সূরা ফাতিহা + একটি ছোট সূরা পড়ুন; এরপর প্রথম রাকাতের মতো রুকু, ক্বাওমাহ ও দুই সিজদা করুন। ২ রাকাত শেষে বসে তাশাহহুদ পড়ুন। ৩ বা ৪ রাকাত নামাজ হলে তাশাহহুদ পড়েই 'আল্লাহু আকবার' বলে ৩য় রাকাতের জন্য দাঁড়িয়ে যান।",
            bodyEn = "Say 'Allahu Akbar' and rise to stand. Without repeating Sana, recite Bismillah + Al-Fatiha + a short surah, then perform Ruku, Qawmah, and two Sujud as before. Sit after the 2nd rakat for Tashahhud. For 3- or 4-rakat prayers, rise immediately after Tashahhud saying 'Allahu Akbar'.",
            bodyHi = "'अल्लाहु अकबर' कहकर खड़े हो जाएं। सना के बिना बिस्मिल्लाह + सूरह फ़ातिहा + एक छोटी सूरह पढ़ें, फिर रुकू, क़ौमा और दो सजदे करें। २ रकात के बाद बैठकर तशह्हुद पढ़ें। ३ या ४ रकात की नमाज़ हो तो तशह्हुद के बाद 'अल्लाहु अकबर' कहकर तीसरी रकात के लिए उठ जाएं।",
            postureManNoteBn = "পুরুষ: সিজদা থেকে দাঁড়ানোর সময় প্রথমে মাথা, তারপর হাত এবং সবশেষে হাঁটু তুলে সোজা দাঁড়ান।",
            postureManNoteEn = "Men: Rise smoothly from Sujud — forehead, then hands, then knees — back to Qiyam.",
            postureManNoteHi = "पुरुष: सजदे से उठते समय पहले सिर, फिर हाथ और अंत में घुटने उठाकर खड़े हों।",
            postureWomanNoteBn = "মহিলা: ২য় রাকাত ও পরবর্তী রাকাতে শান্তভাবে বুকের উপর হাত বেঁধে কিরাত পড়ুন।",
            postureWomanNoteEn = "Women: Stand calmly with hands placed on the chest for the 2nd and subsequent rakats.",
            postureWomanNoteHi = "महिला: दूसरी व अगली रकातों में सीने पर हाथ बांधकर शांति से क़िरात पढ़ें।",
            postureImage = PrayerPostureImage.QIYAM
        ),
        PrayerLessonStep(
            number = 9,
            id = "step_9_final_sitting",
            titleBn = "শেষ বৈঠক (তাশাহহুদ, দরূদ শরীফ ও দোয়া মাসূরা)",
            titleEn = "Final Sitting (Tashahhud, Darud & Dua)",
            titleHi = "आख़िरी बैठक (तशह्हुद, दरूद और दुआ)",
            bodyBn = "নামাজের শেষ রাকাতের দ্বিতীয় সিজদার পর বসে পড়ুন। পূর্ণ তাশাহহুদ পড়ুন ('আশহাদু আল্লা ইলাহা'-তে ডান হাতের শাহাদাত আঙুল উঁচু করে 'ইল্লাল্লাহ'-তে নামিয়ে নিন)। এরপর পূর্ণ দরূদ-এ-ইব্রাহীম এবং সালামের আগের দোয়া (দোয়া মাসূরা) পড়ুন।",
            bodyEn = "After the second Sujud of the final rakat, sit calmly. Recite complete Tashahhud (raising your right index finger at 'Ash-hadu an la ilaha' and lowering it at 'illallah'), followed by full Darud-e-Ibrahim and the Dua before Salam.",
            bodyHi = "आख़िरी रकात के दूसरे सजदे के बाद बैठ जाएं। पूरा तशह्हुद पढ़ें ('अशहदु अल्ला इलाहा' पर दाईं तर्जनी उंगली उठाएं और 'इल्लल्लाह' पर नीचे करें), फिर पूरा दरूद-ए-इब्राहीम और सलाम से पहले की दुआ पढ़ें।",
            postureManNoteBn = "পুরুষ: বাম পায়ের উপর বসুন, ডান পা খাড়া রাখুন এবং দৃষ্টি কোলের দিকে রাখুন।",
            postureManNoteEn = "Men: Sit on your left foot with right foot upright, keeping your gaze toward your lap.",
            postureManNoteHi = "पुरुष: बाएं पैर पर बैठें, दाहिना पैर खड़ा रखें और नज़र गोद की ओर रखें।",
            postureWomanNoteBn = "মহিলা: দুই পা ডান দিকে বের করে শান্তভাবে বসে তাশাহহুদ, দরূদ ও দোয়া পড়ুন।",
            postureWomanNoteEn = "Women: Sit calmly with both legs folded to the right while reciting Tashahhud, Darud, and Dua.",
            postureWomanNoteHi = "महिला: दोनों पैर दाईं ओर निकालकर शांत बैठें और तशह्हुद, दरूद व दुआ पढ़ें।",
            postureImage = PrayerPostureImage.TASHAHHUD
        ),
        PrayerLessonStep(
            number = 10,
            id = "step_10_salam",
            titleBn = "দুই দিকে সালাম ফিরিয়ে নামাজ শেষ করা",
            titleEn = "Salam to Both Sides (Ending the Prayer)",
            titleHi = "दोनों तरफ़ सलाम फेरकर नमाज़ पूरी करना",
            bodyBn = "প্রথমে ডান কাঁধের দিকে মুখ ফিরিয়ে বলুন: 'আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ'। এরপর বাম কাঁধের দিকে মুখ ফিরিয়ে আবার বলুন: 'আসসালামু আলাইকুম ওয়া রাহমাতুল্লাহ'। আলহামদুলিল্লাহ — আপনার নামাজ সম্পন্ন হয়েছে!",
            bodyEn = "Turn your face to the right shoulder and say 'Assalamu 'alaikum wa rahmatullah'. Then turn your face to the left shoulder and say 'Assalamu 'alaikum wa rahmatullah'. Alhamdulillah — your prayer is complete!",
            bodyHi = "पहले दाहिने कंधे की ओर मुंह फेरकर कहें 'अस्सलामु अलैकुम व रहमतुल्लाह', फिर बाएं कंधे की ओर मुंह फेरकर कहें 'अस्सलामु अलैकुम व रहमतुल्लाह'। अल्हम्दुलिल्लाह — आपकी नमाज़ पूरी हुई!",
            postureManNoteBn = "পুরুষ: সালাম ফিরানোর সময় ডান ও বাম কাঁধের দিকে তাকান এবং ফেরেশতা ও মুসল্লিদের প্রতি শান্তির নিয়ত করুন।",
            postureManNoteEn = "Men: Look toward each shoulder while giving Salam, intending peace upon the angels and fellow worshippers.",
            postureManNoteHi = "पुरुष: सलाम फेरते समय कंधों की ओर देखें और फ़रिश्तों व नमाज़ियों पर सलामती की नीयत रखें।",
            postureWomanNoteBn = "মহিলা: বসা অবস্থায় শান্তভাবে ডান ও বাম দিকে সালাম ফিরিয়ে নামাজ শেষ করুন।",
            postureWomanNoteEn = "Women: Remain seated calmly as you turn right and left to complete Salam.",
            postureWomanNoteHi = "महिला: बैठे हुए शांति से दाईं व बाईं ओर सलाम फेरकर नमाज़ पूरी करें।",
            postureImage = PrayerPostureImage.TASHAHHUD
        )
    )

    /**
     * All verified prayer recitations (Arabic + Latin transliteration + Bn/En/Hi meanings).
     * Dua Qunut is marked `onlyInIsha = true` so it appears ONLY in the Isha/Witr guide.
     */
    val allRecitations: List<PrayerRecitationItem> = listOf(
        PrayerRecitationItem(
            id = "sana",
            titleBn = "সানা (নামাজ শুরুর প্রশংসা)",
            titleEn = "Sana (Opening Supplication)",
            titleHi = "सना (नमाज़ शुरू करने की दुआ)",
            whenRecitedBn = "১ম রাকাতে তাকবীরে তাহরীমার পর",
            whenRecitedEn = "After opening Takbir in 1st rakat",
            whenRecitedHi = "पहली रकात में तकबीर के बाद",
            arabic = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ، وَتَبَارَكَ اسْمُكَ، وَتَعَالَى جَدُّكَ، وَلَا إِلَهَ غَيْرُكَ",
            transliteration = "Subhanakallahumma wa bihamdika, wa tabarakasmuka, wa ta'ala jadduka, wa la ilaha ghayruk.",
            meaningBn = "হে আল্লাহ! আপনি পবিত্র এবং আপনারই সমস্ত প্রশংসা; আপনার নাম বরকতময়, আপনার মহিমা অতি উচ্চ এবং আপনি ছাড়া কোনো সত্য উপাস্য নেই। (সহীহ মুসলিম ৩৯৯, আবু দাউদ ৭৭৫)",
            meaningEn = "Glory be to You, O Allah, and praise be to You; blessed is Your name, exalted is Your majesty, and there is no deity worthy of worship except You. (Sahih Muslim 399, Abu Dawud 775)",
            meaningHi = "ऐ अल्लाह! तू पाक है और सारी तारीफ़ तेरे ही लिए है, तेरा नाम बरकत वाला है, तेरी शान बहुत ऊँची है और तेरे सिवा कोई सच्चा माबूद नहीं। (सहीह मुस्लिम ३९९)"
        ),
        PrayerRecitationItem(
            id = "al_fatiha",
            titleBn = "সূরা আল-ফাতিহা (পূর্ণ ৭ আয়াত)",
            titleEn = "Surah Al-Fatiha (Complete 7 Ayahs)",
            titleHi = "सूरह अल-फ़ातिहा (पूरी ७ आयतें)",
            whenRecitedBn = "প্রত্যেক রাকাতে কিয়ামে দাঁড়িয়ে",
            whenRecitedEn = "Standing in every rakat",
            whenRecitedHi = "हर रकात में खड़े होकर",
            arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ ۝ الرَّحْمَٰنِ الرَّحِيمِ ۝ مَالِكِ يَوْمِ الدِّينِ ۝ إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ ۝ اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ ۝ صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ",
            transliteration = "Bismillahir-Rahmanir-Rahim. Al-hamdu lillahi Rabbil-'alamin. Ar-Rahmanir-Rahim. Maliki yawmid-din. Iyyaka na'budu wa iyyaka nasta'in. Ihdinas-siratal-mustaqim. Siratal-ladhina an'amta 'alayhim, ghayril-maghdubi 'alayhim wa lad-dallin. (Ameen)",
            meaningBn = "পরম করুণাময় অসীম দয়ালু আল্লাহর নামে। সমস্ত প্রশংসা জগতসমূহের প্রতিপালক আল্লাহর জন্য। তিনি পরম করুণাময়, অসীম দয়ালু। বিচার দিনের মালিক। আমরা কেবল আপনারই ইবাদত করি এবং কেবল আপনারই সাহায্য প্রার্থনা করি। আমাদের সরল পথ দেখান — তাদের পথ, যাদের প্রতি আপনি অনুগ্রহ করেছেন; তাদের পথ নয় যারা অভিশপ্ত এবং পথভ্রষ্ট। (আল-কুরআন ১:১-৭)",
            meaningEn = "In the name of Allah, the Entirely Merciful, the Especially Merciful. All praise is due to Allah, Lord of the worlds. The Entirely Merciful, the Especially Merciful. Sovereign of the Day of Recompense. It is You we worship and You we ask for help. Guide us to the straight path — the path of those upon whom You have bestowed favor, not of those who have earned anger or of those who are astray. (Al-Quran 1:1-7)",
            meaningHi = "अल्लाह के नाम से जो बड़ा मेहरबान, निहायत रहम वाला है। सब तारीफ़ अल्लाह के लिए है जो तमाम जहानों का पालनहार है। बड़ा मेहरबान, निहायत रहम वाला। बदले के दिन का मालिक। हम केवल तेरी ही इबादत करते हैं और तुझी से मदद मांगते हैं। हमें सीधे रास्ते पर चला — उन लोगों के रास्ते पर जिन पर तूने इनाम किया, न कि उन लोगों के जिन पर ग़ज़ब हुआ और न गुमराहों के। (अल-क़ुरआन १:१-७)"
        ),
        PrayerRecitationItem(
            id = "al_ikhlas",
            titleBn = "সূরা আল-ইখলাস (সংক্ষিপ্ত সূরা)",
            titleEn = "Surah Al-Ikhlas (Short Surah)",
            titleHi = "सूरह अल-इख़लास (छोटी सूरह)",
            whenRecitedBn = "১ম ও ২য় রাকাতে সূরা ফাতিহার পর",
            whenRecitedEn = "After Al-Fatiha in 1st & 2nd rakats",
            whenRecitedHi = "पहली व दूसरी रकात में सूरह फ़ातिहा के बाद",
            arabic = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ۝ قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ",
            transliteration = "Bismillahir-Rahmanir-Rahim. Qul Huwallahu Ahad. Allahus-Samad. Lam yalid wa lam yulad. Wa lam yakun lahu kufuwan ahad.",
            meaningBn = "বলুন, তিনিই আল্লাহ, একক। আল্লাহ অমুখাপেক্ষী। তিনি কাউকে জন্ম দেননি এবং কারও থেকে জন্ম নেননি। আর তাঁর সমতুল্য কেউ নেই। (আল-কুরআন ১১২:১-৪)",
            meaningEn = "Say, 'He is Allah, the One. Allah, the Eternal Refuge. He neither begets nor is born, nor is there to Him any equivalent.' (Al-Quran 112:1-4)",
            meaningHi = "कह दो कि वह अल्लाह एक है। अल्लाह बेनियाज़ है। न उसने किसी को जना और न वह किसी से जना गया। और कोई उसके बराबर नहीं। (अल-क़ुरआन ११२:१-४)"
        ),
        PrayerRecitationItem(
            id = "ruku_tasbih",
            titleBn = "রুকুর তাসবীহ (৩ বার)",
            titleEn = "Ruku Tasbih (3 times)",
            titleHi = "रुकू की तस्बीह (३ बार)",
            whenRecitedBn = "রুকু অবস্থায়",
            whenRecitedEn = "While bowing in Ruku",
            whenRecitedHi = "रुकू की हालत में",
            arabic = "سُبْحَانَ رَبِّيَ الْعَظِيمِ",
            transliteration = "Subhana Rabbiyal-'Azim (3x)",
            meaningBn = "মহান আমার প্রতিপালকের পবিত্রতা ঘোষণা করছি। (সহীহ মুসলিম ৭৭২)",
            meaningEn = "Glory be to my Lord, the Most Great. (Sahih Muslim 772)",
            meaningHi = "पाक है मेरा रब, जो सबसे महान है। (सहीह मुस्लिम ७७२)"
        ),
        PrayerRecitationItem(
            id = "qawmah_dua",
            titleBn = "ক্বাওমাহর দোয়া (রুকু থেকে দাঁড়ানোর সময়)",
            titleEn = "Qawmah Duas (Rising from Ruku)",
            titleHi = "क़ौमा की दुआएं (रुकू से उठते समय)",
            whenRecitedBn = "রুকু থেকে সোজা হয়ে দাঁড়ানোর সময়",
            whenRecitedEn = "While rising & standing upright from Ruku",
            whenRecitedHi = "रुकू से सीधे खड़े होते समय",
            arabic = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ ۝ رَبَّنَا وَلَكَ الْحَمْدُ",
            transliteration = "Sami'Allahu liman hamidah. Rabbana wa lakal-hamd.",
            meaningBn = "আল্লাহ তার কথা শোনেন যে তাঁর প্রশংসা করে। হে আমাদের প্রতিপালক! সমস্ত প্রশংসা আপনারই জন্য। (সহীহ বুখারী ৭৯৫)",
            meaningEn = "Allah hears the one who praises Him. Our Lord, to You belongs all praise. (Sahih al-Bukhari 795)",
            meaningHi = "अल्लाह ने उसकी सुन ली जिसने उसकी तारीफ़ की। ऐ हमारे रब! सारी तारीफ़ तेरे ही लिए है। (सहीह बुख़ारी ७९५)"
        ),
        PrayerRecitationItem(
            id = "sujud_tasbih",
            titleBn = "সিজদার তাসবীহ (৩ বার)",
            titleEn = "Sujud Tasbih (3 times)",
            titleHi = "सजदे की तस्बीह (३ बार)",
            whenRecitedBn = "উভয় সিজদা অবস্থায়",
            whenRecitedEn = "During both prostrations (Sujud)",
            whenRecitedHi = "दोनों सजदों के दौरान",
            arabic = "سُبْحَانَ رَبِّيَ الْأَعْلَى",
            transliteration = "Subhana Rabbiyal-A'la (3x)",
            meaningBn = "সর্বোচ্চ মহান আমার প্রতিপালকের পবিত্রতা ঘোষণা করছি। (সহীহ মুসলিম ৭৭২)",
            meaningEn = "Glory be to my Lord, the Most High. (Sahih Muslim 772)",
            meaningHi = "पाक है मेरा रब, जो सबसे बुलंद है। (सहीह मुस्लिम ७७२)"
        ),
        PrayerRecitationItem(
            id = "jalsa_dua",
            titleBn = "জালসার দোয়া (দুই সিজদার মাঝে)",
            titleEn = "Jalsa Dua (Between Two Sujud)",
            titleHi = "जलसा की दुआ (दो सजदों के बीच)",
            whenRecitedBn = "দুই সিজদার মাঝে বসে",
            whenRecitedEn = "Sitting briefly between the two Sujud",
            whenRecitedHi = "दो सजदों के बीच बैठकर",
            arabic = "رَبِّ اغْفِرْ لِي، رَبِّ اغْفِرْ لِي",
            transliteration = "Rabbighfir li, Rabbighfir li.",
            meaningBn = "হে আমার প্রতিপালক! আমাকে ক্ষমা করুন, হে আমার প্রতিপালক! আমাকে ক্ষমা করুন। (সুনানে আবু দাউদ ৮৭৪, নাসাঈ ১০৬৯)",
            meaningEn = "My Lord, forgive me. My Lord, forgive me. (Sunan Abi Dawud 874, An-Nasa'i 1069)",
            meaningHi = "ऐ मेरे रब! मुझे माफ़ फ़रमा, ऐ मेरे रब! मुझे माफ़ फ़रमा। (सुनन अबू दाऊद ८७४)"
        ),
        PrayerRecitationItem(
            id = "tashahhud",
            titleBn = "তাশাহহুদ (আত্তাহিয়্যাতু — পূর্ণ)",
            titleEn = "Tashahhud (At-Tahiyyat — Full)",
            titleHi = "तशह्हुद (अत्तहिय्यात — पूर्ण)",
            whenRecitedBn = "মধ্যম বৈঠক ও শেষ বৈঠকে বসে",
            whenRecitedEn = "During middle and final sitting",
            whenRecitedHi = "दरमियानी और आख़िरी बैठक में",
            arabic = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
            transliteration = "At-tahiyyatu lillahi was-salawatu wat-tayyibat. As-salamu 'alayka ayyuhan-Nabiyyu wa rahmatullahi wa barakatuh. As-salamu 'alayna wa 'ala 'ibadillahis-salihin. Ash-hadu an la ilaha illallahu wa ash-hadu anna Muhammadan 'abduhu wa rasuluh.",
            meaningBn = "সমস্ত মৌখিক, শারীরিক ও আর্থিক ইবাদত আল্লাহর জন্য। হে নবী! আপনার উপর শান্তি, আল্লাহর রহমত ও বরকত বর্ষিত হোক। শান্তি বর্ষিত হোক আমাদের উপর এবং আল্লাহর সৎকর্মশীল বান্দাদের উপর। আমি সাক্ষ্য দিচ্ছি যে, আল্লাহ ছাড়া কোনো সত্য উপাস্য নেই এবং আমি আরও সাক্ষ্য দিচ্ছি যে, মুহাম্মদ (সা.) তাঁর বান্দা ও রাসূল। (সহীহ বুখারী ৮৩১, সহীহ মুসলিম ৪০২)",
            meaningEn = "All compliments, prayers, and pure words are due to Allah. Peace be upon you, O Prophet, and the mercy of Allah and His blessings. Peace be upon us and upon the righteous servants of Allah. I bear witness that there is no deity worthy of worship except Allah, and I bear witness that Muhammad is His servant and Messenger. (Sahih al-Bukhari 831, Sahih Muslim 402)",
            meaningHi = "तमाम ज़बानी, बदनी और माली इबादतें अल्लाह के लिए हैं। ऐ नबी! आप पर सलामती, अल्लाह की रहमत और बरकतें हों। हम पर और अल्लाह के नेक बंदों पर सलामती हो। मैं गवाही देता/देती हूँ कि अल्लाह के सिवा कोई सच्चा माबूद नहीं और मुहम्मद (स.) उसके बंदे और रसूल हैं। (सहीह बुख़ारी ८३१)"
        ),
        PrayerRecitationItem(
            id = "darud_ibrahim",
            titleBn = "দরূদ-এ-ইব্রাহীম (পূর্ণ)",
            titleEn = "Darud-e-Ibrahim (Full)",
            titleHi = "दरूद-ए-इब्राहीम (पूर्ण)",
            whenRecitedBn = "শেষ বৈঠকে তাশাহহুদের পর",
            whenRecitedEn = "After Tashahhud in the final sitting",
            whenRecitedHi = "आख़िरी बैठक में तशह्हुद के बाद",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ ۝ اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ",
            transliteration = "Allahumma salli 'ala Muhammadin wa 'ala ali Muhammadin, kama sallayta 'ala Ibrahima wa 'ala ali Ibrahima, innaka Hamidun Majid. Allahumma barik 'ala Muhammadin wa 'ala ali Muhammadin, kama barakta 'ala Ibrahima wa 'ala ali Ibrahima, innaka Hamidun Majid.",
            meaningBn = "হে আল্লাহ! আপনি মুহাম্মদ (সা.) ও তাঁর পরিবারবর্গের উপর রহমত বর্ষণ করুন, যেভাবে আপনি ইব্রাহীম (আ.) ও তাঁর পরিবারবর্গের উপর রহমত বর্ষণ করেছেন; নিশ্চয় আপনি প্রশংসিত ও মহিমান্বিত। হে আল্লাহ! আপনি মুহাম্মদ (সা.) ও তাঁর পরিবারবর্গের উপর বরকত বর্ষণ করুন, যেভাবে আপনি ইব্রাহীম (আ.) ও তাঁর পরিবারবর্গের উপর বরকত বর্ষণ করেছেন; নিশ্চয় আপনি প্রশংসিত ও মহিমান্বিত। (সহীহ বুখারী ৩৩৭০)",
            meaningEn = "O Allah, send prayers upon Muhammad and upon the family of Muhammad, as You sent prayers upon Ibrahim and upon the family of Ibrahim; indeed You are Praiseworthy and Glorious. O Allah, bless Muhammad and the family of Muhammad, as You blessed Ibrahim and the family of Ibrahim; indeed You are Praiseworthy and Glorious. (Sahih al-Bukhari 3370)",
            meaningHi = "ऐ अल्लाह! मुहम्मद (स.) और उनकी आल पर रहमत नाज़िल फ़रमा, जैसे तूने इब्राहीम (अ.) और उनकी आल पर रहमत नाज़िल फ़रमाई; बेशक तू तारीफ़ के लायक़ और बुज़ुर्गी वाला है। ऐ अल्लाह! मुहम्मद (स.) और उनकी आल पर बरकत नाज़िल फ़रमा, जैसे तूने इब्राहीम (अ.) और उनकी आल पर बरकत नाज़िल फ़रमाई; बेशक तू तारीफ़ के लायक़ और बुज़ुर्गी वाला है। (सहीह बुख़ारी ३३७०)"
        ),
        PrayerRecitationItem(
            id = "dua_before_salam",
            titleBn = "সালামের আগের দোয়া (দোয়া মাসূরা)",
            titleEn = "Dua Before Salam (Dua Masura)",
            titleHi = "सलाम से पहले की दुआ (दुआ मासूरा)",
            whenRecitedBn = "শেষ বৈঠকে দরূদ-এ-ইব্রাহীমের পর",
            whenRecitedEn = "After Darud-e-Ibrahim, right before Salam",
            whenRecitedHi = "दरूद-ए-इब्राहीम के बाद, सलाम से पहले",
            arabic = "اللَّهُمَّ إِنِّي ظَلَمْتُ نَفْسِي ظُلْمًا كَثِيرًا، وَلَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ، فَاغْفِرْ لِي مَغْفِرَةً مِنْ عِنْدِكَ، وَارْحَمْنِي، إِنَّكَ أَنْتَ الْغَفُورُ الرَّحِيمُ",
            transliteration = "Allahumma inni zalamtu nafsi zulman kathiran, wa la yaghfirudh-dhunuba illa Anta, faghfir li maghfiratan min 'indika, warhamni, innaka Antal-Ghafurur-Rahim.",
            meaningBn = "হে আল্লাহ! আমি আমার নিজের উপর অনেক জুলুম করেছি, আর আপনি ছাড়া গুনাহ ক্ষমা করার কেউ নেই। অতএব আপনার পক্ষ থেকে আমাকে ক্ষমা করে দিন এবং আমার প্রতি দয়া করুন। নিশ্চয় আপনিই পরম ক্ষমাশীল, অসীম দয়ালু। (সহীহ বুখারী ৮৩৪, সহীহ মুসলিম ২৭০৫)",
            meaningEn = "O Allah, I have greatly wronged myself, and none forgives sins except You. So grant me forgiveness from Yourself and have mercy upon me; indeed You are the Most Forgiving, the Most Merciful. (Sahih al-Bukhari 834, Sahih Muslim 2705)",
            meaningHi = "ऐ अल्लाह! मैंने अपने ऊपर बहुत ज़ुल्म किया है और तेरे सिवा गुनाहों को कोई माफ़ नहीं कर सकता। अतः अपनी ओर से मुझे बख़्श दे और मुझ पर रहम फ़रमा। बेशक तू ही सबसे बड़ा माफ़ करने वाला और रहम करने वाला है। (सहीह बुख़ारी ८३४)"
        ),
        PrayerRecitationItem(
            id = "salam",
            titleBn = "সালাম (ডান ও বাম দিকে)",
            titleEn = "Salam (To Right & Left)",
            titleHi = "सलाम (दाईं और बाईं ओर)",
            whenRecitedBn = "নামাজ শেষ করার সময় উভয় দিকে",
            whenRecitedEn = "Turning right, then left to conclude prayer",
            whenRecitedHi = "नमाज़ पूरी करते समय दाईं व बाईं ओर",
            arabic = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
            transliteration = "Assalamu 'alaikum wa rahmatullah.",
            meaningBn = "আপনাদের উপর শান্তি ও আল্লাহর রহমত বর্ষিত হোক। (সহীহ মুসলিম ৫৮২)",
            meaningEn = "Peace and the mercy of Allah be upon you. (Sahih Muslim 582)",
            meaningHi = "आप पर सलामती और अल्लाह की रहमत हो। (सहीह मुस्लिम ५८२)"
        ),
        PrayerRecitationItem(
            id = "dua_qunut",
            titleBn = "দোয়া কুনূত (শুধু এশার বিতর নামাজে — পূর্ণ)",
            titleEn = "Dua Qunut (Isha Witr Prayer Only — Full)",
            titleHi = "दुआ क़ुनूत (केवल इशा की वित्र नमाज़ में — पूर्ण)",
            whenRecitedBn = "বিতরের ৩য় রাকাতে সূরার পর তাকবীর বলে হাত বেঁধে",
            whenRecitedEn = "In 3rd rakat of Witr, after surah & extra Takbir",
            whenRecitedHi = "वित्र की तीसरी रकात में सूरह और तकबीर के बाद",
            arabic = "اللَّهُمَّ إِنَّا نَسْتَعِينُكَ وَنَسْتَغْفِرُكَ وَنُؤْمِنُ بِكَ وَنَتَوَكَّلُ عَلَيْكَ، وَنُثْنِي عَلَيْكَ الْخَيْرَ، وَنَشْكُرُكَ وَلَا نَكْفُرُكَ، وَنَخْلَعُ وَنَتْرُكُ مَنْ يَفْجُرُكَ ۝ اللَّهُمَّ إِيَّاكَ نَعْبُدُ وَلَكَ نُصَلِّي وَنَسْجُدُ وَإِلَيْكَ نَسْعَى وَنَحْفِدُ، وَنَرْجُو رَحْمَتَكَ وَنَخْشَى عَذَابَكَ، إِنَّ عَذَابَكَ بِالْكُفَّارِ مُلْحِقٌ",
            transliteration = "Allahumma inna nasta'inuka wa nastaghfiruka wa nu'minu bika wa natawakkalu 'alayka, wa nuthni 'alaykal-khayr, wa nashkuruka wa la nakfuruka, wa nakhla'u wa natruku man yafjuruk. Allahumma iyyaka na'budu wa laka nusalli wa nasjudu wa ilayka nas'a wa nahfidu, wa narju rahmataka wa nakhsha 'adhabaka, inna 'adhabaka bil-kuffari mulhiq.",
            meaningBn = "হে আল্লাহ! আমরা আপনারই সাহায্য চাই, আপনারই কাছে ক্ষমা প্রার্থনা করি, আপনার প্রতি ঈমান আনি, আপনার উপর ভরসা করি এবং আপনার উত্তম প্রশংসা করি। আমরা আপনার কৃতজ্ঞতা আদায় করি, অকৃতজ্ঞ হই না এবং আপনার অবাধ্য ব্যক্তিদের সাথে সম্পর্ক ছিন্ন করি। হে আল্লাহ! আমরা কেবল আপনারই ইবাদত করি, আপনারই জন্য নামাজ পড়ি ও সিজদা করি, আপনারই দিকে ধাবিত হই ও প্রস্তুত থাকি। আমরা আপনার রহমতের আশা করি এবং আপনার শাস্তিকে ভয় করি। নিশ্চয় আপনার শাস্তি অবিশ্বাসীদের কাছে পৌঁছাবে। (মুসান্নাফ ইবনে আবী শাইবাহ ৬৯৬৫, সুনানে কুবরা বায়হাকী ২/২১০)",
            meaningEn = "O Allah, we seek Your help, ask Your forgiveness, believe in You, rely upon You, praise You with all good, thank You and are not ungrateful to You, and we forsake and leave whoever disobeys You. O Allah, You alone we worship, to You we pray and prostrate, toward You we strive and hasten; we hope for Your mercy and fear Your punishment — surely Your punishment overtakes the disbelievers. (Musannaf Ibn Abi Shaybah 6965, Al-Bayhaqi 2/210)",
            meaningHi = "ऐ अल्लाह! हम तुझी से मदद मांगते हैं, तुझी से माफ़ी चाहते हैं, तुझ पर ईमान लाते हैं, तुझ पर भरोसा करते हैं और तेरी बेहतरीन तारीफ़ करते हैं। हम तेरा शुक्र अदा करते हैं, नाशुक्री नहीं करते और तेरी नाफ़रमानी करने वाले को छोड़ देते हैं। ऐ अल्लाह! हम तेरी ही इबादत करते हैं, तेरे ही लिए नमाज़ व सजदा करते हैं, तेरी ओर दौड़ते और हाज़िर रहते हैं; तेरी रहमत की उम्मीद रखते हैं और तेरे अज़ाब से डरते हैं — बेशक तेरा अज़ाब काफ़िरों को पहुंचने वाला है।",
            onlyInIsha = true
        )
    )

    /**
     * Returns verified recitations applicable to [waqt].
     * Dua Qunut is included ONLY for [WaqtType.ISHA] and NEVER for Fajr, Dhuhr, Asr, or Maghrib.
     */
    fun recitationsFor(waqt: WaqtType): List<PrayerRecitationItem> =
        allRecitations.filter { !it.onlyInIsha || waqt == WaqtType.ISHA }

    /**
     * Explains what changes between rakats (3rd/4th Fard = Al-Fatiha only, middle vs final sitting, Witr in Isha).
     */
    fun rakatDifferencesFor(waqt: WaqtType): List<RakatDifferenceItem> {
        val base = mutableListOf(
            RakatDifferenceItem(
                titleBn = "৩য় ও ৪র্থ ফরয রাকাতে শুধু সূরা ফাতিহা",
                titleEn = "3rd & 4th Fard Rakats: Al-Fatiha Only",
                titleHi = "तीसरी व चौथी फ़र्ज़ रकात में केवल सूरह फ़ातिहा",
                detailBn = "ফরয নামাজের ৩য় ও ৪র্থ রাকাতে (যোহর, আসর, মাগরিব ও এশার ফরযে) সূরা ফাতিহার পর অন্য কোনো সূরা পড়তে হয় না। তবে সুন্নত ও নফল নামাজের প্রতিটি রাকাতে সূরা ফাতিহার সাথে একটি সূরা পড়তে হয়।",
                detailEn = "In the 3rd and 4th rakats of Fard prayers (Dhuhr, Asr, Maghrib, Isha), recite Surah Al-Fatiha only — do not add an extra surah. In Sunnah and Nafl prayers, however, add a surah after Al-Fatiha in every rakat.",
                detailHi = "फ़र्ज़ नमाज़ की तीसरी व चौथी रकात में सूरह फ़ातिहा के बाद कोई अन्य सूरह न मिलाएं। लेकिन सुन्नत और नफ़्ल की हर रकात में सूरह फ़ातिहा के साथ एक सूरह पढ़ी जाती है।"
            ),
            RakatDifferenceItem(
                titleBn = "মধ্যম বৈঠক বনাম শেষ বৈঠক",
                titleEn = "Middle Sitting vs. Final Sitting",
                titleHi = "दरमियानी बैठक बनाम आख़िरी बैठक",
                detailBn = "৩ বা ৪ রাকাত নামাজের ২য় রাকাত শেষে বসে শুধু 'তাশাহহুদ' (আত্তাহিয়্যাতু) পড়েই ৩য় রাকাতের জন্য দাঁড়িয়ে যান। আর একদম শেষ রাকাতের বৈঠকে 'তাশাহহুদ + দরূদ-এ-ইব্রাহীম + দোয়া মাসূরা' পড়ে উভয় দিকে সালাম ফিরিয়ে নামাজ শেষ করুন।",
                detailEn = "In 3- or 4-rakat prayers, after the 2nd rakat sit and recite ONLY Tashahhud, then stand up for the 3rd rakat. In the final sitting of any prayer, recite Tashahhud + Darud-e-Ibrahim + Dua before Salam, then end with Salam.",
                detailHi = "३ या ४ रकात की नमाज़ में दूसरी रकात के बाद बैठकर केवल तशह्हुद पढ़ें और तीसरी रकात के लिए खड़े हो जाएं। आख़िरी बैठक में तशह्हुद + दरूद-ए-इब्राहीम + दुआ पढ़कर सलाम फेरें।"
            )
        )
        if (waqt == WaqtType.ISHA) {
            base.add(
                RakatDifferenceItem(
                    titleBn = "এশার ৩ রাকাত বিতর নামাজের নিয়ম",
                    titleEn = "Witr Structure in Isha (3 Rakats Wajib)",
                    titleHi = "इशा में ३ रकात वित्र का तरीका",
                    detailBn = "বিতর ৩ রাকাত এক সালামে পড়তে হয়: ১ম ও ২য় রাকাতে সূরা ফাতিহা + সূরা, ২য় রাকাতের পর মধ্যম বৈঠকে শুধু তাশাহহুদ। ৩য় রাকাতে সূরা ফাতিহা ও অন্য একটি সূরা পড়ে 'আল্লাহু আকবার' বলে হাত তুলে আবার বাঁধুন এবং দোয়া কুনূত পড়ুন; তারপর রুকু, সিজদা ও শেষ বৈঠক করে সালাম ফিরান।",
                    detailEn = "Witr is prayed as 3 connected rakats with one Salam: 1st & 2nd rakats have Al-Fatiha + a surah, followed by middle sitting (Tashahhud only). In the 3rd rakat, after Al-Fatiha + a surah, say 'Allahu Akbar' raising your hands, fold them again, and recite Dua Qunut before going into Ruku, Sujud, and final sitting.",
                    detailHi = "वित्र ३ रकात एक सलाम से पढ़ी जाती है: पहली व दूसरी रकात में सूरह फ़ातिहा + सूरह, दूसरी रकात के बाद केवल तशह्हुद। तीसरी रकात में सूरह फ़ातिहा व सूरह के बाद 'अल्लाहु अकबर' कहकर हाथ उठाकर बांधें और दुआ क़ुनूत पढ़ें, फिर रुकू, सजदा और आख़िरी बैठक करें।"
                )
            )
        } else {
            base.add(
                RakatDifferenceItem(
                    titleBn = "প্রতিটি নতুন রাকাতে সানা পড়া লাগে না",
                    titleEn = "Sana Is Recited Only in the 1st Rakat",
                    titleHi = "सना केवल पहली रकात में पढ़ी जाती है",
                    detailBn = "তাকবীরে তাহরীমা ও সানা শুধু ১ম রাকাতে পড়তে হয়। ২য়, ৩য় ও ৪র্থ রাকাতে দাঁড়িয়ে সরাসরি 'বিসমিল্লাহ' বলে সূরা ফাতিহা শুরু করবেন।",
                    detailEn = "The opening Takbir with raised hands and Sana are performed only in the 1st rakat. In the 2nd, 3rd, and 4th rakats, begin directly with Bismillah and Surah Al-Fatiha.",
                    detailHi = "हाथ उठाकर तकबीर और सना केवल पहली रकात में होती है। दूसरी, तीसरी व चौथी रकात में सीधे बिस्मिल्लाह और सूरह फ़ातिहा से शुरू करें।"
                )
            )
        }
        return base
    }

    /**
     * 5 common beginner prayer mistakes with clear corrections.
     */
    val commonMistakes: List<CommonPrayerMistake> = listOf(
        CommonPrayerMistake(
            number = 1,
            titleBn = "তাড়াহুড়ো করে নামাজ পড়া (ধীরস্থিরতা না রাখা)",
            titleEn = "Rushing Through Prayer Without Calmness",
            titleHi = "जल्दबाज़ी में नमाज़ पढ़ना",
            fixBn = "রুকু, ক্বাওমাহ, সিজদা ও জালসায় অন্তত একবার তাসবীহ পড়ার মতো সময় শান্তভাবে স্থির থাকুন (তুমআনীনা)।",
            fixEn = "Pause calmly (Tuma'ninah) in Ruku, Qawmah, Sujud, and Jalsa so every limb settles before moving to the next posture.",
            fixHi = "रुकू, क़ौमा, सजदा और जलसा में कम से कम एक तस्बीह के बराबर शांत होकर ठहरें।"
        ),
        CommonPrayerMistake(
            number = 2,
            titleBn = "রুকুতে পিঠ সোজা না রাখা বা মাথা উঁচু করে রাখা",
            titleEn = "Not Keeping the Back Straight in Ruku",
            titleHi = "रुकू में पीठ सीधी न रखना",
            fixBn = "পুরুষরা পিঠ ও মাথা সমান্তরাল সোজা রেখে হাঁটু ধরুন; মহিলারা হাত হাঁটুতে পৌঁছানো পর্যন্ত সামান্য ঝুঁকুন।",
            fixEn = "Men should align back and head flat with hands gripping knees; women should bend gently with hands resting on knees.",
            fixHi = "पुरुष पीठ और सिर सीधा रखकर घुटने पकड़ें; महिलाएं घुटनों तक हाथ पहुंचने भर हल्का झुकें।"
        ),
        CommonPrayerMistake(
            number = 3,
            titleBn = "সিজদায় কপাল-নাক বা পায়ের আঙুল জমিনে না লাগানো",
            titleEn = "Forehead, Nose, or Toes Not Grounded in Sujud",
            titleHi = "सजदे में माथा, नाक या पैरों की उंगलियां ज़मीन पर न टिकना",
            fixBn = "সিজদায় ৭টি অঙ্গ অবশ্যই জমিনে থাকতে হবে: কপালসহ নাক, দুই হাতের তালু, দুই হাঁটু এবং উভয় পায়ের আঙুল।",
            fixEn = "All 7 body parts must rest firmly on the ground in Sujud: forehead with nose, both palms, both knees, and the toes of both feet.",
            fixHi = "सजदे में ७ अंग ज़मीन पर टिकना ज़रूरी है: माथा व नाक, दोनों हथेलियां, दोनों घुटने और दोनों पैरों की उंगलियां।"
        ),
        CommonPrayerMistake(
            number = 4,
            titleBn = "খুব দ্রুত বা অস্পষ্টভাবে কিরাত ও দোয়া পড়া",
            titleEn = "Reciting Too Fast Without Clarity or Focus",
            titleHi = "बहुत तेज़ और बिना ध्यान के पढ़ना",
            fixBn = "প্রতিটি সূরা ও তাসবীহ স্পষ্টভাবে ধীরে ধীরে পড়ুন এবং অর্থের দিকে মনোযোগ রাখার চেষ্টা করুন।",
            fixEn = "Pronounce each verse and tasbih clearly at a steady pace while reflecting on its meaning.",
            fixHi = "हर आयत और तस्बीह को साफ़-साफ़ और आराम से अर्थ पर ध्यान देते हुए पढ़ें।"
        ),
        CommonPrayerMistake(
            number = 5,
            titleBn = "অসম্পূর্ণ অযু বা নামাজে সতর ঠিকমতো না ঢাকা",
            titleEn = "Incomplete Wudu or Improper Covering (Awrah)",
            titleHi = "अधूरा वुज़ू या सतर ठीक से न ढकना",
            fixBn = "অযুতে গোড়ালি ও কনুই শুকনো না থাকে তা নিশ্চিত করুন এবং নামাজের আগে পরিষ্কার পোশাকে সতর সম্পূর্ণ ঢেকে নিন।",
            fixEn = "Ensure water reaches heels, elbows, and between toes in Wudu, and check that your Awrah stays properly covered throughout prayer.",
            fixHi = "वुज़ू में एड़ियां व कोहनियां सूखी न रहें और नमाज़ से पहले पाक कपड़ों से सतर अच्छी तरह ढक लें।"
        )
    )
}

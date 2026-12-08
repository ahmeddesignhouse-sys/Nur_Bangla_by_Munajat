package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalAppSettings
import com.example.data.local.QuranBookmarkEntity
import com.example.data.model.AccentTheme
import com.example.data.model.AdhanAlertMode
import com.example.data.model.AdhanVoice
import com.example.data.model.AsrMethod
import com.example.data.model.BanglaDhikrCatalog
import com.example.data.model.BangladeshiDistricts
import com.example.data.model.BdDistrict
import com.example.data.model.CalculationMethod
import com.example.data.model.DailyPrayerSchedule
import com.example.data.model.ForbiddenTimeWindow
import com.example.data.model.DhikrItem
import com.example.data.model.NextWaqtInfo
import com.example.data.model.QuranSearchHit
import com.example.data.model.Surah
import com.example.data.model.ThemeMode
import com.example.data.model.WaqtType
import com.example.data.repository.NoorRepository
import com.example.util.AudioPlaybackSpeed
import com.example.util.AyahPassageLength
import com.example.util.BanglaUtils
import com.example.util.DailyHadithItem
import com.example.util.DailyInspirationCatalog
import com.example.util.DailyInspirationEntry
import com.example.util.HadithAudioController
import com.example.util.HadithAudioState
import com.example.util.ActiveJamaatReminder
import com.example.util.JamaatReminderEngine
import com.example.util.JamaatTimesConfig
import com.example.util.LANG_BN
import com.example.util.LANG_HI
import com.example.util.PrayerTimeCalculator
import com.example.util.PrayerTrackerEngine
import com.example.util.PrayerTrackerSummary
import com.example.util.QuranAudioController
import com.example.util.QuranAudioState
import com.example.util.QuranReciter
import com.example.util.RamadanEngine
import com.example.util.SehriIftarCountdown
import com.example.util.ShareCardDesign
import com.example.util.ZakatCalculator
import com.example.util.ZakatHistoryRecord
import com.example.util.normalizeLanguageCode
import com.example.util.tr
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class NoorUiState(
    val isLoading: Boolean = true,
    val isGuest: Boolean = false,
    val settings: LocalAppSettings = LocalAppSettings(),
    val activeDistrict: BdDistrict = BangladeshiDistricts.DEFAULT,
    val locationDisplayTitle: String = "Dhaka District",
    val locationSubtitle: String = "Dhaka • GMT+6",
    val activeLatitude: Double = BangladeshiDistricts.DEFAULT.latitude,
    val activeLongitude: Double = BangladeshiDistricts.DEFAULT.longitude,
    val activeTimeZoneId: String = "Asia/Dhaka",
    val todaySchedule: DailyPrayerSchedule? = null,
    val currentWaqt: WaqtType? = null,
    val currentForbiddenWindow: ForbiddenTimeWindow? = null,
    val nextWaqtInfo: NextWaqtInfo? = null,
    val isCurrentlyRamadan: Boolean = false,
    val sehriIftarCountdown: SehriIftarCountdown? = null,
    val zakatHistory: List<ZakatHistoryRecord> = emptyList(),
    val todayDateKey: String = "",
    val dailyQuranReadCount: Int = 0,
    val dailyQuranReadKeys: Set<String> = emptySet(),
    val todayInspiration: DailyInspirationEntry? = null,
    val recentInspirations: List<DailyInspirationEntry> = emptyList(),
    val activeInspirationSlotKey: String = "",
    val nextInspirationCountdown: String = "",
    val quranAudioState: QuranAudioState = QuranAudioState(),
    val hadithAudioState: HadithAudioState = HadithAudioState(),
    val englishDate: String = "",
    val banglaDate: String = "",
    val hijriDate: String = "",
    val qiblaBearing: Float = 277.5f,
    val distanceToKaabaKm: Int = 5176,
    val surahs: List<Surah> = emptyList(),
    val bookmarks: List<QuranBookmarkEntity> = emptyList(),
    val globalSearchQuery: String = "",
    val quranSearchResults: List<QuranSearchHit> = emptyList(),
    val prayerTrackerSummary: PrayerTrackerSummary = PrayerTrackerSummary(),
    val jamaatConfig: JamaatTimesConfig = JamaatTimesConfig(),
    val activeJamaatReminder: ActiveJamaatReminder? = null,
    val cloudSyncError: String? = null,
    val statusMessage: String? = null
)

class NoorViewModel(
    private val appContext: Context,
    private val repository: NoorRepository,
    private val currentUserId: String,
    private val isGuest: Boolean = LocalAppSettings.isGuestUserId(currentUserId)
) : ViewModel() {

    private val _uiState = MutableStateFlow(NoorUiState(isGuest = isGuest))
    val uiState: StateFlow<NoorUiState> = _uiState.asStateFlow()

    private val tzRefreshTick = MutableStateFlow(0L)
    private var hasAppliedInitialRemotePrefs = false

    private val quranAudioController = QuranAudioController(appContext) { surahNumber, ayahNumber ->
        recordQuranAyahHeard(surahNumber, ayahNumber)
    }

    private val hadithAudioController = HadithAudioController(appContext)

    init {
        DailyInspirationCatalog.initialize(appContext)
        loadQuranData()
        observeAudioStream()
        observeLocalStreams()
        if (!isGuest) {
            observeCloudSyncStreams()
        }
        startCountdownTicker()
    }

    private fun observeAudioStream() {
        viewModelScope.launch {
            quranAudioController.audioState.collect { audio ->
                _uiState.update { it.copy(quranAudioState = audio) }
            }
        }
        viewModelScope.launch {
            hadithAudioController.state.collect { audio ->
                _uiState.update { it.copy(hadithAudioState = audio) }
            }
        }
    }

    private fun loadQuranData() {
        viewModelScope.launch {
            val surahs = repository.getSurahs()
            _uiState.update { it.copy(surahs = surahs) }
        }
    }

    private fun observeLocalStreams() {
        viewModelScope.launch {
            combine(
                repository.settingsFlow,
                repository.observeLocalBookmarks(currentUserId),
                tzRefreshTick
            ) { settings, bookmarks, _ ->
                val lang = normalizeLanguageCode(settings.languageCode)
                val district = BangladeshiDistricts.findById(settings.districtId)
                val gpsLat = settings.gpsLatitude
                val gpsLon = settings.gpsLongitude
                val isManual = !settings.useGps || gpsLat == null || gpsLon == null
                val lat = if (!isManual) gpsLat else district.latitude
                val lon = if (!isManual) gpsLon else district.longitude

                val nowMillis = System.currentTimeMillis()
                val targetTz = PrayerTimeCalculator.resolveTimeZone(
                    latitude = lat,
                    longitude = lon,
                    isManualDistrict = isManual,
                    atMillis = nowMillis
                )
                val tzHours = targetTz.getOffset(nowMillis) / 3_600_000.0
                val tzLabel = PrayerTimeCalculator.formatTimeZoneLabel(targetTz, nowMillis, lang)

                val now = Calendar.getInstance(targetTz)
                val todayBase = PrayerTimeCalculator.calculateForDate(
                    calendar = now,
                    latitude = lat,
                    longitude = lon,
                    asrMethod = settings.asrMethod,
                    timeZoneHours = tzHours,
                    calculationMethod = settings.calculationMethod,
                    timeZoneLabel = tzLabel
                )
                val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val tomorrowSchedule = PrayerTimeCalculator.calculateForDate(
                    calendar = tomorrow,
                    latitude = lat,
                    longitude = lon,
                    asrMethod = settings.asrMethod,
                    timeZoneHours = tzHours,
                    calculationMethod = settings.calculationMethod,
                    timeZoneLabel = tzLabel
                )
                val todaySchedule = todayBase.copy(ishaEndMinute = tomorrowSchedule.fajrMinute)
                val nextWaqt = PrayerTimeCalculator.computeNextWaqt(now, todaySchedule, tomorrowSchedule.fajrMinute)
                val currentForbiddenWindow = PrayerTimeCalculator.getActiveForbiddenWindow(now, todaySchedule)
                val currentWaqt = PrayerTimeCalculator.getCurrentWaqt(now, todaySchedule)
                val isRamadanNow = RamadanEngine.isCurrentlyRamadan(now, settings.hijriDayOffset)
                val sehriIftarCd = RamadanEngine.computeSehriIftarCountdown(
                    now = now,
                    todaySchedule = todaySchedule,
                    tomorrowSehriEndMinute = tomorrowSchedule.sehriEndMinute
                )
                val zakatHistory = ZakatCalculator.parseHistoryJson(settings.zakatHistoryJson)
                val todayDateKey = DailyInspirationCatalog.dateKeyFor(now)
                val prayerTrackerSummary = PrayerTrackerEngine.computeSummary(settings.prayerTrackerHistoryJson, now)
                val jamaatConfig = JamaatReminderEngine.parseConfig(settings.jamaatTimesJson)
                val activeJamaatReminder = JamaatReminderEngine.findActiveReminder(now, jamaatConfig)
                val todayReadKeys = settings.todayReadAyahKeys(todayDateKey)
                val activeSlotKey = DailyInspirationCatalog.slotKeyFor(now)
                val nextSlotCountdown = DailyInspirationCatalog.formatNextSlotCountdown(now, lang)
                val recentInspirations = DailyInspirationCatalog.todayAndPreviousSevenDays(
                    todayCalendar = now,
                    hijriDayOffset = settings.hijriDayOffset
                )
                quranAudioController.setReciter(QuranReciter.fromId(settings.quranReciterId))
                val savedSpeed = AudioPlaybackSpeed.fromRate(settings.audioPlaybackSpeed)
                quranAudioController.setPlaybackSpeed(savedSpeed)
                hadithAudioController.setPlaybackSpeed(savedSpeed)

                val methodTag = todaySchedule.appliedMethod.shortLabel(lang)
                val (title, subtitle) = if (isManual) {
                    when (lang) {
                        LANG_BN -> "${district.nameBn} জেলা" to "${district.divisionBn} • $tzLabel • $methodTag"
                        LANG_HI -> "${district.nameEn} ज़िला" to "${district.divisionEn} • $tzLabel • $methodTag"
                        else -> "${district.nameEn} District" to "${district.divisionEn} • $tzLabel • $methodTag"
                    }
                } else if (PrayerTimeCalculator.isInsideBangladesh(lat, lon)) {
                    val label = settings.gpsLocationLabel?.takeIf { it.isNotBlank() } ?: district.displayName(lang)
                    when (lang) {
                        LANG_BN -> "$label (জিপিএস)" to "${district.divisionBn} • $tzLabel • $methodTag"
                        LANG_HI -> "$label (जीपीएस)" to "${district.divisionEn} • $tzLabel • $methodTag"
                        else -> "$label (GPS)" to "${district.divisionEn} • $tzLabel • $methodTag"
                    }
                } else {
                    val coords = String.format(Locale.US, "%.2f°, %.2f°", lat, lon)
                    val label = settings.gpsLocationLabel?.takeIf { it.isNotBlank() }
                        ?: BanglaUtils.formatDigits(coords, lang)
                    when (lang) {
                        LANG_BN -> "$label (জিপিএস)" to "$tzLabel • $methodTag"
                        LANG_HI -> "$label (जीपीएस)" to "$tzLabel • $methodTag"
                        else -> "$label (GPS)" to "$tzLabel • $methodTag"
                    }
                }

                _uiState.value.copy(
                    isLoading = false,
                    isGuest = isGuest,
                    settings = settings,
                    activeDistrict = district,
                    locationDisplayTitle = title,
                    locationSubtitle = subtitle,
                    activeLatitude = lat,
                    activeLongitude = lon,
                    activeTimeZoneId = targetTz.id,
                    todaySchedule = todaySchedule,
                    currentWaqt = currentWaqt,
                    currentForbiddenWindow = currentForbiddenWindow,
                    nextWaqtInfo = nextWaqt,
                    isCurrentlyRamadan = isRamadanNow,
                    sehriIftarCountdown = sehriIftarCd,
                    zakatHistory = zakatHistory,
                    todayDateKey = todayDateKey,
                    dailyQuranReadCount = todayReadKeys.size,
                    dailyQuranReadKeys = todayReadKeys,
                    todayInspiration = recentInspirations.firstOrNull(),
                    recentInspirations = recentInspirations,
                    activeInspirationSlotKey = activeSlotKey,
                    nextInspirationCountdown = nextSlotCountdown,
                    englishDate = BanglaUtils.getGregorianDate(now, lang),
                    banglaDate = BanglaUtils.getBanglaCalendarDate(now, lang),
                    hijriDate = BanglaUtils.getHijriDate(now, lang, settings.hijriDayOffset),
                    qiblaBearing = PrayerTimeCalculator.calculateQiblaBearing(lat, lon),
                    distanceToKaabaKm = PrayerTimeCalculator.distanceToKaabaKm(lat, lon),
                    bookmarks = bookmarks,
                    prayerTrackerSummary = prayerTrackerSummary,
                    jamaatConfig = jamaatConfig,
                    activeJamaatReminder = activeJamaatReminder
                )
            }
                .flowOn(Dispatchers.Default)
                .collect { computed ->
                    _uiState.update { current ->
                        computed.copy(
                            surahs = current.surahs,
                            quranAudioState = current.quranAudioState,
                            globalSearchQuery = current.globalSearchQuery,
                            quranSearchResults = current.quranSearchResults,
                            cloudSyncError = current.cloudSyncError,
                            statusMessage = current.statusMessage
                        )
                    }
                }
        }
    }

    private fun observeCloudSyncStreams() {
        viewModelScope.launch {
            repository.remoteSync.observeBookmarks(currentUserId)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Cloud bookmark sync paused", fsErr ?: error)
                    val lang = _uiState.value.settings.languageCode
                    _uiState.update {
                        it.copy(
                            cloudSyncError = tr(
                                lang,
                                "ক্লাউড সিঙ্ক অফলাইনে রয়েছে (লোকাল ডেটা সুরক্ষিত)",
                                "Cloud sync is offline (local data is safe)"
                            )
                        )
                    }
                }
                .collect { remoteBookmarks ->
                    repository.mergeRemoteBookmarks(currentUserId, remoteBookmarks)
                    _uiState.update { it.copy(cloudSyncError = null) }
                }
        }

        viewModelScope.launch {
            repository.remoteSync.observePreferences(currentUserId)
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    Log.w(TAG, "Cloud preferences sync paused", fsErr ?: error)
                }
                .collect { remotePrefs ->
                    if (remotePrefs != null && !hasAppliedInitialRemotePrefs) {
                        hasAppliedInitialRemotePrefs = true
                        repository.applyRemotePreferences(remotePrefs)
                    }
                }
        }
    }

    private fun startCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = _uiState.value
                val schedule = state.todaySchedule ?: continue
                val lang = state.settings.languageCode
                val targetTz = TimeZone.getTimeZone(state.activeTimeZoneId)
                val now = Calendar.getInstance(targetTz)
                val nowMillis = now.timeInMillis
                val tzHours = targetTz.getOffset(nowMillis) / 3_600_000.0
                val tzLabel = PrayerTimeCalculator.formatTimeZoneLabel(targetTz, nowMillis, lang)
                val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
                val tomorrowSchedule = PrayerTimeCalculator.calculateForDate(
                    calendar = tomorrow,
                    latitude = state.activeLatitude,
                    longitude = state.activeLongitude,
                    asrMethod = state.settings.asrMethod,
                    timeZoneHours = tzHours,
                    calculationMethod = state.settings.calculationMethod,
                    timeZoneLabel = tzLabel
                )
                val nextWaqt = PrayerTimeCalculator.computeNextWaqt(now, schedule, tomorrowSchedule.fajrMinute)
                val currentForbiddenWindow = PrayerTimeCalculator.getActiveForbiddenWindow(now, schedule)
                val currentWaqt = PrayerTimeCalculator.getCurrentWaqt(now, schedule)
                val sehriIftarCd = RamadanEngine.computeSehriIftarCountdown(
                    now = now,
                    todaySchedule = schedule,
                    tomorrowSehriEndMinute = tomorrowSchedule.sehriEndMinute
                )
                val currentDayKey = DailyInspirationCatalog.dateKeyFor(now)
                val currentSlotKey = DailyInspirationCatalog.slotKeyFor(now)
                val nextSlotCountdown = DailyInspirationCatalog.formatNextSlotCountdown(now, lang)
                val slotChanged = state.activeInspirationSlotKey.isNotEmpty() &&
                    currentSlotKey != state.activeInspirationSlotKey
                if ((state.todayDateKey.isNotEmpty() && currentDayKey != state.todayDateKey) || slotChanged) {
                    tzRefreshTick.value = nowMillis
                }
                val refreshedInspirations = if (slotChanged) {
                    DailyInspirationCatalog.todayAndPreviousSevenDays(
                        todayCalendar = now,
                        hijriDayOffset = state.settings.hijriDayOffset
                    )
                } else {
                    null
                }
                val activeJamaat = JamaatReminderEngine.findActiveReminder(now, state.jamaatConfig)
                _uiState.update {
                    it.copy(
                        nextWaqtInfo = nextWaqt,
                        currentWaqt = currentWaqt,
                        currentForbiddenWindow = currentForbiddenWindow,
                        sehriIftarCountdown = sehriIftarCd,
                        activeJamaatReminder = activeJamaat,
                        activeInspirationSlotKey = currentSlotKey,
                        nextInspirationCountdown = nextSlotCountdown,
                        todayInspiration = refreshedInspirations?.firstOrNull() ?: it.todayInspiration,
                        recentInspirations = refreshedInspirations ?: it.recentInspirations
                    )
                }
            }
        }
    }

    fun setLanguageCode(code: String, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            val normalized = normalizeLanguageCode(code)
            repository.preferences.setLanguageCode(normalized)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            repository.syncPreferencesToCloud(currentUserId, latest)
            showMessage(
                tr(
                    normalized,
                    "ভাষা বাংলায় পরিবর্তন করা হয়েছে",
                    "Language switched to English",
                    "भाषा हिन्दी में बदल गई है"
                )
            )
        }
    }

    fun setShareCardDesign(design: ShareCardDesign) {
        viewModelScope.launch {
            repository.preferences.setShareCardDesign(design.name)
        }
    }

    fun setUseGps(enabled: Boolean, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setUseGps(enabled)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            if (!enabled) {
                val lang = latest.languageCode
                val district = BangladeshiDistricts.findById(latest.districtId)
                showMessage(
                    tr(
                        lang,
                        "ম্যানুয়াল জেলা চালু হয়েছে: ${district.nameBn}",
                        "Manual district enabled: ${district.nameEn}",
                        "मैनुअल ज़िला चालू: ${district.nameEn}"
                    )
                )
            }
        }
    }

    fun refreshForTimezoneChange(onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        tzRefreshTick.value = System.currentTimeMillis()
        viewModelScope.launch {
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
        }
    }

    fun selectDistrict(district: BdDistrict, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setDistrict(district.id)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            repository.syncPreferencesToCloud(currentUserId, latest)
            val lang = latest.languageCode
            showMessage(
                tr(
                    lang,
                    "${district.nameBn} জেলার সময়সূচী নির্বাচিত হয়েছে",
                    "Prayer times updated for ${district.nameEn} District",
                    "${district.nameEn} ज़िले का नमाज़ समय अपडेट हुआ"
                )
            )
        }
    }

    fun updateGpsCoordinates(
        lat: Double,
        lon: Double,
        resolvedPlaceLabel: String?,
        showToast: Boolean = true,
        onAlarmsNeedUpdate: (LocalAppSettings) -> Unit
    ) {
        viewModelScope.launch {
            val lang = _uiState.value.settings.languageCode
            val nearest = BangladeshiDistricts.findNearest(lat, lon)
            val displayLabel = when {
                !resolvedPlaceLabel.isNullOrBlank() -> resolvedPlaceLabel
                PrayerTimeCalculator.isInsideBangladesh(lat, lon) -> nearest.displayName(lang)
                else -> String.format(Locale.US, "%.2f°, %.2f°", lat, lon)
            }
            repository.preferences.setGpsLocation(lat, lon, nearest.id, displayLabel)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            repository.syncPreferencesToCloud(currentUserId, latest)
            if (showToast) {
                showMessage(
                    tr(
                        lang,
                        "জিপিএস লোকেশন আপডেট হয়েছে: $displayLabel",
                        "GPS location updated: $displayLabel",
                        "जीपीएस लोकेशन अपडेट हुई: $displayLabel"
                    )
                )
            }
        }
    }

    fun setAsrMethod(method: AsrMethod, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setAsrMethod(method)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            repository.syncPreferencesToCloud(currentUserId, latest)
        }
    }

    fun setCalculationMethod(method: CalculationMethod, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setCalculationMethod(method)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            val lang = latest.languageCode
            showMessage(
                tr(
                    lang,
                    "হিসাব পদ্ধতি: ${method.titleBn}",
                    "Calculation method: ${method.titleEn}",
                    "गणना पद्धति: ${method.titleHi}"
                )
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repository.preferences.setThemeMode(mode)
            val latest = repository.settingsFlow.first()
            repository.syncPreferencesToCloud(currentUserId, latest)
        }
    }

    fun setAccentTheme(accent: AccentTheme) {
        viewModelScope.launch {
            repository.preferences.setAccentTheme(accent)
            val latest = repository.settingsFlow.first()
            repository.syncPreferencesToCloud(currentUserId, latest)
        }
    }

    fun setQuranDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setQuranDarkMode(enabled)
            val latest = repository.settingsFlow.first()
            repository.syncPreferencesToCloud(currentUserId, latest)
        }
    }

    fun setQuranFontSize(size: Int) {
        viewModelScope.launch {
            repository.preferences.setQuranFontSize(size)
            val latest = repository.settingsFlow.first()
            repository.syncPreferencesToCloud(currentUserId, latest)
        }
    }

    fun setWaqtAlertMode(waqt: WaqtType, mode: AdhanAlertMode, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.setWaqtAlertMode(waqt, mode)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
        }
    }

    fun setWaqtEnabled(waqt: WaqtType, enabled: Boolean, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setWaqtEnabled(waqt, enabled)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            val lang = latest.languageCode
            showMessage(
                if (enabled) {
                    tr(lang, "${waqt.titleBn} নোটিফিকেশন চালু হয়েছে", "${waqt.titleEn} notification enabled", "${waqt.titleHi} नोटिफिकेशन चालू")
                } else {
                    tr(lang, "${waqt.titleBn} নোটিফিকেশন বন্ধ করা হয়েছে", "${waqt.titleEn} notification turned off", "${waqt.titleHi} नोटिफिकेशन बंद")
                }
            )
        }
    }

    fun setWaqtAdhanVoice(waqt: WaqtType, voice: AdhanVoice, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setWaqtAdhanVoice(waqt, voice)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            val lang = latest.languageCode
            showMessage(
                tr(
                    lang,
                    "${waqt.titleBn}: ${voice.titleBn}",
                    "${waqt.titleEn}: ${voice.titleEn}",
                    "${waqt.titleHi}: ${voice.titleHi}"
                )
            )
        }
    }

    fun setWaqtReminderMinutes(waqt: WaqtType, minutes: Int, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setWaqtReminderMinutes(waqt, minutes)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            val lang = latest.languageCode
            showMessage(
                if (minutes == 0) {
                    tr(
                        lang,
                        "${waqt.titleBn} পূর্ব-সতর্কতা বন্ধ করা হয়েছে",
                        "${waqt.titleEn} pre-reminder turned off",
                        "${waqt.titleHi} पूर्व-रिमाइंडर बंद"
                    )
                } else {
                    tr(
                        lang,
                        "${waqt.titleBn}: ${BanglaUtils.toBanglaNumber(minutes)} মিনিট আগে রিমাইন্ডার",
                        "${waqt.titleEn}: Remind $minutes min before",
                        "${waqt.titleHi}: ${BanglaUtils.toHindiNumber(minutes)} मिनट पहले रिमाइंडर"
                    )
                }
            )
        }
    }

    fun setPrePrayerMinutes(minutes: Int, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setPrePrayerMinutes(minutes)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            repository.syncPreferencesToCloud(currentUserId, latest)
        }
    }

    fun toggleBookmark(surah: Surah, ayahNumber: Int, arabicText: String, banglaText: String) {
        viewModelScope.launch {
            val lang = _uiState.value.settings.languageCode
            val bId = "${surah.number}_$ayahNumber"
            val exists = _uiState.value.bookmarks.any { it.bookmarkId == bId }
            repository.toggleBookmark(currentUserId, surah, ayahNumber, arabicText, banglaText, exists)
            showMessage(
                if (exists) {
                    tr(lang, "বুকমার্ক সরানো হয়েছে", "Bookmark removed")
                } else {
                    tr(lang, "আয়াত বুকমার্ক করা হয়েছে", "Ayah bookmarked")
                }
            )
        }
    }

    fun updateGlobalSearch(query: String) {
        _uiState.update { it.copy(globalSearchQuery = query) }
        viewModelScope.launch {
            if (query.isBlank()) {
                _uiState.update { it.copy(quranSearchResults = emptyList()) }
            } else {
                val quranHits = repository.searchQuran(query)
                _uiState.update { it.copy(quranSearchResults = quranHits) }
            }
        }
    }

    fun incrementTasbih(): Boolean {
        val current = _uiState.value.settings
        val nextRaw = current.tasbihCount + 1
        val completedCycle = nextRaw >= current.tasbihTarget
        val nextCount = if (completedCycle) 0 else nextRaw
        val nextCycles = if (completedCycle) current.tasbihCycles + 1 else current.tasbihCycles
        viewModelScope.launch {
            repository.preferences.updateTasbih(
                dhikrId = current.tasbihDhikrId,
                target = current.tasbihTarget,
                count = nextCount,
                cycles = nextCycles
            )
        }
        return completedCycle
    }

    fun resetTasbih() {
        val current = _uiState.value.settings
        viewModelScope.launch {
            repository.preferences.updateTasbih(
                dhikrId = current.tasbihDhikrId,
                target = current.tasbihTarget,
                count = 0,
                cycles = 0
            )
        }
    }

    fun selectTasbihDhikr(dhikr: DhikrItem) {
        viewModelScope.launch {
            repository.preferences.updateTasbih(
                dhikrId = dhikr.id,
                target = dhikr.recommendedCount,
                count = 0,
                cycles = _uiState.value.settings.tasbihCycles
            )
        }
    }

    fun setTasbihTarget(target: Int) {
        val current = _uiState.value.settings
        val safeTarget = target.coerceIn(1, 10000)
        viewModelScope.launch {
            repository.preferences.updateTasbih(
                dhikrId = current.tasbihDhikrId,
                target = safeTarget,
                count = current.tasbihCount.coerceAtMost(safeTarget - 1),
                cycles = current.tasbihCycles
            )
        }
    }

    fun currentDhikr(): DhikrItem {
        val id = _uiState.value.settings.tasbihDhikrId
        return BanglaDhikrCatalog.ALL.find { it.id == id } ?: BanglaDhikrCatalog.ALL.first()
    }

    fun setHijriDayOffset(offset: Int) {
        viewModelScope.launch {
            val clamped = offset.coerceIn(-1, 1)
            repository.preferences.setHijriDayOffset(clamped)
            val lang = _uiState.value.settings.languageCode
            val label = when (clamped) {
                -1 -> tr(lang, "-১ দিন", "-1 day", "-१ दिन")
                1 -> tr(lang, "+১ দিন", "+1 day", "+१ दिन")
                else -> tr(lang, "০ দিন (স্বয়ংক্রিয়)", "0 days (Auto)", "० दिन (ऑटो)")
            }
            showMessage(
                tr(
                    lang,
                    "হিজরি তারিখ সমন্বয়: $label",
                    "Hijri date adjustment: $label",
                    "हिजरी तारीख़ समायोजन: $label"
                )
            )
        }
    }

    fun toggleFavoriteDua(duaId: String) {
        viewModelScope.launch {
            val added = repository.preferences.toggleFavoriteDua(duaId)
            val lang = _uiState.value.settings.languageCode
            showMessage(
                if (added) tr(lang, "দোয়া বুকমার্ক করা হয়েছে", "Dua saved to favorites")
                else tr(lang, "দোয়া বুকমার্ক থেকে সরানো হয়েছে", "Dua removed from favorites")
            )
        }
    }

    fun setRamadanMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.preferences.setRamadanMode(enabled)
            val lang = _uiState.value.settings.languageCode
            showMessage(
                if (enabled) tr(lang, "রমজান মোড চালু হয়েছে — হোমে সাহরি ও ইফতার দেখাবে", "Ramadan mode enabled — Home highlights Sehri & Iftar")
                else tr(lang, "রমজান মোড বন্ধ করা হয়েছে", "Ramadan mode turned off")
            )
        }
    }

    fun setMetalPrices(goldPerGramBdt: Double, silverPerGramBdt: Double) {
        viewModelScope.launch {
            repository.preferences.setMetalPrices(goldPerGramBdt, silverPerGramBdt)
            val lang = _uiState.value.settings.languageCode
            showMessage(
                tr(lang, "স্বর্ণ ও রূপার বাজারদর সংরক্ষিত হয়েছে", "Gold & silver rates saved")
            )
        }
    }

    fun saveZakatCalculation(record: ZakatHistoryRecord) {
        viewModelScope.launch {
            repository.preferences.addZakatHistoryRecord(record)
            val lang = _uiState.value.settings.languageCode
            showMessage(
                tr(lang, "যাকাত হিসাব ইতিহাসে সংরক্ষিত হয়েছে", "Zakat calculation saved to history")
            )
        }
    }

    fun deleteZakatCalculation(recordId: String) {
        viewModelScope.launch {
            repository.preferences.deleteZakatHistoryRecord(recordId)
            val lang = _uiState.value.settings.languageCode
            showMessage(
                tr(lang, "যাকাত হিসাব মুছে ফেলা হয়েছে", "Zakat history item deleted")
            )
        }
    }

    fun setQuranReciter(reciter: QuranReciter) {
        viewModelScope.launch {
            repository.preferences.setQuranReciter(reciter.id)
            quranAudioController.setReciter(reciter)
            val lang = _uiState.value.settings.languageCode
            showMessage(
                tr(
                    lang,
                    "ক্বারী নির্বাচিত: ${reciter.nameBn}",
                    "Reciter selected: ${reciter.nameEn}",
                    "क़ारी चुना गया: ${reciter.nameEn}"
                )
            )
        }
    }

    fun setDailyQuranGoal(goalAyahs: Int) {
        viewModelScope.launch {
            repository.preferences.setDailyQuranGoal(goalAyahs)
            val lang = _uiState.value.settings.languageCode
            showMessage(
                tr(
                    lang,
                    "দৈনিক কুরআন লক্ষ্য: ${BanglaUtils.toBanglaNumber(goalAyahs)} আয়াত",
                    "Daily Quran goal set to $goalAyahs Ayahs",
                    "दैनिक क़ुरआन लक्ष्य: ${BanglaUtils.toHindiNumber(goalAyahs)} आयतें"
                )
            )
        }
    }

    fun setAyahPassageLength(length: AyahPassageLength) {
        viewModelScope.launch {
            repository.preferences.setAyahPassageLength(length.id)
        }
    }

    fun setAudioPlaybackSpeed(speed: AudioPlaybackSpeed) {
        setAudioPlaybackSpeedRate(speed.rate)
    }

    fun setAudioPlaybackSpeedRate(rate: Float) {
        val safeRate = AudioPlaybackSpeed.sanitizeRate(rate)
        val nearestPreset = AudioPlaybackSpeed.fromRate(safeRate)
        quranAudioController.setPlaybackSpeed(nearestPreset)
        hadithAudioController.setPlaybackSpeed(nearestPreset)
        viewModelScope.launch {
            repository.preferences.setAudioPlaybackSpeed(safeRate)
        }
    }

    fun playHadithAudio(item: DailyHadithItem) {
        quranAudioController.stop()
        val lang = _uiState.value.settings.languageCode
        hadithAudioController.playHadith(item, lang)
    }

    fun toggleHadithAudioPlayPause() {
        hadithAudioController.togglePlayPause()
    }

    fun stopHadithAudio() {
        hadithAudioController.stop()
    }

    fun playSurahAudio(surah: Surah) {
        hadithAudioController.stop()
        val reciter = QuranReciter.fromId(_uiState.value.settings.quranReciterId)
        quranAudioController.playSurah(surah, reciter)
    }

    fun playAyahAudio(surah: Surah, ayahNumber: Int) {
        hadithAudioController.stop()
        val reciter = QuranReciter.fromId(_uiState.value.settings.quranReciterId)
        quranAudioController.playAyah(surah, ayahNumber, reciter)
    }

    fun toggleQuranAudioPlayPause() {
        quranAudioController.togglePlayPause()
    }

    fun nextQuranAudioAyah() {
        quranAudioController.nextAyah()
    }

    fun previousQuranAudioAyah() {
        quranAudioController.previousAyah()
    }

    fun stopQuranAudio() {
        quranAudioController.stop()
    }

    private fun recordQuranAyahHeard(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            val tz = TimeZone.getTimeZone(_uiState.value.activeTimeZoneId)
            val todayKey = DailyInspirationCatalog.dateKeyFor(Calendar.getInstance(tz))
            repository.preferences.recordQuranAyahProgress(todayKey, surahNumber, ayahNumber)
        }
    }

    fun toggleAyahReadToday(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            val tz = TimeZone.getTimeZone(_uiState.value.activeTimeZoneId)
            val todayKey = DailyInspirationCatalog.dateKeyFor(Calendar.getInstance(tz))
            val marked = repository.preferences.toggleQuranAyahRead(todayKey, surahNumber, ayahNumber)
            val lang = _uiState.value.settings.languageCode
            if (marked) {
                showMessage(tr(lang, "আজকের পাঠে যুক্ত হয়েছে", "Added to today's Quran goal"))
            }
        }
    }

    fun toggleHajjStepCompleted(stepId: String) {
        viewModelScope.launch {
            repository.preferences.toggleHajjStepCompleted(stepId)
        }
    }

    fun resetHajjChecklist() {
        viewModelScope.launch {
            repository.preferences.resetHajjChecklist()
            val lang = _uiState.value.settings.languageCode
            showMessage(tr(lang, "হজ্জ ও উমরাহ চেকলিস্ট রিসেট করা হয়েছে", "Hajj & Umrah checklist reset"))
        }
    }

    fun togglePrayerTrackedToday(waqt: WaqtType) {
        viewModelScope.launch {
            val tz = TimeZone.getTimeZone(_uiState.value.activeTimeZoneId)
            val todayKey = PrayerTrackerEngine.dateKeyFor(Calendar.getInstance(tz))
            val checked = repository.preferences.togglePrayerTracked(todayKey, waqt)
            val lang = _uiState.value.settings.languageCode
            showMessage(
                if (checked) {
                    tr(
                        lang,
                        "${waqt.titleBn} আদায় হিসেবে চিহ্নিত হয়েছে",
                        "${waqt.titleEn} marked as prayed",
                        "${waqt.titleHi} अदा के रूप में चिह्नित"
                    )
                } else {
                    tr(
                        lang,
                        "${waqt.titleBn} চিহ্ন সরানো হয়েছে",
                        "${waqt.titleEn} unmarked",
                        "${waqt.titleHi} चिह्न हटाया गया"
                    )
                }
            )
        }
    }

    fun updateJamaatTimes(config: JamaatTimesConfig, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setJamaatTimesJson(JamaatReminderEngine.serializeConfig(config))
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            val lang = latest.languageCode
            showMessage(
                tr(
                    lang,
                    "জামাতের সময়সূচী সংরক্ষিত হয়েছে — জামাতের ৫ মিনিট আগে রিমাইন্ডার পাবেন",
                    "Jamaat times saved — reminders set 5 min before each known Jamaat",
                    "जमात का समय सहेजा गया — ५ मिनट पहले रिमाइंडर मिलेगा"
                )
            )
        }
    }

    fun setAllWaqtsAdhanVoice(voice: AdhanVoice, onAlarmsNeedUpdate: (LocalAppSettings) -> Unit) {
        viewModelScope.launch {
            repository.preferences.setAllWaqtsAdhanVoice(voice)
            val latest = repository.settingsFlow.first()
            onAlarmsNeedUpdate(latest)
            val lang = latest.languageCode
            showMessage(
                tr(
                    lang,
                    "সব ওয়াক্তের আযান: ${voice.titleBn}",
                    "All prayers Adhan: ${voice.titleEn}",
                    "सभी नमाज़ों की अज़ान: ${voice.titleHi}"
                )
            )
        }
    }

    fun toggleQuranLearningStep(stepId: String) {
        viewModelScope.launch {
            repository.preferences.toggleQuranLearningStep(stepId)
        }
    }

    fun setPrayerGuideGender(gender: String) {
        viewModelScope.launch {
            repository.preferences.setPrayerGuideGender(gender)
        }
    }

    fun showMessage(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    override fun onCleared() {
        quranAudioController.release()
        hadithAudioController.release()
        super.onCleared()
    }

    companion object {
        private const val TAG = "NoorViewModel"
    }
}

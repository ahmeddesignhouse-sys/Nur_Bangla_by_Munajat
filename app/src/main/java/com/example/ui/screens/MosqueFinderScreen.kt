package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.local.BundledPlacesCatalog
import com.example.data.repository.MosqueRepository
import com.example.data.repository.MosqueSearchResult
import com.example.data.repository.NearbyMosque
import com.example.data.repository.SourceAttemptDiagnostic
import com.example.ui.components.FallbackSavedListBanner
import com.example.ui.components.MapPlacePin
import com.example.ui.components.NearbyPlacesMapView
import com.example.ui.components.formatRadiusExpansionBanner
import com.example.ui.components.openExternalGoogleMapsNearMe
import com.example.util.BanglaUtils
import com.example.util.LocalAppLanguage
import com.example.util.LocationHelper
import com.example.util.ResolvedGpsPoint
import com.example.util.isBanglaLang
import com.example.util.tr
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private enum class MosqueViewMode { MAP, LIST }

private sealed class MosqueScreenState {
    data object NeedsPermission : MosqueScreenState()
    data object LocationOff : MosqueScreenState()
    data object Loading : MosqueScreenState()
    data class Loaded(
        val mosques: List<NearbyMosque>,
        val requestedRadiusMeters: Int,
        val effectiveRadiusMeters: Int,
        val answeredMirror: String = "",
        val fromCache: Boolean = false,
        val cachedAtMs: Long? = null,
        val isBundledFallback: Boolean = false,
        val isOfflineFallback: Boolean = false,
        val diagnostics: List<SourceAttemptDiagnostic> = emptyList()
    ) : MosqueScreenState() {
        val wasExpanded: Boolean get() = !isBundledFallback && effectiveRadiusMeters > requestedRadiusMeters
    }
    data class Error(
        val message: String,
        val diagnostics: List<SourceAttemptDiagnostic> = emptyList()
    ) : MosqueScreenState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MosqueFinderScreen(
    fallbackLat: Double? = null,
    fallbackLon: Double? = null,
    fallbackLocationLabel: String? = null,
    onStatusMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val lang = LocalAppLanguage.current
    val repository = remember(context) { MosqueRepository(context) }

    var screenState by remember { mutableStateOf<MosqueScreenState>(MosqueScreenState.Loading) }
    var viewMode by remember { mutableStateOf(MosqueViewMode.LIST) }
    var searchQuery by remember { mutableStateOf("") }
    var radiusMeters by remember { mutableIntStateOf(5000) }
    var userCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var resolvedGps by remember { mutableStateOf<ResolvedGpsPoint?>(null) }
    var userPlaceLabel by remember { mutableStateOf(fallbackLocationLabel) }
    var selectedMosque by remember { mutableStateOf<NearbyMosque?>(null) }
    var selectedMapPinId by remember { mutableStateOf<String?>(null) }
    var activeSearchJob by remember { mutableStateOf<Job?>(null) }
    var geocodeJob by remember { mutableStateOf<Job?>(null) }

    fun hasLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    fun isLocationEnabled(): Boolean {
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
            lm.isProviderEnabled(LocationManager.GPS_PROVIDER) || lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        } catch (_: Exception) {
            false
        }
    }

    fun showOfflineBundledFallback() {
        val refLat = userCoords?.first ?: fallbackLat
        val refLon = userCoords?.second ?: fallbackLon
        val offlineDiag = listOf(
            SourceAttemptDiagnostic(
                sourceName = "network",
                httpStatus = null,
                elapsedMs = 20L,
                errorKind = "no internet"
            )
        )
        if (refLat != null && refLon != null && LocationHelper.isNearDhakaNarayanganj(refLat, refLon)) {
            viewMode = MosqueViewMode.LIST
            screenState = MosqueScreenState.Loaded(
                mosques = BundledPlacesCatalog.mosquesSortedByDistance(refLat, refLon),
                requestedRadiusMeters = radiusMeters,
                effectiveRadiusMeters = radiusMeters,
                answeredMirror = "",
                isBundledFallback = true,
                isOfflineFallback = true,
                diagnostics = offlineDiag
            )
        } else {
            screenState = MosqueScreenState.Error(
                message = tr(
                    lang,
                    "ইন্টারনেট সংযোগ নেই। ইন্টারনেট চালু করে আবার চেষ্টা করুন অথবা Google Maps খুলুন।",
                    "No internet connection. Connect to the internet and retry, or open Google Maps."
                ),
                diagnostics = offlineDiag
            )
        }
    }

    fun applyMosqueSearchResult(res: MosqueSearchResult) {
        when (res) {
            is MosqueSearchResult.Offline -> showOfflineBundledFallback()
            is MosqueSearchResult.Success -> screenState = MosqueScreenState.Loaded(
                mosques = res.mosques,
                requestedRadiusMeters = res.requestedRadiusMeters,
                effectiveRadiusMeters = res.effectiveRadiusMeters,
                answeredMirror = res.answeredMirror,
                fromCache = res.fromCache,
                cachedAtMs = res.cachedAtMs,
                diagnostics = res.diagnostics
            )
            is MosqueSearchResult.FallbackBundled -> {
                viewMode = MosqueViewMode.LIST
                screenState = MosqueScreenState.Loaded(
                    mosques = res.mosques,
                    requestedRadiusMeters = radiusMeters,
                    effectiveRadiusMeters = radiusMeters,
                    answeredMirror = "",
                    isBundledFallback = true,
                    isOfflineFallback = false,
                    diagnostics = res.diagnostics
                )
            }
            is MosqueSearchResult.Error -> screenState = MosqueScreenState.Error(
                message = tr(lang, res.messageBn, res.messageEn),
                diagnostics = res.diagnostics
            )
        }
    }

    fun loadMosquesFor(lat: Double, lon: Double, radius: Int, forceRefresh: Boolean = false) {
        activeSearchJob?.cancel()
        activeSearchJob = scope.launch {
            if (!repository.isOnline()) {
                showOfflineBundledFallback()
                return@launch
            }
            screenState = MosqueScreenState.Loading
            selectedMapPinId = null
            try {
                val res = repository.findNearbyMosques(lat, lon, radius, forceRefresh = forceRefresh)
                applyMosqueSearchResult(res)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                val diag = listOf(
                    SourceAttemptDiagnostic(
                        sourceName = "search",
                        httpStatus = null,
                        elapsedMs = 0L,
                        errorKind = e.javaClass.simpleName,
                        detail = e.message.orEmpty()
                    )
                )
                if (LocationHelper.isNearDhakaNarayanganj(lat, lon)) {
                    viewMode = MosqueViewMode.LIST
                    screenState = MosqueScreenState.Loaded(
                        mosques = BundledPlacesCatalog.mosquesSortedByDistance(lat, lon),
                        requestedRadiusMeters = radius,
                        effectiveRadiusMeters = radius,
                        isBundledFallback = true,
                        isOfflineFallback = !repository.isOnline(),
                        diagnostics = diag
                    )
                } else {
                    screenState = MosqueScreenState.Error(
                        message = tr(
                            lang,
                            "মসজিদ খোঁজার সময় সমস্যা হয়েছে। আবার চেষ্টা করুন।",
                            "Error searching nearby mosques. Please try again."
                        ),
                        diagnostics = diag
                    )
                }
            }
        }
    }

    fun detectGpsAndLoad(forceRefresh: Boolean = false) {
        if (!repository.isOnline()) {
            activeSearchJob?.cancel()
            showOfflineBundledFallback()
            return
        }
        if (!hasLocationPermission()) {
            activeSearchJob?.cancel()
            screenState = MosqueScreenState.NeedsPermission
            return
        }
        if (!isLocationEnabled() && (fallbackLat == null || fallbackLon == null)) {
            activeSearchJob?.cancel()
            screenState = MosqueScreenState.LocationOff
            return
        }
        activeSearchJob?.cancel()
        activeSearchJob = scope.launch {
            screenState = MosqueScreenState.Loading
            selectedMapPinId = null
            val resolved = LocationHelper.resolveHighAccuracyLocation(
                context = context,
                fallbackLat = fallbackLat,
                fallbackLon = fallbackLon,
                forceFresh = forceRefresh
            )
            if (resolved == null) {
                screenState = if (!isLocationEnabled()) {
                    MosqueScreenState.LocationOff
                } else {
                    MosqueScreenState.Error(
                        tr(
                            lang,
                            "জিপিএস লোকেশন পাওয়া যায়নি। লোকেশন চালু করে আবার চেষ্টা করুন।",
                            "GPS location unavailable. Please enable Location and try again."
                        )
                    )
                }
                return@launch
            }

            resolvedGps = resolved
            userCoords = resolved.latitude to resolved.longitude

            geocodeJob?.cancel()
            geocodeJob = scope.launch {
                val place = LocationHelper.reverseGeocodeCityCountry(
                    context,
                    resolved.latitude,
                    resolved.longitude,
                    lang
                )
                if (!place.isNullOrBlank()) {
                    userPlaceLabel = place
                }
            }

            try {
                val res = repository.findNearbyMosques(
                    userLat = resolved.latitude,
                    userLon = resolved.longitude,
                    radiusMeters = radiusMeters,
                    forceRefresh = forceRefresh
                )
                applyMosqueSearchResult(res)
            } catch (ce: CancellationException) {
                throw ce
            } catch (e: Exception) {
                val diag = listOf(
                    SourceAttemptDiagnostic(
                        sourceName = "search",
                        httpStatus = null,
                        elapsedMs = 0L,
                        errorKind = e.javaClass.simpleName,
                        detail = e.message.orEmpty()
                    )
                )
                if (LocationHelper.isNearDhakaNarayanganj(resolved.latitude, resolved.longitude)) {
                    viewMode = MosqueViewMode.LIST
                    screenState = MosqueScreenState.Loaded(
                        mosques = BundledPlacesCatalog.mosquesSortedByDistance(resolved.latitude, resolved.longitude),
                        requestedRadiusMeters = radiusMeters,
                        effectiveRadiusMeters = radiusMeters,
                        isBundledFallback = true,
                        isOfflineFallback = !repository.isOnline(),
                        diagnostics = diag
                    )
                } else {
                    screenState = MosqueScreenState.Error(
                        message = tr(
                            lang,
                            "মসজিদ খোঁজার সময় সমস্যা হয়েছে। আবার চেষ্টা করুন।",
                            "Error searching nearby mosques. Please try again."
                        ),
                        diagnostics = diag
                    )
                }
            }
        }
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            detectGpsAndLoad()
        } else {
            screenState = MosqueScreenState.NeedsPermission
        }
    }

    LaunchedEffect(Unit) {
        detectGpsAndLoad()
    }

    // Cancel any in-flight Overpass / GPS requests when leaving this screen
    DisposableEffect(Unit) {
        onDispose {
            activeSearchJob?.cancel()
            geocodeJob?.cancel()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME &&
                (screenState is MosqueScreenState.LocationOff || screenState is MosqueScreenState.NeedsPermission)
            ) {
                detectGpsAndLoad()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("mosque_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(lang, "পিছনে যান", "Back")
                    )
                }
                Column {
                    Text(
                        text = tr(lang, "নিকটবর্তী মসজিদ", "Mosque Finder"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = userPlaceLabel?.let {
                            "${tr(lang, "বর্তমান অবস্থান", "Near")}: $it"
                        } ?: tr(lang, "জিপিএস দিয়ে কাছের মসজিদ খুঁজুন", "Find nearby mosques via GPS"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { detectGpsAndLoad(forceRefresh = true) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("mosque_refresh_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = tr(lang, "রিফ্রেশ", "Refresh")
                )
            }
        }

        // Map / List Toggle Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = viewMode == MosqueViewMode.MAP,
                onClick = { viewMode = MosqueViewMode.MAP },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Map,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text(tr(lang, "ম্যাপ (Map)", "Map View")) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mosque_view_map")
            )
            FilterChip(
                selected = viewMode == MosqueViewMode.LIST,
                onClick = { viewMode = MosqueViewMode.LIST },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.FormatListBulleted,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                },
                label = { Text(tr(lang, "তালিকা (List)", "List View")) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("mosque_view_list")
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Search input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    tr(
                        lang,
                        "মসজিদের নাম বা এলাকা খুঁজুন...",
                        "Search mosque by name or area..."
                    )
                )
            },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = tr(lang, "মুছুন", "Clear"))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("mosque_search_input")
        )

        Spacer(modifier = Modifier.height(6.dp))

        // Radius Filter Row (500 m / 1 / 2 / 5 / 10 / 20 km)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item {
                Text(
                    text = tr(lang, "দূরত্ব:", "Radius:"),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(MosqueRepository.RADIUS_STEPS_METERS) { r ->
                FilterChip(
                    selected = radiusMeters == r,
                    onClick = {
                        radiusMeters = r
                        val coords = userCoords
                        if (coords != null) {
                            loadMosquesFor(coords.first, coords.second, r)
                        } else {
                            detectGpsAndLoad()
                        }
                    },
                    label = {
                        Text(MosqueRepository.formatRadiusLabel(r, lang))
                    },
                    modifier = Modifier.testTag("mosque_radius_$r")
                )
            }
        }

        // GPS Coordinates + Accuracy Strip (and Low-Accuracy Warning if > 100 m)
        userCoords?.let { (lat, lon) ->
            val accMeters = resolvedGps?.accuracyMeters?.roundToInt()
            val latStr = String.format(Locale.US, "%.5f", lat)
            val lonStr = String.format(Locale.US, "%.5f", lon)
            val accText = if (accMeters != null) {
                val accNum = BanglaUtils.formatNumber(accMeters, lang)
                tr(lang, " • নির্ভুলতা: ±$accNum মি", " • Accuracy: ±$accNum m", " • सटीकता: ±$accNum मी")
            } else {
                ""
            }
            Text(
                text = tr(
                    lang,
                    "আপনার অবস্থান: $latStr, $lonStr$accText",
                    "Your GPS: $latStr, $lonStr$accText",
                    "आपका GPS: $latStr, $lonStr$accText"
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 2.dp)
                    .testTag("mosque_gps_accuracy_strip")
            )
            if (accMeters != null && accMeters > 100) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 3.dp)
                        .testTag("mosque_low_gps_accuracy_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WarningAmber,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tr(
                                lang,
                                "GPS নির্ভুলতা কম (±${BanglaUtils.toBanglaNumber(accMeters)} মি) — খোলা জায়গায় গিয়ে আবার চেষ্টা করুন",
                                "Low GPS accuracy (±$accMeters m) — move outdoors and refresh",
                                "GPS सटीकता कम है (±${BanglaUtils.toHindiNumber(accMeters)} मी) — बाहर जाकर रीफ्रेश करें"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(
                            onClick = { detectGpsAndLoad(forceRefresh = true) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(tr(lang, "রিফ্রেশ", "Refresh"), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        when (val state = screenState) {
            is MosqueScreenState.NeedsPermission -> {
                MosqueStatusCard(
                    icon = Icons.Default.MyLocation,
                    title = tr(lang, "লোকেশন অনুমতি প্রয়োজন", "Location Permission Needed"),
                    body = tr(
                        lang,
                        "আপনার কাছাকাছি মসজিদগুলো দূরত্ব অনুযায়ী দেখাতে জিপিএস লোকেশন অনুমতি দিন।",
                        "Grant location permission so we can find nearby mosques sorted by distance."
                    ),
                    primaryButtonLabel = tr(lang, "লোকেশন অনুমতি দিন", "Allow Location"),
                    onPrimaryClick = {
                        permLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    },
                    buttonTag = "mosque_allow_permission_button"
                )
            }

            is MosqueScreenState.LocationOff -> {
                MosqueStatusCard(
                    icon = Icons.Default.LocationOff,
                    title = tr(lang, "জিপিএস / লোকেশন বন্ধ আছে", "GPS / Location Is Turned Off"),
                    body = tr(
                        lang,
                        "কাছাকাছি মসজিদ খুঁজতে অনুগ্রহ করে ফোনের লোকেশন (GPS) চালু করুন।",
                        "Please turn on your device Location (GPS) to find nearby mosques."
                    ),
                    primaryButtonLabel = tr(lang, "লোকেশন সেটিংস খুলুন", "Open Location Settings"),
                    onPrimaryClick = {
                        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                    },
                    buttonTag = "mosque_open_location_settings"
                )
            }

            is MosqueScreenState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = tr(lang, "কাছাকাছি মসজিদ খোঁজা হচ্ছে...", "Searching for nearby mosques..."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = tr(
                                lang,
                                "সর্বোচ্চ ১৫ সেকেন্ডের মধ্যে ফলাফল দেখানো হবে",
                                "Results or saved list will load within 15 seconds"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is MosqueScreenState.Error -> {
                val gpsLine = userCoords?.let { (lat, lon) ->
                    "GPS: ${String.format(Locale.US, "%.5f, %.5f", lat, lon)}"
                }
                val baseDiag = if (state.diagnostics.isNotEmpty()) {
                    state.diagnostics.joinToString("\n") { it.formatLine(lang) }
                } else {
                    tr(
                        lang,
                        "অবস্থান যাচাই করে আবার চেষ্টা করুন অথবা সরাসরি Google Maps-এ খুঁজুন।",
                        "Please verify location and retry, or open directly in Google Maps."
                    )
                }
                val diagSummary = if (gpsLine != null) "$gpsLine\n$baseDiag" else baseDiag
                MosqueStatusCard(
                    icon = Icons.Default.Mosque,
                    title = state.message,
                    body = diagSummary,
                    primaryButtonLabel = tr(lang, "আবার চেষ্টা করুন", "Try Again"),
                    onPrimaryClick = { detectGpsAndLoad(forceRefresh = true) },
                    buttonTag = "mosque_error_retry"
                )
            }

            is MosqueScreenState.Loaded -> {
                val filtered = remember(state.mosques, searchQuery) {
                    MosqueRepository.filterMosques(state.mosques, searchQuery)
                }

                // Cache Age Notice Banner (only when returning cached data after live fallback)
                if (state.fromCache && state.cachedAtMs != null) {
                    val ageMin = ((System.currentTimeMillis() - state.cachedAtMs) / 60_000L).toInt().coerceAtLeast(1)
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 3.dp)
                            .testTag("mosque_cache_age_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "সংরক্ষিত ফলাফল (${BanglaUtils.toBanglaNumber(ageMin)} মিনিট আগের)",
                                    "Cached result ($ageMin min ago)",
                                    "कैश्ड परिणाम (${BanglaUtils.toHindiNumber(ageMin)} मिनट पहले)"
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { detectGpsAndLoad(forceRefresh = true) },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(tr(lang, "রিফ্রেশ", "Refresh"), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // Fallback banner with real server diagnostics + Retry + Open in Google Maps
                if (state.isBundledFallback) {
                    FallbackSavedListBanner(
                        isOffline = state.isOfflineFallback,
                        diagnostics = state.diagnostics,
                        isEnglish = !isBanglaLang(lang),
                        onRetry = { detectGpsAndLoad(forceRefresh = true) },
                        onOpenGoogleMaps = {
                            openExternalGoogleMapsNearMe(
                                context = context,
                                latitude = userCoords?.first ?: fallbackLat,
                                longitude = userCoords?.second ?: fallbackLon,
                                queryTerm = "mosque near me",
                                languageCode = lang,
                                onStatusMessage = onStatusMessage
                            )
                        },
                        testTagPrefix = "mosque"
                    )
                }

                // Auto-expanded radius notice banner
                if (state.wasExpanded && state.mosques.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("mosque_expanded_radius_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = formatRadiusExpansionBanner(
                                    requestedRadiusMeters = state.requestedRadiusMeters,
                                    effectiveRadiusMeters = state.effectiveRadiusMeters,
                                    isMosque = true,
                                    languageCode = lang
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                if (filtered.isEmpty()) {
                    MosqueStatusCard(
                        icon = Icons.Default.Mosque,
                        title = tr(lang, "এই এলাকায় মসজিদ পাওয়া যায়নি", "No Mosques Found Within 20 km"),
                        body = if (searchQuery.isNotBlank()) {
                            tr(lang, "আপনার অনুসন্ধানের সাথে মিলে এমন কোনো মসজিদ পাওয়া যায়নি।", "No mosques matched your search query.")
                        } else {
                            val mirrorNote = if (state.answeredMirror.isNotBlank()) " (${state.answeredMirror})" else ""
                            tr(
                                lang,
                                "২০ কিমি দূরত্বের মধ্যে ওপেনস্ট্রিটম্যাপে কোনো মসজিদ পাওয়া যায়নি$mirrorNote। সরাসরি Google Maps-এ খুঁজুন বা আবার চেষ্টা করুন।",
                                "No mosques found on OpenStreetMap within 20 km$mirrorNote. Try Google Maps or search again.",
                                "२० किमी के भीतर OpenStreetMap पर कोई मस्जिद नहीं मिली$mirrorNote। Google Maps आज़माएँ या फिर से खोजें।"
                            )
                        },
                        primaryButtonLabel = tr(lang, "পুনরায় খুঁজুন", "Search Again"),
                        onPrimaryClick = { detectGpsAndLoad(forceRefresh = true) },
                        buttonTag = "mosque_empty_retry"
                    )
                } else if (viewMode == MosqueViewMode.MAP) {
                    val coords = userCoords
                    val mapLat = coords?.first ?: filtered.first().latitude
                    val mapLon = coords?.second ?: filtered.first().longitude
                    val pins = remember(filtered, lang) {
                        filtered.map { m ->
                            val dist = formatDistanceKm(m.distanceKm, lang)
                            val dir = MosqueRepository.cardinalLabel(m.bearingFromUserDeg, lang)
                            val qiblaDeg = BanglaUtils.formatNumber(m.qiblaBearingDeg.toInt(), lang)
                            MapPlacePin(
                                id = m.id,
                                title = m.displayName(lang),
                                subtitle = m.address,
                                distanceLabel = "$dist ($dir)",
                                badge = "${tr(lang, "কিবলা", "Qibla")} $qiblaDeg°",
                                latitude = m.latitude,
                                longitude = m.longitude
                            )
                        }
                    }
                    NearbyPlacesMapView(
                        userLat = mapLat,
                        userLon = mapLon,
                        userLocationLabel = userPlaceLabel ?: tr(lang, "আপনার অবস্থান", "Your Location"),
                        pins = pins,
                        selectedPinId = selectedMapPinId,
                        isEnglish = !isBanglaLang(lang),
                        countBadgeText = tr(
                            lang,
                            "${BanglaUtils.formatNumber(filtered.size, "bn")}টি মসজিদ • কাছে: ${formatDistanceKm(filtered.first().distanceKm, "bn")}",
                            "${filtered.size} Mosques • Nearest: ${formatDistanceKm(filtered.first().distanceKm, "en")}",
                            "${BanglaUtils.toHindiNumber(filtered.size)} मस्जिदें • सबसे पास: ${formatDistanceKm(filtered.first().distanceKm, "hi")}"
                        ),
                        pinColor = MaterialTheme.colorScheme.primary,
                        mirrorSourceLabel = state.answeredMirror,
                        onSelectPin = { pinId -> selectedMapPinId = pinId },
                        onClearSelection = { selectedMapPinId = null },
                        onOpenDirections = { pin ->
                            openMosqueDirectionsInGoogleMaps(context, pin.latitude, pin.longitude, pin.title, lang, onStatusMessage)
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    val nearest = filtered.first()
                    val remaining = filtered.drop(1)
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Visible Diagnostic Summary Header (Mirror, Count, Radius, Nearest Distance, GPS Coords)
                        item {
                            val mirrorLabel = state.answeredMirror.ifBlank {
                                if (state.isBundledFallback) tr(lang, "অফলাইন তালিকা", "Offline saved list") else "OSM"
                            }
                            val radiusLabel = MosqueRepository.formatRadiusLabel(state.effectiveRadiusMeters, lang)
                            val nearestDist = formatDistanceKm(nearest.distanceKm, lang)
                            val gpsDiag = userCoords?.let { (lat, lon) ->
                                " • GPS: ${String.format(Locale.US, "%.5f, %.5f", lat, lon)}"
                            }.orEmpty()
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("mosque_diagnostic_header")
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "${BanglaUtils.formatNumber(filtered.size, "bn")}টি মসজিদ • কাছে: $nearestDist • রেডিয়াস: $radiusLabel • সোর্স: $mirrorLabel$gpsDiag",
                                        "${filtered.size} mosques • Nearest: $nearestDist • Radius: $radiusLabel • Source: $mirrorLabel$gpsDiag",
                                        "${BanglaUtils.toHindiNumber(filtered.size)} मस्जिदें • सबसे पास: $nearestDist • दायरा: $radiusLabel • स्रोत: $mirrorLabel$gpsDiag"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        // Highlighted "সবচেয়ে কাছের মসজিদ / Nearest Mosque" Card at TOP of list
                        item(key = "nearest_${nearest.id}") {
                            NearestMosqueHighlightCard(
                                mosque = nearest,
                                languageCode = lang,
                                onClick = { selectedMosque = nearest },
                                onOpenMaps = {
                                    openMosqueDirectionsInGoogleMaps(
                                        context,
                                        nearest.latitude,
                                        nearest.longitude,
                                        nearest.displayName(lang),
                                        lang,
                                        onStatusMessage
                                    )
                                }
                            )
                        }

                        items(remaining, key = { it.id }) { mosque ->
                            MosqueListCard(
                                mosque = mosque,
                                languageCode = lang,
                                onClick = { selectedMosque = mosque },
                                onOpenMaps = {
                                    openMosqueDirectionsInGoogleMaps(
                                        context,
                                        mosque.latitude,
                                        mosque.longitude,
                                        mosque.displayName(lang),
                                        lang,
                                        onStatusMessage
                                    )
                                }
                            )
                        }
                        item { Spacer(modifier = Modifier.height(16.dp)) }
                    }
                }
            }
        }
    }

    // Mosque Detail Sheet with Qibla direction + Directions
    selectedMosque?.let { mosque ->
        val distStr = formatDistanceKm(mosque.distanceKm, lang)
        val dirStr = MosqueRepository.cardinalLabel(mosque.bearingFromUserDeg, lang)
        val qiblaDirStr = MosqueRepository.cardinalLabel(mosque.qiblaBearingDeg, lang)
        val qiblaDegStr = BanglaUtils.formatNumber(mosque.qiblaBearingDeg.toInt(), lang)

        ModalBottomSheet(onDismissRequest = { selectedMosque = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mosque,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = mosque.displayName(lang),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (mosque.address.isNotBlank()) {
                            Text(
                                text = mosque.address,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = tr(lang, "দূরত্ব ও দিক", "Distance & Direction"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "$distStr • $dirStr",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    Icons.Default.Explore,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = tr(lang, "এখান থেকে কিবলা", "Qibla from here"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "$qiblaDegStr° ($qiblaDirStr)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            selectedMapPinId = mosque.id
                            selectedMosque = null
                            viewMode = MosqueViewMode.MAP
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "ম্যাপে দেখুন", "Show on Map"))
                    }
                    Button(
                        onClick = {
                            openMosqueDirectionsInGoogleMaps(
                                context,
                                mosque.latitude,
                                mosque.longitude,
                                mosque.displayName(lang),
                                lang,
                                onStatusMessage
                            )
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mosque_open_maps_button")
                    ) {
                        Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tr(lang, "দিকনির্দেশনা", "Directions"))
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun MosqueListCard(
    mosque: NearbyMosque,
    languageCode: String,
    onClick: () -> Unit,
    onOpenMaps: () -> Unit
) {
    val distStr = formatDistanceKm(mosque.distanceKm, languageCode)
    val dirStr = MosqueRepository.cardinalLabel(mosque.bearingFromUserDeg, languageCode)
    val qiblaDeg = BanglaUtils.formatNumber(mosque.qiblaBearingDeg.toInt(), languageCode)
    val qiblaDir = MosqueRepository.cardinalLabel(mosque.qiblaBearingDeg, languageCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("mosque_card_${mosque.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Mosque,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = mosque.displayName(languageCode),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                if (mosque.address.isNotBlank()) {
                    Text(
                        text = mosque.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "$distStr ($dirStr) • ${tr(languageCode, "কিবলা", "Qibla")} $qiblaDeg° $qiblaDir",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            OutlinedButton(
                onClick = onOpenMaps,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Default.Directions, contentDescription = tr(languageCode, "দিকনির্দেশনা", "Directions"), modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun MosqueStatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
    primaryButtonLabel: String,
    onPrimaryClick: () -> Unit,
    buttonTag: String
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(22.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(44.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Button(
                    onClick = onPrimaryClick,
                    modifier = Modifier.testTag(buttonTag)
                ) {
                    Text(primaryButtonLabel)
                }
            }
        }
    }
}

@Composable
private fun NearestMosqueHighlightCard(
    mosque: NearbyMosque,
    languageCode: String,
    onClick: () -> Unit,
    onOpenMaps: () -> Unit
) {
    val distStr = formatDistanceKm(mosque.distanceKm, languageCode)
    val dirStr = MosqueRepository.cardinalLabel(mosque.bearingFromUserDeg, languageCode)
    val qiblaDeg = BanglaUtils.formatNumber(mosque.qiblaBearingDeg.toInt(), languageCode)
    val qiblaDir = MosqueRepository.cardinalLabel(mosque.qiblaBearingDeg, languageCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("nearest_mosque_highlight_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NearMe,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = tr(languageCode, "সবচেয়ে কাছের মসজিদ", "Nearest Mosque"),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Text(
                    text = distStr,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Text(
                text = mosque.displayName(languageCode),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            if (mosque.address.isNotBlank()) {
                Text(
                    text = mosque.address,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }

            Text(
                text = "$distStr ($dirStr) • ${tr(languageCode, "কিবলা", "Qibla")} $qiblaDeg° $qiblaDir",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )

            Button(
                onClick = onOpenMaps,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("nearest_mosque_directions_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = tr(languageCode, "দিকনির্দেশনা (Directions)", "Directions"),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun formatDistanceKm(distanceKm: Double, languageCode: String): String {
    return MosqueRepository.formatDistanceMetersOrKm(distanceKm, languageCode)
}

private fun openMosqueDirectionsInGoogleMaps(
    context: Context,
    latitude: Double,
    longitude: Double,
    placeName: String,
    languageCode: String,
    onStatusMessage: (String) -> Unit
) {
    val navUri = Uri.parse("google.navigation:q=$latitude,$longitude")
    val navIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
        setPackage("com.google.android.apps.maps")
    }
    val label = Uri.encode(placeName)
    val geoUri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($label)")
    val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
    try {
        when {
            navIntent.resolveActivity(context.packageManager) != null -> context.startActivity(navIntent)
            geoIntent.resolveActivity(context.packageManager) != null -> context.startActivity(geoIntent)
            else -> {
                val webUri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude")
                context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
            }
        }
    } catch (_: Exception) {
        onStatusMessage(
            tr(languageCode, "দিকনির্দেশনা খোলা যায়নি", "Could not open directions")
        )
    }
}

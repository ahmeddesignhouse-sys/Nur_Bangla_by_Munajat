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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.data.repository.HalalRestaurantRepository
import com.example.data.repository.HalalSearchResult
import com.example.data.repository.MosqueRepository
import com.example.data.repository.NearbyHalalRestaurant
import com.example.data.repository.SourceAttemptDiagnostic
import com.example.ui.components.FallbackSavedListBanner
import com.example.ui.components.MapPlacePin
import com.example.ui.components.NearbyPlacesMapView
import com.example.ui.components.formatRadiusExpansionBanner
import com.example.ui.components.openExternalGoogleMapsNearMe
import com.example.ui.theme.StatusOnTimeColor
import com.example.util.BanglaUtils
import com.example.util.LocalAppLanguage
import com.example.util.LocationHelper
import com.example.util.PrayerTimeCalculator
import com.example.util.ResolvedGpsPoint
import com.example.util.isBanglaLang
import com.example.util.tr
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private enum class HalalViewMode { MAP, LIST }

private sealed class HalalScreenState {
    data object NeedsPermission : HalalScreenState()
    data object LocationOff : HalalScreenState()
    data object Loading : HalalScreenState()
    data class Loaded(
        val restaurants: List<NearbyHalalRestaurant>,
        val requestedRadiusMeters: Int,
        val effectiveRadiusMeters: Int,
        val answeredMirror: String = "",
        val fromCache: Boolean = false,
        val cachedAtMs: Long? = null,
        val isInBangladesh: Boolean = false,
        val isBundledFallback: Boolean = false,
        val isOfflineFallback: Boolean = false,
        val diagnostics: List<SourceAttemptDiagnostic> = emptyList()
    ) : HalalScreenState() {
        val wasExpanded: Boolean get() = !isBundledFallback && effectiveRadiusMeters > requestedRadiusMeters
    }
    data class Error(
        val message: String,
        val diagnostics: List<SourceAttemptDiagnostic> = emptyList()
    ) : HalalScreenState()
}

@Composable
fun HalalFinderScreen(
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
    val repository = remember(context) { HalalRestaurantRepository(context) }

    var screenState by remember { mutableStateOf<HalalScreenState>(HalalScreenState.Loading) }
    var viewMode by remember { mutableStateOf(HalalViewMode.LIST) }
    var searchQuery by remember { mutableStateOf("") }
    var radiusMeters by remember { mutableIntStateOf(5000) }
    var userCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var resolvedGps by remember { mutableStateOf<ResolvedGpsPoint?>(null) }
    var userPlaceLabel by remember { mutableStateOf(fallbackLocationLabel) }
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
            viewMode = HalalViewMode.LIST
            screenState = HalalScreenState.Loaded(
                restaurants = BundledPlacesCatalog.halalRestaurantsSorted(refLat, refLon),
                requestedRadiusMeters = radiusMeters,
                effectiveRadiusMeters = radiusMeters,
                answeredMirror = "",
                isInBangladesh = true,
                isBundledFallback = true,
                isOfflineFallback = true,
                diagnostics = offlineDiag
            )
        } else {
            screenState = HalalScreenState.Error(
                message = tr(
                    lang,
                    "ইন্টারনেট সংযোগ নেই। ইন্টারনেট চালু করে আবার চেষ্টা করুন অথবা Google Maps খুলুন।",
                    "No internet connection. Connect to the internet and retry, or open Google Maps."
                ),
                diagnostics = offlineDiag
            )
        }
    }

    fun applyHalalSearchResult(res: HalalSearchResult) {
        when (res) {
            is HalalSearchResult.Offline -> showOfflineBundledFallback()
            is HalalSearchResult.Success -> screenState = HalalScreenState.Loaded(
                restaurants = res.restaurants,
                requestedRadiusMeters = res.requestedRadiusMeters,
                effectiveRadiusMeters = res.effectiveRadiusMeters,
                answeredMirror = res.answeredMirror,
                fromCache = res.fromCache,
                cachedAtMs = res.cachedAtMs,
                isInBangladesh = res.isInBangladesh,
                diagnostics = res.diagnostics
            )
            is HalalSearchResult.FallbackBundled -> {
                viewMode = HalalViewMode.LIST
                screenState = HalalScreenState.Loaded(
                    restaurants = res.restaurants,
                    requestedRadiusMeters = radiusMeters,
                    effectiveRadiusMeters = radiusMeters,
                    answeredMirror = "",
                    isInBangladesh = res.isInBangladesh,
                    isBundledFallback = true,
                    isOfflineFallback = false,
                    diagnostics = res.diagnostics
                )
            }
            is HalalSearchResult.Error -> screenState = HalalScreenState.Error(
                message = tr(lang, res.messageBn, res.messageEn),
                diagnostics = res.diagnostics
            )
        }
    }

    fun loadHalalPlacesFor(lat: Double, lon: Double, radius: Int, forceRefresh: Boolean = false) {
        activeSearchJob?.cancel()
        activeSearchJob = scope.launch {
            if (!repository.isOnline()) {
                showOfflineBundledFallback()
                return@launch
            }
            screenState = HalalScreenState.Loading
            selectedMapPinId = null
            try {
                val res = repository.findNearbyHalalRestaurants(lat, lon, radius, forceRefresh = forceRefresh)
                applyHalalSearchResult(res)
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
                    viewMode = HalalViewMode.LIST
                    screenState = HalalScreenState.Loaded(
                        restaurants = BundledPlacesCatalog.halalRestaurantsSorted(lat, lon),
                        requestedRadiusMeters = radius,
                        effectiveRadiusMeters = radius,
                        isInBangladesh = true,
                        isBundledFallback = true,
                        isOfflineFallback = !repository.isOnline(),
                        diagnostics = diag
                    )
                } else {
                    screenState = HalalScreenState.Error(
                        message = tr(
                            lang,
                            "রেস্টুরেন্ট খোঁজার সময় সমস্যা হয়েছে। আবার চেষ্টা করুন।",
                            "Error searching nearby restaurants. Please try again."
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
            screenState = HalalScreenState.NeedsPermission
            return
        }
        if (!isLocationEnabled() && (fallbackLat == null || fallbackLon == null)) {
            activeSearchJob?.cancel()
            screenState = HalalScreenState.LocationOff
            return
        }
        activeSearchJob?.cancel()
        activeSearchJob = scope.launch {
            screenState = HalalScreenState.Loading
            selectedMapPinId = null
            val resolved = LocationHelper.resolveHighAccuracyLocation(
                context = context,
                fallbackLat = fallbackLat,
                fallbackLon = fallbackLon,
                forceFresh = forceRefresh
            )
            if (resolved == null) {
                screenState = if (!isLocationEnabled()) {
                    HalalScreenState.LocationOff
                } else {
                    HalalScreenState.Error(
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
                val res = repository.findNearbyHalalRestaurants(
                    userLat = resolved.latitude,
                    userLon = resolved.longitude,
                    radiusMeters = radiusMeters,
                    forceRefresh = forceRefresh
                )
                applyHalalSearchResult(res)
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
                    viewMode = HalalViewMode.LIST
                    screenState = HalalScreenState.Loaded(
                        restaurants = BundledPlacesCatalog.halalRestaurantsSorted(resolved.latitude, resolved.longitude),
                        requestedRadiusMeters = radiusMeters,
                        effectiveRadiusMeters = radiusMeters,
                        isInBangladesh = true,
                        isBundledFallback = true,
                        isOfflineFallback = !repository.isOnline(),
                        diagnostics = diag
                    )
                } else {
                    screenState = HalalScreenState.Error(
                        message = tr(
                            lang,
                            "রেস্টুরেন্ট খোঁজার সময় সমস্যা হয়েছে। আবার চেষ্টা করুন।",
                            "Error searching nearby restaurants. Please try again."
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
            screenState = HalalScreenState.NeedsPermission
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
                (screenState is HalalScreenState.LocationOff || screenState is HalalScreenState.NeedsPermission)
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
                        .testTag("halal_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(lang, "পিছনে যান", "Back")
                    )
                }
                Column {
                    Text(
                        text = tr(lang, "হালাল রেস্টুরেন্ট", "Halal Food Finder"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = userPlaceLabel?.let {
                            "${tr(lang, "বর্তমান অবস্থান", "Near")}: $it"
                        } ?: tr(lang, "জিপিএস দিয়ে কাছের হালাল খাবার খুঁজুন", "Find nearby halal restaurants via GPS"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(
                onClick = { detectGpsAndLoad(forceRefresh = true) },
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("halal_refresh_button")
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
                selected = viewMode == HalalViewMode.MAP,
                onClick = { viewMode = HalalViewMode.MAP },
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
                    .testTag("halal_view_map")
            )
            FilterChip(
                selected = viewMode == HalalViewMode.LIST,
                onClick = { viewMode = HalalViewMode.LIST },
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
                    .testTag("halal_view_list")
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
                        "নাম, এলাকা বা খাবারের ধরন খুঁজুন...",
                        "Search by name, area, or cuisine..."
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
                .testTag("halal_search_input")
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
                            loadHalalPlacesFor(coords.first, coords.second, r)
                        } else {
                            detectGpsAndLoad()
                        }
                    },
                    label = {
                        Text(MosqueRepository.formatRadiusLabel(r, lang))
                    },
                    modifier = Modifier.testTag("halal_radius_$r")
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
                    .testTag("halal_gps_accuracy_strip")
            )
            if (accMeters != null && accMeters > 100) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 3.dp)
                        .testTag("halal_low_gps_accuracy_banner")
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
            is HalalScreenState.NeedsPermission -> {
                HalalStatusCard(
                    icon = Icons.Default.MyLocation,
                    title = tr(lang, "লোকেশন অনুমতি প্রয়োজন", "Location Permission Needed"),
                    body = tr(
                        lang,
                        "আপনার কাছাকাছি হালাল রেস্টুরেন্টগুলো দূরত্ব অনুযায়ী দেখাতে জিপিএস লোকেশন অনুমতি দিন।",
                        "Grant location permission to discover nearby halal restaurants sorted by distance."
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
                    buttonTag = "halal_allow_permission_button"
                )
            }

            is HalalScreenState.LocationOff -> {
                HalalStatusCard(
                    icon = Icons.Default.LocationOff,
                    title = tr(lang, "জিপিএস / লোকেশন বন্ধ আছে", "GPS / Location Is Turned Off"),
                    body = tr(
                        lang,
                        "কাছাকাছি হালাল রেস্টুরেন্ট খুঁজতে অনুগ্রহ করে ফোনের লোকেশন (GPS) চালু করুন।",
                        "Please turn on your device Location (GPS) to find nearby halal restaurants."
                    ),
                    primaryButtonLabel = tr(lang, "লোকেশন সেটিংস খুলুন", "Open Location Settings"),
                    onPrimaryClick = {
                        context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                    },
                    buttonTag = "halal_open_location_settings"
                )
            }

            is HalalScreenState.Loading -> {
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
                            text = tr(
                                lang,
                                "কাছাকাছি হালাল রেস্টুরেন্ট খোঁজা হচ্ছে...",
                                "Searching for nearby halal restaurants..."
                            ),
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

            is HalalScreenState.Error -> {
                val diagSummary = if (state.diagnostics.isNotEmpty()) {
                    state.diagnostics.joinToString("\n") { it.formatLine(lang) }
                } else {
                    tr(
                        lang,
                        "অবস্থান যাচাই করে আবার চেষ্টা করুন অথবা সরাসরি Google Maps-এ খুঁজুন।",
                        "Please verify location and retry, or open directly in Google Maps."
                    )
                }
                HalalStatusCard(
                    icon = Icons.Default.Restaurant,
                    title = state.message,
                    body = diagSummary,
                    primaryButtonLabel = tr(lang, "আবার চেষ্টা করুন", "Try Again"),
                    onPrimaryClick = { detectGpsAndLoad(forceRefresh = true) },
                    buttonTag = "halal_error_retry"
                )
            }

            is HalalScreenState.Loaded -> {
                val filtered = remember(state.restaurants, searchQuery) {
                    HalalRestaurantRepository.filterRestaurants(state.restaurants, searchQuery)
                }
                val isBdHere = state.isInBangladesh || (userCoords?.let {
                    PrayerTimeCalculator.isInsideBangladesh(it.first, it.second)
                } == true)

                // Bangladesh Halal Note Banner: ALL restaurants in Bangladesh are Halal
                if (isBdHere) {
                    Surface(
                        color = StatusOnTimeColor.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 3.dp)
                            .testTag("halal_bangladesh_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = StatusOnTimeColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = tr(
                                    lang,
                                    "বাংলাদেশে সব রেস্টুরেন্টই হালাল",
                                    "All restaurants in Bangladesh are Halal"
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = StatusOnTimeColor
                            )
                        }
                    }
                }

                // Cache Age Notice Banner
                if (state.fromCache && state.cachedAtMs != null) {
                    val ageMin = ((System.currentTimeMillis() - state.cachedAtMs) / 60_000L).toInt().coerceAtLeast(1)
                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 3.dp)
                            .testTag("halal_cache_age_banner")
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
                                queryTerm = "halal restaurant near me",
                                languageCode = lang,
                                onStatusMessage = onStatusMessage
                            )
                        },
                        testTagPrefix = "halal"
                    )
                }

                // Auto-expanded radius notice banner
                if (state.wasExpanded && state.restaurants.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .testTag("halal_expanded_radius_banner")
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
                                    isMosque = false,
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
                    HalalStatusCard(
                        icon = Icons.Default.Restaurant,
                        title = tr(lang, "এই এলাকায় রেস্টুরেন্ট পাওয়া যায়নি", "No Restaurants Found Within 20 km"),
                        body = if (searchQuery.isNotBlank()) {
                            tr(
                                lang,
                                "আপনার অনুসন্ধানের সাথে মিলে এমন কোনো রেস্টুরেন্ট পাওয়া যায়নি।",
                                "No restaurants matched your search query."
                            )
                        } else {
                            tr(
                                lang,
                                "২০ কিমি দূরত্বের মধ্যে ওপেনস্ট্রিটম্যাপে কোনো রেস্টুরেন্ট পাওয়া যায়নি। আবার চেষ্টা করুন।",
                                "No restaurants found on OpenStreetMap within 20 km. Please try again."
                            )
                        },
                        primaryButtonLabel = tr(lang, "পুনরায় খুঁজুন", "Search Again"),
                        onPrimaryClick = { detectGpsAndLoad(forceRefresh = true) },
                        buttonTag = "halal_empty_retry"
                    )
                } else if (viewMode == HalalViewMode.MAP) {
                    val coords = userCoords
                    val mapLat = coords?.first ?: filtered.first().latitude
                    val mapLon = coords?.second ?: filtered.first().longitude
                    val pins = remember(filtered, lang) {
                        filtered.map { r ->
                            val dist = formatHalalDistanceKm(r.distanceKm, lang)
                            val dir = MosqueRepository.cardinalLabel(r.bearingFromUserDeg, lang)
                            val sub = listOf(r.cuisine, r.address)
                                .filter { it.isNotBlank() }
                                .joinToString(" • ")
                            MapPlacePin(
                                id = r.id,
                                title = r.displayName(lang),
                                subtitle = sub,
                                distanceLabel = "$dist ($dir)",
                                badge = r.halalBadge(lang),
                                latitude = r.latitude,
                                longitude = r.longitude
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
                            "${BanglaUtils.formatNumber(filtered.size, "bn")}টি রেস্টুরেন্ট",
                            "${filtered.size} Places",
                            "${BanglaUtils.toHindiNumber(filtered.size)} स्थान"
                        ),
                        pinColor = StatusOnTimeColor,
                        mirrorSourceLabel = state.answeredMirror,
                        onSelectPin = { pinId -> selectedMapPinId = pinId },
                        onClearSelection = { selectedMapPinId = null },
                        onOpenDirections = { pin ->
                            openHalalDirectionsInGoogleMaps(
                                context,
                                pin.latitude,
                                pin.longitude,
                                pin.title,
                                lang,
                                onStatusMessage
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            val mirrorLabel = state.answeredMirror.ifBlank {
                                if (state.isBundledFallback) tr(lang, "অফলাইন তালিকা", "Offline saved list") else "OSM"
                            }
                            val radiusLabel = MosqueRepository.formatRadiusLabel(state.effectiveRadiusMeters, lang)
                            val nearestDist = formatHalalDistanceKm(filtered.first().distanceKm, lang)
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("halal_diagnostic_header")
                            ) {
                                Text(
                                    text = tr(
                                        lang,
                                        "${BanglaUtils.formatNumber(filtered.size, "bn")}টি রেস্টুরেন্ট • কাছে: $nearestDist • রেডিয়াস: $radiusLabel • সোর্স: $mirrorLabel",
                                        "${filtered.size} restaurants • Nearest: $nearestDist • Radius: $radiusLabel • Source: $mirrorLabel",
                                        "${BanglaUtils.toHindiNumber(filtered.size)} रेस्तरां • सबसे पास: $nearestDist • दायरा: $radiusLabel • स्रोत: $mirrorLabel"
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        items(filtered, key = { it.id }) { place ->
                            HalalRestaurantCard(
                                place = place,
                                languageCode = lang,
                                onCardTap = {
                                    selectedMapPinId = place.id
                                    viewMode = HalalViewMode.MAP
                                },
                                onOpenMaps = {
                                    openHalalDirectionsInGoogleMaps(
                                        context,
                                        place.latitude,
                                        place.longitude,
                                        place.displayName(lang),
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
}

@Composable
private fun HalalRestaurantCard(
    place: NearbyHalalRestaurant,
    languageCode: String,
    onCardTap: () -> Unit,
    onOpenMaps: () -> Unit
) {
    val distStr = formatHalalDistanceKm(place.distanceKm, languageCode)
    val dirStr = MosqueRepository.cardinalLabel(place.bearingFromUserDeg, languageCode)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardTap)
            .testTag("halal_card_${place.id}"),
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
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = place.displayName(languageCode),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val badgeBg = if (place.isExplicitHalal) {
                        StatusOnTimeColor.copy(alpha = 0.14f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                    val badgeInk = if (place.isExplicitHalal) {
                        StatusOnTimeColor
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        color = badgeBg,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = if (place.isExplicitHalal) Icons.Default.Verified else Icons.Default.Info,
                                contentDescription = null,
                                tint = badgeInk,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = place.halalBadge(languageCode),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = badgeInk
                            )
                        }
                    }

                    place.rating?.let { ratingVal ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = BanglaUtils.formatDigits(ratingVal, languageCode),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }

                if (place.cuisine.isNotBlank()) {
                    Text(
                        text = place.cuisine,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (place.address.isNotBlank()) {
                    Text(
                        text = place.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "$distStr ($dirStr)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    place.openingHours?.let { hours ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = hours,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onOpenMaps,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier.testTag("halal_maps_${place.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Directions,
                    contentDescription = tr(languageCode, "দিকনির্দেশনা", "Directions"),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun HalalStatusCard(
    icon: ImageVector,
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

private fun formatHalalDistanceKm(distanceKm: Double, languageCode: String): String {
    return MosqueRepository.formatDistanceMetersOrKm(distanceKm, languageCode)
}

private fun openHalalDirectionsInGoogleMaps(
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

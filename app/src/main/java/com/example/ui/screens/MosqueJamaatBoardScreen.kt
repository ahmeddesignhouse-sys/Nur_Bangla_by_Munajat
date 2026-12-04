package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PreferencesDataStore
import com.example.data.model.WaqtType
import com.example.util.BanglaUtils
import com.example.util.JamaatTimesConfig
import com.example.util.LocalAppLanguage
import com.example.util.MosqueJamaatBoardCodec
import com.example.util.MosqueJamaatBoardEntry
import com.example.util.MosqueJamaatBoardRemoteRepository
import com.example.util.tr
import kotlinx.coroutines.launch

/**
 * Feature 15 — Live Mosque Jamaat Board (মসজিদের লাইভ জামাত বোর্ড).
 * Community-maintained mosque Jamaat timetable synced via Firestore (when signed in) with local
 * offline storage and one-tap apply into Feature 2's 5-minute Jamaat Reminder.
 * Never hardcodes any mosque names or fake schedules.
 */
@Composable
fun MosqueJamaatBoardScreen(
    localBoardsJson: String,
    defaultAreaLabel: String,
    isGuest: Boolean,
    currentUserId: String,
    onApplyJamaatSchedule: (JamaatTimesConfig) -> Unit,
    onStatusMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val lang = LocalAppLanguage.current
    val scope = rememberCoroutineScope()
    val prefs = remember(context) { PreferencesDataStore(context) }

    var cloudBoards by remember { mutableStateOf<List<MosqueJamaatBoardEntry>>(emptyList()) }
    var showAddDialog by remember { mutableStateOf(false) }

    val localBoards = remember(localBoardsJson) {
        MosqueJamaatBoardCodec.parseLocalBoards(localBoardsJson)
    }

    LaunchedEffect(isGuest, currentUserId) {
        if (!isGuest && currentUserId.isNotBlank()) {
            runCatching {
                val remoteRepo = MosqueJamaatBoardRemoteRepository(context)
                remoteRepo.observeCloudBoards().collect { remoteList ->
                    cloudBoards = remoteList
                }
            }
        } else {
            cloudBoards = emptyList()
        }
    }

    val allBoards = remember(localBoards, cloudBoards) {
        MosqueJamaatBoardCodec.mergeLocalAndCloud(localBoards, cloudBoards)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("mosque_jamaat_board_screen"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("jamaat_board_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = tr(lang, "ফিরে যান", "Back")
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr(lang, "মসজিদের লাইভ জামাত বোর্ড", "Live Mosque Jamaat Board"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isGuest) {
                            tr(
                                lang,
                                "লোকাল মোড • গুগল সাইন-ইন করলে সবার সাথে লাইভ শেয়ার হবে",
                                "Local Mode • Sign in with Google to sync live with community"
                            )
                        } else {
                            tr(
                                lang,
                                "ক্লাউড সিঙ্ক চালু • আপনার এলাকার মসজিদের জামাত সময় যুক্ত করুন",
                                "Cloud sync active • Add or apply your local mosque's Jamaat times"
                            )
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Button(
                onClick = { showAddDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("jamaat_board_add_button")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(tr(lang, "নতুন মসজিদের জামাত সময় যোগ করুন", "Add Mosque Jamaat Board"))
            }
        }

        if (allBoards.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jamaat_board_empty_state"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mosque,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = tr(
                                lang,
                                "এখনো কোনো মসজিদের জামাত বোর্ড যোগ করা হয়নি",
                                "No Mosque Jamaat Boards Yet"
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = tr(
                                lang,
                                "আপনার নিকটবর্তী মসজিদের ফজর, যোহর, আসর, মাগরিব, এশা ও জুমার জামাতের সময় যুক্ত করুন এবং এক ট্যাপেই জামাত রিমাইন্ডারে সেট করুন।",
                                "Add your nearby mosque's Fajr, Zuhr, Asr, Maghrib, Isha & Jumu'ah Jamaat times, then apply them to your 5-minute Jamaat Reminders in one tap."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(allBoards, key = { it.id }) { board ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("jamaat_board_card_${board.id}"),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = board.mosqueName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (board.areaLabel.isNotBlank()) {
                                    Text(
                                        text = board.areaLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (board.isSyncedToCloud) Icons.Default.CloudDone else Icons.Default.PhoneAndroid,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (board.isSyncedToCloud) tr(lang, "লাইভ", "Live") else tr(lang, "লোকাল", "Local"),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        HorizontalDivider()

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            WaqtType.entries.forEach { waqt ->
                                val min = board.minuteFor(waqt)
                                if (min != null) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = waqt.title(lang),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = BanglaUtils.formatTime12h(min, lang),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                            if (board.jumuahMinute != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = tr(lang, "জুমা", "Jumu'ah"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = BanglaUtils.formatTime12h(board.jumuahMinute, lang),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }

                        if (board.note.isNotBlank()) {
                            Text(
                                text = board.note,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = {
                                val config = board.toJamaatTimesConfig()
                                onApplyJamaatSchedule(config)
                                onStatusMessage(
                                    tr(
                                        lang,
                                        "${board.mosqueName}-এর জামাত সময় রিমাইন্ডারে সেট হয়েছে",
                                        "Applied ${board.mosqueName} Jamaat times to reminders"
                                    )
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("jamaat_board_apply_${board.id}")
                        ) {
                            Icon(Icons.Default.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(tr(lang, "আমার জামাত রিমাইন্ডারে সেট করুন", "Apply to My Jamaat Reminders"))
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddMosqueJamaatBoardDialog(
            lang = lang,
            defaultAreaLabel = defaultAreaLabel,
            isGuest = isGuest,
            onDismiss = { showAddDialog = false },
            onSave = { draft ->
                showAddDialog = false
                scope.launch {
                    val savedEntry = draft.copy(
                        updatedByUid = currentUserId,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                    var finalEntry = savedEntry
                    if (!isGuest && currentUserId.isNotBlank()) {
                        val remoteRepo = MosqueJamaatBoardRemoteRepository(context)
                        val res = remoteRepo.publishBoard(savedEntry)
                        if (res.isSuccess) {
                            finalEntry = savedEntry.copy(isSyncedToCloud = true)
                        }
                    }
                    val (updatedJson, _) = MosqueJamaatBoardCodec.upsertLocalBoard(localBoardsJson, finalEntry)
                    prefs.setMosqueJamaatBoardsJson(updatedJson)
                    onStatusMessage(
                        if (finalEntry.isSyncedToCloud) {
                            tr(lang, "মসজিদের জামাত বোর্ড লাইভ আপডেট হয়েছে", "Mosque Jamaat board published live")
                        } else {
                            tr(lang, "মসজিদের জামাত বোর্ড লোকালি সংরক্ষিত হয়েছে", "Mosque Jamaat board saved locally")
                        }
                    )
                }
            }
        )
    }
}

@Composable
private fun AddMosqueJamaatBoardDialog(
    lang: String,
    defaultAreaLabel: String,
    isGuest: Boolean,
    onDismiss: () -> Unit,
    onSave: (MosqueJamaatBoardEntry) -> Unit
) {
    var mosqueName by remember { mutableStateOf("") }
    var areaLabel by remember { mutableStateOf(defaultAreaLabel) }
    var fajrInput by remember { mutableStateOf("") }
    var dhuhrInput by remember { mutableStateOf("") }
    var asrInput by remember { mutableStateOf("") }
    var maghribInput by remember { mutableStateOf("") }
    var ishaInput by remember { mutableStateOf("") }
    var jumuahInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }

    fun parseHm(raw: String): Int? {
        val parts = raw.trim().split(":")
        if (parts.size != 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return h * 60 + m
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = tr(lang, "মসজিদের জামাত বোর্ড যোগ করুন", "Add Mosque Jamaat Board"),
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = mosqueName,
                        onValueChange = { mosqueName = it.take(120) },
                        label = { Text(tr(lang, "মসজিদের নাম *", "Mosque Name *")) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("jamaat_board_input_name")
                    )
                }
                item {
                    OutlinedTextField(
                        value = areaLabel,
                        onValueChange = { areaLabel = it.take(120) },
                        label = { Text(tr(lang, "এলাকা / জেলা", "Area / District")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item {
                    Text(
                        text = tr(
                            lang,
                            "২৪-ঘণ্টা ফরম্যাটে সময় লিখুন (যেমন: 05:15, 13:30, 16:45, 18:20, 20:00)",
                            "Enter 24h times HH:mm (e.g., 05:15, 13:30, 16:45, 18:20, 20:00)"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = fajrInput,
                            onValueChange = { fajrInput = it.take(5) },
                            label = { Text(tr(lang, "ফজর", "Fajr")) },
                            placeholder = { Text("05:15") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = dhuhrInput,
                            onValueChange = { dhuhrInput = it.take(5) },
                            label = { Text(tr(lang, "যোহর", "Zuhr")) },
                            placeholder = { Text("13:30") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = asrInput,
                            onValueChange = { asrInput = it.take(5) },
                            label = { Text(tr(lang, "আসর", "Asr")) },
                            placeholder = { Text("16:45") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = maghribInput,
                            onValueChange = { maghribInput = it.take(5) },
                            label = { Text(tr(lang, "মাগরিব", "Maghrib")) },
                            placeholder = { Text("18:20") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ishaInput,
                            onValueChange = { ishaInput = it.take(5) },
                            label = { Text(tr(lang, "এশা", "Isha")) },
                            placeholder = { Text("20:00") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = jumuahInput,
                            onValueChange = { jumuahInput = it.take(5) },
                            label = { Text(tr(lang, "জুমা", "Jumu'ah")) },
                            placeholder = { Text("13:15") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it.take(240) },
                        label = { Text(tr(lang, "নোট (ঐচ্ছিক)", "Note (Optional)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                enabled = mosqueName.trim().isNotEmpty(),
                onClick = {
                    onSave(
                        MosqueJamaatBoardEntry(
                            id = MosqueJamaatBoardCodec.generateBoardId(),
                            mosqueName = mosqueName.trim(),
                            areaLabel = areaLabel.trim(),
                            fajrMinute = parseHm(fajrInput),
                            dhuhrMinute = parseHm(dhuhrInput),
                            asrMinute = parseHm(asrInput),
                            maghribMinute = parseHm(maghribInput),
                            ishaMinute = parseHm(ishaInput),
                            jumuahMinute = parseHm(jumuahInput),
                            note = noteInput.trim()
                        )
                    )
                },
                modifier = Modifier.testTag("jamaat_board_save_button")
            ) {
                Text(
                    if (isGuest) tr(lang, "লোকালি সংরক্ষণ", "Save Locally")
                    else tr(lang, "লাইভ প্রকাশ করুন", "Publish Live")
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(lang, "বাতিল", "Cancel"))
            }
        }
    )
}

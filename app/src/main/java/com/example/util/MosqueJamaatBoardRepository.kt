package com.example.util

import android.content.Context
import com.example.R
import com.example.data.model.MosqueJamaatBoardDoc
import com.example.data.model.WaqtType
import com.example.data.remote.OperationType
import com.example.data.remote.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class MosqueJamaatBoardEntry(
    val id: String,
    val mosqueName: String,
    val areaLabel: String,
    val fajrMinute: Int? = null,
    val dhuhrMinute: Int? = null,
    val asrMinute: Int? = null,
    val maghribMinute: Int? = null,
    val ishaMinute: Int? = null,
    val jumuahMinute: Int? = null,
    val note: String = "",
    val updatedByUid: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
    val isSyncedToCloud: Boolean = false
) {
    fun minuteFor(waqt: WaqtType): Int? = when (waqt) {
        WaqtType.FAJR -> fajrMinute
        WaqtType.DHUHR -> dhuhrMinute
        WaqtType.ASR -> asrMinute
        WaqtType.MAGHRIB -> maghribMinute
        WaqtType.ISHA -> ishaMinute
    }

    /**
     * Converts this mosque's Jamaat schedule into Feature 2's [JamaatTimesConfig].
     * Any waqt whose Jamaat time is unset (null) is omitted so Feature 2 silently skips it.
     */
    fun toJamaatTimesConfig(): JamaatTimesConfig {
        val map = LinkedHashMap<WaqtType, Int>()
        fajrMinute?.takeIf { it in 0..1439 }?.let { map[WaqtType.FAJR] = it }
        dhuhrMinute?.takeIf { it in 0..1439 }?.let { map[WaqtType.DHUHR] = it }
        asrMinute?.takeIf { it in 0..1439 }?.let { map[WaqtType.ASR] = it }
        maghribMinute?.takeIf { it in 0..1439 }?.let { map[WaqtType.MAGHRIB] = it }
        ishaMinute?.takeIf { it in 0..1439 }?.let { map[WaqtType.ISHA] = it }
        return JamaatTimesConfig(
            mosqueName = mosqueName.trim(),
            timesByWaqtMinute = map
        )
    }

    fun toFirestoreDoc(uid: String): MosqueJamaatBoardDoc = MosqueJamaatBoardDoc(
        id = id,
        updatedByUid = uid,
        mosqueName = mosqueName,
        areaLabel = areaLabel,
        fajrMinute = (fajrMinute ?: -1).toLong(),
        dhuhrMinute = (dhuhrMinute ?: -1).toLong(),
        asrMinute = (asrMinute ?: -1).toLong(),
        maghribMinute = (maghribMinute ?: -1).toLong(),
        ishaMinute = (ishaMinute ?: -1).toLong(),
        jumuahMinute = (jumuahMinute ?: -1).toLong(),
        note = note
    )

    companion object {
        fun fromFirestoreDoc(doc: MosqueJamaatBoardDoc): MosqueJamaatBoardEntry {
            fun Long.toMinuteOrNull(): Int? = if (this in 0L..1439L) this.toInt() else null
            return MosqueJamaatBoardEntry(
                id = doc.id,
                mosqueName = doc.mosqueName,
                areaLabel = doc.areaLabel,
                fajrMinute = doc.fajrMinute.toMinuteOrNull(),
                dhuhrMinute = doc.dhuhrMinute.toMinuteOrNull(),
                asrMinute = doc.asrMinute.toMinuteOrNull(),
                maghribMinute = doc.maghribMinute.toMinuteOrNull(),
                ishaMinute = doc.ishaMinute.toMinuteOrNull(),
                jumuahMinute = doc.jumuahMinute.toMinuteOrNull(),
                note = doc.note,
                updatedByUid = doc.updatedByUid,
                updatedAtMillis = doc.updatedAt?.toDate()?.time ?: System.currentTimeMillis(),
                isSyncedToCloud = true
            )
        }
    }
}

/**
 * Pure JSON serialization & merge logic for Feature 15 (Live Mosque Jamaat Board).
 * Never hardcodes fake mosques; starts empty until users or signed-in community members add boards.
 */
object MosqueJamaatBoardCodec {
    fun generateBoardId(): String = "board_${UUID.randomUUID().toString().replace("-", "").take(16)}"

    fun parseLocalBoards(json: String): List<MosqueJamaatBoardEntry> {
        if (json.isBlank() || json.trim() == "[]") return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            val out = ArrayList<MosqueJamaatBoardEntry>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                fun optMinute(key: String): Int? =
                    if (obj.has(key) && !obj.isNull(key)) obj.optInt(key, -1).takeIf { it in 0..1439 } else null
                val name = obj.optString("mosqueName").trim()
                if (name.isBlank()) continue
                out.add(
                    MosqueJamaatBoardEntry(
                        id = obj.optString("id").ifBlank { generateBoardId() },
                        mosqueName = name,
                        areaLabel = obj.optString("areaLabel"),
                        fajrMinute = optMinute("fajrMinute"),
                        dhuhrMinute = optMinute("dhuhrMinute"),
                        asrMinute = optMinute("asrMinute"),
                        maghribMinute = optMinute("maghribMinute"),
                        ishaMinute = optMinute("ishaMinute"),
                        jumuahMinute = optMinute("jumuahMinute"),
                        note = obj.optString("note"),
                        updatedByUid = obj.optString("updatedByUid"),
                        updatedAtMillis = obj.optLong("updatedAtMillis", 0L),
                        isSyncedToCloud = obj.optBoolean("isSyncedToCloud", false)
                    )
                )
            }
            out.sortedByDescending { it.updatedAtMillis }
        }.getOrElse { emptyList() }
    }

    fun serializeLocalBoards(boards: List<MosqueJamaatBoardEntry>): String {
        val arr = JSONArray()
        boards.forEach { b ->
            val obj = JSONObject()
            obj.put("id", b.id)
            obj.put("mosqueName", b.mosqueName)
            obj.put("areaLabel", b.areaLabel)
            b.fajrMinute?.let { obj.put("fajrMinute", it) }
            b.dhuhrMinute?.let { obj.put("dhuhrMinute", it) }
            b.asrMinute?.let { obj.put("asrMinute", it) }
            b.maghribMinute?.let { obj.put("maghribMinute", it) }
            b.ishaMinute?.let { obj.put("ishaMinute", it) }
            b.jumuahMinute?.let { obj.put("jumuahMinute", it) }
            obj.put("note", b.note)
            obj.put("updatedByUid", b.updatedByUid)
            obj.put("updatedAtMillis", b.updatedAtMillis)
            obj.put("isSyncedToCloud", b.isSyncedToCloud)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun upsertLocalBoard(
        existingJson: String,
        entry: MosqueJamaatBoardEntry
    ): Pair<String, List<MosqueJamaatBoardEntry>> {
        val current = parseLocalBoards(existingJson).toMutableList()
        val idx = current.indexOfFirst { it.id == entry.id }
        if (idx >= 0) {
            current[idx] = entry
        } else {
            current.add(0, entry)
        }
        val sorted = current.sortedByDescending { it.updatedAtMillis }
        return serializeLocalBoards(sorted) to sorted
    }

    fun mergeLocalAndCloud(
        localBoards: List<MosqueJamaatBoardEntry>,
        cloudBoards: List<MosqueJamaatBoardEntry>
    ): List<MosqueJamaatBoardEntry> {
        val byId = LinkedHashMap<String, MosqueJamaatBoardEntry>()
        cloudBoards.forEach { byId[it.id] = it }
        localBoards.forEach { local ->
            val existing = byId[local.id]
            if (existing == null || local.updatedAtMillis > existing.updatedAtMillis) {
                byId[local.id] = local
            }
        }
        return byId.values.sortedByDescending { it.updatedAtMillis }
    }
}

/**
 * Firestore-backed Live Mosque Jamaat Board repository.
 * Strictly uses the named database from R.string.firestore_database_id and gates all cloud
 * reads/writes behind Firebase Authentication.
 */
class MosqueJamaatBoardRemoteRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    fun observeCloudBoards(): Flow<List<MosqueJamaatBoardEntry>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = COLLECTION_PATH
        emitAll(
            db.collection(COLLECTION_PATH)
                .limit(50)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MosqueJamaatBoardDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).map { MosqueJamaatBoardEntry.fromFirestoreDoc(it) }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun publishBoard(entry: MosqueJamaatBoardEntry): Result<Unit> {
        val uid = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("Sign in with Google to publish live boards."))
        val safeId = entry.id.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            .ifBlank { MosqueJamaatBoardCodec.generateBoardId() }
        val docPath = "$COLLECTION_PATH/$safeId"
        return try {
            val doc = entry.copy(id = safeId).toFirestoreDoc(uid)
            val ref = db.collection(COLLECTION_PATH).document(safeId)
            val snap = ref.get().await()
            if (snap.exists()) {
                val ownerUid = snap.getString("updatedByUid").orEmpty()
                if (ownerUid == uid) {
                    ref.update(doc.toUpdateMap()).await()
                } else {
                    // Preserve ownership of existing board; create a new document ID for this user
                    val newId = MosqueJamaatBoardCodec.generateBoardId()
                    db.collection(COLLECTION_PATH).document(newId).set(doc.toCreateMap(uid)).await()
                }
            } else {
                ref.set(doc.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val COLLECTION_PATH = "mosque_jamaat_boards"
    }
}

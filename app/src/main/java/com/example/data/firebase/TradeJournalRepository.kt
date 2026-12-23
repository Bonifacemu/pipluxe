package com.example.data.firebase

import android.content.Context
import android.net.Uri
import com.example.R
import com.example.data.model.TradeDirection
import com.example.data.model.TradeEntry
import com.example.data.offline.SyncedSnapshot
import com.example.data.offline.WriteOutcome
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.PersistentCacheSettings
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.UUID

class TradeJournalRepository(
    private val db: FirebaseFirestore,
    private val appContext: Context
) {
    constructor(context: Context) : this(
        db = createPersistentFirestore(context.applicationContext),
        appContext = context.applicationContext
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google before accessing your Trading Journal.")
        }
        return uid
    }

    private fun tradesCollection(uid: String) =
        db.collection("users").document(uid).collection("trades")

    /**
     * Streams the current user's journal entries along with offline cache & pending write status.
     */
    fun observeTradesWithSync(): Flow<SyncedSnapshot<TradeEntry>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/trades"
        emitAll(
            tradesCollection(uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots(MetadataChanges.INCLUDE)
                .map { snapshot ->
                    val items = snapshot.toObjects(
                        TradeEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                    SyncedSnapshot(
                        items = items,
                        hasPendingWrites = snapshot.metadata.hasPendingWrites(),
                        isFromCache = snapshot.metadata.isFromCache
                    )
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
                    throw error
                }
        )
    }

    fun observeTrades(): Flow<List<TradeEntry>> = observeTradesWithSync().map { it.items }

    suspend fun flushPendingWrites(timeoutMs: Long = 8_000L): Boolean {
        return try {
            withTimeoutOrNull(timeoutMs) {
                db.waitForPendingWrites().await()
                true
            } ?: false
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun addTrade(
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String
    ): Result<WriteOutcome> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trades"
        return try {
            val uid = requireUserId()
            val cleanPair = pair.trim().uppercase()
            val cleanEntry = entryTime.trim()
            val cleanExit = exitTime.trim()
            val cleanNotes = notes.trim()
            val cleanScreenshot = screenshotUri.trim()

            validateTradeFields(cleanPair, cleanEntry, cleanExit, lotSize, profitLoss, cleanNotes, cleanScreenshot)

            val docRef = tradesCollection(uid).document()
            docPath = docRef.path

            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "pair" to cleanPair,
                "direction" to direction.name,
                "entryTime" to cleanEntry,
                "exitTime" to cleanExit,
                "lotSize" to lotSize,
                "profitLoss" to profitLoss,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (cleanNotes.isNotEmpty()) payload["notes"] = cleanNotes
            if (cleanScreenshot.isNotEmpty()) payload["screenshotUri"] = cleanScreenshot

            // Commit locally right away; wait briefly for cloud ack without blocking offline users.
            val task = docRef.set(payload)
            val synced = withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                task.await()
                true
            } ?: false
            Result.success(WriteOutcome(syncedToCloud = synced))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateTrade(
        tradeId: String,
        pair: String,
        direction: TradeDirection,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String
    ): Result<WriteOutcome> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trades/$tradeId"
        return try {
            val uid = requireUserId()
            require(tradeId.isNotBlank()) { "Trade ID cannot be blank" }
            val cleanPair = pair.trim().uppercase()
            val cleanEntry = entryTime.trim()
            val cleanExit = exitTime.trim()
            val cleanNotes = notes.trim()
            val cleanScreenshot = screenshotUri.trim()

            validateTradeFields(cleanPair, cleanEntry, cleanExit, lotSize, profitLoss, cleanNotes, cleanScreenshot)

            val docRef = tradesCollection(uid).document(tradeId)
            docPath = docRef.path

            val payload = mapOf<String, Any>(
                "pair" to cleanPair,
                "direction" to direction.name,
                "entryTime" to cleanEntry,
                "exitTime" to cleanExit,
                "lotSize" to lotSize,
                "profitLoss" to profitLoss,
                "notes" to cleanNotes,
                "screenshotUri" to cleanScreenshot,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val task = docRef.update(payload)
            val synced = withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                task.await()
                true
            } ?: false
            Result.success(WriteOutcome(syncedToCloud = synced))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteTrade(tradeId: String): Result<WriteOutcome> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/trades/$tradeId"
        return try {
            val uid = requireUserId()
            require(tradeId.isNotBlank()) { "Trade ID cannot be blank" }
            val docRef = tradesCollection(uid).document(tradeId)
            docPath = docRef.path
            val task = docRef.delete()
            val synced = withTimeoutOrNull(SERVER_ACK_TIMEOUT_MS) {
                task.await()
                true
            } ?: false
            Result.success(WriteOutcome(syncedToCloud = synced))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Copies a user-selected Photo Picker screenshot into app-private storage so the
     * thumbnail stays readable across sessions without broad storage permissions.
     */
    suspend fun persistPickedScreenshot(sourceUri: Uri): Result<String> = withContext(Dispatchers.IO) {
        try {
            val dir = File(appContext.filesDir, "screenshots").apply { mkdirs() }
            val outFile = File(dir, "chart_${UUID.randomUUID()}.jpg")
            val input = appContext.contentResolver.openInputStream(sourceUri)
                ?: return@withContext Result.failure(IllegalStateException("Unable to read selected image."))
            input.use { stream ->
                outFile.outputStream().use { out ->
                    stream.copyTo(out)
                }
            }
            Result.success(Uri.fromFile(outFile).toString())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun validateTradeFields(
        pair: String,
        entryTime: String,
        exitTime: String,
        lotSize: Double,
        profitLoss: Double,
        notes: String,
        screenshotUri: String
    ) {
        require(pair.length in 3..15) { "Currency pair must be between 3 and 15 characters." }
        require(entryTime.length in 1..40) { "Entry time is required (max 40 characters)." }
        require(exitTime.length in 1..40) { "Exit time is required (max 40 characters)." }
        require(lotSize.isFinite() && lotSize > 0.0 && lotSize <= 10_000.0) {
            "Lot size must be between 0.01 and 10,000."
        }
        require(profitLoss.isFinite() && profitLoss in -10_000_000.0..10_000_000.0) {
            "Profit/Loss value is out of allowed range."
        }
        require(notes.length <= 2000) { "Notes must be 2,000 characters or fewer." }
        require(screenshotUri.length <= 1000) { "Screenshot reference is too long." }
    }

    companion object {
        private const val SERVER_ACK_TIMEOUT_MS = 2_000L

        fun createPersistentFirestore(context: Context): FirebaseFirestore {
            val db = FirebaseFirestore.getInstance(
                context.applicationContext.getString(R.string.firestore_database_id)
            )
            try {
                val settings = FirebaseFirestoreSettings.Builder()
                    .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
                    .build()
                db.firestoreSettings = settings
            } catch (_: IllegalStateException) {
                // Already initialized; default persistent cache remains active.
            }
            return db
        }
    }
}

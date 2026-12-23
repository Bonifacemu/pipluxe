package com.example.data.firebase

import android.content.Context
import com.example.data.model.WatchlistItem
import com.example.data.offline.SyncedSnapshot
import com.example.data.offline.WriteOutcome
import com.example.domain.MarketCatalog
import com.example.domain.MarketInstrument
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class WatchlistRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        db = TradeJournalRepository.createPersistentFirestore(context.applicationContext)
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank()) {
            throw IllegalStateException("Please sign in with Google before updating your Watchlist.")
        }
        return uid
    }

    private fun watchlistCollection(uid: String) =
        db.collection("users").document(uid).collection("watchlist")

    fun observeWatchlistWithSync(): Flow<SyncedSnapshot<WatchlistItem>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/watchlist"
        emitAll(
            watchlistCollection(uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots(MetadataChanges.INCLUDE)
                .map { snapshot ->
                    val items = snapshot.toObjects(
                        WatchlistItem::class.java,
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

    fun observeWatchlist(): Flow<List<WatchlistItem>> = observeWatchlistWithSync().map { it.items }

    suspend fun addFavorite(instrument: MarketInstrument): Result<WriteOutcome> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/watchlist"
        return try {
            val uid = requireUserId()
            val cleanSymbol = instrument.symbol.trim().uppercase()
            val cleanCode = instrument.displayCode.trim().uppercase()
            val cleanName = instrument.name.trim()
            require(cleanSymbol.length in 1..24) { "Symbol must be between 1 and 24 characters." }
            require(cleanCode.length in 1..16) { "Ticker code must be between 1 and 16 characters." }
            require(cleanName.length in 1..60) { "Name must be between 1 and 60 characters." }

            val docId = MarketCatalog.toSafeDocId(cleanSymbol)
            val docRef = watchlistCollection(uid).document(docId)
            docPath = docRef.path

            val payload = mapOf<String, Any>(
                "userId" to uid,
                "symbol" to cleanSymbol,
                "displayCode" to cleanCode,
                "name" to cleanName,
                "category" to instrument.category.name,
                "createdAt" to FieldValue.serverTimestamp()
            )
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

    suspend fun removeFavorite(symbol: String): Result<WriteOutcome> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/watchlist"
        return try {
            val uid = requireUserId()
            val docId = MarketCatalog.toSafeDocId(symbol)
            val docRef = watchlistCollection(uid).document(docId)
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

    companion object {
        private const val SERVER_ACK_TIMEOUT_MS = 2_000L
    }
}

package com.example.data.offline

data class SyncedSnapshot<T>(
    val items: List<T>,
    val hasPendingWrites: Boolean = false,
    val isFromCache: Boolean = false
)

data class WriteOutcome(
    val syncedToCloud: Boolean
)

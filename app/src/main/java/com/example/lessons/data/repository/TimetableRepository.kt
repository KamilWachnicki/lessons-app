package com.example.lessons.data.repository

import com.example.lessons.data.Timetable
import kotlinx.coroutines.flow.Flow

interface TimetableRepository {

    /** Emits cached timetable from Room; re-emits on every DB change. */
    fun getTimetable(): Flow<Timetable?>

    /**
     * POSTs credentials to the server, writes the response to Room,
     * and saves credentials to DataStore.
     * Throws ApiException on server errors or network failures.
     */
    suspend fun fetchAndStore(login: String, pass: String)

    /** Returns true when the local cache is stale (older than 1 hour). */
    suspend fun isCacheStale(): Boolean

    /** Returns saved credentials, or null if not logged in yet. */
    suspend fun getSavedCredentials(): Pair<String, String>?

    suspend fun clearCredentials()

    /** Fetches the latest data from network using saved credentials. */
    suspend fun refresh()
}

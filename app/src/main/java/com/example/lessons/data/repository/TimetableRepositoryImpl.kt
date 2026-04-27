package com.example.lessons.data.repository

import androidx.room.withTransaction
import com.example.lessons.data.Timetable
import com.example.lessons.data.local.dao.LessonDao
import com.example.lessons.data.local.dao.TimetableMetaDao
import com.example.lessons.data.local.database.AppDatabase
import com.example.lessons.data.local.preferences.CredentialsDataStore
import com.example.lessons.data.mapper.buildTimetable
import com.example.lessons.data.mapper.toEntities
import com.example.lessons.data.remote.api.TimetableApi
import com.example.lessons.data.remote.dto.LoginRequest
import com.example.lessons.data.remote.toApiException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

private const val STALE_THRESHOLD_MS = 60 * 60 * 1_000L // 1 hour

@Singleton
class TimetableRepositoryImpl @Inject constructor(
    private val api: TimetableApi,
    private val lessonDao: LessonDao,
    private val metaDao: TimetableMetaDao,
    private val dataStore: CredentialsDataStore,
    private val db: AppDatabase
) : TimetableRepository {

    override fun getTimetable(): Flow<Timetable?> = combine(
        lessonDao.observeAll(), metaDao.observe()
    ) { lessons, meta ->
        if (meta == null) null else buildTimetable(meta, lessons)
    }

    override suspend fun fetchAndStore(login: String, pass: String) {
        try {
            val response = api.getTimetable(LoginRequest(login, pass))
            val (meta, lessons) = response.toEntities()

            db.withTransaction {
                metaDao.upsert(meta)
                lessonDao.replaceAll(lessons)
            }
            dataStore.save(login, pass)
        } catch (e: HttpException) {
            throw e.toApiException()
        }
    }

    override suspend fun isCacheStale(): Boolean {
        val lastUpdated = metaDao.get()?.lastUpdated ?: return true
        return System.currentTimeMillis() - lastUpdated > STALE_THRESHOLD_MS
    }

    override suspend fun getSavedCredentials(): Pair<String, String>? {
        dataStore.migrateLegacyIfNeeded()
        return dataStore.credentials.firstOrNull()?.let { it.login to it.pass }
    }

    override suspend fun clearCredentials() {
        dataStore.clear()
        db.withTransaction {
            lessonDao.deleteAll()
            metaDao.deleteAll()
        }
    }

    override suspend fun refresh() {
        val credentials = getSavedCredentials() ?: return
        fetchAndStore(credentials.first, credentials.second)
    }
}

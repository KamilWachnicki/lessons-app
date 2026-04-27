package com.example.lessons.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.example.lessons.data.local.entity.LessonEntity
import com.example.lessons.data.local.entity.TimetableMetaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LessonDao {

    @Query("SELECT * FROM lessons ORDER BY day, slotIndex")
    fun observeAll(): Flow<List<LessonEntity>>

    @Query("DELETE FROM lessons")
    suspend fun deleteAll()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(lessons: List<LessonEntity>)

    @Transaction
    suspend fun replaceAll(lessons: List<LessonEntity>) {
        deleteAll()
        insertAll(lessons)
    }
}

@Dao
interface TimetableMetaDao {

    @Query("SELECT * FROM timetable_meta WHERE id = 0")
    suspend fun get(): TimetableMetaEntity?

    @Query("SELECT * FROM timetable_meta WHERE id = 0")
    fun observe(): Flow<TimetableMetaEntity?>

    @Query("DELETE FROM timetable_meta")
    suspend fun deleteAll()

    @Upsert
    suspend fun upsert(meta: TimetableMetaEntity)
}

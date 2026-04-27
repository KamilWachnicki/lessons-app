package com.example.lessons.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.lessons.data.local.dao.LessonDao
import com.example.lessons.data.local.dao.TimetableMetaDao
import com.example.lessons.data.local.entity.LessonEntity
import com.example.lessons.data.local.entity.TimetableMetaEntity
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@Database(
    entities = [LessonEntity::class, TimetableMetaEntity::class], version = 1, exportSchema = true
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun lessonDao(): LessonDao
    abstract fun timetableMetaDao(): TimetableMetaDao
}

class StringListConverter {
    private val gson = Gson()
    private val type = object : TypeToken<List<String>>() {}.type

    @TypeConverter
    fun fromList(value: List<String>): String = gson.toJson(value)

    @TypeConverter
    fun toList(value: String): List<String> = gson.fromJson(value, type)
}
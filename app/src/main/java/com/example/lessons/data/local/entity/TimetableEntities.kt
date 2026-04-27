package com.example.lessons.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "lessons",
    primaryKeys = ["day", "slotIndex"]
)
data class LessonEntity(
    val day: String,
    val slotIndex: Int,
    val subject: String?,
    val teacher: String?,
    val room: String?,
    val time: String,
    val status: String,
    val statusDetails: String?
)

@Entity(tableName = "timetable_meta")
data class TimetableMetaEntity(
    @PrimaryKey val id: Int = 0,
    val hours: List<String>,
    val lastUpdated: Long
)
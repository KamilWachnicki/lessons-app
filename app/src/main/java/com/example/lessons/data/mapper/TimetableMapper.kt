package com.example.lessons.data.mapper

import com.example.lessons.data.Lesson
import com.example.lessons.data.LessonStatus
import com.example.lessons.data.StatusDetails
import com.example.lessons.data.Timetable
import com.example.lessons.data.local.entity.LessonEntity
import com.example.lessons.data.local.entity.TimetableMetaEntity
import com.example.lessons.data.remote.dto.LessonDto
import com.example.lessons.data.remote.dto.TimetableResponse

fun TimetableResponse.toEntities(): Pair<TimetableMetaEntity, List<LessonEntity>> {
    val meta = TimetableMetaEntity(
        id = 0,
        hours = hours,
        lastUpdated = System.currentTimeMillis()
    )
    val lessons = table.flatMap { (day, slots) ->
        slots.mapIndexedNotNull { index, dto ->
            dto?.toLessonEntity(day, index)
        }
    }
    return meta to lessons
}

fun LessonDto.toLessonEntity(day: String, slotIndex: Int) = LessonEntity(
    day = day,
    slotIndex = slotIndex,
    subject = subject,
    teacher = teacher,
    room = room,
    time = time,
    status = status,
    statusDetails = statusDetails?.nrLekcji
)

fun LessonEntity.toDomain() = Lesson(
    subject = subject,
    teacher = teacher,
    room = room,
    time = time,
    status = LessonStatus.from(status),
    statusDetails = statusDetails?.let { StatusDetails(it) }
)

fun buildTimetable(meta: TimetableMetaEntity, entities: List<LessonEntity>): Timetable {
    val hours = meta.hours
    val byDay = entities.groupBy { it.day }

    val table = byDay.mapValues { (_, slots) ->
        val slotMap = slots.associateBy { it.slotIndex }
        List(hours.size) { index -> slotMap[index]?.toDomain() }
    }

    return Timetable(hours = hours, table = table)
}
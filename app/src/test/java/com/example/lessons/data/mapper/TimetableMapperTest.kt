package com.example.lessons.data.mapper

import com.example.lessons.data.local.entity.LessonEntity
import com.example.lessons.data.local.entity.TimetableMetaEntity
import com.example.lessons.data.remote.dto.LessonDto
import com.example.lessons.data.remote.dto.TimetableResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TimetableMapperTest {

    @Test
    fun `toEntities maps metadata and only non-null lessons`() {
        val response = TimetableResponse(
            hours = listOf("08:00", "08:55"),
            table = mapOf(
                "Monday" to listOf(
                    LessonDto("Math", "Teacher", "101", "08:00","moved",null),
                    null
                )
            )
        )

        val (meta, lessons) = response.toEntities()

        assertEquals(listOf("08:00", "08:55"), meta.hours)
        assertEquals(1, lessons.size)
        assertEquals("Monday", lessons.first().day)
        assertEquals(0, lessons.first().slotIndex)
    }

    @Test
    fun `buildTimetable restores empty slots`() {
        val meta = TimetableMetaEntity(
            hours = listOf("08:00", "08:55"),
            lastUpdated = 0L
        )
        val entities = listOf(
            LessonEntity(
                day = "Monday",
                slotIndex = 0,
                subject = "Math",
                teacher = "Teacher",
                room = "101",
                time = "08:00",
                status = "moved",
                statusDetails = null
            )
        )

        val timetable = buildTimetable(meta, entities)
        val monday = timetable.table["Monday"]!!

        assertEquals(2, monday.size)
        assertEquals("Math", monday[0]?.subject)
        assertNull(monday[1])
    }
}

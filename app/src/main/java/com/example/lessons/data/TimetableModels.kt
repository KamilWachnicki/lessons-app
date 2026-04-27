package com.example.lessons.data

enum class LessonStatus {
    NORMAL, SUBSTITUTION, CANCELLED, MOVED, UNKNOWN;

    companion object {
        fun from(value: String?): LessonStatus = when (value) {
            "normal" -> NORMAL
            "substitution" -> SUBSTITUTION
            "cancelled" -> CANCELLED
            "moved" -> MOVED
            else -> UNKNOWN
        }
    }
}

data class StatusDetails(
    val nrLekcji: String? = null
)

data class Lesson(
    val subject: String?,
    val teacher: String?,
    val room: String?,
    val time: String,
    val status: LessonStatus,
    val statusDetails: StatusDetails?
)

data class Timetable(
    val hours: List<String>, val table: Map<String, List<Lesson?>>
)
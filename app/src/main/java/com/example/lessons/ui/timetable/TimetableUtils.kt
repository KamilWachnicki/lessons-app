package com.example.lessons.ui.timetable

import androidx.compose.ui.graphics.Color
import java.time.DayOfWeek
import java.time.LocalDate

val DAYS = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")

private val accentPalette = listOf(
    Color(0xFF6366F1), // indigo
    Color(0xFF10B981), // emerald
    Color(0xFFF59E0B), // amber
    Color(0xFFEF4444), // red
    Color(0xFF3B82F6), // blue
    Color(0xFF8B5CF6), // violet
    Color(0xFFEC4899), // pink
    Color(0xFF14B8A6), // teal
    Color(0xFFF97316), // orange
    Color(0xFF06B6D4), // cyan
    Color(0xFF84CC16), // lime
    Color(0xFFA855F7), // purple
    Color(0xFF0EA5E9), // sky
    Color(0xFFF43F5E), // rose
    Color(0xFF22C55E), // green
    Color(0xFFD946EF), // fuchsia
    Color(0xFF64748B), // slate
    Color(0xFFEA580C), // deep orange
    Color(0xFF0891B2), // dark cyan
    Color(0xFF7C3AED), // deep violet
)

/**
 * Polynomial rolling hash (prime=31) — gives much better distribution than
 * String.hashCode() for short, similar-looking subject names like "Math" / "Maths".
 */
fun subjectColor(subject: String): Color {
    val key = subject.trim().lowercase()
    var hash = 0L
    for (ch in key) {
        hash = hash * 31 + ch.code
    }
    return accentPalette[Math.floorMod(hash, accentPalette.size.toLong()).toInt()]
}

fun todayIndex(): Int = when (LocalDate.now().dayOfWeek) {
    DayOfWeek.MONDAY -> 0
    DayOfWeek.TUESDAY -> 1
    DayOfWeek.WEDNESDAY -> 2
    DayOfWeek.THURSDAY -> 3
    DayOfWeek.FRIDAY -> 4
    else -> 0
}
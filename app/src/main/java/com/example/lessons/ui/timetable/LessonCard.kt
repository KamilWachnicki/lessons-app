package com.example.lessons.ui.timetable

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lessons.R
import com.example.lessons.data.Lesson
import com.example.lessons.data.LessonStatus

@Composable
fun LessonCard(lessonNumber: Int, lesson: Lesson, modifier: Modifier = Modifier) {

    val safeSubject = lesson.subject ?: "Brak przedmiotu"
    val safeTeacher = lesson.teacher ?: "Brak nauczyciela"

    val formattedSubject = remember(lesson.subject) {
        safeSubject.trim().replaceFirstChar { it.uppercase() }
    }
    val cleanTeacher = remember(lesson.teacher) {
        safeTeacher.replace(Regex("\\s*\\(.*?\\)"), "").trim()
    }
    val accent = subjectColor(safeSubject)


    val statusLabel = when (lesson.status) {
        LessonStatus.MOVED -> "PRZESUNIĘCIE"
        LessonStatus.SUBSTITUTION -> "ZASTĘPSTWO"
        LessonStatus.CANCELLED -> "ODWOŁANA"
        LessonStatus.UNKNOWN -> "NIEZNANA"
        else -> null
    }

    val statusColor = when (lesson.status) {
        LessonStatus.MOVED -> MaterialTheme.colorScheme.tertiary
        LessonStatus.SUBSTITUTION -> Color(0xFF00B0FF)
        LessonStatus.CANCELLED -> MaterialTheme.colorScheme.error
        LessonStatus.UNKNOWN -> Color.Gray
        else -> Color.Transparent
    }

    val statusIcon = when (lesson.status) {
        LessonStatus.MOVED -> ImageVector.vectorResource(id = R.drawable.arrow_forward)
        LessonStatus.SUBSTITUTION -> ImageVector.vectorResource(id = R.drawable.substitute)
        LessonStatus.CANCELLED -> ImageVector.vectorResource(id = R.drawable.cancel)
        LessonStatus.UNKNOWN -> ImageVector.vectorResource(id = R.drawable.warning)
        else -> null
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left accent bar
            Box(
                modifier = Modifier
                    .width(8.dp)
                    .fillMaxHeight()
                    .background(
                        color = accent,
                        shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp)
                    )
            )

            // Lesson number bubble
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f))
            ) {
                Text(
                    text = lessonNumber.toString(),
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }

            // Subject + teacher + time badge
            Column(
                modifier = Modifier
                    .weight(1f) // Ensures this column only takes available space, preventing overlap
                    .padding(start = 12.dp, top = 14.dp, bottom = 14.dp, end = 8.dp)
            ) {
                Text(
                    text = formattedSubject,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = cleanTeacher,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                InfoBadge(
                    icon = ImageVector.vectorResource(id = R.drawable.schedule),
                    text = lesson.time,
                    color = accent
                )
            }

            // Right-side column for Status and Room Badges
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(top = 14.dp, bottom = 14.dp, end = 12.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Status badge — top-right corner (Only show if a status exists)
                if (statusLabel != null && statusIcon != null) {
                    InfoBadge(
                        icon = statusIcon, text = statusLabel, color = statusColor
                    )
                }

                // Pushes the room badge to the very bottom, even if the status badge is missing
                Spacer(modifier = Modifier.weight(1f))

                // Room badge — bottom-right corner
                InfoBadge(
                    icon = ImageVector.vectorResource(id = R.drawable.baseline_location_on_24),
                    text = lesson.room?.ifBlank { stringResource(R.string.room_missing) } ?: "Brak",
                    color = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
private fun InfoBadge(
    icon: ImageVector, text: String, color: Color, modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = color.copy(alpha = 0.08f),
        contentColor = color,
        modifier = modifier
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
        }
    }
}
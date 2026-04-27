package com.example.lessons.ui.timetable

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lessons.R
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.TemporalAdjusters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimetableScreen(
    onLogoutSuccess: () -> Unit, viewModel: TimetableViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedDay by rememberSaveable { mutableIntStateOf(todayIndex()) }

    val today = LocalDate.now().plusDays(1)

    val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val friday = today.with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY))
    val formatter = DateTimeFormatter.ofPattern("dd-MM")
    val start = monday.format(formatter)
    val end = friday.format(formatter)

    LaunchedEffect(uiState.error) {
        uiState.error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.dismissError()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                Column {
                    Text(
                        text = stringResource(R.string.timetable_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$start - $end",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }, actions = {
                if (uiState.isLoggingOut) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(20.dp), strokeWidth = 2.dp
                    )
                } else {
                    TextButton(
                        onClick = { viewModel.logout(onLogoutSuccess) }) {
                        Text(stringResource(R.string.logout_action))
                    }
                }
            }, colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.background
            )
            )
        }) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when {
                uiState.isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.timetable != null -> {
                    val timetable = uiState.timetable!!

                    Column(Modifier.fillMaxSize()) {
                        DaySelector(
                            selectedDay = selectedDay, onDaySelected = { selectedDay = it })

                        Text(
                            text = fullDayName(selectedDay),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        AnimatedContent(
                            targetState = selectedDay, transitionSpec = {
                                if (targetState > initialState) {
                                    slideInHorizontally { it } + fadeIn() togetherWith slideOutHorizontally { -it } + fadeOut()
                                } else {
                                    slideInHorizontally { -it } + fadeIn() togetherWith slideOutHorizontally { it } + fadeOut()
                                }
                            }, label = "day_transition"
                        ) { dayIndex ->

                            // OPTIMIZATION: Cache the list calculation.
                            // It only recalculates if the timetable or selected day changes.
                            val nonEmpty = remember(timetable, dayIndex) {
                                val lessons = timetable.table[DAYS[dayIndex]] ?: emptyList()
                                timetable.hours.zip(lessons).mapIndexedNotNull { i, (_, lesson) ->
                                    lesson?.let { i + 1 to it }
                                }
                            }

                            if (nonEmpty.isEmpty()) {
                                EmptyDay()
                            } else {
                                LazyColumn(
                                    contentPadding = PaddingValues(
                                        start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp
                                    ), verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    items(nonEmpty, key = { it.first }) { (index, lesson) ->
                                        LessonCard(lessonNumber = index - 1, lesson = lesson)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = stringResource(R.string.timetable_load_error),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(onClick = viewModel::refresh) {
                                Text(stringResource(R.string.retry_action))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun fullDayName(dayIndex: Int): String = when (dayIndex) {
    0 -> stringResource(R.string.day_full_monday)
    1 -> stringResource(R.string.day_full_tuesday)
    2 -> stringResource(R.string.day_full_wednesday)
    3 -> stringResource(R.string.day_full_thursday)
    else -> stringResource(R.string.day_full_friday)
}

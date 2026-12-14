package com.example.fokus_cuy.feature.statistik

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fokus_cuy.FokusCuyApplication
import com.example.fokus_cuy.domain.StreakCalculator
import com.example.fokus_cuy.domain.model.AuthProvider
import com.example.fokus_cuy.domain.model.DistractionNote
import com.example.fokus_cuy.domain.model.Quadrant
import com.example.fokus_cuy.domain.model.User
import com.example.fokus_cuy.domain.repository.DistractionRepository
import com.example.fokus_cuy.domain.repository.FocusSessionRepository
import com.example.fokus_cuy.domain.repository.TaskRepository
import com.example.fokus_cuy.domain.repository.UserRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class StatistikUiState(
    val userName: String = "Sobat Fokus",
    val currentUser: User? = null,
    val totalFocusHours: Double = 0.0,
    val weeklyTotalMinutes: Int = 0,
    val todayIndex: Int = 0,
    val selectedDate: String = "",
    val todayDate: String = "",
    val minDate: String = "",
    val weekRangeLabel: String = "",
    val isViewingCurrentWeek: Boolean = true,
    val canShiftPrevWeek: Boolean = false,
    val canShiftNextWeek: Boolean = false,
    val completedStepsCount: Int = 0,
    val streakDays: Int = 0,
    val weeklyMinutes: List<Int> = listOf(0, 0, 0, 0, 0, 0, 0),
    val parkedNotes: List<DistractionNote> = emptyList()
)

@OptIn(ExperimentalCoroutinesApi::class)
class StatistikViewModel(
    private val taskRepository: TaskRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val distractionRepository: DistractionRepository,
    private val userRepository: UserRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {

    private val today: LocalDate get() = LocalDate.now(clock)
    private val currentTodayFlow = MutableStateFlow(today)
    private val selectedAnchorDateFlow = MutableStateFlow(today)

    @Volatile
    private var minNavigableDate: LocalDate = today.withDayOfMonth(1)

    fun syncCurrentDate() {
        val latest = LocalDate.now(clock)
        val previous = currentTodayFlow.value
        if (previous != latest) {
            currentTodayFlow.value = latest
            if (selectedAnchorDateFlow.value == previous || selectedAnchorDateFlow.value.isAfter(latest)) {
                selectedAnchorDateFlow.value = latest
            }
        }
    }

    fun shiftWeek(deltaWeeks: Long) {
        val curToday = currentTodayFlow.value
        val currentWeekMonday = curToday.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val current = selectedAnchorDateFlow.value
        val viewingMonday = current.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        if (deltaWeeks < 0L) {
            if (!viewingMonday.isAfter(minNavigableDate)) return
            val target = current.plusWeeks(deltaWeeks)
            selectedAnchorDateFlow.value = if (target.isBefore(minNavigableDate)) minNavigableDate else target
        } else if (deltaWeeks > 0L) {
            if (!viewingMonday.isBefore(currentWeekMonday)) return
            val target = current.plusWeeks(deltaWeeks)
            selectedAnchorDateFlow.value = if (target.isAfter(curToday)) curToday else target
        }
    }

    fun selectDate(date: LocalDate) {
        val curToday = currentTodayFlow.value
        selectedAnchorDateFlow.value = when {
            date.isBefore(minNavigableDate) -> minNavigableDate
            date.isAfter(curToday) -> curToday
            else -> date
        }
    }

    fun jumpToCurrentWeek() {
        syncCurrentDate()
        selectedAnchorDateFlow.value = maxOf(currentTodayFlow.value, minNavigableDate)
    }

    private fun computeMinDate(user: User?, curToday: LocalDate): LocalDate {
        val createdMillis = user?.createdAt ?: clock.millis()
        val joinedMonthStart = Instant.ofEpochMilli(createdMillis)
            .atZone(clock.zone)
            .toLocalDate()
            .withDayOfMonth(1)
        val todayMonthStart = curToday.withDayOfMonth(1)
        return minOf(joinedMonthStart, todayMonthStart)
    }

    private fun formatShortMonth(monthValue: Int): String = when (monthValue) {
        1 -> "Jan"
        2 -> "Feb"
        3 -> "Mar"
        4 -> "Apr"
        5 -> "Mei"
        6 -> "Jun"
        7 -> "Jul"
        8 -> "Agu"
        9 -> "Sep"
        10 -> "Okt"
        11 -> "Nov"
        12 -> "Des"
        else -> ""
    }

    private fun formatWeekRangeLabel(monday: LocalDate, sunday: LocalDate): String {
        val startMonth = formatShortMonth(monday.monthValue)
        val endMonth = formatShortMonth(sunday.monthValue)
        return when {
            monday.year != sunday.year ->
                "${monday.dayOfMonth} $startMonth ${monday.year}–${sunday.dayOfMonth} $endMonth ${sunday.year}"
            monday.monthValue != sunday.monthValue ->
                "${monday.dayOfMonth} $startMonth–${sunday.dayOfMonth} $endMonth ${sunday.year}"
            else ->
                "${monday.dayOfMonth}–${sunday.dayOfMonth} $endMonth ${sunday.year}"
        }
    }

    private val userFlow = userRepository.observeCurrentUser()
    private val userIdFlow = userFlow
        .map { it?.id ?: "user_guest_local" }
        .distinctUntilChanged()
        .onEach { selectedAnchorDateFlow.value = currentTodayFlow.value }

    private val weeklySessionsFlow = combine(
        userIdFlow,
        selectedAnchorDateFlow,
        currentTodayFlow
    ) { uid, anchor, curToday ->
        val clampedAnchor = if (anchor.isAfter(curToday)) curToday else anchor
        val monday = clampedAnchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sunday = monday.plusDays(6)
        Triple(uid, monday, sunday)
    }.distinctUntilChanged().flatMapLatest { (uid, monday, sunday) ->
        focusSessionRepository.observeCompletedSessionsInRange(uid, monday, sunday)
    }

    private val streakFlow = combine(
        userIdFlow.flatMapLatest { uid -> focusSessionRepository.observeFocusDays(uid) },
        currentTodayFlow
    ) { days, curToday ->
        StreakCalculator.calculate(days, curToday)
    }

    private val tasksFlow = userIdFlow.flatMapLatest { uid ->
        taskRepository.observeAllActiveTasks(uid)
    }

    private val notesFlow = userIdFlow.flatMapLatest { uid ->
        distractionRepository.observeActiveNotes(uid)
    }

    private val summaryMetaFlow = combine(
        streakFlow,
        currentTodayFlow,
        selectedAnchorDateFlow
    ) { streak, curToday, anchor ->
        Triple(streak, curToday, anchor)
    }

    val uiState: StateFlow<StatistikUiState> = combine(
        userFlow,
        weeklySessionsFlow,
        summaryMetaFlow,
        tasksFlow,
        notesFlow
    ) { user, weeklySessions, summaryMeta, tasks, notes ->
        val (streak, curToday, rawAnchor) = summaryMeta
        val minDate = computeMinDate(user, curToday)
        minNavigableDate = minDate

        val effectiveAnchor = when {
            rawAnchor.isBefore(minDate) -> maxOf(curToday, minDate).also {
                if (selectedAnchorDateFlow.value != it) selectedAnchorDateFlow.value = it
            }
            rawAnchor.isAfter(curToday) -> curToday.also {
                if (selectedAnchorDateFlow.value != it) selectedAnchorDateFlow.value = it
            }
            else -> rawAnchor
        }

        val viewingMonday = effectiveAnchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val viewingSunday = viewingMonday.plusDays(6)
        val currentWeekMonday = curToday.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val isViewingCurrentWeek = (viewingMonday == currentWeekMonday)

        val minutesPerDay = IntArray(7)
        val zone = clock.zone
        for (session in weeklySessions) {
            val sessionDate = Instant.ofEpochMilli(session.startedAt).atZone(zone).toLocalDate()
            val idx = sessionDate.dayOfWeek.value - 1
            if (idx in 0..6) {
                minutesPerDay[idx] += session.actualDurationSec / 60
            }
        }

        val completedSteps = tasks.sumOf { task ->
            if (task.subtasks.isNotEmpty()) {
                task.subtasks.count { it.isCompleted }
            } else if (task.isCompleted) {
                1
            } else {
                0
            }
        }

        val weeklyTotalMinutes = minutesPerDay.sum()
        val hoursRounded = ((weeklyTotalMinutes / 60.0) * 10.0).toInt() / 10.0
        val defaultSelectedDayIndex = if (isViewingCurrentWeek) {
            (curToday.dayOfWeek.value - 1).coerceIn(0, 6)
        } else {
            val maxMin = minutesPerDay.max()
            if (maxMin > 0) minutesPerDay.indexOf(maxMin) else 0
        }

        StatistikUiState(
            userName = user?.name ?: "Sobat Fokus",
            currentUser = user,
            totalFocusHours = hoursRounded,
            weeklyTotalMinutes = weeklyTotalMinutes,
            todayIndex = defaultSelectedDayIndex,
            selectedDate = effectiveAnchor.toString(),
            todayDate = curToday.toString(),
            minDate = minDate.toString(),
            weekRangeLabel = formatWeekRangeLabel(viewingMonday, viewingSunday),
            isViewingCurrentWeek = isViewingCurrentWeek,
            canShiftPrevWeek = viewingMonday.isAfter(minDate),
            canShiftNextWeek = viewingMonday.isBefore(currentWeekMonday),
            completedStepsCount = completedSteps,
            streakDays = streak,
            weeklyMinutes = minutesPerDay.toList(),
            parkedNotes = notes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatistikUiState()
    )

    fun convertNoteToTask(noteId: String, quadrantCode: String) {
        val quadrant = runCatching { Quadrant.valueOf(quadrantCode.uppercase()) }
            .getOrDefault(Quadrant.Q4)
        viewModelScope.launch {
            distractionRepository.convertToTask(
                noteId = noteId,
                quadrant = quadrant,
                scheduledDate = today.toString()
            )
        }
    }

    fun resolveNote(noteId: String) {
        viewModelScope.launch {
            distractionRepository.resolveNote(noteId)
        }
    }

    fun loginStudent(
        name: String,
        email: String,
        campus: String,
        provider: AuthProvider,
        avatarUrl: String? = null
    ) {
        if (name.trim().isEmpty()) return
        viewModelScope.launch {
            userRepository.signInStudent(
                name = name,
                email = email,
                campus = campus,
                provider = provider,
                avatarUrl = avatarUrl
            )
        }
    }

    fun logoutToGuest() {
        viewModelScope.launch {
            userRepository.switchToGuest()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as FokusCuyApplication
                StatistikViewModel(
                    taskRepository = app.container.taskRepository,
                    focusSessionRepository = app.container.focusSessionRepository,
                    distractionRepository = app.container.distractionRepository,
                    userRepository = app.container.userRepository,
                    clock = app.container.clock
                )
            }
        }
    }
}

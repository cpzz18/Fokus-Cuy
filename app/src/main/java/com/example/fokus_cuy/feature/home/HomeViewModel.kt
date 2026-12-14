package com.example.fokus_cuy.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fokus_cuy.FokusCuyApplication
import com.example.fokus_cuy.domain.StreakCalculator
import com.example.fokus_cuy.domain.model.AuthProvider
import com.example.fokus_cuy.domain.model.Quadrant
import com.example.fokus_cuy.domain.model.Subtask
import com.example.fokus_cuy.domain.model.Task
import com.example.fokus_cuy.domain.model.TaskSource
import com.example.fokus_cuy.domain.model.User
import java.time.Instant
import java.util.UUID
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
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.TemporalAdjusters

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val taskRepository: TaskRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val userRepository: UserRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {

    private val today: LocalDate get() = LocalDate.now(clock)

    private val currentTodayFlow = MutableStateFlow(today)
    private val currentHourFlow = MutableStateFlow(LocalTime.now(clock).hour)
    private val selectedDateFlow = MutableStateFlow(today)
    private val quoteIndexFlow = MutableStateFlow(0)

    @Volatile
    private var minNavigableDate: LocalDate = today.withDayOfMonth(1)

    fun syncCurrentDateTime() {
        val latestToday = LocalDate.now(clock)
        val latestHour = LocalTime.now(clock).hour
        val previousToday = currentTodayFlow.value
        if (latestToday != previousToday) {
            currentTodayFlow.value = latestToday
            if (selectedDateFlow.value == previousToday) {
                selectedDateFlow.value = maxOf(latestToday, minNavigableDate)
            }
        }
        if (currentHourFlow.value != latestHour) {
            currentHourFlow.value = latestHour
        }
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

    private fun buildWeekDays(
        anchorDate: LocalDate,
        minDate: LocalDate = minNavigableDate,
        curToday: LocalDate = currentTodayFlow.value
    ): List<WeekDay> {
        val monday = anchorDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val days = mutableListOf<WeekDay>()
        for (i in 0..6) {
            val d = monday.plusDays(i.toLong())
            days.add(
                WeekDay(
                    dayName = formatDayShort(d.dayOfWeek),
                    dateNum = d.dayOfMonth.toString(),
                    dateString = d.toString(),
                    isToday = (d == curToday),
                    isEnabled = !d.isBefore(minDate)
                )
            )
        }
        return days
    }

    private fun formatDayShort(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "Sen"
        DayOfWeek.TUESDAY -> "Sel"
        DayOfWeek.WEDNESDAY -> "Rab"
        DayOfWeek.THURSDAY -> "Kam"
        DayOfWeek.FRIDAY -> "Jum"
        DayOfWeek.SATURDAY -> "Sab"
        DayOfWeek.SUNDAY -> "Min"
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

    private fun formatShortDate(date: LocalDate): String =
        "${date.dayOfMonth} ${formatShortMonth(date.monthValue)}"

    private fun formatDateStatusLabel(selectedDate: LocalDate, curToday: LocalDate): String {
        val shortDay = formatDayShort(selectedDate.dayOfWeek)
        val shortDate = formatShortDate(selectedDate)
        return when {
            selectedDate == curToday -> "Hari Ini • $shortDay, $shortDate"
            selectedDate.isBefore(curToday) -> "Riwayat • $shortDay, $shortDate"
            else -> "Terjadwal • $shortDay, $shortDate"
        }
    }

    private fun formatMonthYear(date: LocalDate): String {
        val monthName = when (date.monthValue) {
            1 -> "Januari"
            2 -> "Februari"
            3 -> "Maret"
            4 -> "April"
            5 -> "Mei"
            6 -> "Juni"
            7 -> "Juli"
            8 -> "Agustus"
            9 -> "September"
            10 -> "Oktober"
            11 -> "November"
            12 -> "Desember"
            else -> ""
        }
        return "$monthName ${date.year}"
    }

    private val currentUserFlow = userRepository.observeCurrentUser()
    private val userIdFlow = currentUserFlow.map { it?.id ?: DEFAULT_GUEST_ID }.distinctUntilChanged()

    private val tasksForSelectedDateFlow = combine(userIdFlow, selectedDateFlow) { userId, date ->
        userId to date.toString()
    }.distinctUntilChanged().flatMapLatest { (userId, dateString) ->
        taskRepository.observeTasksByDate(userId, dateString)
    }

    private val focusDaysFlow = userIdFlow.flatMapLatest { userId ->
        focusSessionRepository.observeFocusDays(userId)
    }

    private val weeklyFocusMinutesFlow = combine(userIdFlow, currentTodayFlow) { userId, curToday ->
        userId to curToday
    }.flatMapLatest { (userId, curToday) ->
        val monday = curToday.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val sunday = monday.plusDays(6)
        focusSessionRepository.observeCompletedSessionsInRange(userId, monday, sunday).map { sessions ->
            sessions.sumOf { (it.actualDurationSec / 60).coerceAtLeast(0) }
        }
    }

    private val focusSummaryFlow = combine(focusDaysFlow, weeklyFocusMinutesFlow) { days, weeklyMins ->
        days to weeklyMins
    }

    private val clockMetaFlow = combine(currentTodayFlow, currentHourFlow, quoteIndexFlow) { curToday, curHour, quoteIdx ->
        Triple(curToday, curHour, quoteIdx)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        currentUserFlow,
        selectedDateFlow,
        tasksForSelectedDateFlow,
        focusSummaryFlow,
        clockMetaFlow
    ) { user, selectedDate, tasks, focusSummary, clockMeta ->
        val (focusDays, weeklyFocusMinutes) = focusSummary
        val (curToday, curHour, quoteIdx) = clockMeta
        val userName = user?.name ?: "Sobat Fokus"
        val streak = StreakCalculator.calculate(focusDays, curToday)
        val minDate = computeMinDate(user, curToday)
        minNavigableDate = minDate
        val effectiveSelectedDate = if (selectedDate.isBefore(minDate)) {
            maxOf(curToday, minDate).also { clamped ->
                if (selectedDateFlow.value != clamped) {
                    selectedDateFlow.value = clamped
                }
            }
        } else {
            selectedDate
        }
        val weekStart = effectiveSelectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekDays = buildWeekDays(effectiveSelectedDate, minDate, curToday)
        val dayIdx = (effectiveSelectedDate.dayOfWeek.value - 1).coerceIn(0, 6)
        val selectedDateStr = effectiveSelectedDate.toString()
        val isViewingToday = (effectiveSelectedDate == curToday)
        val shortDateLabel = formatShortDate(effectiveSelectedDate)

        var totalSteps = 0
        var completedSteps = 0

        for (t in tasks) {
            if (t.subtasks.isNotEmpty()) {
                totalSteps += t.subtasks.size
                completedSteps += t.subtasks.count { it.isCompleted }
            } else {
                totalSteps += 1
                if (t.isCompleted) completedSteps += 1
            }
        }

        val progress = if (totalSteps > 0) {
            (completedSteps.toFloat() / totalSteps.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

        // Prioritas main task: Q1 belum selesai > Tugas apapun belum selesai > Tugas pertama
        val mainTask = tasks.firstOrNull { it.quadrant == Quadrant.Q1 && !it.isCompleted }
            ?: tasks.firstOrNull { !it.isCompleted }
            ?: tasks.firstOrNull()

        val hasMainTask = mainTask != null
        val nextIncompleteSubtask = mainTask?.subtasks?.firstOrNull { !it.isCompleted }
        val lastCompletedSubtask = mainTask?.subtasks?.lastOrNull { it.isCompleted }

        val mainTaskTitle = mainTask?.title ?: if (tasks.isEmpty()) {
            if (isViewingToday) "Belum ada tugas hari ini" else "Belum ada tugas pada $shortDateLabel"
        } else {
            "Semua tugas tuntas!"
        }
        val mainTaskNextStep = if (mainTask != null) {
            nextIncompleteSubtask?.title ?: if (mainTask.isCompleted) "Semua langkah selesai!" else "Langkah awal"
        } else {
            "Tekan + untuk membuat tugas baru"
        }

        val mainTaskCompletedSteps = mainTask?.subtasks?.count { it.isCompleted }
            ?: if (mainTask?.isCompleted == true) 1 else 0
        val mainTaskTotalSteps = if ((mainTask?.subtasks?.size ?: 0) > 0) mainTask!!.subtasks.size
            else if (hasMainTask) 1 else 0
        val mainTaskPomodoroCount = mainTask?.subtasks?.sumOf { it.pomodoroEstimate }?.takeIf { it > 0 }
            ?: if (hasMainTask) 1 else 0

        HomeUiState(
            userName = userName,
            currentUser = user,
            streakDays = streak,
            weeklyFocusMinutes = weeklyFocusMinutes,
            weekDays = weekDays,
            selectedDayIndex = dayIdx,
            selectedDate = selectedDateStr,
            todayDate = curToday.toString(),
            minDate = minDate.toString(),
            canShiftPrevWeek = weekStart.isAfter(minDate),
            selectedMonthYearLabel = formatMonthYear(effectiveSelectedDate),
            selectedDateShortLabel = shortDateLabel,
            selectedDateStatusLabel = formatDateStatusLabel(effectiveSelectedDate, curToday),
            isViewingToday = isViewingToday,
            quoteIndex = quoteIdx,
            progress = progress,
            completedSteps = completedSteps,
            totalSteps = totalSteps,
            hasMainTask = hasMainTask,
            mainTaskId = mainTask?.id,
            mainTaskTitle = mainTaskTitle,
            mainTaskNextStep = mainTaskNextStep,
            mainTaskQuadrant = mainTask?.quadrant ?: Quadrant.Q1,
            mainTaskSource = mainTask?.source ?: TaskSource.MANUAL,
            mainTaskCompletedSteps = mainTaskCompletedSteps,
            mainTaskTotalSteps = mainTaskTotalSteps,
            mainTaskPomodoroCount = mainTaskPomodoroCount,
            isMainTaskChecked = mainTask?.isCompleted ?: false,
            mainTaskFirstIncompleteSubtaskId = nextIncompleteSubtask?.id,
            mainTaskLastCompletedSubtaskId = lastCompletedSubtask?.id,
            currentHour = curHour
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(
            weekDays = buildWeekDays(today),
            selectedDayIndex = (today.dayOfWeek.value - 1).coerceIn(0, 6),
            selectedDate = today.toString(),
            todayDate = today.toString(),
            minDate = today.withDayOfMonth(1).toString(),
            canShiftPrevWeek = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).isAfter(today.withDayOfMonth(1)),
            selectedMonthYearLabel = formatMonthYear(today),
            selectedDateShortLabel = formatShortDate(today),
            selectedDateStatusLabel = formatDateStatusLabel(today, today),
            isViewingToday = true,
            currentHour = LocalTime.now(clock).hour
        )
    )

    fun selectDay(index: Int) {
        if (index in 0..6) {
            val monday = selectedDateFlow.value.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            val candidate = monday.plusDays(index.toLong())
            if (!candidate.isBefore(minNavigableDate)) {
                selectedDateFlow.value = candidate
            }
        }
    }

    fun shiftWeek(deltaWeeks: Long) {
        if (deltaWeeks < 0L) {
            val current = selectedDateFlow.value
            val currentWeekStart = current.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            if (!currentWeekStart.isAfter(minNavigableDate)) return
            val target = current.plusWeeks(deltaWeeks)
            selectedDateFlow.value = if (target.isBefore(minNavigableDate)) minNavigableDate else target
        } else {
            selectedDateFlow.update { it.plusWeeks(deltaWeeks) }
        }
    }

    fun selectDate(date: LocalDate) {
        selectedDateFlow.value = if (date.isBefore(minNavigableDate)) minNavigableDate else date
    }

    fun jumpToToday() {
        syncCurrentDateTime()
        selectedDateFlow.value = maxOf(currentTodayFlow.value, minNavigableDate)
    }

    fun nextQuote() {
        val count = uiState.value.quotes.size
        quoteIndexFlow.update { if (count > 0) (it + 1) % count else 0 }
    }

    fun toggleMainTask() {
        viewModelScope.launch {
            val state = uiState.value
            val taskId = state.mainTaskId ?: return@launch
            val subtaskIdToComplete = state.mainTaskFirstIncompleteSubtaskId
            val lastDoneSubtaskId = state.mainTaskLastCompletedSubtaskId

            if (subtaskIdToComplete != null) {
                // Centang langkah berikutnya
                taskRepository.toggleSubtask(subtaskIdToComplete, true)
            } else if (state.mainTaskTotalSteps > 0 && lastDoneSubtaskId != null) {
                // Semua langkah sudah selesai, batalkan centang langkah terakhir
                taskRepository.toggleSubtask(lastDoneSubtaskId, false)
            } else {
                // Tugas mandiri tanpa subtask
                taskRepository.toggleTaskCompletion(taskId, !state.isMainTaskChecked)
            }
        }
    }

    fun createTask(
        title: String,
        quadrant: Quadrant,
        subtasks: List<Pair<String, Int>> = emptyList(),
        source: TaskSource = TaskSource.MANUAL
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        viewModelScope.launch {
            val user = userRepository.ensureLocalGuestUser()
            val now = clock.millis()
            val taskId = UUID.randomUUID().toString()
            val selectedDate = uiState.value.selectedDate

            val domainSubtasks = subtasks
                .map { (subTitle, est) -> subTitle.trim() to est }
                .filter { (subTitle, _) -> subTitle.isNotEmpty() }
                .mapIndexed { index, (subTitle, est) ->
                    Subtask(
                        id = UUID.randomUUID().toString(),
                        taskId = taskId,
                        title = subTitle.take(255),
                        pomodoroEstimate = est.coerceIn(1, 4),
                        orderIndex = index,
                        isCompleted = false,
                        createdAt = now,
                        updatedAt = now
                    )
                }

            taskRepository.upsertTask(
                Task(
                    id = taskId,
                    userId = user.id,
                    title = cleanTitle.take(255),
                    quadrant = quadrant,
                    scheduledDate = selectedDate,
                    source = source,
                    isCompleted = false,
                    createdAt = now,
                    updatedAt = now,
                    subtasks = domainSubtasks
                )
            )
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
            val latestToday = today
            currentTodayFlow.value = latestToday
            selectedDateFlow.value = latestToday
        }
    }

    fun logoutToGuest() {
        viewModelScope.launch {
            userRepository.switchToGuest()
            val latestToday = today
            currentTodayFlow.value = latestToday
            selectedDateFlow.value = latestToday
        }
    }

    companion object {
        private const val DEFAULT_GUEST_ID = "user_guest_local"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as FokusCuyApplication
                val container = app.container
                HomeViewModel(
                    taskRepository = container.taskRepository,
                    focusSessionRepository = container.focusSessionRepository,
                    userRepository = container.userRepository,
                    clock = container.clock
                )
            }
        }
    }
}

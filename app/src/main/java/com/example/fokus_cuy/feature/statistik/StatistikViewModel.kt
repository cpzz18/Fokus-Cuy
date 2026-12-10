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
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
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
    private val mondayOfWeek: LocalDate get() = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    private val sundayOfWeek: LocalDate get() = mondayOfWeek.plusDays(6)

    private val userFlow = userRepository.observeCurrentUser()
    private val userIdFlow = userFlow
        .map { it?.id ?: "user_guest_local" }
        .distinctUntilChanged()

    private val totalMinutesFlow = userIdFlow.flatMapLatest { uid ->
        focusSessionRepository.observeTotalFocusMinutes(uid)
    }

    private val weeklySessionsFlow = userIdFlow.flatMapLatest { uid ->
        focusSessionRepository.observeCompletedSessionsInRange(uid, mondayOfWeek, sundayOfWeek)
    }

    private val streakFlow = userIdFlow.flatMapLatest { uid ->
        focusSessionRepository.observeFocusDays(uid).map { days ->
            StreakCalculator.calculate(days, today)
        }
    }

    private val tasksFlow = userIdFlow.flatMapLatest { uid ->
        taskRepository.observeAllActiveTasks(uid)
    }

    private val notesFlow = userIdFlow.flatMapLatest { uid ->
        distractionRepository.observeActiveNotes(uid)
    }

    val uiState: StateFlow<StatistikUiState> = combine(
        userFlow,
        weeklySessionsFlow,
        streakFlow,
        tasksFlow,
        notesFlow
    ) { user, weeklySessions, streak, tasks, notes ->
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

        StatistikUiState(
            userName = user?.name ?: "Sobat Fokus",
            currentUser = user,
            totalFocusHours = hoursRounded,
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
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val current = userRepository.ensureLocalGuestUser()
            val now = clock.millis()
            userRepository.upsertUser(
                current.copy(
                    name = cleanName.take(100),
                    email = email.trim().ifBlank { null },
                    campus = campus.trim().ifBlank { null },
                    avatarUrl = avatarUrl ?: current.avatarUrl,
                    authProvider = provider,
                    lastLoginAt = now,
                    updatedAt = now
                )
            )
        }
    }

    fun logoutToGuest() {
        viewModelScope.launch {
            val current = userRepository.ensureLocalGuestUser()
            val now = clock.millis()
            userRepository.upsertUser(
                current.copy(
                    name = "Sobat Fokus",
                    email = null,
                    campus = null,
                    authProvider = AuthProvider.GUEST,
                    updatedAt = now
                )
            )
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

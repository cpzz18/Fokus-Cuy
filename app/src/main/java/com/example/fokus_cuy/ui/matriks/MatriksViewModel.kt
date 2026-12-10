package com.example.fokus_cuy.ui.matriks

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
import com.example.fokus_cuy.domain.model.Subtask
import com.example.fokus_cuy.domain.model.Task
import com.example.fokus_cuy.domain.model.TaskSource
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
import java.time.LocalDate
import java.util.UUID

data class MatriksUiState(
    val isLoading: Boolean = true,
    val tasks: List<Task> = emptyList(),
    val activeNotes: List<DistractionNote> = emptyList(),
    val currentUser: User? = null,
    val streakDays: Int = 0
)

@OptIn(ExperimentalCoroutinesApi::class)
class MatriksViewModel(
    private val taskRepository: TaskRepository,
    private val distractionRepository: DistractionRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val userRepository: UserRepository,
    private val clock: Clock = Clock.systemDefaultZone()
) : ViewModel() {

    private val userFlow = userRepository.observeCurrentUser()
    private val userIdFlow = userFlow
        .map { it?.id ?: "user_guest_local" }
        .distinctUntilChanged()

    private val tasksFlow = userIdFlow.flatMapLatest { uid ->
        taskRepository.observeAllActiveTasks(uid)
    }

    private val notesFlow = userIdFlow.flatMapLatest { uid ->
        distractionRepository.observeActiveNotes(uid)
    }

    private val streakFlow = userIdFlow.flatMapLatest { uid ->
        focusSessionRepository.observeFocusDays(uid).map { days ->
            StreakCalculator.calculate(days, LocalDate.now(clock))
        }
    }

    val uiState: StateFlow<MatriksUiState> = combine(
        tasksFlow,
        notesFlow,
        userFlow,
        streakFlow
    ) { tasks, notes, user, streak ->
        MatriksUiState(
            isLoading = false,
            tasks = tasks,
            activeNotes = notes,
            currentUser = user,
            streakDays = streak
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MatriksUiState()
    )

    fun toggleTask(task: Task) {
        viewModelScope.launch {
            taskRepository.toggleTaskCompletion(task.id, !task.isCompleted)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.deleteTask(task.id)
        }
    }

    fun moveTaskQuadrant(task: Task, newQuadrant: Quadrant) {
        if (task.quadrant == newQuadrant) return
        viewModelScope.launch {
            taskRepository.upsertTask(
                task.copy(
                    quadrant = newQuadrant,
                    updatedAt = clock.millis()
                )
            )
        }
    }

    fun saveNewTask(
        title: String,
        quadrant: Quadrant,
        subtasks: List<Pair<String, Int>>,
        source: TaskSource = TaskSource.MANUAL,
        sourceFileName: String? = null
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return

        viewModelScope.launch {
            val user = userRepository.ensureLocalGuestUser()
            val now = clock.millis()
            val taskId = UUID.randomUUID().toString()
            val todayStr = LocalDate.now(clock).toString()

            val mappedSubtasks = subtasks.mapIndexedNotNull { index, (subTitle, pomodoros) ->
                val trimmed = subTitle.trim()
                if (trimmed.isEmpty()) null
                else Subtask(
                    id = UUID.randomUUID().toString(),
                    taskId = taskId,
                    title = trimmed.take(255),
                    pomodoroEstimate = pomodoros.coerceIn(1, 4),
                    orderIndex = index,
                    isCompleted = false,
                    createdAt = now,
                    updatedAt = now
                )
            }

            val newTask = Task(
                id = taskId,
                userId = user.id,
                title = cleanTitle.take(255),
                quadrant = quadrant,
                scheduledDate = todayStr,
                source = source,
                sourceFileName = sourceFileName,
                isCompleted = false,
                createdAt = now,
                updatedAt = now,
                subtasks = mappedSubtasks
            )
            taskRepository.upsertTask(newTask)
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
                MatriksViewModel(
                    taskRepository = app.container.taskRepository,
                    distractionRepository = app.container.distractionRepository,
                    focusSessionRepository = app.container.focusSessionRepository,
                    userRepository = app.container.userRepository,
                    clock = app.container.clock
                )
            }
        }
    }
}

package com.example.fokus_cuy.feature.fokus

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.fokus_cuy.FokusCuyApplication
import com.example.fokus_cuy.FokusMode
import com.example.fokus_cuy.FokusSubTask
import com.example.fokus_cuy.FokusTaskGroup
import com.example.fokus_cuy.domain.StreakCalculator
import com.example.fokus_cuy.domain.model.AuthProvider
import com.example.fokus_cuy.domain.model.DistractionNote
import com.example.fokus_cuy.domain.model.FocusMode
import com.example.fokus_cuy.domain.model.FocusSession
import com.example.fokus_cuy.domain.model.FocusStatus
import com.example.fokus_cuy.domain.model.Task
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

data class FokusStepBinding(
    val stepId: Int,
    val taskId: String,
    val subtaskId: String?
)

data class FokusUiState(
    val userName: String = "Sobat Fokus",
    val streakDays: Int = 0,
    val currentUser: User? = null,
    val taskGroups: List<FokusTaskGroup> = emptyList(),
    val stepBindings: Map<Int, FokusStepBinding> = emptyMap(),
    val initialSelectedStepId: Int = 1
)

@OptIn(ExperimentalCoroutinesApi::class)
class FokusViewModel(
    private val taskRepository: TaskRepository,
    private val focusSessionRepository: FocusSessionRepository,
    private val distractionRepository: DistractionRepository,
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

    private val streakFlow = userIdFlow.flatMapLatest { uid ->
        focusSessionRepository.observeFocusDays(uid).map { days ->
            StreakCalculator.calculate(days, LocalDate.now(clock))
        }
    }

    val uiState: StateFlow<FokusUiState> = combine(
        userFlow,
        tasksFlow,
        streakFlow
    ) { user, tasks, streak ->
        val (groups, bindings) = mapTasksToGroups(tasks)
        val firstStepId = groups.firstOrNull()?.steps?.firstOrNull()?.id ?: 1
        FokusUiState(
            userName = user?.name ?: "Sobat Fokus",
            streakDays = streak,
            currentUser = user,
            taskGroups = groups,
            stepBindings = bindings,
            initialSelectedStepId = firstStepId
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FokusUiState()
    )

    private fun mapTasksToGroups(tasks: List<Task>): Pair<List<FokusTaskGroup>, Map<Int, FokusStepBinding>> {
        var nextId = 1
        val bindings = mutableMapOf<Int, FokusStepBinding>()
        val groups = mutableListOf<FokusTaskGroup>()

        for (task in tasks.filter { !it.isCompleted }) {
            val incompleteSubtasks = task.subtasks.filter { !it.isCompleted }
            if (incompleteSubtasks.isNotEmpty()) {
                val steps = incompleteSubtasks.map { sub ->
                    val id = nextId++
                    bindings[id] = FokusStepBinding(stepId = id, taskId = task.id, subtaskId = sub.id)
                    FokusSubTask(
                        id = id,
                        title = sub.title,
                        minutes = (sub.pomodoroEstimate * 25).coerceAtLeast(15)
                    )
                }
                groups.add(FokusTaskGroup(title = task.title, steps = steps))
            } else {
                val id = nextId++
                bindings[id] = FokusStepBinding(stepId = id, taskId = task.id, subtaskId = null)
                groups.add(
                    FokusTaskGroup(
                        title = task.title,
                        steps = listOf(FokusSubTask(id = id, title = task.title, minutes = 25))
                    )
                )
            }
        }
        return groups to bindings
    }

    fun recordSessionCompleted(
        mode: FokusMode,
        durationSec: Int,
        selectedStepId: Int,
        markStepDone: Boolean
    ) {
        viewModelScope.launch {
            val user = userRepository.ensureLocalGuestUser()
            val now = clock.millis()
            val binding = uiState.value.stepBindings[selectedStepId]

            val domainMode = when (mode) {
                FokusMode.FOKUS -> FocusMode.POMODORO
                FokusMode.KILAT -> FocusMode.TWO_MINUTE
                FokusMode.ISTIRAHAT -> FocusMode.BREAK
            }

            val session = FocusSession(
                id = UUID.randomUUID().toString(),
                userId = user.id,
                taskId = binding?.taskId,
                subtaskId = binding?.subtaskId,
                mode = domainMode,
                plannedDurationSec = mode.minutes * 60,
                actualDurationSec = durationSec.coerceAtLeast(1),
                status = FocusStatus.COMPLETED,
                startedAt = now - (durationSec * 1000L),
                endedAt = now
            )
            focusSessionRepository.startSession(session)

            if (markStepDone && binding != null) {
                if (binding.subtaskId != null) {
                    taskRepository.toggleSubtask(binding.subtaskId, true)
                } else {
                    taskRepository.toggleTaskCompletion(binding.taskId, true)
                }
            }
        }
    }

    fun markStepDone(stepId: Int) {
        val binding = uiState.value.stepBindings[stepId] ?: return
        viewModelScope.launch {
            if (binding.subtaskId != null) {
                taskRepository.toggleSubtask(binding.subtaskId, true)
            } else {
                taskRepository.toggleTaskCompletion(binding.taskId, true)
            }
        }
    }

    fun saveParkedThought(content: String) {
        val clean = content.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val user = userRepository.ensureLocalGuestUser()
            val now = clock.millis()
            distractionRepository.createNote(
                DistractionNote(
                    id = UUID.randomUUID().toString(),
                    userId = user.id,
                    sessionId = null,
                    content = clean.take(500),
                    isResolved = false,
                    createdAt = now,
                    updatedAt = now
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
                FokusViewModel(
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

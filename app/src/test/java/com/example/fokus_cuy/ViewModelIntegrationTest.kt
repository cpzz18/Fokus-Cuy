package com.example.fokus_cuy

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.fokus_cuy.data.local.AppDatabase
import com.example.fokus_cuy.data.repository.DistractionRepositoryImpl
import com.example.fokus_cuy.data.repository.FocusSessionRepositoryImpl
import com.example.fokus_cuy.data.repository.TaskRepositoryImpl
import com.example.fokus_cuy.data.repository.UserRepositoryImpl
import com.example.fokus_cuy.domain.model.AuthProvider
import com.example.fokus_cuy.domain.model.Quadrant
import com.example.fokus_cuy.feature.fokus.FokusViewModel
import com.example.fokus_cuy.feature.home.HomeViewModel
import com.example.fokus_cuy.feature.statistik.StatistikViewModel
import com.example.fokus_cuy.ui.matriks.MatriksViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ViewModelIntegrationTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val fixedClock = Clock.fixed(
        Instant.parse("2026-12-10T08:00:00Z"),
        ZoneId.of("Asia/Jakarta")
    )

    private lateinit var database: AppDatabase
    private lateinit var taskRepo: TaskRepositoryImpl
    private lateinit var sessionRepo: FocusSessionRepositoryImpl
    private lateinit var distractionRepo: DistractionRepositoryImpl
    private lateinit var userRepo: UserRepositoryImpl

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        )
            .allowMainThreadQueries()
            .setTransactionExecutor { it.run() }
            .setQueryExecutor { it.run() }
            .build()

        taskRepo = TaskRepositoryImpl(database, fixedClock)
        sessionRepo = FocusSessionRepositoryImpl(database, fixedClock)
        distractionRepo = DistractionRepositoryImpl(database, fixedClock)
        userRepo = UserRepositoryImpl(database, fixedClock)
    }

    @After
    fun tearDown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `HomeViewModel creates task and reflects in uiState`() = runTest(testDispatcher) {
        userRepo.ensureLocalGuestUser()
        val vm = HomeViewModel(taskRepo, sessionRepo, userRepo, fixedClock)

        vm.createTask("Skripsi Bab 3", Quadrant.Q1, "Tulis metodologi", 2)

        val state = withTimeout(5_000) {
            vm.uiState.first { it.hasMainTask && it.mainTaskTitle == "Skripsi Bab 3" }
        }
        assertTrue(state.hasMainTask)
        assertEquals("Tulis metodologi", state.mainTaskNextStep)
    }

    @Test
    fun `MatriksViewModel saves, moves quadrant, deletes task, and manages login`() = runTest(testDispatcher) {
        userRepo.ensureLocalGuestUser()
        val vm = MatriksViewModel(taskRepo, distractionRepo, sessionRepo, userRepo, fixedClock)

        vm.saveNewTask("Basis Data", Quadrant.Q2, listOf("Buat ERD" to 2))
        var state = withTimeout(5_000) {
            vm.uiState.first { !it.isLoading && it.tasks.size == 1 }
        }
        assertEquals(Quadrant.Q2, state.tasks.first().quadrant)

        vm.moveTaskQuadrant(state.tasks.first(), Quadrant.Q1)
        state = withTimeout(5_000) {
            vm.uiState.first { it.tasks.firstOrNull()?.quadrant == Quadrant.Q1 }
        }
        assertEquals(Quadrant.Q1, state.tasks.first().quadrant)

        vm.loginStudent("Chand", "chand@kampus.ac.id", "Informatika", AuthProvider.GOOGLE_CAMPUS)
        state = withTimeout(5_000) {
            vm.uiState.first { it.currentUser?.name == "Chand" }
        }
        assertEquals(AuthProvider.GOOGLE_CAMPUS, state.currentUser?.authProvider)

        vm.logoutToGuest()
        state = withTimeout(5_000) {
            vm.uiState.first { it.currentUser?.authProvider == AuthProvider.GUEST }
        }
        assertEquals("Sobat Fokus", state.currentUser?.name)

        vm.deleteTask(state.tasks.first())
        state = withTimeout(5_000) {
            vm.uiState.first { it.tasks.isEmpty() }
        }
        assertTrue(state.tasks.isEmpty())
    }

    @Test
    fun `FokusViewModel and StatistikViewModel sync sessions and parked thoughts end-to-end`() = runTest(testDispatcher) {
        userRepo.ensureLocalGuestUser()
        val matriksVm = MatriksViewModel(taskRepo, distractionRepo, sessionRepo, userRepo, fixedClock)
        val fokusVm = FokusViewModel(taskRepo, sessionRepo, distractionRepo, userRepo, fixedClock)
        val statsVm = StatistikViewModel(taskRepo, sessionRepo, distractionRepo, userRepo, fixedClock)

        val initialStats = statsVm.uiState.first()
        assertEquals(0.0, initialStats.totalFocusHours, 0.01)
        assertEquals(listOf(0, 0, 0, 0, 0, 0, 0), initialStats.weeklyMinutes)

        matriksVm.saveNewTask("Tugas Akhir", Quadrant.Q1, listOf("Implementasi DAO" to 1))
        val fokusState = withTimeout(5_000) {
            fokusVm.uiState.first { it.taskGroups.isNotEmpty() }
        }

        fokusVm.recordSessionCompleted(
            FokusMode.FOKUS,
            1800,
            fokusState.initialSelectedStepId,
            markStepDone = true
        )
        fokusVm.saveParkedThought("Beli kopi nanti sore")

        val stats = withTimeout(5_000) {
            statsVm.uiState.first { it.totalFocusHours >= 0.5 && it.parkedNotes.size == 1 && it.completedStepsCount == 1 }
        }
        assertEquals(0.5, stats.totalFocusHours, 0.01)
        assertEquals(1, stats.completedStepsCount)
        assertEquals(1, stats.streakDays)

        statsVm.convertNoteToTask(stats.parkedNotes.first().id, "Q4")
        val updatedStats = withTimeout(5_000) {
            statsVm.uiState.first { it.parkedNotes.isEmpty() }
        }
        assertTrue(updatedStats.parkedNotes.isEmpty())

        val updatedMatriks = withTimeout(5_000) {
            matriksVm.uiState.first { it.tasks.size == 2 }
        }
        assertEquals(2, updatedMatriks.tasks.size)
    }
}

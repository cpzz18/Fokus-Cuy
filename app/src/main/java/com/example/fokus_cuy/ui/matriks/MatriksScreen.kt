package com.example.fokus_cuy.ui.matriks

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.fokus_cuy.data.remote.GeminiTaskBreakdownService
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fokus_cuy.core.designsystem.component.FokusTopBar
import com.example.fokus_cuy.core.designsystem.component.PressableSurface
import com.example.fokus_cuy.core.designsystem.theme.Dimens
import com.example.fokus_cuy.domain.model.User
import com.example.fokus_cuy.core.designsystem.icon.CheckIcon
import com.example.fokus_cuy.core.designsystem.icon.ClockIcon
import com.example.fokus_cuy.core.designsystem.icon.CompassIcon
import com.example.fokus_cuy.core.designsystem.icon.FlameIcon
import com.example.fokus_cuy.core.designsystem.icon.FokusLogoIcon
import com.example.fokus_cuy.core.designsystem.icon.GridIcon
import com.example.fokus_cuy.core.designsystem.icon.LayersIcon
import com.example.fokus_cuy.core.designsystem.icon.PlayTriangleIcon
import com.example.fokus_cuy.core.designsystem.icon.SparkleIcon
import com.example.fokus_cuy.core.designsystem.icon.SpeakerIcon
import com.example.fokus_cuy.core.designsystem.modifier.bounceClick
import com.example.fokus_cuy.core.designsystem.modifier.entrance
import com.example.fokus_cuy.core.designsystem.modifier.innerHighlight
import com.example.fokus_cuy.core.designsystem.theme.CardWhite
import com.example.fokus_cuy.core.designsystem.theme.CreamBg
import com.example.fokus_cuy.core.designsystem.theme.DarkText
import com.example.fokus_cuy.core.designsystem.theme.GrayText
import com.example.fokus_cuy.core.designsystem.theme.IconButtonBg
import com.example.fokus_cuy.core.designsystem.theme.InkBg
import com.example.fokus_cuy.core.designsystem.theme.InkBorder
import com.example.fokus_cuy.core.designsystem.theme.LightBorder
import com.example.fokus_cuy.core.designsystem.theme.OrangeAccent
import com.example.fokus_cuy.core.designsystem.theme.StreakBg
import com.example.fokus_cuy.core.designsystem.theme.StreakBorder
import com.example.fokus_cuy.core.designsystem.theme.YellowBorder
import com.example.fokus_cuy.core.designsystem.theme.YellowPrimary
import com.example.fokus_cuy.domain.model.Quadrant
import com.example.fokus_cuy.domain.model.Task
import com.example.fokus_cuy.domain.model.TaskSource
import com.example.fokus_cuy.feature.auth.LoginBottomSheet

/** Definisi 4 Kuadran Eisenhower sesuai dengan desain Figma */
enum class EisenhowerQuadrant(
    val code: String,
    val displayName: String,
    val badgeText: String,
    val subtitle: String,
    val bg: Color,
    val border: Color,
    val accent: Color
) {
    Q1(
        code = "q1",
        displayName = "Sikat Sekarang",
        badgeText = "Q1: SIKAT SEKARANG!",
        subtitle = "Penting & Mendesak",
        bg = Color(0xFFFFF0F0),
        border = Color(0xFFFECDD3),
        accent = Color(0xFFD9381E)
    ),
    Q2(
        code = "q2",
        displayName = "Cicil Terjadwal",
        badgeText = "Q2: CICIL TERJADWAL",
        subtitle = "Penting, Nggak Buru-buru",
        bg = Color(0xFFFFFDF0),
        border = Color(0xFFFDE68A),
        accent = Color(0xFFD97706)
    ),
    Q3(
        code = "q3",
        displayName = "Selesaikan Cepat",
        badgeText = "Q3: SELESAIKAN CEPAT",
        subtitle = "Mendesak, Bisa Dikebut",
        bg = Color(0xFFF0FDF4),
        border = Color(0xFFBBF7D0),
        accent = Color(0xFF15803D)
    ),
    Q4(
        code = "q4",
        displayName = "Simpan di Kulkas",
        badgeText = "Q4: SIMPAN DI KULKAS",
        subtitle = "Nanti Dulu / Hiburan",
        bg = Color(0xFFF9FAFB),
        border = Color(0xFFE5E7EB),
        accent = Color(0xFF4B5563)
    );

    companion object {
        fun fromCode(code: String): EisenhowerQuadrant {
            return entries.find { it.code.equals(code, ignoreCase = true) } ?: Q1
        }
    }
}

/** Data metadata tugas untuk subtask & sesi pomodoro */
data class TaskMetadata(
    val completedSubtasks: Int,
    val totalSubtasks: Int,
    val sessions: Int
)

private fun Task.toMetadata(): TaskMetadata = TaskMetadata(
    completedSubtasks = subtasks.count { it.isCompleted },
    totalSubtasks = subtasks.size,
    sessions = subtasks.sumOf { it.pomodoroEstimate }.coerceAtLeast(1)
)

private fun Quadrant.toEisenhower(): EisenhowerQuadrant = when (this) {
    Quadrant.Q1 -> EisenhowerQuadrant.Q1
    Quadrant.Q2 -> EisenhowerQuadrant.Q2
    Quadrant.Q3 -> EisenhowerQuadrant.Q3
    Quadrant.Q4 -> EisenhowerQuadrant.Q4
}

private fun EisenhowerQuadrant.toDomainQuadrant(): Quadrant = when (this) {
    EisenhowerQuadrant.Q1 -> Quadrant.Q1
    EisenhowerQuadrant.Q2 -> Quadrant.Q2
    EisenhowerQuadrant.Q3 -> Quadrant.Q3
    EisenhowerQuadrant.Q4 -> Quadrant.Q4
}

@Composable
fun MatriksScreen(
    modifier: Modifier = Modifier,
    viewModel: MatriksViewModel = viewModel(factory = MatriksViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val allTasksWithMeta = remember(uiState.tasks) {
        uiState.tasks.map { it to it.toMetadata() }
    }

    // viewMode: "grid" (Grid 2x2) atau "tab" (Tab Kuadran)
    var viewMode by remember { mutableStateOf("grid") }
    var activeQuadrantTab by remember { mutableStateOf(EisenhowerQuadrant.Q1) }

    // BottomSheet Dialog states
    var showImportBottomSheet by remember { mutableStateOf(false) }
    var initialQuadrantForImport by remember { mutableStateOf(EisenhowerQuadrant.Q1) }
    var isDirectPdfImport by remember { mutableStateOf(false) }

    var showProfileBottomSheet by remember { mutableStateOf(false) }
    var showCompassBottomSheet by remember { mutableStateOf(false) }
    var showLoginBottomSheet by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CreamBg)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp)
    ) {
        // 1. Header Konsisten (FokusTopBar + Judul Halaman)
        FokusTopBar(
            userName = uiState.currentUser?.name ?: "Sobat Fokus",
            streakDays = uiState.streakDays,
            onAvatarClick = { showProfileBottomSheet = true },
            onCompassClick = { showCompassBottomSheet = true }
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Dimens.ScreenHorizontalPadding)
                .padding(top = 4.dp, bottom = 8.dp)
        ) {
            Text(
                text = "Matriks Prioritas",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                letterSpacing = (-0.3).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Kelompokkan tugas berdasarkan tingkat urgensi dan dampaknya.",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = GrayText
            )
        }

        // 2. Sub-header "Peta Prioritasmu" & Tombol Impor PDF
        MatriksSectionHeader(
            onImportPdfClick = {
                initialQuadrantForImport = EisenhowerQuadrant.Q1
                isDirectPdfImport = true
                showImportBottomSheet = true
            }
        )

        // 3. Segmented Toggle (Grid 2x2 vs Tab Kuadran)
        ViewModeSwitcher(
            viewMode = viewMode,
            onViewModeChange = { viewMode = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )

        // 4. Tab Selector jika mode Tab Kuadran aktif
        if (viewMode == "tab") {
            QuadrantTabSelector(
                quadrants = EisenhowerQuadrant.entries,
                activeTab = activeQuadrantTab,
                tasks = allTasksWithMeta.map { it.first },
                onTabSelected = { activeQuadrantTab = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        // 5. Main Content Container
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = YellowPrimary)
            }
        } else {
            Crossfade(
                targetState = viewMode,
                animationSpec = tween(240),
                label = "matrixViewMode"
            ) { mode ->
                if (mode == "grid") {
                    Grid2x2Content(
                        tasksWithMeta = allTasksWithMeta,
                        onToggleTask = viewModel::toggleTask,
                        onDeleteTask = viewModel::deleteTask,
                        onMoveQuadrant = { task, newQ ->
                            viewModel.moveTaskQuadrant(task, newQ.toDomainQuadrant())
                        },
                        onAddInQuadrant = { q ->
                            initialQuadrantForImport = q
                            isDirectPdfImport = false
                            showImportBottomSheet = true
                        }
                    )
                } else {
                    TabSingleQuadrantContent(
                        quadrant = activeQuadrantTab,
                        tasksWithMeta = allTasksWithMeta.filter { it.first.quadrant.toEisenhower() == activeQuadrantTab },
                        onToggleTask = viewModel::toggleTask,
                        onDeleteTask = viewModel::deleteTask,
                        onMoveQuadrant = { task, newQ ->
                            viewModel.moveTaskQuadrant(task, newQ.toDomainQuadrant())
                        },
                        onAddInQuadrant = { q ->
                            initialQuadrantForImport = q
                            isDirectPdfImport = false
                            showImportBottomSheet = true
                        }
                    )
                }
            }
        }
    }

    // Modal BottomSheet Dialog "Ada Misi Baru Apa Hari Ini?"
    if (showImportBottomSheet) {
        ImportPdfBottomSheet(
            onDismissRequest = { showImportBottomSheet = false },
            initialQuadrant = initialQuadrantForImport,
            isDirectPdfImport = isDirectPdfImport,
            onSaveTask = { title, quadrant, subtasks ->
                viewModel.saveNewTask(
                    title = title,
                    quadrant = quadrant.toDomainQuadrant(),
                    subtasks = subtasks,
                    source = if (isDirectPdfImport) TaskSource.AI_PDF else TaskSource.MANUAL
                )
                showImportBottomSheet = false
            }
        )
    }

    // Modal BottomSheet Dialog "Profil Pengguna"
    if (showProfileBottomSheet) {
        ProfileBottomSheet(
            currentUser = uiState.currentUser,
            streakDays = uiState.streakDays,
            onDismissRequest = { showProfileBottomSheet = false },
            onSwitchAccount = {
                showProfileBottomSheet = false
                showLoginBottomSheet = true
            },
            onLogout = {
                viewModel.logoutToGuest()
                showProfileBottomSheet = false
            }
        )
    }

    // Modal BottomSheet Dialog "Panduan 4 Alur Prototipe PRD"
    if (showCompassBottomSheet) {
        CompassGuideBottomSheet(
            onDismissRequest = { showCompassBottomSheet = false },
            onOpenLogin = {
                showCompassBottomSheet = false
                showLoginBottomSheet = true
            }
        )
    }

    if (showLoginBottomSheet) {
        LoginBottomSheet(
            currentUser = uiState.currentUser,
            onDismissRequest = { showLoginBottomSheet = false },
            onLoginSuccess = viewModel::loginStudent,
            onLogout = viewModel::logoutToGuest
        )
    }
}

/** Header Sambutan Atas */
@Composable
private fun TopHeaderSection(
    onAvatarClick: () -> Unit = {},
    onCompassClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .entrance(0)
            .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 8.dp)
    ) {
        // Logo Capsule + Avatar & Status Icons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo Pill Capsule
            PressableSurface(
                onClick = { },
                color = InkBg,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, InkBorder),
                pressedScale = 0.96f
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .innerHighlight(alpha = 0.12f)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    FokusLogoIcon(size = 20.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "FOKUS",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 0.3.sp
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = "CUY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = YellowPrimary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            // Right Action Pills (Avatar D, Streak 5 Hari, Compass, Speaker)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Avatar 'D' Circle Button
                Surface(
                    color = YellowPrimary,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, YellowBorder),
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick(pressedScale = 0.88f) { onAvatarClick() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "D",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Black,
                            color = DarkText
                        )
                    }
                }

                // 5 Hari Streak Pill
                PressableSurface(
                    onClick = { },
                    color = StreakBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, StreakBorder),
                    pressedScale = 0.94f
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .innerHighlight(alpha = 0.8f)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        FlameIcon(size = 15.dp)
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "5 Hari",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText,
                            letterSpacing = 0.1.sp
                        )
                    }
                }

                // Compass Icon Circle Button
                PressableSurface(
                    onClick = { onCompassClick() },
                    color = IconButtonBg,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, LightBorder),
                    shadowElevation = 1.dp,
                    pressedScale = 0.88f,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CompassIcon(size = 18.dp, color = OrangeAccent)
                    }
                }

                // Speaker Icon Circle
                PressableSurface(
                    onClick = { },
                    color = IconButtonBg,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, LightBorder),
                    shadowElevation = 1.dp,
                    pressedScale = 0.88f,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        SpeakerIcon(size = 17.dp, color = GrayText)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Greeting Text
        Text(
            text = "Pagi, Dimas! Siap bikin hari ini produktif?",
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DarkText,
            letterSpacing = (-0.4).sp,
            lineHeight = 23.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Yuk, cicil langkah kecilmu hari ini agar target tercapai tanpa beban.",
            fontSize = 13.sp,
            color = GrayText,
            lineHeight = 18.sp
        )
    }
}

/** Sub-header Halaman Matriks ("Peta Prioritasmu" & Tombol Impor PDF) */
@Composable
private fun MatriksSectionHeader(
    onImportPdfClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .entrance(1)
            .padding(start = 18.dp, end = 18.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "Peta Prioritasmu",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText,
                letterSpacing = (-0.4).sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Pilih mana yang harus digas sekarang, mana yang bisa santai.",
                fontSize = 12.sp,
                color = GrayText
            )
        }

        // Tombol Impor Modul PDF
        Surface(
            color = Color(0xFFFFF6CC),
            shape = RoundedCornerShape(50),
            border = BorderStroke(1.dp, Color(0x66FFAA00)),
            shadowElevation = 1.dp,
            modifier = Modifier
                .padding(start = 8.dp)
                .bounceClick(pressedScale = 0.94f, shape = RoundedCornerShape(50)) { onImportPdfClick() }
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                SparkleIcon(size = 14.dp, color = Color(0xFFFFAA00))
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Impor Modul PDF",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
            }
        }
    }
}

/** Segmented Control Switcher (Grid 2x2 vs Tab Kuadran) */
@Composable
private fun ViewModeSwitcher(
    viewMode: String,
    onViewModeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LightBorder),
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val isGrid = viewMode == "grid"
            val isTab = viewMode == "tab"

            // Grid 2x2 Button
            Surface(
                color = if (isGrid) YellowPrimary else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
                border = if (isGrid) BorderStroke(1.dp, YellowBorder) else null,
                modifier = Modifier
                    .weight(1f)
                    .bounceClick(pressedScale = 0.95f, shape = RoundedCornerShape(12.dp)) {
                        onViewModeChange("grid")
                    }
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    GridIcon(size = 14.dp, color = if (isGrid) DarkText else GrayText)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Grid 2x2",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isGrid) DarkText else GrayText
                    )
                }
            }

            // Tab Kuadran Button
            Surface(
                color = if (isTab) YellowPrimary else Color.Transparent,
                shape = RoundedCornerShape(12.dp),
                border = if (isTab) BorderStroke(1.dp, YellowBorder) else null,
                modifier = Modifier
                    .weight(1f)
                    .bounceClick(pressedScale = 0.95f, shape = RoundedCornerShape(12.dp)) {
                        onViewModeChange("tab")
                    }
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    LayersIcon(size = 14.dp, color = if (isTab) DarkText else GrayText)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Tab Kuadran",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isTab) DarkText else GrayText
                    )
                }
            }
        }
    }
}

/** Tab Selector untuk Mode Tab Kuadran */
@Composable
private fun QuadrantTabSelector(
    quadrants: List<EisenhowerQuadrant>,
    activeTab: EisenhowerQuadrant,
    tasks: List<Task>,
    onTabSelected: (EisenhowerQuadrant) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        quadrants.forEach { q ->
            val isActive = activeTab == q
            val count = tasks.count { it.quadrant.toEisenhower() == q }

            Surface(
                color = if (isActive) q.bg else CardWhite,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (isActive) q.border else LightBorder),
                shadowElevation = if (isActive) 1.dp else 0.dp,
                modifier = Modifier
                    .weight(1f)
                    .bounceClick(pressedScale = 0.95f, shape = RoundedCornerShape(14.dp)) {
                        onTabSelected(q)
                    }
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
                ) {
                    Text(
                        text = q.code.uppercase(),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) q.accent else DarkText
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "$count tugas",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isActive) q.accent.copy(alpha = 0.85f) else GrayText
                    )
                }
            }
        }
    }
}

/** Tampilan Grid 2x2 (Vertikal List Kuadran) */
@Composable
private fun Grid2x2Content(
    tasksWithMeta: List<Pair<Task, TaskMetadata>>,
    onToggleTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onMoveQuadrant: (Task, EisenhowerQuadrant) -> Unit,
    onAddInQuadrant: (EisenhowerQuadrant) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        EisenhowerQuadrant.entries.forEachIndexed { index, q ->
            QuadrantSection(
                quadrant = q,
                tasks = tasksWithMeta.filter { it.first.quadrant.toEisenhower() == q },
                onToggleTask = onToggleTask,
                onDeleteTask = onDeleteTask,
                onMoveQuadrant = onMoveQuadrant,
                onAddClick = { onAddInQuadrant(q) },
                expanded = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .entrance(index + 2)
            )
        }
    }
}

/** Tampilan Single Quadrant untuk Mode Tab Kuadran */
@Composable
private fun TabSingleQuadrantContent(
    quadrant: EisenhowerQuadrant,
    tasksWithMeta: List<Pair<Task, TaskMetadata>>,
    onToggleTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onMoveQuadrant: (Task, EisenhowerQuadrant) -> Unit,
    onAddInQuadrant: (EisenhowerQuadrant) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        QuadrantSection(
            quadrant = quadrant,
            tasks = tasksWithMeta,
            onToggleTask = onToggleTask,
            onDeleteTask = onDeleteTask,
            onMoveQuadrant = onMoveQuadrant,
            onAddClick = { onAddInQuadrant(quadrant) },
            expanded = true,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/** Kartu Seksi Kuadran */
@Composable
private fun QuadrantSection(
    quadrant: EisenhowerQuadrant,
    tasks: List<Pair<Task, TaskMetadata>>,
    onToggleTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onMoveQuadrant: (Task, EisenhowerQuadrant) -> Unit,
    onAddClick: () -> Unit,
    expanded: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        color = quadrant.bg,
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, quadrant.border),
        shadowElevation = 1.dp,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .innerHighlight(alpha = 0.4f, corner = 22.dp)
                .padding(14.dp)
        ) {
            // Quadrant Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = Color.White.copy(alpha = 0.85f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = quadrant.badgeText,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Black,
                                color = quadrant.accent,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(${tasks.size})",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = quadrant.subtitle,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = GrayText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Plus Button (+)
                Surface(
                    color = Color.White.copy(alpha = 0.95f),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color(0x1A000000)),
                    modifier = Modifier.bounceClick(pressedScale = 0.9f, shape = CircleShape) { onAddClick() }
                ) {
                    Box(
                        modifier = Modifier.size(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "+",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Task list in quadrant
            if (tasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (expanded) 180.dp else 90.dp)
                        .background(Color.White.copy(alpha = 0.4f), shape = RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0x1A000000), shape = RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Belum ada misi di kuadran ini.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = GrayText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "+ Tambah tugas sekarang",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = quadrant.accent,
                            modifier = Modifier.bounceClick { onAddClick() }
                        )
                    }
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tasks.forEach { (task, meta) ->
                        MatriksTaskCard(
                            task = task,
                            metadata = meta,
                            quadrant = quadrant,
                            onToggle = { onToggleTask(task) },
                            onDelete = { onDeleteTask(task) },
                            onMoveQuadrant = { targetQ -> onMoveQuadrant(task, targetQ) }
                        )
                    }
                }
            }
        }
    }
}

/** Card Item Tugas di Kuadran */
@Composable
private fun MatriksTaskCard(
    task: Task,
    metadata: TaskMetadata,
    quadrant: EisenhowerQuadrant,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onMoveQuadrant: (EisenhowerQuadrant) -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    PressableSurface(
        onClick = onToggle,
        color = CardWhite,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, LightBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .innerHighlight(alpha = 0.4f, corner = 16.dp)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Title & Badges
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (task.isCompleted) GrayText else DarkText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )

                Spacer(modifier = Modifier.height(6.dp))

                // Badges Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Subtask counter pill (Green)
                    Surface(
                        color = Color(0xFFF0FDF4),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0xFFDCFCE7))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            CheckIcon(size = 10.dp, color = Color(0xFF15803D))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${metadata.completedSubtasks}/${metadata.totalSubtasks} beres",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF15803D)
                            )
                        }
                    }

                    // Pomodoro session pill (Yellow/Amber)
                    Surface(
                        color = Color(0xFFFFF6CC),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(0x40FFAA00))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            ClockIcon(size = 10.dp, color = Color(0xFFFFAA00))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${metadata.sessions} Sesi",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFD97706)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Action Buttons (Play Focus + Options Menu)
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Focus Play Button
                Surface(
                    color = Color(0xFFFFF6CC),
                    shape = CircleShape,
                    modifier = Modifier
                        .size(30.dp)
                        .bounceClick(pressedScale = 0.9f, shape = CircleShape) { }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PlayTriangleIcon(size = 11.dp, color = DarkText)
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Menu Opsi (3-dots)
                Box {
                    Surface(
                        color = Color.Transparent,
                        shape = CircleShape,
                        modifier = Modifier
                            .size(28.dp)
                            .bounceClick(pressedScale = 0.9f, shape = CircleShape) {
                                menuExpanded = !menuExpanded
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "⋮",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = GrayText
                            )
                        }
                    }

                    // Context Menu for Moving Quadrant or Deleting
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(CardWhite)
                    ) {
                        Text(
                            text = "PINDAH KUADRAN",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                        EisenhowerQuadrant.entries.filter { it != quadrant }.forEach { target ->
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = "Ke ${target.code.uppercase()} (${target.displayName})",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = DarkText
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onMoveQuadrant(target)
                                }
                            )
                        }
                        HorizontalDivider(color = LightBorder)
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "Hapus Tugas",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color.Red
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

/** Dialog BottomSheet "Panduan 4 Alur Prototipe PRD" sesuai dengan screenshot */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompassGuideBottomSheet(
    onDismissRequest: () -> Unit,
    onOpenLogin: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = CreamBg,
        dragHandle = {
            Surface(
                color = GrayText.copy(alpha = 0.3f),
                shape = CircleShape,
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 38.dp, height = 4.dp)
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header: Logo + Title + Subtitle + Close (✕)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FokusLogoIcon(size = 28.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Panduan 4 Alur Prototipe PRD",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkText,
                            letterSpacing = (-0.3).sp
                        )
                        Text(
                            text = "Jelajahi alur interaktif aplikasi dari awal hingga akhir",
                            fontSize = 11.5.sp,
                            color = GrayText
                        )
                    }
                }

                Surface(
                    color = Color.Transparent,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick(pressedScale = 0.88f) { onDismissRequest() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "✕",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Item 0: Banner Login (Kuning Soft)
            Surface(
                color = Color(0xFFFFFDF0),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = "Fitur Login & Akun Mahasiswa",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                color = YellowPrimary,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "BARU",
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = DarkText,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Button Buka Login
                        Surface(
                            color = InkBg,
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.bounceClick { onOpenLogin() }
                        ) {
                            Text(
                                text = "Buka Login",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = YellowPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Masuk dengan SSO Google/Kampus, email, atau coba Mode Tamu.",
                        fontSize = 11.5.sp,
                        color = GrayText,
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Item 1: Pecah Tugas AI & Manual
            GuideFlowCard(
                stepNumber = "1",
                title = "Pecah Tugas AI & Manual",
                buttonText = "▶ Uji Alur 1",
                description = "Klik FAB (+) → Buka Lembar Tambah Tugas → Pilih file PDF (Modul Kuliah) → AI mengurai jadi 4 langkah kecil dengan estimasi Pomodoro → Simpan ke Matriks."
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Item 2: Mulai Fokus & Aturan 2 Menit (The Hook)
            GuideFlowCard(
                stepNumber = "2",
                title = "Mulai Fokus & Aturan 2 Menit (The Hook)",
                buttonText = "▶ Uji Alur 2",
                description = "Buka Detail Roadmap Tugas → Klik tombol 'Gas Fokus' pada sub-tugas → Pindah ke Tab Fokus → Coba mode Aturan 2 Menit → Selesai memicu dialog momentum 25 menit."
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Item 3: Isolasi Distraksi Tanpa Jeda (Parkir Pikiran)
            GuideFlowCard(
                stepNumber = "3",
                title = "Isolasi Distraksi Tanpa Jeda (Parkir Pikiran)",
                buttonText = "▶ Uji Alur 3",
                description = "Saat timer Pomodoro berdetak → Muncul distraksi di kepala → Klik tombol 'Parkir Pikiran' → Tulis secepat kilat (timer tetap berdetak di background!) → Simpan & amankan di Brankas."
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Item 4: Penyelesaian & Evaluasi (Statistik & Brankas)
            GuideFlowCard(
                stepNumber = "4",
                title = "Penyelesaian & Evaluasi (Statistik & Brankas)",
                buttonText = "▶ Uji Alur 4",
                description = "Timer mencapai 00:00 → Dialog Selebrasi Piala & Konfeti Emas → Centang sub-tugas tuntas → Lihat grafik jam fokus mingguan & kelola Brankas Parkir Pikiran."
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Tombol Siap, Mulai Jelajahi Sendiri
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                PressableSurface(
                    onClick = onDismissRequest,
                    color = InkBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, InkBorder),
                    shadowElevation = 2.dp
                ) {
                    Text(
                        text = "Siap, Mulai Jelajahi Sendiri",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

/** Card Alur Panduan PRD */
@Composable
private fun GuideFlowCard(
    stepNumber: String,
    title: String,
    buttonText: String,
    description: String
) {
    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, LightBorder),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .innerHighlight(alpha = 0.4f, corner = 20.dp)
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Circle Step Number
                    Surface(
                        color = Color(0xFFFFF6CC),
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color(0x33FFAA00)),
                        modifier = Modifier.size(26.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stepNumber,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Yellow Uji Alur Button
                Surface(
                    color = YellowPrimary,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, YellowBorder),
                    modifier = Modifier.bounceClick { }
                ) {
                    Text(
                        text = buttonText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                fontSize = 11.5.sp,
                color = GrayText,
                lineHeight = 16.sp
            )
        }
    }
}

/** Dialog BottomSheet "Profil Pengguna" sesuai dengan screenshot */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileBottomSheet(
    onDismissRequest: () -> Unit,
    currentUser: User? = null,
    streakDays: Int = 0,
    onSwitchAccount: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val displayName = currentUser?.name ?: "Sobat Fokus"
    val displayEmail = currentUser?.email ?: "Mode Tamu (Offline)"
    val displayCampus = currentUser?.campus ?: "Ketuk tombol Login di Kompas untuk masuk"
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = CreamBg,
        dragHandle = {
            Surface(
                color = GrayText.copy(alpha = 0.3f),
                shape = CircleShape,
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 38.dp, height = 4.dp)
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
        ) {
            // Header: Judul "Profil Pengguna" & Close Button (✕)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Profil Pengguna",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )

                Surface(
                    color = Color.Transparent,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick(pressedScale = 0.88f) { onDismissRequest() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "✕",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 1. User Info Card
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, LightBorder),
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .innerHighlight(alpha = 0.4f, corner = 22.dp)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Avatar DP Initials
                    Surface(
                        color = YellowPrimary,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, YellowBorder),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "DP",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = DarkText
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    // User Details
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayName,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )

                            // Badge Pill "🛡 Mahasiswa"
                            Surface(
                                color = Color(0xFFF0FDF4),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, Color(0xFFBBF7D0))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "🛡 Mahasiswa",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF15803D)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "✉ $displayEmail",
                            fontSize = 12.sp,
                            color = GrayText
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = "🎓 $displayCampus",
                            fontSize = 12.sp,
                            color = GrayText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 2. Stats Row (2 Cards)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Stat 1: 5 Hari STREAK BERTURUT
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = StreakBg,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, StreakBorder),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                FlameIcon(size = 16.dp)
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "$streakDays Hari",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkText
                            )
                            Text(
                                text = "STREAK BERTURUT",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GrayText,
                                letterSpacing = 0.2.sp
                            )
                        }
                    }
                }

                // Stat 2: 12.8 Jam FOKUS MINGGU INI
                Surface(
                    color = CardWhite,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, LightBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = Color(0xFFFFF6CC),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color(0x33FFAA00)),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                ClockIcon(size = 16.dp, color = Color(0xFFFFAA00))
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column {
                            Text(
                                text = "12.8 Jam",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = DarkText
                            )
                            Text(
                                text = "FOKUS MINGGU INI",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = GrayText,
                                letterSpacing = 0.2.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Tombol Ganti Akun Mahasiswa Lain
            PressableSurface(
                onClick = onSwitchAccount,
                color = CardWhite,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Text(text = "⇄", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = DarkText)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Ganti Akun Mahasiswa Lain",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 4. Tombol Keluar dari Sesi
            PressableSurface(
                onClick = onLogout,
                color = CardWhite,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0xFFFECDD3)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Text(text = "↳", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD97706))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Keluar dari Sesi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD9381E)
                    )
                }
            }
        }
    }
}

/** Dialog BottomSheet "Ada Misi Baru Apa Hari Ini?" sesuai dengan screenshot */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportPdfBottomSheet(
    onDismissRequest: () -> Unit,
    onSaveTask: (String, EisenhowerQuadrant, List<Pair<String, Int>>) -> Unit,
    initialQuadrant: EisenhowerQuadrant = EisenhowerQuadrant.Q1,
    isDirectPdfImport: Boolean = false
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var taskTitle by remember { mutableStateOf("Laporan Praktikum Basis Data Bab 3") }
    var selectedQuadrant by remember { mutableStateOf(initialQuadrant) }

    // Mode Switcher: 0 = Pecah Pakai AI (PDF), 1 = Ketik Manual (Offline)
    var inputMode by remember { mutableIntStateOf(0) }

    // Mode AI (PDF) state
    var selectedPdfIndex by remember { mutableIntStateOf(0) }
    var pickedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var pickedPdfName by remember { mutableStateOf<String?>(null) }
    var isAiLoading by remember { mutableStateOf(false) }
    var aiErrorMessage by remember { mutableStateOf<String?>(null) }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            pickedPdfUri = uri
            pickedPdfName = uri.lastPathSegment?.substringAfterLast('/') ?: "dokumen_terpilih.pdf"
            aiErrorMessage = null
        }
    }

    val samplePdfs = listOf(
        Pair("Modul_Praktikum_Basis_Data_Bab3.pdf", "Normalisasi Database & Query SQL • 1.8 MB"),
        Pair("Silabus_Tugas_Kalkulus_Lanjut.pdf", "Integral Lipat Dua & Volume Ruang • 940 KB"),
        Pair("Brief_Presentasi_Etika_Profesi.pdf", "Studi Kasus Hak Cipta Perangkat Lunak • 2.1 MB")
    )

    // Mode Manual (Offline) state
    var manualText by remember {
        mutableStateOf(
            "Baca modul bab pendahuluan\nRangkum poin utama konsep\nKerjakan latihan studi kasus"
        )
    }

    // Subtasks Preview State
    var subtasks by remember {
        mutableStateOf(
            listOf(
                Pair("Baca bab pendahuluan konsep", 1),
                Pair("Bikin tabel contoh normalisasi", 2),
                Pair("Tulis query SQL CREATE TABLE", 2),
                Pair("Tanggapan layar hasil running", 1)
            )
        )
    }

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = CreamBg,
        dragHandle = {
            Surface(
                color = GrayText.copy(alpha = 0.3f),
                shape = CircleShape,
                modifier = Modifier
                    .padding(vertical = 10.dp)
                    .size(width = 38.dp, height = 4.dp)
            ) {}
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp)
        ) {
            // Header Dialog: Logo + Title + Close Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FokusLogoIcon(size = 28.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Ada Misi Baru Apa Hari Ini?",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = DarkText,
                            letterSpacing = (-0.3).sp
                        )
                        Text(
                            text = "Pecah tugas besar jadi langkah ringan anti-overthinking.",
                            fontSize = 11.5.sp,
                            color = GrayText
                        )
                    }
                }

                // Close X Button
                Surface(
                    color = Color.Transparent,
                    shape = CircleShape,
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick(pressedScale = 0.88f) { onDismissRequest() }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "✕",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // JIKA BUKAN DARI TOMBOL IMPOR PDF LANGSUNG (General Add Task Mode)
            if (!isDirectPdfImport) {
                // 1. Judul Tugas Utama
                Text(
                    text = "Judul Tugas Utama",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        focusedBorderColor = YellowBorder,
                        unfocusedBorderColor = LightBorder,
                        focusedTextColor = DarkText,
                        unfocusedTextColor = DarkText
                    ),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 2. Seberapa mendesak tugas ini? (Pilih Kuadran)
                Text(
                    text = "Seberapa mendesak tugas ini?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkText
                )
                Spacer(modifier = Modifier.height(8.dp))

                // 2x2 Grid Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuadrantSelectorChip(
                            quadrant = EisenhowerQuadrant.Q1,
                            isSelected = selectedQuadrant == EisenhowerQuadrant.Q1,
                            onClick = { selectedQuadrant = EisenhowerQuadrant.Q1 },
                            modifier = Modifier.weight(1f)
                        )
                        QuadrantSelectorChip(
                            quadrant = EisenhowerQuadrant.Q2,
                            isSelected = selectedQuadrant == EisenhowerQuadrant.Q2,
                            onClick = { selectedQuadrant = EisenhowerQuadrant.Q2 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuadrantSelectorChip(
                            quadrant = EisenhowerQuadrant.Q3,
                            isSelected = selectedQuadrant == EisenhowerQuadrant.Q3,
                            onClick = { selectedQuadrant = EisenhowerQuadrant.Q3 },
                            modifier = Modifier.weight(1f)
                        )
                        QuadrantSelectorChip(
                            quadrant = EisenhowerQuadrant.Q4,
                            isSelected = selectedQuadrant == EisenhowerQuadrant.Q4,
                            onClick = { selectedQuadrant = EisenhowerQuadrant.Q4 },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // 3. Segmented Switcher (Pecah Pakai AI (PDF) vs Ketik Manual (Offline))
            Surface(
                color = CardWhite,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, LightBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(3.dp)) {
                    // Option 0: AI PDF
                    val isAi = inputMode == 0
                    Surface(
                        color = if (isAi) YellowPrimary else Color.Transparent,
                        shape = RoundedCornerShape(50),
                        border = if (isAi) BorderStroke(1.dp, YellowBorder) else null,
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(pressedScale = 0.95f, shape = RoundedCornerShape(50)) { inputMode = 0 }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            SparkleIcon(size = 14.dp, color = DarkText)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pecah Pakai AI (PDF)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        }
                    }

                    // Option 1: Ketik Manual
                    val isManual = inputMode == 1
                    Surface(
                        color = if (isManual) YellowPrimary else Color.Transparent,
                        shape = RoundedCornerShape(50),
                        border = if (isManual) BorderStroke(1.dp, YellowBorder) else null,
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(pressedScale = 0.95f, shape = RoundedCornerShape(50)) { inputMode = 1 }
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            Text(text = "🏷️", fontSize = 12.sp)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Ketik Manual (Offline)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 4. Content berdasarkan inputMode (0 = AI PDF, 1 = Manual)
            if (inputMode == 0) {
                // MODE 1: AI PDF (Sesuai Screenshot 2)
                Surface(
                    color = Color(0xFFFFFDF5),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.5.dp, Color(0xFFFDE68A)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Top Upload Circle Button (Pilih PDF dari HP)
                        PressableSurface(
                            onClick = { pdfLauncher.launch(arrayOf("application/pdf")) },
                            color = Color(0xFFFFF6CC),
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, YellowBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp)
                            ) {
                                Text(text = "📎", fontSize = 14.sp)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = pickedPdfName?.let { "File: $it" } ?: "Pilih File PDF dari Perangkat",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Punya modul atau soal tugas PDF yang panjang?",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Unggah ke sini, biar AI Gemini yang pecah jadi langkah-langkah kecil!",
                            fontSize = 11.sp,
                            color = GrayText,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Sample PDF Selection
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "PILIH CONTOH MODUL KULIAH:",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = GrayText
                            )

                            samplePdfs.forEachIndexed { index, (fileName, desc) ->
                                val isSelected = selectedPdfIndex == index
                                Surface(
                                    color = CardWhite,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, if (isSelected) YellowBorder else LightBorder),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .bounceClick { selectedPdfIndex = index }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "📄", fontSize = 16.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = fileName,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = DarkText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = desc,
                                                fontSize = 10.5.sp,
                                                color = GrayText
                                            )
                                        }
                                        if (isSelected) {
                                            Surface(
                                                color = YellowPrimary,
                                                shape = CircleShape,
                                                modifier = Modifier.size(18.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    CheckIcon(size = 10.dp, color = DarkText)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Button Urai Tugas dengan AI (Google Gemini)
                        PressableSurface(
                            onClick = {
                                if (!isAiLoading) {
                                    isAiLoading = true
                                    aiErrorMessage = null
                                    coroutineScope.launch {
                                        val sample = samplePdfs.getOrNull(selectedPdfIndex)
                                        val result = GeminiTaskBreakdownService.breakdownTask(
                                            context = context,
                                            taskTitle = taskTitle,
                                            pdfUri = pickedPdfUri,
                                            fallbackFileName = sample?.first,
                                            fallbackDesc = sample?.second
                                        )
                                        isAiLoading = false
                                        result.onSuccess { breakdown ->
                                            if (isDirectPdfImport && !breakdown.suggestedTitle.isNullOrBlank()) {
                                                taskTitle = breakdown.suggestedTitle
                                            }
                                            subtasks = breakdown.subtasks
                                        }.onFailure { err ->
                                            aiErrorMessage = err.message
                                        }
                                    }
                                }
                            },
                            color = YellowPrimary,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, YellowBorder),
                            shadowElevation = 2.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                if (isAiLoading) {
                                    CircularProgressIndicator(
                                        color = DarkText,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Memecah tugas dengan Gemini AI...",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )
                                } else {
                                    SparkleIcon(size = 15.dp, color = DarkText)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Urai Tugas dengan AI ✨",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )
                                }
                            }
                        }

                        if (aiErrorMessage != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = aiErrorMessage.orEmpty(),
                                fontSize = 11.5.sp,
                                color = Color(0xFFD9381E),
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                // MODE 2: Ketik Manual (Offline)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Ketik langkah kerjamu di bawah. Tekan Enter untuk memisahkan tiap sub-tugas secara otomatis!",
                        fontSize = 11.5.sp,
                        color = GrayText,
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = manualText,
                        onValueChange = { manualText = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = DarkText,
                            unfocusedTextColor = DarkText,
                            cursorColor = OrangeAccent,
                            focusedContainerColor = CardWhite,
                            unfocusedContainerColor = CardWhite,
                            focusedBorderColor = YellowBorder,
                            unfocusedBorderColor = LightBorder
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Button Konversi Baris Menjadi Langkah
                    PressableSurface(
                        onClick = {
                            val lines = manualText.lines().filter { it.isNotBlank() }
                            if (lines.isNotEmpty()) {
                                subtasks = lines.map { Pair(it.trim(), 1) }
                            }
                        },
                        color = CardWhite,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, LightBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Text(text = "→", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Konversi Baris Menjadi Langkah",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Pratinjau Langkah Kerja Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Pratinjau Langkah Kerja (${subtasks.size})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "• Total ${subtasks.sumOf { it.second }} Sesi",
                        fontSize = 11.sp,
                        color = GrayText
                    )
                }

                Text(
                    text = "+ Tambah Langkah",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD97706),
                    modifier = Modifier.bounceClick {
                        subtasks = subtasks + Pair("Sub-tugas baru", 1)
                    }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // List of Subtasks Items
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                subtasks.forEachIndexed { index, (title, sessions) ->
                    SubtaskPreviewRow(
                        stepNumber = index + 1,
                        title = title,
                        sessions = sessions,
                        onSessionsChange = { newSessions ->
                            if (newSessions >= 1) {
                                subtasks = subtasks.toMutableList().apply {
                                    this[index] = Pair(title, newSessions)
                                }
                            }
                        },
                        onDelete = {
                            subtasks = subtasks.toMutableList().apply { removeAt(index) }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 6. Bottom Action Bar (Batal & Simpan ke Matriks →)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Tombol Batal
                PressableSurface(
                    onClick = onDismissRequest,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Batal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = GrayText
                        )
                    }
                }

                // Tombol Simpan ke Matriks →
                PressableSurface(
                    onClick = {
                        if (taskTitle.isNotBlank()) {
                            onSaveTask(
                                taskTitle,
                                selectedQuadrant,
                                subtasks
                            )
                        }
                    },
                    color = YellowPrimary,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, YellowBorder),
                    shadowElevation = 2.dp,
                    modifier = Modifier.weight(2f)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = "Simpan ke Matriks →",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }
                }
            }
        }
    }
}

/** Chip Pemilihan Kuadran pada Dialog Tambah Tugas */
@Composable
private fun QuadrantSelectorChip(
    quadrant: EisenhowerQuadrant,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = if (isSelected) quadrant.bg else CardWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, if (isSelected) quadrant.border else LightBorder),
        shadowElevation = if (isSelected) 1.dp else 0.dp,
        modifier = modifier.bounceClick(pressedScale = 0.95f, shape = RoundedCornerShape(14.dp)) { onClick() }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp)
        ) {
            Text(
                text = quadrant.code.uppercase(),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) quadrant.accent else DarkText
            )
            Text(
                text = quadrant.displayName,
                fontSize = 10.5.sp,
                color = if (isSelected) quadrant.accent.copy(alpha = 0.85f) else GrayText
            )
        }
    }
}

/** Row Sub-tugas pada Pratinjau Langkah Kerja Dialog */
@Composable
private fun SubtaskPreviewRow(
    stepNumber: Int,
    title: String,
    sessions: Int,
    onSessionsChange: (Int) -> Unit,
    onDelete: () -> Unit
) {
    Surface(
        color = CardWhite,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, LightBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle Number
            Surface(
                color = Color(0xFFFFF6CC),
                shape = CircleShape,
                modifier = Modifier.size(20.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "$stepNumber",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Subtask Title
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = DarkText,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.width(6.dp))

            // Session Pill (misal: 1 Sesi (25m))
            Surface(
                color = Color(0xFFFFF6CC),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color(0x33FFAA00))
            ) {
                Text(
                    text = "⏱ $sessions Sesi (${sessions * 25}m)",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFD97706),
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Minus / Plus / Delete
            Text(
                text = "-",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GrayText,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .bounceClick { onSessionsChange(sessions - 1) }
            )
            Text(
                text = "+",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = GrayText,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .bounceClick { onSessionsChange(sessions + 1) }
            )
            Text(
                text = "🗑",
                fontSize = 12.sp,
                modifier = Modifier
                    .padding(start = 2.dp)
                    .bounceClick { onDelete() }
            )
        }
    }
}

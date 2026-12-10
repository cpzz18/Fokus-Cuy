package com.example.fokus_cuy

/*
 * DOKUMENTASI FITUR FOKUSCUY
 * File ini berisi halaman Fokus yang saya kerjakan.
 *
 * Tanggung jawab pada bagian ini:
 * 1. Menyusun tampilan halaman Fokus menggunakan Jetpack Compose.
 * 2. Mengatur pilihan tugas dan tiga mode timer.
 * 3. Membuat logika hitung mundur, reset, jeda, dan progres timer.
 * 4. Menyusun tombol kontrol, Parkir Pikiran, panduan, profil,
 *    serta dialog ketika sesi selesai.
 *
 * Catatan:
 * Komentar ini menjelaskan kode yang ada. Integrasi penyimpanan permanen,
 * audio, dan proses fitur lain bergantung pada callback/halaman induk.
 */

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fokus_cuy.core.designsystem.component.FokusTopBar
import com.example.fokus_cuy.core.designsystem.theme.Dimens
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.feature.auth.LoginBottomSheet
import com.example.fokus_cuy.feature.fokus.FokusViewModel
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random


// =====================================================================
//  IKON SEDERHANA BUATAN SENDIRI (pengganti material-icons, tanpa library)
// =====================================================================
// Daftar jenis ikon yang digambar sendiri pada file ini.
internal enum class FkIc { CheckCircle, Close, Email, KeyboardArrowDown, KeyboardArrowUp, PlayArrow, Refresh }

private object FkIcons {
    object Filled {
        val CheckCircle = FkIc.CheckCircle
        val Close = FkIc.Close
        val Email = FkIc.Email
        val KeyboardArrowDown = FkIc.KeyboardArrowDown
        val KeyboardArrowUp = FkIc.KeyboardArrowUp
        val PlayArrow = FkIc.PlayArrow
        val Refresh = FkIc.Refresh
    }
}

// Menggambar ikon berdasarkan jenis FkIc menggunakan Canvas.
@Composable
private fun FkIcon(
    icon: FkIc,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF1C1917)
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        when (icon) {
            FkIc.Close -> {
                val sw = w * 0.12f
                drawLine(tint, Offset(w * 0.2f, h * 0.2f), Offset(w * 0.8f, h * 0.8f), sw, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.8f, h * 0.2f), Offset(w * 0.2f, h * 0.8f), sw, StrokeCap.Round)
            }
            FkIc.KeyboardArrowDown -> {
                val p = Path().apply {
                    moveTo(w * 0.2f, h * 0.38f); lineTo(w * 0.5f, h * 0.68f); lineTo(w * 0.8f, h * 0.38f)
                }
                drawPath(p, tint, style = Stroke(w * 0.11f, cap = StrokeCap.Round))
            }
            FkIc.KeyboardArrowUp -> {
                val p = Path().apply {
                    moveTo(w * 0.2f, h * 0.62f); lineTo(w * 0.5f, h * 0.32f); lineTo(w * 0.8f, h * 0.62f)
                }
                drawPath(p, tint, style = Stroke(w * 0.11f, cap = StrokeCap.Round))
            }
            FkIc.PlayArrow -> {
                val p = Path().apply {
                    moveTo(w * 0.25f, h * 0.15f); lineTo(w * 0.85f, h * 0.5f); lineTo(w * 0.25f, h * 0.85f); close()
                }
                drawPath(p, tint)
            }
            FkIc.CheckCircle -> {
                drawCircle(tint, radius = w * 0.5f)
                val p = Path().apply {
                    moveTo(w * 0.28f, h * 0.52f); lineTo(w * 0.44f, h * 0.67f); lineTo(w * 0.74f, h * 0.36f)
                }
                drawPath(p, Color.White, style = Stroke(w * 0.1f, cap = StrokeCap.Round))
            }
            FkIc.Email -> {
                drawRoundRect(
                    tint, Offset(w * 0.1f, h * 0.22f), Size(w * 0.8f, h * 0.56f),
                    CornerRadius(w * 0.08f), style = Stroke(w * 0.08f)
                )
                val p = Path().apply {
                    moveTo(w * 0.14f, h * 0.3f); lineTo(w * 0.5f, h * 0.56f); lineTo(w * 0.86f, h * 0.3f)
                }
                drawPath(p, tint, style = Stroke(w * 0.08f, cap = StrokeCap.Round))
            }
            FkIc.Refresh -> {
                val r = w * 0.32f
                val c = Offset(w / 2f, h / 2f)
                drawArc(
                    tint, startAngle = -60f, sweepAngle = 300f, useCenter = false,
                    topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2, r * 2),
                    style = Stroke(w * 0.1f, cap = StrokeCap.Round)
                )
                val theta = Math.toRadians(240.0)
                val px = c.x + r * cos(theta).toFloat()
                val py = c.y + r * sin(theta).toFloat()
                val dx = (-sin(theta)).toFloat()
                val dy = cos(theta).toFloat()
                val nx = -dy
                val ny = dx
                val a = w * 0.17f
                val head = Path().apply {
                    moveTo(px + dx * a, py + dy * a)
                    lineTo(px + nx * a * 0.8f, py + ny * a * 0.8f)
                    lineTo(px - nx * a * 0.8f, py - ny * a * 0.8f)
                    close()
                }
                drawPath(head, tint)
            }
        }
    }
}

// =====================================================================
//  WARNA
// =====================================================================
// Palet warna terpusat agar seluruh komponen memiliki identitas visual konsisten.
// (Deklarasi warna terpusat dipakai agar latar, tombol, teks, dan aksen memiliki tampilan yang konsisten).
// ( identitas logo, latar cream, aksen kuning, dan teks gelap.)
private val FkCream = Vanilla
private val FkYellow = Color(0xFFFFCF24)
private val FkYellowSoft = Color(0xFFFFF1BF)
private val FkYellowCard = Color(0xFFFFF3C9)
private val FkYellowBorder = Color(0xFFFFE08A)
private val FkOrange = Color(0xFFF59E0B)
private val FkOrangeStrong = Color(0xFFFFB300)
private val FkInk = Espresso
private val FkMuted = Color(0xFF78716C)
private val FkHairline = Color(0xFFF1E6C3)
private val FkGreen = Color(0xFF3F7D20)
private val FkGreenSoft = Color(0xFFE8F8DC)
private val FkRed = Color(0xFFE53935)

// =====================================================================
//  MODEL SEDERHANA (nanti bisa diganti dengan model dari folder data/domain)
// =====================================================================
// FokusSubTask menyimpan identitas, judul, dan perkiraan durasi satu sub-tugas.
// FokusTaskGroup mengelompokkan beberapa sub-tugas. sampleTaskGroups menyediakan data contoh untuk pemilih tugas.
data class FokusSubTask(val id: Int, val title: String, val minutes: Int)
// Kelompok tugas berisi beberapa langkah/sub-tugas.
data class FokusTaskGroup(val title: String, val steps: List<FokusSubTask>)

// Data contoh untuk mengisi pemilih tugas ketika data belum diberikan dari luar.
val sampleTaskGroups = listOf(
    FokusTaskGroup(
        "Laporan Akhir Praktikum Basis Data",
        listOf(
            FokusSubTask(1, "Baca konsep dependensi fungsional modul Basis Data", 25),
            FokusSubTask(2, "Bikin tabel contoh normalisasi bentuk 1NF s/d 3NF", 50),
            FokusSubTask(3, "Tulis query SQL CREATE TABLE & FOREIGN KEY di PostgreSQL", 50),
            FokusSubTask(4, "Tangkapan layar hasil running query untuk laporan", 25),
            FokusSubTask(5, "Susun kesimpulan dan cek format template laporan", 25)
        )
    ),
    FokusTaskGroup(
        "Revisi Proposal Skripsi Bab 2 Kajian Pustaka",
        listOf(
            FokusSubTask(6, "Cari lima jurnal pendukung kajian pustaka", 50),
            FokusSubTask(7, "Rapikan sitasi dan daftar pustaka", 25)
        )
    )
)

// (Enum menyatukan nama mode, durasi dalam menit, dan label sesi.)
enum class FokusMode(val label: String, val minutes: Int, val sessionLabel: String) {
    FOKUS("Fokus (25m)", 25, "Sesi Pomodoro"),
    KILAT("2 Menit Aja", 2, "Sesi Kilat"),
    ISTIRAHAT("Istirahat (5m)", 5, "Sesi Istirahat")
}

// =====================================================================
//  IKON BUATAN SENDIRI (tanpa library tambahan)
// =====================================================================
// Ikon jeda: dua batang vertikal yang digambar manual.
@Composable
private fun FkPauseIcon(color: Color, dp: Dp = 22.dp) {
    Canvas(Modifier.size(dp)) {
        val w = size.width
        val h = size.height
        drawRoundRect(color, Offset(w * 0.2f, h * 0.15f), Size(w * 0.22f, h * 0.7f), CornerRadius(w * 0.05f))
        drawRoundRect(color, Offset(w * 0.58f, h * 0.15f), Size(w * 0.22f, h * 0.7f), CornerRadius(w * 0.05f))
    }
}

// Ikon percepat/skip untuk tombol uji coba timer.
@Composable
private fun FkFastForwardIcon(color: Color, dp: Dp = 22.dp) {
    Canvas(Modifier.size(dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.08f, h * 0.2f); lineTo(w * 0.5f, h * 0.5f); lineTo(w * 0.08f, h * 0.8f); close()
            moveTo(w * 0.5f, h * 0.2f); lineTo(w * 0.92f, h * 0.5f); lineTo(w * 0.5f, h * 0.8f); close()
        }
        drawPath(p, color)
    }
}

// Ikon petir untuk mode 2 menit.
@Composable
private fun FkBoltIcon(color: Color, dp: Dp = 16.dp) {
    Canvas(Modifier.size(dp)) {
        val w = size.width
        val h = size.height
        val p = Path().apply {
            moveTo(w * 0.58f, h * 0.04f)
            lineTo(w * 0.18f, h * 0.56f)
            lineTo(w * 0.46f, h * 0.56f)
            lineTo(w * 0.40f, h * 0.96f)
            lineTo(w * 0.82f, h * 0.40f)
            lineTo(w * 0.54f, h * 0.40f)
            close()
        }
        drawPath(p, color)
    }
}

// Ikon jam sederhana untuk label durasi.
@Composable
private fun FkClockIcon(color: Color, dp: Dp = 16.dp) {
    Canvas(Modifier.size(dp)) {
        val w = size.width
        val c = Offset(w / 2f, w / 2f)
        val sw = w * 0.1f
        drawCircle(color, radius = w * 0.42f, center = c, style = Stroke(sw))
        drawLine(color, c, Offset(c.x, w * 0.26f), strokeWidth = sw, cap = StrokeCap.Round)
        drawLine(color, c, Offset(w * 0.68f, c.y), strokeWidth = sw, cap = StrokeCap.Round)
    }
}

/** FkEmoji sebagai ikon dekoratif. */
// Menampilkan emoji sebagai elemen dekoratif pada antarmuka.
@Composable
private fun FkEmoji(e: String, sizeSp: Int = 16) {
    Text(e, fontSize = sizeSp.sp, lineHeight = (sizeSp + 4).sp)
}

// =====================================================================
//  LAYAR FOKUS
// =====================================================================
/*
 * COMPOSABLE UTAMA HALAMAN FOKUS
 * Semua bagian utama halaman dirangkai dari fungsi ini.
 * Parameter callback menghubungkan aksi di halaman Fokus dengan halaman induk.
 * FokusScreen adalah composable utama yang menerima parameter pengguna, streak, daftar tugas, ID sub-tugas awal, dan callback untuk komunikasi dengan halaman induk.
 * Parameter seperti userName dan streakDays dipakai untuk informasi pengguna. State mode, remaining, dan running mengatur pilihan mode, sisa waktu, serta apakah timer aktif.
 */
@Composable
fun FokusScreen(
    modifier: Modifier = Modifier,
    userName: String = "Sobat Fokus",
    userEmail: String? = null,
    userCampus: String? = null,
    streakDays: Int = 5,
    groups: List<FokusTaskGroup> = sampleTaskGroups,
    initialSelectedId: Int = 3,
    onParkThoughtClick: () -> Unit = {},
    onSubTaskDone: (Int) -> Unit = {},
    onOpenStatistics: () -> Unit = {},
    onTestFlow: (Int) -> Unit = {},
    onOpenLogin: () -> Unit = {},
    onSwitchAccount: () -> Unit = {},
    onLogout: () -> Unit = {},
    onSaveParkedThought: (String) -> Unit = {},
    onSessionCompleted: (mode: FokusMode, durationSec: Int, selectedStepId: Int, markDone: Boolean) -> Unit = { _, _, _, _ -> }
) {
    // STATE (keadaan tampilan)
    // mode: mode timer yang sedang dipilih.
    // remaining: sisa waktu dalam detik.
    // running: true jika timer berjalan, false jika berhenti/jeda.
    // remember menjaga nilai selama composable masih aktif.
    var mode by remember { mutableStateOf(FokusMode.FOKUS) }
    var remaining by remember(mode) { mutableIntStateOf(mode.minutes * 60) }
    var running by remember { mutableStateOf(false) }
    var soundOn by remember { mutableStateOf(true) }

    // State untuk pemilih tugas, tugas yang dipilih, dan daftar tugas yang ditandai selesai.
    var pickerOpen by remember { mutableStateOf(false) }
    var selectedId by remember { mutableIntStateOf(initialSelectedId) }
    val doneIds: SnapshotStateList<Int> = remember { mutableStateListOf() }

    // State untuk membuka/menutup dialog profil, panduan, dan sesi selesai.
    var showProfile by remember { mutableStateOf(false) }
    var showGuide by remember { mutableStateOf(false) }
    var showComplete by remember { mutableStateOf(false) }
    var markDone by remember { mutableStateOf(true) }
    var showToast by remember { mutableStateOf(false) }
    var toastTitle by remember { mutableStateOf("Tersimpan") }
    var toastBody by remember { mutableStateOf("Catatan masuk ke Brankas Statistik.") }
    var showParkThoughtDialog by remember { mutableStateOf(false) }
    var parkThoughtText by remember { mutableStateOf("") }
    val parkedThoughts = remember { mutableStateListOf<String>() }

    // Menggabungkan semua sub-tugas dari setiap kelompok menjadi satu daftar.
    // selectedStep mengambil sub-tugas yang ID-nya sama dengan selectedId.
    val allSteps = remember(groups) { groups.flatMap { it.steps } }
    val selectedStep = allSteps.firstOrNull { it.id == selectedId }

    LaunchedEffect(allSteps) {
        if (selectedStep == null && allSteps.isNotEmpty()) {
            selectedId = allSteps.first().id
        }
    }

    // LOGIKA HITUNG MUNDUR
    // LaunchedEffect berjalan ulang saat running atau mode berubah.
    // Selama timer aktif, delay(1000) menunggu satu detik lalu sisa waktu dikurangi satu.
    // Saat waktu habis, mode Fokus membuka dialog selesai; mode lain kembali ke durasi awal.
    LaunchedEffect(running, mode) {
        while (running && remaining > 0) {
            delay(1000)
            remaining -= 1
        }
        if (running && remaining == 0) {
            running = false
            if (mode == FokusMode.FOKUS || mode == FokusMode.KILAT) {
                markDone = true
                showComplete = true
            } else {
                onSessionCompleted(mode, mode.minutes * 60, selectedId, false)
                remaining = mode.minutes * 60
            }
        }
    }
    // Notifikasi kecil untuk mode uji coba ditutup otomatis setelah 3,5 detik.
    LaunchedEffect(showToast) {
        if (showToast) {
            delay(3500)
            showToast = false
        }
    }

    // Durasi total mode diubah ke detik. Progres 0 berarti belum berjalan,
    // sedangkan progres 1 berarti seluruh durasi telah berlalu.
    val total = mode.minutes * 60
    val progress by animateFloatAsState(
        targetValue = 1f - remaining.toFloat() / total.toFloat(),
        label = "ring"
    )

    // Menutup dialog selesai. Jika pengguna memilih menandai tugas selesai,
    // ID dimasukkan ke state lokal dan diteruskan melalui callback ke halaman induk.
    fun closeCompleteDialog() {
        onSessionCompleted(mode, mode.minutes * 60, selectedId, markDone)
        if (markDone) {
            if (!doneIds.contains(selectedId)) doneIds.add(selectedId)
            onSubTaskDone(selectedId)
        }
        showComplete = false
        remaining = mode.minutes * 60
    }

    // KERANGKA TAMPILAN HALAMAN
    // Box menjadi wadah utama; Column menyusun isi secara vertikal dan dapat di-scroll.
    Box(modifier.fillMaxSize().background(FkCream)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            FokusTopBar(
                userName = userName,
                streakDays = streakDays,
                onAvatarClick = { showProfile = true },
                onCompassClick = { showGuide = true },
                onSpeakerClick = { soundOn = !soundOn },
                soundEnabled = soundOn
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontalPadding)
            ) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Sesi Fokus",
                    fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = FkInk, lineHeight = 22.sp
                )
            Text(
                "Yuk, cicil langkah kecilmu hari ini agar target tercapai tanpa beban.",
                fontSize = 10.sp, color = FkMuted, lineHeight = 13.sp,
                modifier = Modifier.padding(top = 2.dp)
            )

            Spacer(Modifier.height(12.dp))
            // Kartu pemilih tugas. Saat sub-tugas dipilih, timer dihentikan
            // agar pengguna tidak berpindah tugas ketika timer masih berjalan.
            FkTaskPicker(
                groups = groups,
                selectedId = selectedId,
                doneIds = doneIds,
                selectedTitle = selectedStep?.title ?: "Pilih langkah kerja",
                expanded = pickerOpen,
                onToggle = { pickerOpen = !pickerOpen },
                onDismiss = { pickerOpen = false },
                onPick = { id ->
                    selectedId = id
                    pickerOpen = false
                    running = false
                }
            )

            Spacer(Modifier.height(10.dp))
            // Tab untuk memilih Fokus 25 menit, Kilat 2 menit, atau Istirahat 5 menit.
            // Pergantian mode menghentikan timer; sisa waktu mengikuti durasi mode baru.
            FkModeTabs(
                selected = mode,
                onSelect = { m ->
                    mode = m
                    running = false
                }
            )

            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                // Lingkaran timer menampilkan waktu, keterangan mode, dan animasi progres.
                FkTimerRing(
                    progress = progress,
                    timeText = "%02d:%02d".format(remaining / 60, remaining % 60),
                    subtitle = if (running) {
                        "Fokus dulu, kamu pasti bisa!"
                    } else {
                        when (mode) {
                            FokusMode.FOKUS -> "Siap melaju 25 menit?"
                            FokusMode.KILAT -> "Cuma 120 detik kok. Janji nggak berat!"
                            FokusMode.ISTIRAHAT -> "Waktunya peregangan, minum air putih, dan istirahatkan mata."
                        }
                    },
                    sessionLabel = when (mode) {
                        FokusMode.FOKUS -> "Sesi Pomodoro"
                        FokusMode.KILAT -> "Mode Anti-Mager"
                        FokusMode.ISTIRAHAT -> "Mode Istirahat Otak"
                    }
                )
            }

            Spacer(Modifier.height(18.dp))
            // Kontrol timer: reset, mulai/jeda, dan percepatan untuk pengujian.
            FkTimerControls(
                running = running,
                onReset = {
                    running = false
                    remaining = total
                },
                onToggle = { running = !running },
                // Tombol skip = "Mode Uji Coba Cepat": loncat ke detik-detik akhir
                onSkip = {
                    remaining = minOf(remaining, 3)
                    running = true
                    toastTitle = "Mode Uji Coba Cepat"
                    toastBody = "Timer dipercepat ke detik akhir untuk testing!"
                    showToast = true
                }
            )

            Spacer(Modifier.height(12.dp))
            // Tombol membuka dialog Parkir Pikiran di halaman ini.
            FkParkThoughtButton { showParkThoughtDialog = true }

            Text(
                "Tulis kilat tanpa memutus detak timer fokusmu.",
                fontSize = 11.sp, color = FkMuted, textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
            )
            }
        }

        if (showToast) {
            FkTestModeToast(
                title = toastTitle,
                body = toastBody,
                onClose = { showToast = false },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }

    // DIALOG TAMBAHAN
    // Masing-masing dialog hanya ditampilkan ketika state terkait bernilai true.
    if (showParkThoughtDialog) {
        FkParkThoughtDialog(
            remainingText = "%02d:%02d".format(remaining / 60, remaining % 60),
            value = parkThoughtText,
            onValueChange = { parkThoughtText = it },
            onDismiss = { showParkThoughtDialog = false },
            onSave = {
                val note = parkThoughtText.trim()
                if (note.isNotEmpty()) {
                    parkedThoughts.add(note)
                    onSaveParkedThought(note)
                    parkThoughtText = ""
                    toastTitle = "Tersimpan ke Brankas Statistik"
                    toastBody = "Catatanmu aman. Lanjutkan sesi fokusmu!"
                    showToast = true
                }
                showParkThoughtDialog = false
            }
        )
    }
    if (showProfile) {
        FkProfileDialog(
            userName = userName,
            userEmail = userEmail,
            userCampus = userCampus,
            streakDays = streakDays,
            onDismiss = { showProfile = false },
            onSwitchAccount = {
                showProfile = false
                onSwitchAccount()
            },
            onLogout = {
                showProfile = false
                onLogout()
            }
        )
    }
    if (showGuide) {
        FkGuideDialog(
            onDismiss = { showGuide = false },
            onOpenLogin = {
                showGuide = false
                onOpenLogin()
            },
            onTestFlow = { n ->
                showGuide = false
                onTestFlow(n)
            }
        )
    }
    if (showComplete) {
        FkSessionCompleteDialog(
            minutes = mode.minutes,
            subTaskTitle = selectedStep?.title ?: "",
            markDone = markDone,
            onMarkDoneChange = { markDone = it },
            onBreak = {
                closeCompleteDialog()
                mode = FokusMode.ISTIRAHAT
                running = true
            },
            onNext = { closeCompleteDialog() },
            onStats = {
                closeCompleteDialog()
                onOpenStatistics()
            }
        )
    }
}

// =====================================================================
//  HEADER
// =====================================================================
// Logo utama berbentuk kapsul hitam; menggunakan aset logo dari drawable.
@Composable
private fun FkLogoBadge(modifier: Modifier = Modifier, height: Dp = 38.dp) {
    Image(
        painter = painterResource(R.drawable.logo_fokuscuy),
        contentDescription = "FokusCuy",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(50))
            .background(FkInk)
            .border(1.dp, Color(0xFF29251C), RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 5.dp)
    )
}

// Logo kecil berbentuk lingkaran untuk kartu tugas dan bagian timer.
@Composable
private fun FkLogoMark(sizeDp: Dp) {
    Image(
        painter = painterResource(R.drawable.logo_fokuscuy_mark),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = Modifier
            .size(sizeDp)
            .background(Color(0xFF1C1917), CircleShape)
            .clip(CircleShape)
    )
}

// Tombol ikon bundar yang dapat dipakai ulang di beberapa bagian.
@Composable
private fun FkCircleIconButton(onClick: () -> Unit = {}, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .background(Color.White, CircleShape)
            .border(1.dp, FkYellowBorder, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { content() }
}

// Menyusun header: logo, streak, avatar, panduan, dan tombol suara.
@Composable
private fun FkFokusHeader(
    streakDays: Int,
    soundOn: Boolean,
    onAvatarClick: () -> Unit,
    onGuideClick: () -> Unit,
    onSoundClick: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        FkLogoBadge()
        Spacer(Modifier.weight(1f))
        Box(
            Modifier
                .size(24.dp)
                .background(FkYellow, CircleShape)
                .clickable(onClick = onAvatarClick),
            contentAlignment = Alignment.Center
        ) { Text("D", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FkInk) }
        Spacer(Modifier.width(6.dp))
        Row(
            modifier = Modifier
                .background(FkYellowCard, RoundedCornerShape(20.dp))
                .border(1.dp, FkYellowBorder, RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FkEmoji("\uD83D\uDD25", 13)
            Spacer(Modifier.width(4.dp))
            Text("$streakDays Hari", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FkInk)
        }
        Spacer(Modifier.width(6.dp))
        FkCircleIconButton(onGuideClick) { FkEmoji("\uD83E\uDDED", 15) }
        Spacer(Modifier.width(8.dp))
        FkCircleIconButton(onSoundClick) { FkEmoji(if (soundOn) "\uD83D\uDD0A" else "\uD83D\uDD07", 15) }
    }
}

// =====================================================================
//  KARTU "SEDANG DIKERJAKAN" + DROPDOWN
// =====================================================================
// Pemilih tugas: menampilkan tugas terpilih dan daftar kelompok/sub-tugas.
@Composable
private fun FkTaskPicker(
    groups: List<FokusTaskGroup>,
    selectedId: Int,
    doneIds: List<Int>,
    selectedTitle: String,
    expanded: Boolean,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    onPick: (Int) -> Unit
) {
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { boxSize = it }
                .background(FkYellowCard, RoundedCornerShape(20.dp))
                .border(1.dp, FkYellowBorder, RoundedCornerShape(20.dp))
                .clickable(onClick = onToggle)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FkLogoMark(32.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    "SEDANG DIKERJAKAN",
                    fontSize = 10.sp, fontWeight = FontWeight.SemiBold,
                    color = FkMuted, letterSpacing = 0.8.sp
                )
                Text(
                    selectedTitle, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = FkInk,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
            FkIcon(
                if (expanded) FkIcons.Filled.KeyboardArrowUp else FkIcons.Filled.KeyboardArrowDown,
                contentDescription = null, tint = FkMuted, modifier = Modifier.size(20.dp)
            )
        }

        if (expanded) {
            Popup(
                alignment = Alignment.TopStart,
                offset = IntOffset(0, boxSize.height + with(density) { 6.dp.roundToPx() }),
                onDismissRequest = onDismiss,
                properties = PopupProperties(focusable = true)
            ) {
                Surface(
                    modifier = Modifier.width(with(density) { boxSize.width.toDp() }),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.White,
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.dp, FkHairline)
                ) {
                    Column(
                        Modifier
                            .heightIn(max = 270.dp)
                            .verticalScroll(rememberScrollState())
                            .padding(12.dp)
                    ) {
                        Text(
                            "PILIH LANGKAH KERJA UNTUK DIFOKUSKAN:",
                            fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            color = FkMuted, letterSpacing = 0.6.sp
                        )
                        groups.forEachIndexed { gi, group ->
                            if (gi > 0) {
                                Spacer(Modifier.height(8.dp))
                                Box(Modifier.fillMaxWidth().height(1.dp).background(FkHairline))
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(group.title, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = FkInk)
                            Spacer(Modifier.height(4.dp))
                            group.steps.forEach { step ->
                                val sel = step.id == selectedId
                                val done = doneIds.contains(step.id)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 6.dp)
                                        .background(if (sel) FkYellow else Color.Transparent, RoundedCornerShape(10.dp))
                                        .clickable { onPick(step.id) }
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        step.title,
                                        modifier = Modifier.weight(1f),
                                        fontSize = 11.sp,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (done) FkMuted else FkInk,
                                        textDecoration = if (done) TextDecoration.LineThrough else null,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        "${step.minutes}m", fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (sel) FkInk else FkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
//  TAB MODE, RING TIMER, KONTROL
// =====================================================================
// Tiga tab mode timer. Tab yang dipilih diberi tampilan aktif.
@Composable
private fun FkModeTabs(selected: FokusMode, onSelect: (FokusMode) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(28.dp))
            .border(1.dp, FkHairline, RoundedCornerShape(28.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        for (m in FokusMode.values()) {
            val isSel = m == selected
            val tint = when {
                isSel -> FkInk
                m == FokusMode.KILAT -> FkOrange
                else -> Color(0xFFB7791F)
            }
            Row(
                modifier = Modifier
                    .weight(if (m == FokusMode.FOKUS) 1.15f else 1f)
                    .background(if (isSel) FkYellow else Color.Transparent, RoundedCornerShape(24.dp))
                    .clickable { onSelect(m) }
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when (m) {
                    FokusMode.FOKUS -> FkClockIcon(tint, 15.dp)
                    FokusMode.KILAT -> FkBoltIcon(tint, 15.dp)
                    FokusMode.ISTIRAHAT -> FkEmoji("\u2615", 12)
                }
                Spacer(Modifier.width(4.dp))
                Text(m.label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = tint, maxLines = 1)
            }
        }
    }
}

// Menggambar ring timer dan menempatkan angka serta keterangan di tengah lingkaran.
// ( FkTimerRing menampilkan angka waktu, keterangan mode, logo kecil, dan lingkaran progres. )
// ( Canvas/drawArc digunakan untuk menggambar bentuk lingkaran, sedangkan progress dihitung dari sisa waktu dibanding durasi total.)
@Composable
private fun FkTimerRing(
    progress: Float,
    timeText: String,
    subtitle: String,
    sessionLabel: String
) {
    Box(Modifier.size(260.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 22.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = FkYellowSoft, startAngle = 0f, sweepAngle = 360f, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke)
            )
            if (progress > 0.001f) {
                drawArc(
                    color = FkYellow, startAngle = -90f, sweepAngle = 360f * progress,
                    useCenter = false, topLeft = Offset(inset, inset), size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round)
                )
            }
        }
        Column(
            modifier = Modifier.width(210.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FkLogoMark(26.dp)
            Spacer(Modifier.height(6.dp))
            Text(
                text = timeText,
                fontSize = 56.sp,
                fontWeight = FontWeight.Black,
                color = FkInk,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = subtitle,
                modifier = Modifier.fillMaxWidth(),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = FkMuted,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp,
                maxLines = 2
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .border(1.dp, FkYellowBorder, RoundedCornerShape(16.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FkClockIcon(FkOrange, 12.dp)
                Spacer(Modifier.width(4.dp))
                Text(
                    sessionLabel,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = FkOrange,
                    maxLines = 1
                )
            }
        }
    }
}

// Tombol reset, mulai/jeda, dan percepatan timer.
// ( FkTimerControls menyusun tombol reset, mulai/jeda, dan percepatan. Tombol percepatan pada implementasi ini dipakai untuk menguji alur menuju akhir sesi.)
@Composable
private fun FkTimerControls(
    running: Boolean,
    onReset: () -> Unit,
    onToggle: () -> Unit,
    onSkip: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(46.dp)
                .background(Color.White, CircleShape)
                .border(1.dp, FkYellowBorder, CircleShape)
                .clickable(onClick = onReset),
            contentAlignment = Alignment.Center
        ) { FkIcon(FkIcons.Filled.Refresh, null, tint = FkMuted, modifier = Modifier.size(22.dp)) }

        Spacer(Modifier.width(12.dp))

        Row(
            modifier = Modifier
                .weight(1f)
                .height(50.dp)
                .shadow(8.dp, RoundedCornerShape(28.dp), ambientColor = FkYellow, spotColor = FkYellow)
                .background(FkYellow, RoundedCornerShape(28.dp))
                .clickable(onClick = onToggle),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (running) {
                FkPauseIcon(FkInk, 22.dp)
            } else {
                FkIcon(FkIcons.Filled.PlayArrow, null, tint = FkInk, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(
                if (running) "Jeda" else "Mulai Fokus",
                fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = FkInk
            )
        }

        Spacer(Modifier.width(12.dp))

        Box(
            Modifier
                .size(46.dp)
                .background(FkYellowCard, CircleShape)
                .border(1.dp, FkYellowBorder, CircleShape)
                .clickable(onClick = onSkip),
            contentAlignment = Alignment.Center
        ) { FkFastForwardIcon(FkInk, 22.dp) }
    }
}

// Tombol menuju fitur Parkir Pikiran melalui callback.
// (  tombol “Ada Distraksi? Parkir Pikiran di Sini!”.)
@Composable
private fun FkParkThoughtButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(Color.White, RoundedCornerShape(24.dp))
            .border(BorderStroke(2.dp, FkOrangeStrong), RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FkEmoji("\uD83D\uDCA1", 16)
        Spacer(Modifier.width(8.dp))
        Text("Ada Distraksi? Parkir Pikiran di Sini!", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = FkInk)
    }
}

// =====================================================================
//  TOAST "MODE UJI COBA CEPAT"
// =====================================================================
// Toast/notifikasi singkat yang menjelaskan bahwa timer sedang diuji/dipercepat.
@Composable
private fun FkTestModeToast(
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Mode Uji Coba Cepat",
    body: String = "Timer dipercepat ke detik akhir untuk testing!"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1F1B16), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = FkYellow, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
            Text(
                body,
                color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold
            )
        }
        FkIcon(
            FkIcons.Filled.Close, null, tint = Color.White,
            modifier = Modifier.size(14.dp).clickable(onClick = onClose)
        )
    }
}

// =====================================================================
//  DIALOG: PARKIR PIKIRAN / DISTRAKSI
// =====================================================================
// Dialog dibuat mengikuti prototype Figma. Dialog tidak menghentikan timer:
// LaunchedEffect timer tetap berjalan ketika Dialog tampil.
@Composable
private fun FkParkThoughtDialog(
    remainingText: String,
    value: String,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(22.dp),
            color = FkCream,
            shadowElevation = 16.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(FkYellowCard, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        FkEmoji("\uD83D\uDCA1", 15)
                    }

                    Spacer(Modifier.width(10.dp))

                    Text(
                        text = "Kepikiran Sesuatu\nMendadak?",
                        modifier = Modifier.weight(1f),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = FkInk,
                        lineHeight = 18.sp
                    )

                    Spacer(Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .background(FkYellowCard, RoundedCornerShape(16.dp))
                            .border(1.dp, FkYellowBorder, RoundedCornerShape(16.dp))
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FkClockIcon(FkOrange, 12.dp)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            remainingText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = FkInk
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Jangan biarkan fokusmu buyar! Tulis cepat di sini, nanti kita urus bareng setelah sesi selesai.",
                    fontSize = 10.sp,
                    color = FkMuted,
                    lineHeight = 15.sp
                )

                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .background(Color.White, RoundedCornerShape(13.dp))
                        .border(2.dp, FkYellow, RoundedCornerShape(13.dp))
                        .padding(horizontal = 13.dp, vertical = 12.dp)
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = "Cth: Beli pulsa listrik, balas chat dosen, ide jualan",
                            color = Color(0xFFB8B1A5),
                            fontSize = 11.sp,
                            lineHeight = 16.sp
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = FkInk,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        ),
                        minLines = 1,
                        maxLines = 3
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Batal",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = FkMuted
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Row(
                        modifier = Modifier
                            .background(
                                if (value.isNotBlank()) FkYellow else FkYellowSoft,
                                RoundedCornerShape(13.dp)
                            )
                            .clickable(enabled = value.isNotBlank(), onClick = onSave)
                            .padding(horizontal = 13.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("\uD83D\uDD12", fontSize = 10.sp)
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "Parkir & Lanjut Fokus",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (value.isNotBlank()) FkInk else FkMuted
                        )
                    }
                }
            }
        }
    }
}

// =====================================================================
//  DIALOG: PROFIL PENGGUNA
// =====================================================================
// Dialog profil: menampilkan informasi pengguna serta aksi akun.
@Composable
private fun FkProfileDialog(
    streakDays: Int,
    onDismiss: () -> Unit,
    onSwitchAccount: () -> Unit,
    onLogout: () -> Unit,
    userName: String = "Sobat Fokus",
    userEmail: String? = null,
    userCampus: String? = null
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.padding(horizontal = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = FkCream
        ) {
            Column {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFFEFA))
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Profil Pengguna", Modifier.weight(1f),
                        fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = FkInk
                    )
                    FkIcon(
                        FkIcons.Filled.Close, null, tint = FkInk,
                        modifier = Modifier.size(20.dp).clickable(onClick = onDismiss)
                    )
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(FkHairline))

                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Kartu identitas
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(18.dp))
                            .border(1.dp, FkHairline, RoundedCornerShape(18.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(58.dp).background(FkYellow, CircleShape), contentAlignment = Alignment.Center) {
                            Text(
                                userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "S",
                                fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = FkInk
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(userName, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = FkInk)
                                Spacer(Modifier.width(6.dp))
                                Row(
                                    Modifier
                                        .background(FkGreenSoft, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FkIcon(FkIcons.Filled.CheckCircle, null, tint = FkGreen, modifier = Modifier.size(10.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("Mahasiswa", fontSize = 8.sp, fontWeight = FontWeight.Bold, color = FkGreen)
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FkIcon(FkIcons.Filled.Email, null, tint = FkOrange, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(userEmail ?: "Mode Tamu (Offline)", fontSize = 10.sp, color = FkMuted)
                            }
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                FkEmoji("\uD83C\uDF93", 11)
                                Spacer(Modifier.width(4.dp))
                                Text(userCampus ?: "Lengkapi profil di Login", fontSize = 10.sp, color = FkMuted)
                            }
                        }
                    }

                    // Statistik singkat
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        FkProfileStat("$streakDays Hari", "STREAK BERTURUT", Modifier.weight(1f)) { FkEmoji("\uD83D\uDD25", 15) }
                        FkProfileStat("12.8 Jam", "FOKUS MINGGU INI", Modifier.weight(1f)) { FkClockIcon(FkOrange, 16.dp) }
                    }

                    FkProfileActionButton("Ganti Akun Mahasiswa Lain", FkInk, FkHairline, onSwitchAccount) {
                        Text("\u21C4", fontSize = 14.sp, color = FkOrange, fontWeight = FontWeight.Bold)
                    }
                    FkProfileActionButton("Keluar dari Sesi", FkRed, Color(0xFFFFCDD2), onLogout) {
                        Text("\u21AA", fontSize = 14.sp, color = FkRed, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Komponen kecil untuk menampilkan satu statistik di dialog profil.
@Composable
private fun FkProfileStat(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit
) {
    Row(
        modifier
            .background(Color.White, RoundedCornerShape(16.dp))
            .border(1.dp, FkHairline, RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).background(FkYellowCard, CircleShape), contentAlignment = Alignment.Center) { icon() }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = FkInk)
            Text(
                label, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = FkMuted,
                letterSpacing = 0.5.sp, lineHeight = 10.sp
            )
        }
    }
}

// Tombol aksi yang digunakan di dalam dialog profil.
@Composable
private fun FkProfileActionButton(
    text: String,
    textColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(42.dp)
            .background(Color.White, RoundedCornerShape(14.dp))
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = textColor)
    }
}

// =====================================================================
//  DIALOG: PANDUAN 4 ALUR PROTOTIPE
// =====================================================================
// Model satu langkah panduan penggunaan aplikasi.
private data class FkGuideFlow(val no: Int, val title: String, val desc: String)

// Isi panduan ditampilkan berurutan dalam dialog bantuan.
private val FkguideFlows = listOf(
    FkGuideFlow(
        1, "Pecah Tugas AI & Manual",
        "Klik FAB (+) → Buka Lembar Tambah Tugas → Pilih file PDF (Modul Kuliah) → AI mengurai jadi 4 langkah kecil dengan estimasi Pomodoro → Simpan ke Matriks."
    ),
    FkGuideFlow(
        2, "Mulai Fokus & Aturan 2 Menit (The Hook)",
        "Buka Detail Roadmap Tugas → Klik tombol \"Gas Fokus\" pada sub-tugas → Pindah ke Tab Fokus → Coba mode Aturan 2 Menit → Selesai memicu dialog momentum 25 menit."
    ),
    FkGuideFlow(
        3, "Isolasi Distraksi Tanpa Jeda (Parkir Pikiran)",
        "Saat timer Pomodoro berdetak → Muncul distraksi di kepala → Klik tombol \"Parkir Pikiran\" → Tulis secepat kilat (timer tetap berdetak di background!) → Simpan & amankan di Brankas."
    )
)

// Dialog panduan yang menjelaskan langkah-langkah menggunakan aplikasi.
@Composable
private fun FkGuideDialog(
    onDismiss: () -> Unit,
    onOpenLogin: () -> Unit,
    onTestFlow: (Int) -> Unit
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.padding(horizontal = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color.White
        ) {
            Column(Modifier.heightIn(max = 600.dp)) {
                // Header
                Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.Top) {
                    FkLogoBadge(Modifier.padding(top = 4.dp), 30.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Panduan 4 Alur Prototipe PRD",
                            fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = FkInk, lineHeight = 18.sp
                        )
                        Text(
                            "Jelajahi alur interaktif aplikasi dari awal hingga akhir",
                            fontSize = 10.sp, color = FkMuted, lineHeight = 13.sp
                        )
                    }
                    FkIcon(
                        FkIcons.Filled.Close, null, tint = FkInk,
                        modifier = Modifier.size(20.dp).clickable(onClick = onDismiss)
                    )
                }

                // Isi
                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .background(FkCream)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Kartu login
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(FkYellowCard, RoundedCornerShape(16.dp))
                            .border(1.dp, FkYellowBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Fitur Login & Akun Mahasiswa", Modifier.weight(1f),
                                    fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = FkInk, lineHeight = 16.sp
                                )
                                Text(
                                    "BARU", fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = FkInk,
                                    modifier = Modifier
                                        .background(FkYellow, RoundedCornerShape(8.dp))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Masuk dengan SSO Google/Kampus, email, atau coba Mode Tamu.",
                                fontSize = 10.sp, color = FkMuted, lineHeight = 13.sp
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Buka Login", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = Color.White,
                            modifier = Modifier
                                .background(FkInk, RoundedCornerShape(14.dp))
                                .clickable(onClick = onOpenLogin)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }

                    for (flow in FkguideFlows) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .background(Color.White, RoundedCornerShape(16.dp))
                                .border(1.dp, FkHairline, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    Modifier.size(22.dp).background(FkYellowCard, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${flow.no}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = FkInk)
                                }
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    flow.title, Modifier.weight(1f),
                                    fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = FkInk, lineHeight = 16.sp
                                )
                                Spacer(Modifier.width(8.dp))
                                Row(
                                    Modifier
                                        .background(FkYellow, RoundedCornerShape(14.dp))
                                        .clickable { onTestFlow(flow.no) }
                                        .padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FkIcon(FkIcons.Filled.PlayArrow, null, tint = FkInk, modifier = Modifier.size(12.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("Uji Alur ${flow.no}", fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = FkInk)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(flow.desc, fontSize = 10.sp, color = FkMuted, lineHeight = 15.sp)
                        }
                    }
                }

                // Footer
                Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.CenterEnd) {
                    Text(
                        "Siap, Mulai Jelajahi Sendiri",
                        fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = Color.White,
                        modifier = Modifier
                            .background(FkInk, RoundedCornerShape(14.dp))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 16.dp, vertical = 11.dp)
                    )
                }
            }
        }
    }
}

// =====================================================================
//  DIALOG: SESI SELESAI
// =====================================================================
// Data posisi dan warna satu potongan konfeti pada animasi perayaan.
private data class FkConfettiPiece(val x: Float, val y: Float, val color: Color, val big: Boolean)

// Dialog yang muncul saat timer mode Fokus mencapai nol.
// ( FkSessionCompleteDialog menampilkan hasil ketika sesi Fokus selesai, termasuk opsi menandai sub-tugas selesai, mengambil istirahat, melanjutkan sesi, atau membuka statistik.)
@Composable
private fun FkSessionCompleteDialog(
    minutes: Int,
    subTaskTitle: String,
    markDone: Boolean,
    onMarkDoneChange: (Boolean) -> Unit,
    onBreak: () -> Unit,
    onNext: () -> Unit,
    onStats: () -> Unit
) {
    val confetti = remember {
        val r = Random(7)
        val palette = listOf(FkYellow, FkOrange, Color(0xFFFF8A65))
        List(30) { FkConfettiPiece(r.nextFloat(), r.nextFloat(), palette[r.nextInt(palette.size)], r.nextBoolean()) }
    }

    Dialog(onDismissRequest = { }, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.padding(horizontal = 24.dp),
            shape = RoundedCornerShape(28.dp),
            color = FkCream
        ) {
            Box {
                Canvas(Modifier.matchParentSize()) {
                    for (p in confetti) {
                        drawCircle(
                            color = p.color.copy(alpha = 0.8f),
                            radius = (if (p.big) 3.dp else 2.dp).toPx(),
                            center = Offset(p.x * size.width, p.y * size.height)
                        )
                    }
                }
                Column(
                    Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier
                            .size(66.dp)
                            .background(FkYellowCard, CircleShape)
                            .border(2.dp, FkYellow, CircleShape),
                        contentAlignment = Alignment.Center
                    ) { FkEmoji("\uD83C\uDFC6", 30) }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier
                            .background(FkYellowCard, RoundedCornerShape(14.dp))
                            .border(1.dp, FkYellowBorder, RoundedCornerShape(14.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FkEmoji("\uD83D\uDD25", 11)
                        Spacer(Modifier.width(4.dp))
                        Text("Streak Harianmu Bertambah!", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = FkInk)
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Gokil! +$minutes Menit Fokus Masuk Kantong!",
                        fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = FkInk,
                        textAlign = TextAlign.Center, lineHeight = 25.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        buildAnnotatedString {
                            append("Satu sesi tuntas tanpa menyerah. Apakah sub-tugas ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = FkInk)) {
                                append("\"" + subTaskTitle + "\"")
                            }
                            append(" sudah beres sekalian?")
                        },
                        fontSize = 11.sp, color = FkMuted, textAlign = TextAlign.Center, lineHeight = 17.sp
                    )

                    Spacer(Modifier.height(14.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(Color.White, RoundedCornerShape(14.dp))
                            .border(1.dp, FkHairline, RoundedCornerShape(14.dp))
                            .clickable { onMarkDoneChange(!markDone) }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (markDone) {
                            FkIcon(FkIcons.Filled.CheckCircle, null, tint = FkGreen, modifier = Modifier.size(22.dp))
                        } else {
                            Box(Modifier.size(22.dp).border(2.dp, FkHairline, CircleShape))
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("Tandai sub-tugas ini selesai!", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = FkInk)
                    }

                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .background(FkYellow, RoundedCornerShape(16.dp))
                            .clickable(onClick = onBreak),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FkEmoji("\u2615", 15)
                        Spacer(Modifier.width(8.dp))
                        Text("Ambil Istirahat 5 Menit", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = FkInk)
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(48.dp)
                                .background(Color.White, RoundedCornerShape(14.dp))
                                .border(1.dp, FkHairline, RoundedCornerShape(14.dp))
                                .clickable(onClick = onNext),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Lanjut Sesi Berikutnya",
                                fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FkInk,
                                textAlign = TextAlign.Center, lineHeight = 14.sp
                            )
                        }
                        Row(
                            Modifier
                                .weight(1f)
                                .height(40.dp)
                                .background(FkYellowCard, RoundedCornerShape(14.dp))
                                .border(1.dp, FkYellowBorder, RoundedCornerShape(14.dp))
                                .clickable(onClick = onStats),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FkEmoji("\uD83D\uDCCA", 12)
                            Spacer(Modifier.width(4.dp))
                            Text("Lihat Statistik", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = FkInk)
                        }
                    }
                }
            }
        }
    }
}

// =====================================================================
//  PREVIEW
// =====================================================================
@Preview(showBackground = true, showSystemUi = true)
// Preview agar tampilan FokusScreen dapat dilihat dari Android Studio.
@Composable
private fun FkFokusScreenPreview() {
    FokusScreen()
}
/*
 * PEMBUNGKUS UNTUK INTEGRASI
 * HomeScreen memanggil FokusContent(); fungsi ini kemudian menampilkan FokusScreen.
 * Dengan cara ini, halaman induk tidak perlu mengetahui detail komponen di dalamnya.
 * (  FokusContent menjadi pembungkus sederhana yang memanggil FokusScreen. HomeScreen dapat memanggil fungsi pembungkus ini untuk menampilkan halaman Fokus.)
 *  ( enu navigasi bawah dengan tab Fokus yang sedang aktif.)
 */
@Composable
fun FokusContent(
    modifier: Modifier = Modifier,
    onNavigateToStats: () -> Unit = {},
    viewModel: FokusViewModel = viewModel(factory = FokusViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    var showLoginSheet by remember { mutableStateOf(false) }

    FokusScreen(
        modifier = modifier,
        userName = uiState.userName,
        userEmail = uiState.currentUser?.email,
        userCampus = uiState.currentUser?.campus,
        streakDays = uiState.streakDays,
        groups = uiState.taskGroups.ifEmpty { sampleTaskGroups },
        initialSelectedId = uiState.initialSelectedStepId,
        onSubTaskDone = viewModel::markStepDone,
        onOpenStatistics = onNavigateToStats,
        onOpenLogin = { showLoginSheet = true },
        onSwitchAccount = { showLoginSheet = true },
        onLogout = viewModel::logoutToGuest,
        onSaveParkedThought = viewModel::saveParkedThought,
        onSessionCompleted = viewModel::recordSessionCompleted
    )

    if (showLoginSheet) {
        LoginBottomSheet(
            currentUser = uiState.currentUser,
            onDismissRequest = { showLoginSheet = false },
            onLoginSuccess = viewModel::loginStudent,
            onLogout = viewModel::logoutToGuest
        )
    }
}

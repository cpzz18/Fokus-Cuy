package com.example.fokus_cuy.feature.statistik

// ==========================================
// 1. IMPORT PUSTAKA & KOMPONEN JETPACK COMPOSE
// ==========================================
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Sunburst
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.core.designsystem.theme.WarmBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fokus_cuy.core.designsystem.component.BoundedDatePickerDialog
import com.example.fokus_cuy.core.designsystem.component.FokusTopBar
import com.example.fokus_cuy.core.designsystem.modifier.bounceClick
import com.example.fokus_cuy.core.designsystem.theme.Custard
import com.example.fokus_cuy.core.designsystem.theme.Dimens
import com.example.fokus_cuy.core.designsystem.theme.YellowBorder
import com.example.fokus_cuy.domain.model.DistractionNote
import com.example.fokus_cuy.feature.statistik.StatistikViewModel
import kotlinx.coroutines.delay
import java.time.LocalDate

// ==========================================
// 2. PALET WARNA TEMA (DESIGN TOKENS)
// ==========================================
private val Krem = Vanilla
private val KremMuda = Color(0xFFFFFBEA)
private val Garis = WarmBorder
private val TextDark = Espresso
private val TextGray = Umber
private val Kuning = Sunburst
private val KuningMuda = Color(0xFFFBE48A)
private val KuningTeks = Color(0xFFF5A800)
private val PillLatar = Color(0xFFFFF3C4)
private val PillGaris = Color(0xFFFBE48A)
private val WarnaApi = Color(0xFFFF9800)

// Model Data Sederhana untuk Brankas Parkir Pikiran
private data class Catatan(val id: Int, val teks: String)

// ==========================================
// 3. FUNGSI UTAMA HALAMAN STATISTIK
// ==========================================
@Composable
fun StatistikScreen(
    modifier: Modifier = Modifier,
    userName: String = "Sobat Fokus",
    jamFokus: Double = 0.0,
    weeklyTotalMinutes: Int? = 0,
    todayIndex: Int = 6,
    langkahTuntas: Int = 0,
    hariKonsisten: Int = 0,
    menitMingguan: List<Int>? = null,
    catatanEksternal: List<DistractionNote>? = null,
    weekRangeLabel: String = "",
    selectedDateIso: String = "",
    todayDateIso: String = "",
    minDateIso: String = "",
    isViewingCurrentWeek: Boolean = true,
    canShiftPrevWeek: Boolean = false,
    canShiftNextWeek: Boolean = false,
    onShiftWeek: (Long) -> Unit = {},
    onDatePicked: (LocalDate) -> Unit = {},
    onJumpToCurrentWeek: () -> Unit = {},
    onOpenLogin: () -> Unit = {},
    onOpenFaq: () -> Unit = {},
    onConvertNoteToTask: (String, String) -> Unit = { _, _ -> },
    onDeleteNote: (String) -> Unit = {},
    onSimpanTugas: (String, String) -> Unit = { _, _ -> }
) {
    // State dan Data Statistik Harian (selalu mulai kosong jika belum disuplai ViewModel)
    val hari = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
    val hariPenuh = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    val menit = menitMingguan?.takeIf { it.size == 7 } ?: List(7) { 0 }

    var terpilih by remember(todayIndex, selectedDateIso) { mutableStateOf(todayIndex.coerceIn(0, 6)) } // Default hari terpilih
    var idCatatanAktif by remember { mutableStateOf<String?>(null) } // Status expand catatan
    var kuadranPilihan by remember { mutableStateOf("Q4") } // Pilihan kuadran Eisenhower

    var showNotif by remember { mutableStateOf(false) } // Status tampil pop-up notifikasi
    var savedTaskText by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    // Efek Samping (Side Effect): Otomatis menutup notifikasi setelah 3.5 detik
    LaunchedEffect(showNotif) {
        if (showNotif) {
            delay(3500L)
            showNotif = false
        }
    }

    // State List catatan (kosong bila tidak ada daftar eksternal)
    val catatan = remember { mutableStateListOf<Catatan>() }

    // Animasi denyut/napas pelan pada ikon api streak
    val flicker by rememberInfiniteTransition(label = "flameStat").animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flameScaleStat"
    )

    // Box sebagai root layout agar notifikasi melayang bisa diposisikan di atasnya
    Box(modifier = modifier.fillMaxSize().background(Krem)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            FokusTopBar(
                userName = userName,
                streakDays = hariKonsisten,
                onAvatarClick = onOpenLogin,
                onCompassClick = onOpenFaq
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ScreenHorizontalPadding)
            ) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Jejak Produktivitasmu",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Bukti nyata dari setiap langkah kecil dan sesi fokusmu.",
                    fontSize = 13.5.sp,
                    color = TextGray
                )

                Spacer(Modifier.height(20.dp))

            // ==========================================
            // 6. 3 KARTU RINGKASAN STATISTIK
            // ==========================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val showMinutesOnly = weeklyTotalMinutes != null && weeklyTotalMinutes < 60
                KartuStat(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    ikon = Icons.Outlined.Schedule,
                    warnaIkon = KuningTeks,
                    warnaLatar = Color(0xFFFFF1B8),
                    angka = if (showMinutesOnly) weeklyTotalMinutes.toString() else jamFokus.toString(),
                    satuan = if (showMinutesOnly) "Menit" else "Jam",
                    label = if (isViewingCurrentWeek) "FOKUS MINGGU INI" else "FOKUS PERIODE INI"
                )
                KartuStat(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    ikon = Icons.Outlined.CheckCircle,
                    warnaIkon = Color(0xFF3F8A1F),
                    warnaLatar = Color(0xFFE8F5E0),
                    angka = langkahTuntas.toString(),
                    satuan = "Langkah",
                    label = "LANGKAH TUNTAS"
                )
                KartuStat(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    ikon = Icons.Filled.LocalFireDepartment,
                    warnaIkon = WarnaApi,
                    warnaLatar = Color(0xFFFCE4E0),
                    angka = hariKonsisten.toString(),
                    satuan = "Hari",
                    label = "KONSISTEN!"
                )
            }

            Spacer(Modifier.height(24.dp))

            // ==========================================
            // 7. KARTU GRAFIK JAM FOKUS MINGGU INI
            // ==========================================
            KartuPutih {
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Outlined.BarChart,
                        contentDescription = null,
                        tint = KuningTeks,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = if (isViewingCurrentWeek) "Grafik Jam Fokus Minggu Ini" else "Grafik Jam Fokus",
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Rata-rata: ${menit.average().toInt()} mnt/hari",
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextGray
                        )
                        Text(
                            text = "${hariPenuh[terpilih]}: ${menit[terpilih]} mnt",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = KuningTeks
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Kontrol navigasi minggu, bulan, & tahun (sama seperti kalender Hari Ini)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Krem,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Garis),
                        modifier = Modifier.bounceClick(pressedScale = 0.95f) {
                            showDatePicker = true
                        }
                    ) {
                        Text(
                            text = "${weekRangeLabel.ifBlank { "Pilih Minggu" }} ▾",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (!isViewingCurrentWeek) {
                            Surface(
                                color = Custard,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, YellowBorder),
                                modifier = Modifier.bounceClick(pressedScale = 0.94f) {
                                    onJumpToCurrentWeek()
                                }
                            ) {
                                Text(
                                    text = "Minggu Ini",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Surface(
                            color = Krem,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Garis),
                            modifier = Modifier
                                .size(28.dp)
                                .alpha(if (canShiftPrevWeek) 1f else 0.35f)
                                .then(
                                    if (canShiftPrevWeek) {
                                        Modifier.bounceClick(pressedScale = 0.9f) { onShiftWeek(-1L) }
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "‹",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            }
                        }

                        Surface(
                            color = Krem,
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Garis),
                            modifier = Modifier
                                .size(28.dp)
                                .alpha(if (canShiftNextWeek) 1f else 0.35f)
                                .then(
                                    if (canShiftNextWeek) {
                                        Modifier.bounceClick(pressedScale = 0.9f) { onShiftWeek(1L) }
                                    } else {
                                        Modifier
                                    }
                                )
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "›",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                color = if (isViewingCurrentWeek) KuningTeks else TextGray.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = if (isViewingCurrentWeek) {
                            "Minggu Ini • ${weekRangeLabel.ifBlank { "Berjalan" }}"
                        } else {
                            "Riwayat • ${weekRangeLabel.ifBlank { "Minggu Terpilih" }}"
                        },
                        fontSize = 11.5.sp,
                        fontWeight = if (isViewingCurrentWeek) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isViewingCurrentWeek) TextDark else TextGray
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Memanggil Komponen Grafik Batang Interaktif
                GrafikBatang(
                    hari = hari,
                    menit = menit,
                    terpilih = terpilih,
                    todayBarIndex = if (isViewingCurrentWeek) todayIndex.coerceIn(0, 6) else -1,
                    onPilih = { terpilih = it }
                )

                Spacer(Modifier.height(20.dp))

                // Kalkulasi otomatis hari paling produktif
                val maks = menit.max()
                val idxMaks = menit.indexOf(maks)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(KremMuda)
                        .border(1.dp, Garis, RoundedCornerShape(22.dp))
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                        contentDescription = null,
                        tint = KuningTeks,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(14.dp))
                    if (maks == 0) {
                        Text(
                            text = if (isViewingCurrentWeek) {
                                "Belum ada sesi fokus minggu ini. Mulai sesi pertamamu di tab Fokus!"
                            } else {
                                "Belum ada sesi fokus pada ${weekRangeLabel.ifBlank { "minggu tersebut" }}."
                            },
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDark
                        )
                    } else {
                        Text(
                            text = buildAnnotatedString {
                                append(
                                    if (isViewingCurrentWeek) {
                                        "Hari paling produktifmu minggu ini adalah "
                                    } else {
                                        "Hari paling produktif pada ${weekRangeLabel.ifBlank { "minggu tersebut" }} adalah "
                                    }
                                )
                                withStyle(SpanStyle(color = KuningTeks, fontWeight = FontWeight.ExtraBold)) {
                                    append(hariPenuh[idxMaks])
                                }
                                append(" dengan ")
                                withStyle(SpanStyle(fontWeight = FontWeight.ExtraBold)) {
                                    append("$maks menit")
                                }
                                append(" fokus. Pertahankan ritmenya, Cuy!")
                            },
                            fontSize = 13.5.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextDark
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ==========================================
            // 8. BRANKAS PARKIR PIKIRAN (CATATAN DISTRAKSI)
            // ==========================================
            KartuPutih {
                val daftarCatatan = catatanEksternal?.mapIndexed { idx, note ->
                    Triple(note.id, Catatan(idx + 1, note.content), true)
                } ?: catatan.toList().map { Triple(it.id.toString(), it, false) }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFF1B8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = KuningTeks,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Brankas Parkir Pikiran (${daftarCatatan.size} Catatan)",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextDark
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Ini daftar hal-hal yang sempat mampir di kepalamu pas lagi fokus tadi. Mau dieksekusi sekarang atau dihapus aja?",
                    fontSize = 14.sp,
                    lineHeight = 22.sp,
                    color = TextGray
                )

                Spacer(Modifier.height(16.dp))

                if (daftarCatatan.isEmpty()) {
                    Text(
                        text = "Brankas kosong. Pikiranmu lega, Cuy!",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextGray
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        daftarCatatan.forEach { (rawId, item, isRealNote) ->
                            ItemCatatanPikiran(
                                item = item,
                                isExpanded = idCatatanAktif == rawId,
                                kuadranPilihan = kuadranPilihan,
                                onJadikanTugasClick = {
                                    idCatatanAktif = if (idCatatanAktif == rawId) null else rawId
                                },
                                onPilihKuadran = { kuadranPilihan = it },
                                onSimpanBaru = {
                                    if (isRealNote) {
                                        onConvertNoteToTask(rawId, kuadranPilihan)
                                    } else {
                                        onSimpanTugas(item.teks, kuadranPilihan)
                                        catatan.remove(item)
                                    }
                                    savedTaskText = item.teks
                                    showNotif = true
                                    idCatatanAktif = null
                                },
                                onHapus = {
                                    if (isRealNote) {
                                        onDeleteNote(rawId)
                                    } else {
                                        catatan.remove(item)
                                    }
                                    if (idCatatanAktif == rawId) idCatatanAktif = null
                                }
                            )
                        }
                    }
                }
            }
            }
        }

        // ==========================================
        // 9. POP-UP NOTIFIKASI MELAYANG (OVERLAY)
        // ==========================================
        AnimatedVisibility(
            visible = showNotif,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            if (showNotif) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF262626),
                        border = BorderStroke(1.dp, Color(0xFF404040)),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color(0xFF3F8A1F), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.CheckCircle,
                                    contentDescription = null,
                                    tint = Color(0xFF3F8A1F),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Tugas Tersimpan",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Kuning
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "Misi baru \"$savedTaskText\" berhasil disimpan ke Matriks!",
                                    fontSize = 12.sp,
                                    color = Color(0xFFE5E5E5),
                                    lineHeight = 16.sp
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Tutup",
                                tint = Color(0xFF888888),
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { showNotif = false }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        BoundedDatePickerDialog(
            selectedDateIso = selectedDateIso,
            todayDateIso = todayDateIso,
            minDateIso = minDateIso,
            maxDateIso = todayDateIso,
            onDismissRequest = { showDatePicker = false },
            onDatePicked = onDatePicked
        )
    }
}

// ==========================================
// 10. KOMPONEN PENDUKUNG (HELPER COMPOSABLES)
// ==========================================

// Kerangka kartu putih melengkung modern
@Composable
private fun KartuPutih(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Garis),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(24.dp), content = content)
    }
}

// Komponen cetakan untuk 3 kotak statistik di atas
@Composable
private fun KartuStat(
    modifier: Modifier,
    ikon: ImageVector,
    warnaIkon: Color,
    warnaLatar: Color,
    angka: String,
    satuan: String,
    label: String
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Garis),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(warnaLatar),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = ikon,
                    contentDescription = null,
                    tint = warnaIkon,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            fontSize = 26.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = TextDark
                        )
                    ) { append(angka) }
                    withStyle(
                        SpanStyle(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextGray
                        )
                    ) { append(" $satuan") }
                }
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                lineHeight = 17.sp,
                letterSpacing = 1.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextGray
            )
        }
    }
}

// Komponen untuk merender grafik batang (Bar Chart) harian
@Composable
private fun GrafikBatang(
    hari: List<String>,
    menit: List<Int>,
    terpilih: Int,
    todayBarIndex: Int = -1,
    onPilih: (Int) -> Unit
) {
    val tinggiMaks = 110.dp
    val maks = (menit.maxOrNull() ?: 0).coerceAtLeast(1).toFloat()

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = tinggiMaks + 34.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            menit.forEachIndexed { i, nilai ->
                val dipilih = i == terpilih
                val warna by animateColorAsState(
                    targetValue = if (dipilih) Kuning else KuningMuda,
                    label = "warnaBatang"
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onPilih(i) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${nilai}m",
                        fontSize = 12.sp,
                        fontWeight = if (dipilih) FontWeight.ExtraBold else FontWeight.Medium,
                        color = if (dipilih) TextDark else TextGray
                    )
                    Spacer(Modifier.height(6.dp))
                    // Tinggi batang dihitung proporsional (minimal 4.dp jika 0 agar tetap terlihat & bebas NaN)
                    val barHeight = if (nilai <= 0) 4.dp else (tinggiMaks * (nilai / maks)).coerceAtLeast(4.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(barHeight)
                            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                            .background(warna)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            hari.forEachIndexed { i, nama ->
                val dipilih = i == terpilih
                val isTodayBar = i == todayBarIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onPilih(i) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = nama,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        fontSize = 13.sp,
                        fontWeight = if (dipilih) FontWeight.ExtraBold else FontWeight.Normal,
                        color = if (dipilih) TextDark else TextGray
                    )
                    Spacer(Modifier.height(3.dp))
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .background(
                                color = if (isTodayBar) KuningTeks else Color.Transparent,
                                shape = CircleShape
                            )
                    )
                }
            }
        }
    }
}

// Komponen baris catatan di Brankas Pikiran yang bisa di-expand (diperluas)
@Composable
private fun ItemCatatanPikiran(
    item: Catatan,
    isExpanded: Boolean,
    kuadranPilihan: String,
    onJadikanTugasClick: () -> Unit,
    onPilihKuadran: (String) -> Unit,
    onSimpanBaru: () -> Unit,
    onHapus: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(KremMuda)
            .border(1.dp, Garis, RoundedCornerShape(22.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Text(
                text = "\"${item.teks}\"",
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 6.dp),
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextDark
            )

            Spacer(Modifier.width(8.dp))

            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PillLatar)
                    .border(1.dp, PillGaris, CircleShape)
                    .clickable(onClick = onJadikanTugasClick)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = TextDark,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Jadikan Tugas",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark,
                    maxLines = 1,
                    softWrap = false
                )
            }

            Box(
                modifier = Modifier
                    .padding(start = 4.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onHapus),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Hapus catatan",
                    tint = TextGray,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Tampilan form pilihan kuadran jika tombol "Jadikan Tugas" diklik
        if (isExpanded) {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "PILIH KUADRAN MATRIKS:",
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextGray,
                letterSpacing = 1.sp
            )
            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Q1", "Q2", "Q3", "Q4", "Q5").forEach { q ->
                    val aktif = kuadranPilihan == q
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (aktif) TextDark else Color.White)
                            .border(1.dp, if (aktif) TextDark else Garis, RoundedCornerShape(10.dp))
                            .clickable { onPilihKuadran(q) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = q,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (aktif) Color.White else TextDark
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onSimpanBaru,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Kuning)
            ) {
                Text(
                    text = "Simpan sebagai Tugas Baru",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextDark
                )
            }
        }
    }
}

@Composable
fun StatistikContent(
    modifier: Modifier = Modifier,
    onOpenProfile: () -> Unit = {},
    onOpenFaq: () -> Unit = {},
    viewModel: StatistikViewModel = viewModel(factory = StatistikViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    com.example.fokus_cuy.core.designsystem.component.SyncDateOnResumeEffect(onSync = viewModel::syncCurrentDate)
    LaunchedEffect(Unit) { viewModel.syncCurrentDate() }

    StatistikScreen(
        modifier = modifier,
        userName = uiState.userName,
        jamFokus = uiState.totalFocusHours,
        weeklyTotalMinutes = uiState.weeklyTotalMinutes,
        todayIndex = uiState.todayIndex,
        langkahTuntas = uiState.completedStepsCount,
        hariKonsisten = uiState.streakDays,
        menitMingguan = uiState.weeklyMinutes,
        catatanEksternal = uiState.parkedNotes,
        weekRangeLabel = uiState.weekRangeLabel,
        selectedDateIso = uiState.selectedDate,
        todayDateIso = uiState.todayDate,
        minDateIso = uiState.minDate,
        isViewingCurrentWeek = uiState.isViewingCurrentWeek,
        canShiftPrevWeek = uiState.canShiftPrevWeek,
        canShiftNextWeek = uiState.canShiftNextWeek,
        onShiftWeek = viewModel::shiftWeek,
        onDatePicked = viewModel::selectDate,
        onJumpToCurrentWeek = viewModel::jumpToCurrentWeek,
        onOpenLogin = onOpenProfile,
        onOpenFaq = onOpenFaq,
        onConvertNoteToTask = viewModel::convertNoteToTask,
        onDeleteNote = viewModel::resolveNote
    )
}
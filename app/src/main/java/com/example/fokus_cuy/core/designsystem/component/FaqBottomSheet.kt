package com.example.fokus_cuy.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fokus_cuy.core.designsystem.modifier.bounceClick
import com.example.fokus_cuy.core.designsystem.theme.Custard
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Sunburst
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.core.designsystem.theme.WarmBorder
import com.example.fokus_cuy.core.designsystem.theme.WarmWhite
import com.example.fokus_cuy.core.designsystem.theme.YellowBorder

private data class FaqItem(
    val question: String,
    val answer: String
)

private val DEFAULT_FAQS = listOf(
    FaqItem(
        question = "Apa itu Estimasi Sesi Fokus?",
        answer = "1 Sesi Fokus setara 1 blok timer Pomodoro (25 menit). Jika memilih 2 Sesi, artinya perkiraan waktu tugas tersebut adalah 50 menit (bukan mingguan)."
    ),
    FaqItem(
        question = "Bagaimana cara membagi tugas di Matriks Q1–Q4?",
        answer = "Q1 (Sikat Sekarang) untuk tugas penting & mendesak. Q2 (Jadwalkan) untuk tugas penting tapi belum mendesak. Q3 (Selesaikan Cepat) untuk urusan mendesak ringan. Q4 (Simpan di Kulkas) untuk ide atau hal santai."
    ),
    FaqItem(
        question = "Bagaimana cara memecah tugas atau PDF pakai AI?",
        answer = "Buka tab Matriks → tekan Impor PDF (atau tombol + di kuadran) → pilih file PDF dari perangkat atau isi judul tugas → tekan Urai Tugas dengan AI. Gemini AI akan memecahnya menjadi langkah-langkah kecil."
    ),
    FaqItem(
        question = "Apa fungsi Aturan 2 Menit & Parkir Pikiran?",
        answer = "Aturan 2 Menit membantu Anda memulai saat sedang malas lewat timer singkat 2 menit. Parkir Pikiran dipakai untuk mencatat ide atau distraksi mendadak saat timer berjalan; catatannya aman tersimpan di Brankas Statistik."
    ),
    FaqItem(
        question = "Mengapa data Mode Tamu & Akun Pribadi terpisah?",
        answer = "Setiap akun (Google atau profil lokal) memiliki ruang data SQLite sendiri. Saat Anda login dengan akun pribadi, data percobaan Mode Tamu tidak akan ikut terbawa."
    )
)

/**
 * BottomSheet FAQ Interaktif (Accordion) untuk membantu pengguna memahami fitur FokusCuy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaqBottomSheet(
    onDismissRequest: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var expandedIndex by remember { mutableIntStateOf(0) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = Vanilla,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "FAQ & Panduan Aplikasi",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Espresso
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Ketuk pertanyaan untuk melihat penjelasan.",
                        fontSize = 12.sp,
                        color = Umber
                    )
                }

                Surface(
                    color = Custard,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, YellowBorder)
                ) {
                    Text(
                        text = "BANTUAN",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                DEFAULT_FAQS.forEachIndexed { index, faq ->
                    val isExpanded = expandedIndex == index
                    Surface(
                        color = if (isExpanded) Custard else WarmWhite,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, if (isExpanded) YellowBorder else WarmBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .bounceClick(pressedScale = 0.98f) {
                                expandedIndex = if (isExpanded) -1 else index
                            }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = faq.question,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Espresso,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isExpanded) "−" else "+",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Marigold
                                )
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = faq.answer,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.sp,
                                        color = Umber
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            PressableSurface(
                onClick = onDismissRequest,
                color = Sunburst,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, YellowBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 12.dp)
                ) {
                    Text(
                        text = "Mengerti",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                }
            }
        }
    }
}

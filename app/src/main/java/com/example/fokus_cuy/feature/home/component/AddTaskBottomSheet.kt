package com.example.fokus_cuy.feature.home.component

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fokus_cuy.core.designsystem.component.PressableSurface
import com.example.fokus_cuy.core.designsystem.modifier.bounceClick
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Q1Accent
import com.example.fokus_cuy.core.designsystem.theme.Q1Bg
import com.example.fokus_cuy.core.designsystem.theme.Q1Border
import com.example.fokus_cuy.core.designsystem.theme.Q2Accent
import com.example.fokus_cuy.core.designsystem.theme.Q2Bg
import com.example.fokus_cuy.core.designsystem.theme.Q2Border
import com.example.fokus_cuy.core.designsystem.theme.Q3Accent
import com.example.fokus_cuy.core.designsystem.theme.Q3Bg
import com.example.fokus_cuy.core.designsystem.theme.Q3Border
import com.example.fokus_cuy.core.designsystem.theme.Q4Accent
import com.example.fokus_cuy.core.designsystem.theme.Q4Bg
import com.example.fokus_cuy.core.designsystem.theme.Q4Border
import com.example.fokus_cuy.core.designsystem.theme.Sunburst
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.core.designsystem.theme.WarmBorder
import com.example.fokus_cuy.core.designsystem.theme.WarmWhite
import com.example.fokus_cuy.core.designsystem.theme.YellowBorder
import com.example.fokus_cuy.domain.model.Quadrant

/**
 * BottomSheet Tambah Tugas Baru dari halaman Hari Ini.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskBottomSheet(
    onDismissRequest: () -> Unit,
    onSaveTask: (title: String, quadrant: Quadrant, firstStepTitle: String, pomodoros: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var firstStep by remember { mutableStateOf("") }
    var selectedQuadrant by remember { mutableStateOf(Quadrant.Q1) }
    var pomodoros by remember { mutableIntStateOf(2) }
    var showError by remember { mutableStateOf(false) }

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
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Tambah Misi Baru",
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Espresso
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tersimpan ke jadwal hari ini dan Matriks.",
                fontSize = 12.5.sp,
                color = Umber
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = title,
                onValueChange = {
                    title = it
                    showError = false
                },
                label = { Text("Judul Tugas") },
                placeholder = { Text("Contoh: Finalisasi Presentasi Proyek") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Espresso,
                    unfocusedTextColor = Espresso,
                    focusedLabelColor = Espresso,
                    unfocusedLabelColor = Umber,
                    focusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    unfocusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    cursorColor = Marigold,
                    focusedBorderColor = Marigold,
                    unfocusedBorderColor = WarmBorder,
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = firstStep,
                onValueChange = { firstStep = it },
                label = { Text("Langkah Pertama (Opsional)") },
                placeholder = { Text("Contoh: Susun 5 slide utama") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Espresso,
                    unfocusedTextColor = Espresso,
                    focusedLabelColor = Espresso,
                    unfocusedLabelColor = Umber,
                    focusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    unfocusedPlaceholderColor = Umber.copy(alpha = 0.6f),
                    cursorColor = Marigold,
                    focusedBorderColor = Marigold,
                    unfocusedBorderColor = WarmBorder,
                    focusedContainerColor = WarmWhite,
                    unfocusedContainerColor = WarmWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Prioritas Kuadran",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = Espresso
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Quadrant.entries.forEach { q ->
                    val isSelected = selectedQuadrant == q
                    val (bg, border, accent) = when (q) {
                        Quadrant.Q1 -> Triple(Q1Bg, Q1Border, Q1Accent)
                        Quadrant.Q2 -> Triple(Q2Bg, Q2Border, Q2Accent)
                        Quadrant.Q3 -> Triple(Q3Bg, Q3Border, Q3Accent)
                        Quadrant.Q4 -> Triple(Q4Bg, Q4Border, Q4Accent)
                    }
                    Surface(
                        color = if (isSelected) bg else WarmWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) accent else border),
                        modifier = Modifier
                            .weight(1f)
                            .bounceClick(pressedScale = 0.94f) { selectedQuadrant = q }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(vertical = 10.dp)
                        ) {
                            Text(
                                text = q.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) accent else Umber
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estimasi Sesi Fokus",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Espresso
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = WarmWhite,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WarmBorder),
                        modifier = Modifier.bounceClick { if (pomodoros > 1) pomodoros-- }
                    ) {
                        Text(
                            text = "−",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Espresso,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = "$pomodoros Sesi",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                    Surface(
                        color = WarmWhite,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, WarmBorder),
                        modifier = Modifier.bounceClick { if (pomodoros < 4) pomodoros++ }
                    ) {
                        Text(
                            text = "+",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Espresso,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            if (showError) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Judul tugas tidak boleh kosong.",
                    fontSize = 12.sp,
                    color = Q1Accent,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            PressableSurface(
                onClick = {
                    if (title.isBlank()) {
                        showError = true
                    } else {
                        onSaveTask(title, selectedQuadrant, firstStep, pomodoros)
                        onDismissRequest()
                    }
                },
                color = Sunburst,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, YellowBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(vertical = 13.dp)
                ) {
                    Text(
                        text = "Simpan Tugas",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso
                    )
                }
            }
        }
    }
}

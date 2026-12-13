package com.example.fokus_cuy.feature.home.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fokus_cuy.core.designsystem.component.BoundedDatePickerDialog
import com.example.fokus_cuy.core.designsystem.modifier.bounceClick
import com.example.fokus_cuy.core.designsystem.modifier.entrance
import com.example.fokus_cuy.core.designsystem.modifier.innerHighlight
import com.example.fokus_cuy.core.designsystem.theme.Custard
import com.example.fokus_cuy.core.designsystem.theme.Dimens
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Sunburst
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import com.example.fokus_cuy.core.designsystem.theme.WarmBorder
import com.example.fokus_cuy.core.designsystem.theme.WarmWhite
import com.example.fokus_cuy.core.designsystem.theme.YellowBorder
import com.example.fokus_cuy.feature.home.WeekDay
import java.time.LocalDate

/**
 * Weekly Calendar Strip dengan navigasi riwayat minggu, bulan, & tahun.
 */
@Composable
fun WeekCalendarCard(
    weekDays: List<WeekDay>,
    selectedDayIndex: Int,
    onDaySelected: (Int) -> Unit,
    monthYearLabel: String = "",
    selectedDateIso: String = "",
    todayDateIso: String = "",
    dateStatusLabel: String = "",
    minDateIso: String = "",
    canShiftPrevWeek: Boolean = true,
    isViewingToday: Boolean = true,
    onShiftWeek: (Long) -> Unit = {},
    onDatePicked: (LocalDate) -> Unit = {},
    onJumpToToday: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Surface(
        color = WarmWhite,
        shape = RoundedCornerShape(Dimens.CardCornerRadius),
        border = BorderStroke(1.dp, WarmBorder),
        shadowElevation = Dimens.CardElevation,
        modifier = modifier
            .fillMaxWidth()
            .entrance(1)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            // Baris Navigasi Bulan/Tahun & Geser Minggu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Vanilla,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, WarmBorder),
                    modifier = Modifier.bounceClick(pressedScale = 0.95f) {
                        showDatePicker = true
                    }
                ) {
                    Text(
                        text = "${monthYearLabel.ifBlank { "Pilih Tanggal" }} ▾",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Espresso,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (!isViewingToday) {
                        Surface(
                            color = Custard,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, YellowBorder),
                            modifier = Modifier.bounceClick(pressedScale = 0.94f) {
                                onJumpToToday()
                            }
                        ) {
                            Text(
                                text = "Hari Ini",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Espresso,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Surface(
                        color = Vanilla,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, WarmBorder),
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
                                color = Espresso
                            )
                        }
                    }

                    Surface(
                        color = Vanilla,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, WarmBorder),
                        modifier = Modifier
                            .size(28.dp)
                            .bounceClick(pressedScale = 0.9f) { onShiftWeek(1L) }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "›",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Espresso
                            )
                        }
                    }
                }
            }

            if (dateStatusLabel.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(if (isViewingToday) Marigold else Umber.copy(alpha = 0.5f), CircleShape)
                    )
                    Text(
                        text = dateStatusLabel,
                        fontSize = 11.5.sp,
                        fontWeight = if (isViewingToday) FontWeight.Bold else FontWeight.SemiBold,
                        color = if (isViewingToday) Espresso else Umber
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                weekDays.forEachIndexed { index, day ->
                    val isSelected = selectedDayIndex == index
                    val dayShape = RoundedCornerShape(16.dp)

                    val bg by animateColorAsState(
                        targetValue = when {
                            isSelected -> Sunburst
                            day.isToday -> Vanilla
                            else -> Color.Transparent
                        },
                        animationSpec = tween(240),
                        label = "dayBg"
                    )
                    val edge by animateColorAsState(
                        targetValue = if (isSelected) YellowBorder else Color.Transparent,
                        animationSpec = tween(240),
                        label = "dayEdge"
                    )
                    val nameColor by animateColorAsState(
                        targetValue = if (isSelected) Espresso else Umber,
                        animationSpec = tween(240),
                        label = "dayName"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .alpha(if (day.isEnabled) 1f else 0.35f)
                            .then(
                                if (day.isEnabled) {
                                    Modifier.bounceClick(pressedScale = 0.92f, shape = dayShape) {
                                        onDaySelected(index)
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .background(bg)
                            .border(1.dp, edge, dayShape)
                            .then(
                                if (isSelected) Modifier.innerHighlight(alpha = 0.55f, corner = 16.dp)
                                else Modifier
                            )
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = day.dayName,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                            color = nameColor,
                            letterSpacing = 0.2.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = day.dateNum,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Espresso,
                            style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum")
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .background(
                                    color = if (day.isToday) Marigold else Color.Transparent,
                                    shape = CircleShape
                                )
                        )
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
            maxDateIso = null,
            onDismissRequest = { showDatePicker = false },
            onDatePicked = onDatePicked
        )
    }
}

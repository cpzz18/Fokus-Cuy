package com.example.fokus_cuy.core.designsystem.component

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.example.fokus_cuy.core.designsystem.theme.Espresso
import com.example.fokus_cuy.core.designsystem.theme.Marigold
import com.example.fokus_cuy.core.designsystem.theme.Sunburst
import com.example.fokus_cuy.core.designsystem.theme.Umber
import com.example.fokus_cuy.core.designsystem.theme.Vanilla
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/**
 * DatePickerDialog Material 3 terpadu dengan pembatasan tanggal minimum (bulan daftar user)
 * dan opsional batas maksimum (mis. hari ini untuk statistik historis).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoundedDatePickerDialog(
    selectedDateIso: String,
    todayDateIso: String,
    minDateIso: String,
    maxDateIso: String? = null,
    onDismissRequest: () -> Unit,
    onDatePicked: (LocalDate) -> Unit
) {
    val currentToday = runCatching { LocalDate.parse(todayDateIso) }.getOrNull() ?: LocalDate.now()
    val initialDate = runCatching { LocalDate.parse(selectedDateIso) }.getOrNull() ?: currentToday
    val minDate = runCatching { LocalDate.parse(minDateIso) }.getOrNull()
    val maxDate = maxDateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    val minDateMillis = minDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    val maxDateMillis = maxDate?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()

    val minYear = minDate?.year ?: (initialDate.year - 5)
    val maxYear = maxDate?.year?.coerceAtLeast(minYear)
        ?: maxOf(currentToday.year + 2, initialDate.year + 2, minYear + 2)

    val initialMillis = initialDate
        .atStartOfDay(ZoneOffset.UTC)
        .toInstant()
        .toEpochMilli()

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        yearRange = minYear..maxYear,
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val afterMin = minDateMillis == null || utcTimeMillis >= minDateMillis
                val beforeMax = maxDateMillis == null || utcTimeMillis <= maxDateMillis
                return afterMin && beforeMax
            }

            override fun isSelectableYear(year: Int): Boolean {
                val afterMin = minDate == null || year >= minDate.year
                val beforeMax = maxDate == null || year <= maxDate.year
                return afterMin && beforeMax
            }
        }
    )

    DatePickerDialog(
        onDismissRequest = onDismissRequest,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val picked = Instant.ofEpochMilli(millis)
                            .atZone(ZoneOffset.UTC)
                            .toLocalDate()
                        onDatePicked(picked)
                    }
                    onDismissRequest()
                }
            ) {
                Text("Pilih", fontWeight = FontWeight.Bold, color = Marigold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismissRequest) {
                Text("Batal", color = Umber)
            }
        },
        colors = DatePickerDefaults.colors(containerColor = Vanilla)
    ) {
        DatePicker(
            state = datePickerState,
            colors = DatePickerDefaults.colors(
                containerColor = Vanilla,
                selectedDayContainerColor = Sunburst,
                selectedDayContentColor = Espresso,
                todayDateBorderColor = Marigold,
                todayContentColor = Espresso
            )
        )
    }
}

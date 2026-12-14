package com.example.oilchangenotice.ui

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.oilchangenotice.DayScheduleType
import com.example.oilchangenotice.OilFilterUtils
import com.example.oilchangenotice.ui.theme.OilChangeNoticeTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OilFilterScreen(
    context: Context = LocalContext.current,
) {
    // Variable for saved base date (loaded from preferences or default 18/11/2026)
    var baseDate by remember { mutableStateOf(OilFilterUtils.loadBaseDate(context)) }

    // Today's date when opening the app
    val today = remember { LocalDate.now() }

    // Date currently selected for testing / checking (defaults to today)
    var selectedTestDate by remember { mutableStateOf(today) }

    // Calculate schedule type for today
    val todayScheduleType = remember(baseDate, today) {
        OilFilterUtils.getDayScheduleType(today, baseDate)
    }

    // Days elapsed between base date and today
    val daysFromBaseToToday = remember(baseDate, today) {
        OilFilterUtils.getDaysBetween(today, baseDate)
    }

    // State for showing DatePicker dialog to edit base date
    var showDatePickerDialog by remember { mutableStateOf(value = false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Oil Change & Filter Schedule",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = "Oil Change (% 2 == 0) | Oil Filter (% 2 != 0)",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Today's Date Banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "TODAY'S DATE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Text(
                            text = OilFilterUtils.formatDateDisplay(today),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = OilFilterUtils.formatDateShort(today),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // PRIMARY HERO STATUS CARD: Is today Oil Change Day or Oil Filter Day?
            StatusHeroCard(
                scheduleType = todayScheduleType,
                today = today,
                baseDate = baseDate
            )

            // ALGORITHM & SAVED VARIABLE DETAILS CARD
            AlgorithmDetailsCard(
                baseDate = baseDate,
                daysBetween = daysFromBaseToToday,
                scheduleType = todayScheduleType,
                onResetToToday = {
                    baseDate = today
                    OilFilterUtils.saveBaseDate(context, today)
                },
                onResetToDefault = {
                    val defaultDate = OilFilterUtils.DEFAULT_BASE_DATE
                    baseDate = defaultDate
                    OilFilterUtils.saveBaseDate(context, defaultDate)
                },
                onOpenDatePicker = {
                    showDatePickerDialog = true
                }
            )

            // INTERACTIVE DATE TESTER CARD
            DateTesterCard(
                selectedDate = selectedTestDate,
                baseDate = baseDate,
                onDateChanged = { newDate ->
                    selectedTestDate = newDate
                },
                onResetToToday = {
                    selectedTestDate = today
                }
            )
        }

        // Date Picker Dialog to set custom Base Date
        if (showDatePickerDialog) {
            val initialMillis = baseDate.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = initialMillis
            )

            DatePickerDialog(
                onDismissRequest = { showDatePickerDialog = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val selectedLocalDate = Instant.ofEpochMilli(millis)
                                    .atZone(ZoneId.of("UTC"))
                                    .toLocalDate()
                                baseDate = selectedLocalDate
                                OilFilterUtils.saveBaseDate(context, selectedLocalDate)
                            }
                            showDatePickerDialog = false
                        }
                    ) {
                        Text("Save Base Date")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePickerDialog = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }
    }
}

/**
 * Hero Card displaying today's schedule status (Oil Change Day vs Oil Filter Day).
 */
@Composable
fun StatusHeroCard(
    scheduleType: DayScheduleType,
    today: LocalDate,
    baseDate: LocalDate
) {
    val isOilChangeDay = scheduleType == DayScheduleType.OIL_CHANGE_DAY

    val containerColor = if (isOilChangeDay) {
        Color(0xFFE8F5E9) // Light Green for Oil Change Day
    } else {
        Color(0xFFFFF3E0) // Light Warm Amber/Orange for Oil Filter Day
    }

    val contentColor = if (isOilChangeDay) {
        Color(0xFF1B5E20) // Dark Green
    } else {
        Color(0xFFE65100) // Dark Orange
    }

    val iconVector = if (isOilChangeDay) Icons.Default.CheckCircle else Icons.Default.Info

    val nextOilChangeDate = remember(today, baseDate) {
        OilFilterUtils.getNextOilChangeDate(today, baseDate)
    }

    val nextOilFilterDate = remember(today, baseDate) {
        OilFilterUtils.getNextOilFilterDate(today, baseDate)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(contentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(38.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isOilChangeDay) "TODAY IS OIL CHANGE DAY 🛢️" else "TODAY IS OIL FILTER DAY 🧰",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = contentColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isOilChangeDay) {
                    "Today is Oil Change Day! ((Date - 18/11/2026) % 2 == 0). Perform a full oil change.\nNext Oil Filter Day: ${OilFilterUtils.formatDateShort(nextOilFilterDate)}."
                } else {
                    "Today is Oil Filter Day. We just filter oil today (NOT oil change day: % 2 != 0).\nNext Oil Change Day: ${OilFilterUtils.formatDateShort(nextOilChangeDate)}."
                },
                fontSize = 14.sp,
                color = contentColor.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(14.dp))

            Surface(
                color = contentColor,
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(
                    text = if (isOilChangeDay) {
                        "STATUS: OIL CHANGE DAY 🛢️"
                    } else {
                        "STATUS: OIL FILTER DAY (FILTER ONLY) 🧰"
                    },
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

/**
 * Card explaining the stored base date variable, formula, and controls to update base date.
 */
@Composable
fun AlgorithmDetailsCard(
    baseDate: LocalDate,
    daysBetween: Long,
    scheduleType: DayScheduleType,
    onResetToToday: () -> Unit,
    onResetToDefault: () -> Unit,
    onOpenDatePicker: () -> Unit
) {
    val daysMod2 = kotlin.math.abs(daysBetween) % 2L

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Saved Base Date & Schedule Rules",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onOpenDatePicker) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Base Date",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Base Reference Date Variable",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "${OilFilterUtils.formatDateShort(baseDate)} (${OilFilterUtils.formatDateDisplay(baseDate)})",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Text(
                text = "Schedule Formula Rules",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
                    Text(
                        text = "if (date - baseDate) % 2 == 0 : Oil Change Day",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1B5E20)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "if (date - baseDate) % 2 != 0 : Oil Filter Day (just filter oil)",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE65100)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Today Calculation: ($daysBetween days) % 2 = $daysMod2 -> ${
                            if (scheduleType == DayScheduleType.OIL_CHANGE_DAY) 
                                "0 -> Oil Change Day" 
                            else 
                                "1 -> Oil Filter Day (Filter oil only)"
                        }",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onResetToToday,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Set to Today", fontSize = 12.sp)
                }

                OutlinedButton(
                    onClick = onResetToDefault,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(text = "Reset (18/11/2026)", fontSize = 11.sp)
                }
            }
        }
    }
}

/**
 * Card allowing user to test any specific date.
 */
@Composable
fun DateTesterCard(
    selectedDate: LocalDate,
    baseDate: LocalDate,
    onDateChanged: (LocalDate) -> Unit,
    onResetToToday: () -> Unit
) {
    val testScheduleType = remember(selectedDate, baseDate) {
        OilFilterUtils.getDayScheduleType(selectedDate, baseDate)
    }

    val isOilChangeDay = testScheduleType == DayScheduleType.OIL_CHANGE_DAY

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Test Any Date",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                if (selectedDate != LocalDate.now()) {
                    TextButton(onClick = onResetToToday) {
                        Text("Today", fontSize = 12.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { onDateChanged(selectedDate.minusDays(1)) },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("← -1 Day")
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = OilFilterUtils.formatDateShort(selectedDate),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = OilFilterUtils.formatDateDisplay(selectedDate),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.outline
                    )
                }

                OutlinedButton(
                    onClick = { onDateChanged(selectedDate.plusDays(1)) },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("+1 Day →")
                }
            }

            Surface(
                color = if (isOilChangeDay) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isOilChangeDay) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (isOilChangeDay) Color(0xFF1B5E20) else Color(0xFFE65100),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isOilChangeDay) {
                            "${OilFilterUtils.formatDateShort(selectedDate)} IS an Oil Change Day! 🛢️"
                        } else {
                            "${OilFilterUtils.formatDateShort(selectedDate)} IS an Oil Filter Day (Just filter oil)! 🧰"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isOilChangeDay) Color(0xFF1B5E20) else Color(0xFFE65100)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun OilFilterScreenOilChangePreview() {
    OilChangeNoticeTheme {
        StatusHeroCard(
            scheduleType = DayScheduleType.OIL_CHANGE_DAY,
            today = LocalDate.of(2026, 11, 18),
            baseDate = LocalDate.of(2026, 11, 18)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OilFilterScreenOilFilterPreview() {
    OilChangeNoticeTheme {
        StatusHeroCard(
            scheduleType = DayScheduleType.OIL_FILTER_DAY,
            today = LocalDate.of(2026, 11, 19),
            baseDate = LocalDate.of(2026, 11, 18)
        )
    }
}

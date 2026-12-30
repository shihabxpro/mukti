@file:OptIn(ExperimentalMaterial3ExpressiveApi::class, ExperimentalMaterial3Api::class)

package com.shihab.mukti.ui.dialogs

import android.text.format.DateFormat as AndroidDateFormat
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.shihab.mukti.R
import com.shihab.mukti.Strings
import com.shihab.mukti.data.model.Language
import com.shihab.mukti.ui.common.REASON_KEYS
import com.shihab.mukti.ui.common.formatElapsedShort
import com.shihab.mukti.ui.common.formatStartDate
import com.shihab.mukti.ui.common.formatStartTime
import com.shihab.mukti.ui.common.reasonLabelFor
import java.time.Instant
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale

/**
 * One picker for both first start ("started earlier") and correcting an existing
 * streak. Quick chips cover the common backdates; date and time open Material 3
 * pickers; future dates and times are clamped to now.
 */
@Composable
internal fun JourneyStartPickerDialog(
    strings: Strings,
    language: Language,
    initialMillis: Long?,
    adjusting: Boolean,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val zone = remember { ZoneId.systemDefault() }
    val openedAt = remember { System.currentTimeMillis() }
    val nowLocal = remember(openedAt, zone) { Instant.ofEpochMilli(openedAt).atZone(zone) }
    val today = remember(nowLocal) { nowLocal.toLocalDate() }
    val initialLocal = remember(initialMillis, openedAt, zone) {
        Instant.ofEpochMilli(initialMillis ?: openedAt).atZone(zone)
    }
    var selectedDate by remember { mutableStateOf(initialLocal.toLocalDate()) }
    var selectedHour by remember { mutableIntStateOf(initialLocal.hour) }
    var selectedMinute by remember { mutableIntStateOf(initialLocal.minute) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    val pickedMillis = remember(selectedDate, selectedHour, selectedMinute, zone) {
        selectedDate.atTime(selectedHour, selectedMinute)
            .atZone(zone)
            .toInstant()
            .toEpochMilli()
    }
    val effectiveMillis = pickedMillis.coerceAtMost(openedAt)
    val elapsed = (openedAt - effectiveMillis).coerceAtLeast(0L)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (adjusting) strings.adjustStartTitle else strings.pickStartTitle,
                style = MaterialTheme.typography.headlineSmallEmphasized,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.pickStartBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1, 2, 7).chunked(2).forEach { rowDays ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowDays.forEach { days ->
                                val chipLabel = when (days) {
                                    0 -> strings.todayLabel
                                    1 -> strings.dayAgo
                                    else -> String.format(Locale.ROOT, strings.daysAgo, days)
                                }
                                PickerQuickChip(
                                    label = chipLabel,
                                    selected = selectedDate == today.minusDays(days.toLong()),
                                    onClick = {
                                        selectedDate = today.minusDays(days.toLong())
                                        selectedHour = nowLocal.hour
                                        selectedMinute = nowLocal.minute
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                PickerField(
                    icon = R.drawable.ic_calendar,
                    label = strings.dateLabel,
                    value = formatStartDate(effectiveMillis, language),
                    onClick = { showDatePicker = true },
                )
                PickerField(
                    icon = R.drawable.ic_schedule,
                    label = strings.timeLabel,
                    value = formatStartTime(effectiveMillis, language),
                    onClick = { showTimePicker = true },
                )
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    color = Color.Transparent,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                        Text(
                            text = strings.elapsedLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = formatElapsedShort(elapsed, strings),
                            style = MaterialTheme.typography.titleMediumEmphasized,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(effectiveMillis) }) {
                Text(
                    text = if (adjusting) strings.save else strings.startConfirm,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        },
    )

    if (showDatePicker) {
        val todayUtcStart = remember(today) {
            today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        }
        val selectableDates = remember(today) {
            object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= todayUtcStart

                override fun isSelectableYear(year: Int): Boolean = year <= today.year
            }
        }
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli(),
            selectableDates = selectableDates,
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        dateState.selectedDateMillis?.let { utcMillis ->
                            selectedDate = Instant.ofEpochMilli(utcMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                        }
                        showDatePicker = false
                    },
                ) {
                    Text(strings.ok)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.cancel)
                }
            },
        ) {
            DatePicker(state = dateState)
        }
    }

    if (showTimePicker) {
        val timeState = rememberTimePickerState(
            initialHour = selectedHour,
            initialMinute = selectedMinute,
            is24Hour = AndroidDateFormat.is24HourFormat(context),
        )
        TimePickerDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(strings.timeLabel) },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedHour = timeState.hour
                        selectedMinute = timeState.minute
                        showTimePicker = false
                    },
                ) {
                    Text(strings.ok)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(strings.cancel)
                }
            },
        ) {
            TimePicker(state = timeState)
        }
    }
}

@Composable
internal fun ResetReasonDialog(
    strings: Strings,
    onChoose: (String?) -> Unit,
) {
    AlertDialog(
        onDismissRequest = { onChoose(null) },
        title = {
            Text(
                text = strings.reasonTitle,
                style = MaterialTheme.typography.headlineSmallEmphasized,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.reasonOptional,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    REASON_KEYS.chunked(2).forEach { rowKeys ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowKeys.forEach { key ->
                                PickerQuickChip(
                                    label = reasonLabelFor(key, strings) ?: key,
                                    selected = false,
                                    onClick = { onChoose(key) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (rowKeys.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onChoose(null) }) {
                Text(strings.reasonSkip)
            }
        },
    )
}

@Composable
internal fun PickerQuickChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(40.dp),
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent,
        contentColor = if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) Color.Transparent else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun PickerField(
    icon: Int,
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painter = painterResource(icon),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

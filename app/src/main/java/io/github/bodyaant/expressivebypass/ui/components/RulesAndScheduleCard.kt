package io.github.bodyaant.expressivebypass.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.ui.designsystem.AppTimePickerDialog
import io.github.bodyaant.expressivebypass.ui.designsystem.SegmentedSelector
import io.github.bodyaant.expressivebypass.ui.designsystem.SettingsSectionHeader
import io.github.bodyaant.expressivebypass.ui.designsystem.SwitchThumbIcon
import io.github.bodyaant.expressivebypass.ui.theme.HapticFeedbackHelper
import io.github.bodyaant.expressivebypass.ui.theme.Spacing
import java.util.Locale

/**
 * Unified "Sound & schedule" section combining:
 * 1. Emergency Ringer Volume Slider ([VolumeSettingSegment])
 * 2. Gentle Volume Ramp-Up with native M3E [SegmentedSelector]
 * 3. Active Schedule with equal-height tonal time tiles and connected day-of-week ToggleButtons
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SoundAndScheduleSection(
    volumePercent: Int,
    maxSteps: Int,
    minSteps: Int,
    onVolumeChange: (Int) -> Unit,
    onTestSound: () -> Unit,
    isAscendingEnabled: Boolean,
    ascendingDurationSec: Int,
    onToggleAscending: (Boolean) -> Unit,
    onSetAscendingDuration: (Int) -> Unit,
    isScheduleEnabled: Boolean,
    scheduleStartHour: Int,
    scheduleStartMinute: Int,
    scheduleEndHour: Int,
    scheduleEndMinute: Int,
    scheduleDays: Set<String>,
    onToggleSchedule: (Boolean) -> Unit,
    onSetScheduleTime: (Int, Int, Int, Int) -> Unit,
    onToggleScheduleDay: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        SettingsSectionHeader(text = stringResource(R.string.sound_and_rules_title))

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            VolumeSettingSegment(
                volumePercent = volumePercent,
                maxSteps = maxSteps,
                minSteps = minSteps,
                onVolumeChange = onVolumeChange,
                onTestSound = onTestSound,
                shape = ListItemDefaults.segmentedShapes(0, 3).shape
            )

            AscendingVolumeSegment(
                isAscendingEnabled = isAscendingEnabled,
                ascendingDurationSec = ascendingDurationSec,
                onToggleAscending = onToggleAscending,
                onSetAscendingDuration = onSetAscendingDuration,
                shape = ListItemDefaults.segmentedShapes(1, 3).shape
            )

            ScheduleSegment(
                isScheduleEnabled = isScheduleEnabled,
                scheduleStartHour = scheduleStartHour,
                scheduleStartMinute = scheduleStartMinute,
                scheduleEndHour = scheduleEndHour,
                scheduleEndMinute = scheduleEndMinute,
                scheduleDays = scheduleDays,
                onToggleSchedule = onToggleSchedule,
                onSetScheduleTime = onSetScheduleTime,
                onToggleScheduleDay = onToggleScheduleDay,
                shape = ListItemDefaults.segmentedShapes(2, 3).shape
            )
        }
    }
}

@Composable
private fun ExpandableSwitchHeader(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    Surface(
        checked = checked,
        onCheckedChange = { newChecked ->
            HapticFeedbackHelper.performToggle(newChecked, haptic)
            onCheckedChange(newChecked)
        },
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .semantics { role = Role.Switch }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(Spacing.xxs))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(Spacing.lg))
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = { SwitchThumbIcon(checked) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AscendingVolumeSegment(
    isAscendingEnabled: Boolean,
    ascendingDurationSec: Int,
    onToggleAscending: (Boolean) -> Unit,
    onSetAscendingDuration: (Int) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val durations = listOf(3, 5, 8, 12)
    val motion = MaterialTheme.motionScheme

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ExpandableSwitchHeader(
                title = stringResource(R.string.rules_ascending_title),
                subtitle = stringResource(R.string.rules_ascending_desc, ascendingDurationSec),
                checked = isAscendingEnabled,
                onCheckedChange = onToggleAscending
            )

            AnimatedVisibility(
                visible = isAscendingEnabled,
                enter = expandVertically(animationSpec = motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
            ) {
                SegmentedSelector(
                    options = durations,
                    selected = ascendingDurationSec,
                    onSelect = onSetAscendingDuration,
                    label = { stringResource(R.string.rules_seconds_short, it) },
                    modifier = Modifier
                        .padding(horizontal = Spacing.lg)
                        .padding(bottom = Spacing.md)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ScheduleSegment(
    isScheduleEnabled: Boolean,
    scheduleStartHour: Int,
    scheduleStartMinute: Int,
    scheduleEndHour: Int,
    scheduleEndMinute: Int,
    scheduleDays: Set<String>,
    onToggleSchedule: (Boolean) -> Unit,
    onSetScheduleTime: (Int, Int, Int, Int) -> Unit,
    onToggleScheduleDay: (String) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    var showTimePickerForStart by remember { mutableStateOf(false) }
    var showTimePickerForEnd by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme

    val daysOfWeek = listOf(
        "1" to stringResource(R.string.day_mon),
        "2" to stringResource(R.string.day_tue),
        "3" to stringResource(R.string.day_wed),
        "4" to stringResource(R.string.day_thu),
        "5" to stringResource(R.string.day_fri),
        "6" to stringResource(R.string.day_sat),
        "7" to stringResource(R.string.day_sun)
    )

    val startTimeFormatted = String.format(Locale.ROOT, "%02d:%02d", scheduleStartHour, scheduleStartMinute)
    val endTimeFormatted = String.format(Locale.ROOT, "%02d:%02d", scheduleEndHour, scheduleEndMinute)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            ExpandableSwitchHeader(
                title = stringResource(R.string.rules_schedule_title),
                subtitle = if (isScheduleEnabled) {
                    stringResource(R.string.rules_schedule_active_desc, startTimeFormatted, endTimeFormatted)
                } else {
                    stringResource(R.string.rules_schedule_always_desc)
                },
                checked = isScheduleEnabled,
                onCheckedChange = onToggleSchedule
            )

            AnimatedVisibility(
                visible = isScheduleEnabled,
                enter = expandVertically(animationSpec = motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg)
                        .padding(bottom = Spacing.md)
                ) {
                    // Equal-height tonal Start & End Time tiles
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min),
                        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
                    ) {
                        ScheduleTimeTile(
                            label = stringResource(R.string.rules_schedule_start_btn),
                            time = startTimeFormatted,
                            onClick = { showTimePickerForStart = true },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        ScheduleTimeTile(
                            label = stringResource(R.string.rules_schedule_end_btn),
                            time = endTimeFormatted,
                            onClick = { showTimePickerForEnd = true },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Spacer(modifier = Modifier.height(Spacing.sm))

                    // Multi-select connected day-of-week ToggleButton group
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        daysOfWeek.forEachIndexed { index, (key, label) ->
                            val isSelected = scheduleDays.contains(key)
                            ToggleButton(
                                checked = isSelected,
                                onCheckedChange = {
                                    if (scheduleDays.size == 1 && isSelected) {
                                        HapticFeedbackHelper.performReject(haptic)
                                    } else {
                                        HapticFeedbackHelper.performTick(haptic)
                                        onToggleScheduleDay(key)
                                    }
                                },
                                shapes = when (index) {
                                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                    daysOfWeek.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                                },
                                colors = ToggleButtonDefaults.colors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                ),
                                contentPadding = PaddingValues(horizontal = Spacing.xxs),
                                modifier = Modifier
                                    .weight(1f)
                                    .semantics { role = Role.Checkbox }
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showTimePickerForStart) {
        val startPickerState = rememberTimePickerState(
            initialHour = scheduleStartHour,
            initialMinute = scheduleStartMinute,
            is24Hour = true
        )
        AppTimePickerDialog(
            title = stringResource(R.string.rules_dialog_start_title),
            onConfirm = {
                onSetScheduleTime(
                    startPickerState.hour,
                    startPickerState.minute,
                    scheduleEndHour,
                    scheduleEndMinute
                )
                showTimePickerForStart = false
            },
            onDismissRequest = { showTimePickerForStart = false }
        ) {
            TimePicker(state = startPickerState)
        }
    }

    if (showTimePickerForEnd) {
        val endPickerState = rememberTimePickerState(
            initialHour = scheduleEndHour,
            initialMinute = scheduleEndMinute,
            is24Hour = true
        )
        AppTimePickerDialog(
            title = stringResource(R.string.rules_dialog_end_title),
            onConfirm = {
                onSetScheduleTime(
                    scheduleStartHour,
                    scheduleStartMinute,
                    endPickerState.hour,
                    endPickerState.minute
                )
                showTimePickerForEnd = false
            },
            onDismissRequest = { showTimePickerForEnd = false }
        ) {
            TimePicker(state = endPickerState)
        }
    }
}

@Composable
private fun ScheduleTimeTile(
    label: String,
    time: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.md),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = time,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

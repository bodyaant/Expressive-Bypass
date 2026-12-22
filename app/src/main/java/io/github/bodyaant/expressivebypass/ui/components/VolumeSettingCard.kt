package io.github.bodyaant.expressivebypass.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.ui.theme.HapticFeedbackHelper
import io.github.bodyaant.expressivebypass.ui.theme.Spacing
import kotlin.math.roundToInt

/**
 * Emergency Volume segment with percentage badge, inline test-sound icon button,
 * and discrete M3 [Slider].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VolumeSettingSegment(
    volumePercent: Int,
    shape: Shape,
    modifier: Modifier = Modifier,
    maxSteps: Int = 15,
    minSteps: Int = 0,
    onVolumeChange: (Int) -> Unit,
    onTestSound: () -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    val safeMaxSteps = if (maxSteps <= 0) 15 else maxSteps
    val safeMinSteps = minSteps.coerceIn(0, safeMaxSteps - 1)
    val currentStep = ((volumePercent / 100f) * safeMaxSteps).roundToInt().coerceIn(safeMinSteps, safeMaxSteps)
    val stepsCount = (safeMaxSteps - safeMinSteps - 1).coerceAtLeast(0)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.lg, vertical = Spacing.md)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.volume_card_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(Spacing.xxs))
                    Text(
                        text = stringResource(R.string.volume_card_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(Spacing.sm))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$volumePercent%",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                        )
                    }

                    FilledTonalIconButton(
                        onClick = onTestSound,
                        shapes = IconButtonDefaults.shapes(),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.volume_test_sound_btn)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(Spacing.xs))

            Slider(
                value = currentStep.toFloat(),
                onValueChange = { newStepFloat ->
                    val newStep = newStepFloat.roundToInt().coerceIn(safeMinSteps, safeMaxSteps)
                    if (newStep != currentStep) {
                        HapticFeedbackHelper.performTick(haptic)
                    }
                    val newPercent = ((newStep.toFloat() / safeMaxSteps.toFloat()) * 100f).roundToInt()
                    onVolumeChange(newPercent)
                },
                valueRange = safeMinSteps.toFloat()..safeMaxSteps.toFloat(),
                steps = stepsCount,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

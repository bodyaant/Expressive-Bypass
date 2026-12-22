package io.github.bodyaant.expressivebypass.ui.designsystem

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.bodyaant.expressivebypass.ui.theme.ExpressiveBypassTheme
import io.github.bodyaant.expressivebypass.ui.theme.HapticFeedbackHelper
import io.github.bodyaant.expressivebypass.ui.theme.Spacing

/**
 * Expressive hero main switch bar modeled after AOSP SettingsLib MainSwitchPreference.
 * The entire pill acts as a single accessible Switch node with native ripple and state layers.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MainSwitchBar(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    shape: Shape = CircleShape,
    enabled: Boolean = true,
) {
    val haptic = LocalHapticFeedback.current
    val motion = MaterialTheme.motionScheme

    val targetContainerColor = when {
        !enabled -> MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.38f)
        checked -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHighest
    }
    val targetTitleColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
        checked -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurface
    }
    val targetSubtitleColor = when {
        !enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
        checked -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.80f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val containerColor by animateColorAsState(
        targetValue = targetContainerColor,
        animationSpec = motion.fastEffectsSpec(),
        label = "MainSwitchBarContainerColor",
    )
    val titleColor by animateColorAsState(
        targetValue = targetTitleColor,
        animationSpec = motion.fastEffectsSpec(),
        label = "MainSwitchBarTitleColor",
    )
    val subtitleColor by animateColorAsState(
        targetValue = targetSubtitleColor,
        animationSpec = motion.fastEffectsSpec(),
        label = "MainSwitchBarSubtitleColor",
    )

    Surface(
        checked = checked,
        onCheckedChange = { newChecked ->
            HapticFeedbackHelper.performToggle(newChecked, haptic)
            onCheckedChange(newChecked)
        },
        modifier = modifier
            .fillMaxWidth()
            .semantics { role = Role.Switch },
        enabled = enabled,
        shape = shape,
        color = containerColor,
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 72.dp)
                .padding(horizontal = Spacing.xl, vertical = Spacing.lg),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = titleColor,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(Spacing.lg))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(Spacing.xxs))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = subtitleColor,
                    )
                }
            }

            Spacer(modifier = Modifier.width(Spacing.lg))

            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                thumbContent = { SwitchThumbIcon(checked) },
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun MainSwitchBarPreview() {
    ExpressiveBypassTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                MainSwitchBar(
                    title = "Call bypass is on",
                    subtitle = "VIP calls will ring out loud even when silent mode is on",
                    icon = Icons.Filled.NotificationsActive,
                    checked = true,
                    onCheckedChange = {},
                )
                MainSwitchBar(
                    title = "Call bypass is off",
                    subtitle = "Normal system sound and Do Not Disturb rules apply",
                    icon = Icons.Filled.NotificationsOff,
                    checked = false,
                    onCheckedChange = {},
                )
            }
        }
    }
}

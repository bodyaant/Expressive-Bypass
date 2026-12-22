package io.github.bodyaant.expressivebypass.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.ui.designsystem.SettingsRow
import io.github.bodyaant.expressivebypass.ui.designsystem.SettingsSectionHeader
import io.github.bodyaant.expressivebypass.ui.theme.Spacing

private data class HealthCheckItem(
    val title: String,
    val subtitle: String,
    val actionLabel: String,
    val onAction: () -> Unit
)

/**
 * Collapsible System Health segment for embedding inside the "Activity & system" section
 * when all permissions are healthy.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SystemHealthCollapsibleSegment(
    isIgnoringBatteryOpt: Boolean,
    isDndAccessGranted: Boolean,
    isCallScreeningRoleHeld: Boolean,
    hasPhonePermissions: Boolean,
    onRequestBatteryOpt: () -> Unit,
    onRequestDndAccess: () -> Unit,
    onRequestCallScreeningRole: () -> Unit,
    onRequestPhonePermissions: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val allOptimal = isIgnoringBatteryOpt && isDndAccessGranted && isCallScreeningRoleHeld && hasPhonePermissions
    var isExpanded by remember { mutableStateOf(!allOptimal) }
    val motion = MaterialTheme.motionScheme

    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        animationSpec = motion.fastSpatialSpec(),
        label = "health_chevron_rotation"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Surface(
                onClick = { isExpanded = !isExpanded },
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.health_card_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(Spacing.xxs))
                        Text(
                            text = if (allOptimal) stringResource(R.string.health_optimal) else stringResource(R.string.health_needs_action),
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
                            color = if (allOptimal) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = if (allOptimal) stringResource(R.string.health_badge_100) else stringResource(R.string.health_badge_attention),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (allOptimal) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = Spacing.md, vertical = Spacing.xs)
                            )
                        }

                        Box(
                            modifier = Modifier.size(40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(24.dp)
                                    .graphicsLayer { rotationZ = chevronRotation }
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically(animationSpec = motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                exit = shrinkVertically(animationSpec = motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg)
                        .padding(bottom = Spacing.lg)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                    Spacer(modifier = Modifier.height(Spacing.xs))

                    HealthInlineRow(
                        title = stringResource(R.string.health_permissions_title),
                        subtitle = if (hasPhonePermissions) stringResource(R.string.health_permissions_optimal) else stringResource(R.string.health_permissions_restricted),
                        isOk = hasPhonePermissions,
                        actionLabel = stringResource(R.string.health_action_allow),
                        onAction = onRequestPhonePermissions
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                    HealthInlineRow(
                        title = stringResource(R.string.health_dnd_title),
                        subtitle = if (isDndAccessGranted) stringResource(R.string.health_dnd_optimal) else stringResource(R.string.health_dnd_restricted),
                        isOk = isDndAccessGranted,
                        actionLabel = stringResource(R.string.health_action_configure),
                        onAction = onRequestDndAccess
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                    HealthInlineRow(
                        title = stringResource(R.string.health_screening_title),
                        subtitle = if (isCallScreeningRoleHeld) stringResource(R.string.health_screening_optimal) else stringResource(R.string.health_screening_restricted),
                        isOk = isCallScreeningRoleHeld,
                        actionLabel = stringResource(R.string.health_action_enable),
                        onAction = onRequestCallScreeningRole
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f))

                    HealthInlineRow(
                        title = stringResource(R.string.health_battery_title),
                        subtitle = if (isIgnoringBatteryOpt) stringResource(R.string.health_battery_optimal) else stringResource(R.string.health_battery_restricted),
                        isOk = isIgnoringBatteryOpt,
                        actionLabel = stringResource(R.string.health_action_allow),
                        onAction = onRequestBatteryOpt
                    )
                }
            }
        }
    }
}

/**
 * Prominent System Health & Diagnostics section displayed when setup is incomplete (`!allOptimal`).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SystemHealthCard(
    isIgnoringBatteryOpt: Boolean,
    isDndAccessGranted: Boolean,
    isCallScreeningRoleHeld: Boolean,
    onRequestBatteryOpt: () -> Unit,
    onRequestDndAccess: () -> Unit,
    onRequestCallScreeningRole: () -> Unit,
    modifier: Modifier = Modifier,
    hasPhonePermissions: Boolean = true,
    onRequestPhonePermissions: () -> Unit = {}
) {
    val missingItems = buildList {
        if (!hasPhonePermissions) {
            add(
                HealthCheckItem(
                    title = stringResource(R.string.health_permissions_title),
                    subtitle = stringResource(R.string.health_permissions_restricted),
                    actionLabel = stringResource(R.string.health_action_allow),
                    onAction = onRequestPhonePermissions
                )
            )
        }
        if (!isDndAccessGranted) {
            add(
                HealthCheckItem(
                    title = stringResource(R.string.health_dnd_title),
                    subtitle = stringResource(R.string.health_dnd_restricted),
                    actionLabel = stringResource(R.string.health_action_configure),
                    onAction = onRequestDndAccess
                )
            )
        }
        if (!isCallScreeningRoleHeld) {
            add(
                HealthCheckItem(
                    title = stringResource(R.string.health_screening_title),
                    subtitle = stringResource(R.string.health_screening_restricted),
                    actionLabel = stringResource(R.string.health_action_enable),
                    onAction = onRequestCallScreeningRole
                )
            )
        }
        if (!isIgnoringBatteryOpt) {
            add(
                HealthCheckItem(
                    title = stringResource(R.string.health_battery_title),
                    subtitle = stringResource(R.string.health_battery_restricted),
                    actionLabel = stringResource(R.string.health_action_allow),
                    onAction = onRequestBatteryOpt
                )
            )
        }
    }

    if (missingItems.isEmpty()) return

    Column(modifier = modifier) {
        SettingsSectionHeader(
            text = stringResource(R.string.health_card_title),
            badgeText = stringResource(R.string.health_badge_attention),
            badgeIsError = true
        )

        Column(verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap)) {
            missingItems.forEachIndexed { index, item ->
                SettingsRow(
                    title = item.title,
                    supporting = item.subtitle,
                    index = index,
                    count = missingItems.size,
                    trailing = {
                        FilledTonalButton(onClick = item.onAction) {
                            Text(text = item.actionLabel)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun HealthInlineRow(
    title: String,
    subtitle: String,
    isOk: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(Spacing.xxs))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.width(Spacing.sm))

        if (isOk) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
        } else {
            FilledTonalButton(onClick = onAction) {
                Text(text = actionLabel)
            }
        }
    }
}

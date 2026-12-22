package io.github.bodyaant.expressivebypass.ui.designsystem

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItemColors
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.PreviewLightDark
import io.github.bodyaant.expressivebypass.ui.theme.ExpressiveBypassTheme
import io.github.bodyaant.expressivebypass.ui.theme.ContainerIcon
import io.github.bodyaant.expressivebypass.ui.theme.HapticFeedbackHelper
import io.github.bodyaant.expressivebypass.ui.theme.Spacing

/** Defaults shared by segmented list rows and custom segmented cards. */
object SettingsRowDefaults {
    // Default segmented container is `surface`, same as the page, so groups would be invisible.
    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @Composable
    fun colors(): ListItemColors =
        ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
}

/** Animated check/close glyph inside native M3 Switch thumbs. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SwitchThumbIcon(checked: Boolean) {
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = checked,
        transitionSpec = {
            scaleIn(animationSpec = motion.fastSpatialSpec()) togetherWith
                scaleOut(animationSpec = motion.fastSpatialSpec())
        },
        label = "switch_thumb_icon",
    ) { isChecked ->
        Icon(
            imageVector = if (isChecked) Icons.Filled.Check else Icons.Filled.Close,
            contentDescription = null,
            modifier = Modifier.size(SwitchDefaults.IconSize),
        )
    }
}

/**
 * Settings row on native SegmentedListItem. Place rows of one group in a Column with
 * `Arrangement.spacedBy(ListItemDefaults.SegmentedGap)`; [index]/[count] give the corner shapes.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsRow(
    title: String,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    supporting: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val shapes = ListItemDefaults.segmentedShapes(index, count)
    val leading: (@Composable () -> Unit)? = icon?.let { { RowIcon(it) } }
    val supportingContent: (@Composable () -> Unit)? = supporting?.let { { Text(it) } }
    if (onClick != null) {
        SegmentedListItem(
            onClick = onClick,
            shapes = shapes,
            colors = SettingsRowDefaults.colors(),
            enabled = enabled,
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier,
            leadingContent = leading,
            trailingContent = trailing,
            supportingContent = supportingContent,
        ) { Text(title) }
    } else {
        SegmentedListItem(
            shapes = shapes,
            colors = SettingsRowDefaults.colors(),
            enabled = enabled,
            verticalAlignment = Alignment.CenterVertically,
            modifier = modifier,
            leadingContent = leading,
            trailingContent = trailing,
            supportingContent = supportingContent,
        ) { Text(title) }
    }
}

/** The whole row toggles; the Switch is visual only, so semantics stay on one node. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SettingsSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    supporting: String? = null,
    enabled: Boolean = true,
    hapticEnabled: Boolean = true,
) {
    val haptic = LocalHapticFeedback.current
    SegmentedListItem(
        checked = checked,
        onCheckedChange = { newChecked ->
            if (hapticEnabled) {
                HapticFeedbackHelper.performToggle(newChecked, haptic)
            }
            onCheckedChange(newChecked)
        },
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors = SettingsRowDefaults.colors(),
        enabled = enabled,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
        leadingContent = icon?.let { { RowIcon(it) } },
        supportingContent = supporting?.let { { Text(it) } },
        trailingContent = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = enabled,
                thumbContent = { SwitchThumbIcon(checked) },
            )
        },
    ) { Text(title) }
}

/** Section title above a group of [SettingsRow]s; [first] drops the top gap under the app bar. */
@Composable
fun SettingsSectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    first: Boolean = false,
    badgeText: String? = null,
    badgeIsError: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = if (first) Spacing.sm else Spacing.xl,
                bottom = Spacing.sm,
            )
            .semantics { heading() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        if (!badgeText.isNullOrBlank()) {
            val containerColor = if (badgeIsError) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.primaryContainer
            }
            val contentColor = if (badgeIsError) {
                MaterialTheme.colorScheme.onErrorContainer
            } else {
                MaterialTheme.colorScheme.onPrimaryContainer
            }
            Surface(
                shape = CircleShape,
                color = containerColor,
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = contentColor,
                    modifier = Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xxs),
                )
            }
        }
    }
}

@Composable
private fun RowIcon(icon: ImageVector) = ContainerIcon(
    icon = icon,
    tint = MaterialTheme.colorScheme.onPrimaryContainer,
    backdropColor = MaterialTheme.colorScheme.primaryContainer,
)

@PreviewLightDark
@Composable
private fun SettingsRowPreview() {
    ExpressiveBypassTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            Column(
                modifier = Modifier.padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
            ) {
                SettingsSectionHeader(text = "Who can reach you", first = true, badgeText = "2")
                SettingsSwitchRow(
                    title = "Starred contacts",
                    supporting = "Ring for any contact marked as favorite in your phonebook",
                    checked = true,
                    onCheckedChange = {},
                    index = 0,
                    count = 2,
                    icon = Icons.Filled.Star,
                )
                SettingsRow(
                    title = "System permissions",
                    supporting = "All set up and working properly",
                    index = 1,
                    count = 2,
                    icon = Icons.Filled.Notifications,
                    onClick = {},
                    trailing = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                )
            }
        }
    }
}

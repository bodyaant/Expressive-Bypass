package io.github.bodyaant.expressivebypass.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedListItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.data.model.VipContact
import io.github.bodyaant.expressivebypass.ui.designsystem.SettingsRowDefaults
import io.github.bodyaant.expressivebypass.ui.theme.ContainerIcon
import io.github.bodyaant.expressivebypass.ui.theme.HapticFeedbackHelper
import io.github.bodyaant.expressivebypass.ui.theme.Spacing
import io.github.bodyaant.expressivebypass.ui.theme.vipAvatarPolygon

/**
 * Deterministic expressive MaterialShapes avatar for VIP contacts.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VipContactAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp
) {
    Surface(
        shape = vipAvatarPolygon(name).toShape(),
        color = MaterialTheme.colorScheme.primaryContainer,
        modifier = modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            val initials = name.trim().take(1).uppercase()
            if (initials.isNotEmpty() && initials.first().isLetter()) {
                Text(
                    text = initials,
                    style = if (size >= 56.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(size * 0.5f)
                )
            }
        }
    }
}

/**
 * VIP Contact row built on native [SegmentedListItem] with deterministic [VipContactAvatar].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VipContactRow(
    contact: VipContact,
    index: Int,
    count: Int,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    SegmentedListItem(
        shapes = ListItemDefaults.segmentedShapes(index, count),
        colors = SettingsRowDefaults.colors(),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
        leadingContent = { VipContactAvatar(name = contact.name) },
        supportingContent = {
            Text(
                text = contact.phoneNumber,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        trailingContent = {
            IconButton(
                onClick = {
                    HapticFeedbackHelper.performConfirm(haptic)
                    onDelete()
                },
                colors = IconButtonDefaults.iconButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = stringResource(R.string.vip_delete_cd)
                )
            }
        }
    ) {
        Text(
            text = contact.name,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Two-target "Add VIP contact" segment placed at the bottom of the "Who can reach you" group.
 * - Left target: opens system Contact Picker (1 tap).
 * - Right target (separated by a 32dp vertical divider): opens Manual Number Entry bottom sheet (1 tap).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AddVipContactSegment(
    onPickFromContacts: () -> Unit,
    onAddManually: () -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onPickFromContacts,
                color = Color.Transparent,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Spacing.lg, vertical = Spacing.md),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContainerIcon(
                        icon = Icons.Default.Add,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        backdropColor = MaterialTheme.colorScheme.secondaryContainer,
                        size = 40.dp
                    )

                    Spacer(modifier = Modifier.width(Spacing.lg))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.fab_add_vip),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(Spacing.xxs))
                        Text(
                            text = stringResource(R.string.add_from_phonebook_title),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            VerticalDivider(
                modifier = Modifier.height(Spacing.xxl),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )

            Box(
                modifier = Modifier.padding(horizontal = Spacing.sm),
                contentAlignment = Alignment.Center
            ) {
                FilledTonalIconButton(
                    onClick = onAddManually,
                    shapes = IconButtonDefaults.shapes(),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = stringResource(R.string.add_manually_title)
                    )
                }
            }
        }
    }
}

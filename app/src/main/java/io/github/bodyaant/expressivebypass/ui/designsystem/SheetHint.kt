package io.github.bodyaant.expressivebypass.ui.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import io.github.bodyaant.expressivebypass.ui.theme.ExpressiveBypassTheme
import io.github.bodyaant.expressivebypass.ui.theme.Spacing

/**
 * Supporting note in a sheet or screen following Android Settings FooterPreference:
 * icon stacked above plain body text, no container (avoids card-in-card).
 */
@Composable
fun SheetHint(
    text: String,
    modifier: Modifier = Modifier,
    secondaryText: String? = null,
    icon: ImageVector = Icons.Outlined.Info,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.sm, vertical = Spacing.xs),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
        horizontalAlignment = Alignment.Start,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (secondaryText != null) {
            Text(
                text = secondaryText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@PreviewLightDark
@Composable
private fun SheetHintPreview() {
    ExpressiveBypassTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.surface) {
            SheetHint(
                text = "Expressive Bypass automatically raises ringer volume for incoming calls from selected contacts and restores Silent or Do Not Disturb mode as soon as the call ends.",
                modifier = Modifier.padding(Spacing.lg),
            )
        }
    }
}

package io.github.bodyaant.expressivebypass.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessAuto
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.bodyaant.expressivebypass.R
import io.github.bodyaant.expressivebypass.ui.designsystem.SegmentedSelector
import io.github.bodyaant.expressivebypass.ui.theme.Spacing

/**
 * M3 Expressive Theme Selector Segment built on the shared [SegmentedSelector].
 */
@Composable
fun ThemeSelectorSegment(
    currentTheme: String,
    onThemeSelected: (String) -> Unit,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val options = listOf("SYSTEM", "LIGHT", "DARK")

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
            Text(
                text = stringResource(R.string.theme_card_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(Spacing.xxs))
            Text(
                text = stringResource(R.string.theme_card_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(Spacing.md))

            SegmentedSelector(
                options = options,
                selected = if (currentTheme in options) currentTheme else "SYSTEM",
                onSelect = onThemeSelected,
                label = {
                    stringResource(
                        when (it) {
                            "LIGHT" -> R.string.theme_light
                            "DARK" -> R.string.theme_dark
                            else -> R.string.theme_system
                        }
                    )
                },
                icon = {
                    when (it) {
                        "LIGHT" -> Icons.Filled.LightMode
                        "DARK" -> Icons.Filled.DarkMode
                        else -> Icons.Filled.BrightnessAuto
                    }
                }
            )
        }
    }
}

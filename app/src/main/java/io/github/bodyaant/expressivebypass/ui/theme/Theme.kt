package io.github.bodyaant.expressivebypass.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.graphics.shapes.RoundedPolygon

tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ContainerIcon(
    icon: ImageVector,
    tint: Color,
    backdropColor: Color,
    size: Dp = 40.dp
) {
    Surface(
        shape = MaterialShapes.Cookie9Sided.toShape(),
        color = backdropColor,
        modifier = Modifier.size(size)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
internal val VipAvatarPolygons: List<RoundedPolygon> by lazy {
    listOf(
        MaterialShapes.Circle,
        MaterialShapes.Cookie4Sided,
        MaterialShapes.Cookie6Sided,
        MaterialShapes.Cookie7Sided,
        MaterialShapes.Cookie9Sided,
        MaterialShapes.Cookie12Sided,
        MaterialShapes.Sunny,
        MaterialShapes.VerySunny,
        MaterialShapes.SoftBurst,
        MaterialShapes.Clover8Leaf,
        MaterialShapes.Flower
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
fun vipAvatarPolygon(identifier: String): RoundedPolygon {
    val index = (identifier.hashCode() and 0x7FFFFFFF) % VipAvatarPolygons.size
    return VipAvatarPolygons[index]
}

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest
)

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ExpressiveBypassTheme(
    themeMode: String = "SYSTEM",
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        "LIGHT" -> false
        "DARK" -> true
        else -> isSystemInDarkTheme()
    }

    val context = LocalContext.current
    val finalColors = remember(darkTheme, dynamicColor, context) {
        val baseColors = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dynamic = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            dynamic.ensureDynamicContrast()
        } else {
            if (darkTheme) DarkColorScheme else LightColorScheme
        }

        if (darkTheme) {
            baseColors
        } else {
            val lowContainer = lerp(baseColors.surface, Color.White, 0.45f)
            val midContainer = Color.White
            val highContainer = lerp(Color.White, baseColors.surfaceContainerHighest, 0.35f)
            baseColors.copy(
                background = baseColors.surfaceContainerLow,
                surface = baseColors.surfaceContainerLow,
                surfaceContainerLowest = baseColors.surfaceContainerLow,
                surfaceContainerLow = lowContainer,
                surfaceContainer = midContainer,
                surfaceContainerHigh = highContainer
            )
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    // Default Shapes() already carries the Expressive scale (4/8/12/16/20/28/32/48dp), so no custom shapes here.
    MaterialExpressiveTheme(
        colorScheme = finalColors,
        motionScheme = MotionScheme.expressive(),
        typography = BypassTypography,
        content = content
    )
}

val ColorScheme.subContainer: Color
    get() = if (surface.luminance() < 0.5f) {
        surfaceContainerHighest
    } else {
        surfaceVariant.copy(alpha = 0.45f)
    }

private fun Color.contrastRatio(other: Color): Float {
    val l1 = this.luminance()
    val l2 = other.luminance()
    val maxL = maxOf(l1, l2)
    val minL = minOf(l1, l2)
    return (maxL + 0.05f) / (minL + 0.05f)
}

private fun ensureRoleContrast(
    container: Color,
    content: Color,
    preferredDark: Color = Color(0xFF1D1B20),
    preferredLight: Color = Color(0xFFF4EFF4),
    minRatio: Float = 3.5f
): Color {
    if (container.contrastRatio(content) >= minRatio) return content
    return if (container.luminance() > 0.4f) preferredDark else preferredLight
}

fun ColorScheme.ensureDynamicContrast(): ColorScheme {
    val fixedOnPrimary = ensureRoleContrast(primary, onPrimary)
    val fixedOnPrimaryContainer = ensureRoleContrast(primaryContainer, onPrimaryContainer)
    val fixedOnSecondary = ensureRoleContrast(secondary, onSecondary)
    val fixedOnSecondaryContainer = ensureRoleContrast(secondaryContainer, onSecondaryContainer)
    val fixedOnTertiary = ensureRoleContrast(tertiary, onTertiary)
    val fixedOnTertiaryContainer = ensureRoleContrast(tertiaryContainer, onTertiaryContainer)
    val fixedOnSurface = ensureRoleContrast(surface, onSurface)
    val fixedOnSurfaceVariant = ensureRoleContrast(surface, onSurfaceVariant, minRatio = 3.0f)

    return copy(
        onPrimary = fixedOnPrimary,
        onPrimaryContainer = fixedOnPrimaryContainer,
        onSecondary = fixedOnSecondary,
        onSecondaryContainer = fixedOnSecondaryContainer,
        onTertiary = fixedOnTertiary,
        onTertiaryContainer = fixedOnTertiaryContainer,
        onSurface = fixedOnSurface,
        onSurfaceVariant = fixedOnSurfaceVariant
    )
}

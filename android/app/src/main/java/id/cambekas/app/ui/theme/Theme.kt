package id.cambekas.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkObsidianScheme = darkColorScheme(
    primary = ObsidianColors.DarkPrimary,
    onPrimary = ObsidianColors.DarkOnPrimary,
    background = ObsidianColors.DarkBackground,
    onBackground = ObsidianColors.DarkOnBackground,
    surface = ObsidianColors.DarkSurface,
    surfaceContainerLowest = ObsidianColors.DarkSurfaceLowest,
    surfaceContainerLow = ObsidianColors.DarkSurfaceLow,
    surfaceContainer = ObsidianColors.DarkSurfaceContainer,
    surfaceContainerHigh = ObsidianColors.DarkSurfaceHigh,
    surfaceContainerHighest = ObsidianColors.DarkSurfaceHighest,
    onSurface = ObsidianColors.DarkOnSurface,
    onSurfaceVariant = ObsidianColors.DarkOnSurfaceVariant,
    outline = ObsidianColors.DarkOutline,
    outlineVariant = ObsidianColors.DarkOutlineVariant,
    error = ObsidianColors.DarkError,
    errorContainer = ObsidianColors.DarkErrorContainer
)

private val LightAlabasterScheme = lightColorScheme(
    primary = ObsidianColors.LightPrimary,
    onPrimary = ObsidianColors.LightOnPrimary,
    background = ObsidianColors.LightBackground,
    onBackground = ObsidianColors.LightOnBackground,
    surface = ObsidianColors.LightSurface,
    surfaceContainerLow = ObsidianColors.LightSurfaceLow,
    surfaceContainer = ObsidianColors.LightSurfaceContainer,
    surfaceContainerHigh = ObsidianColors.LightSurfaceHigh,
    onSurface = ObsidianColors.LightOnSurface,
    onSurfaceVariant = ObsidianColors.LightOnSurfaceVariant,
    outlineVariant = ObsidianColors.LightOutlineVariant,
    error = ObsidianColors.LightError
)

@Composable
fun CamBekasTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkObsidianScheme else LightAlabasterScheme,
        content = content
    )
}

package app.xent.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF0F766E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFCCEFEA),
    onPrimaryContainer = Color(0xFF00312D),
    background = Color(0xFFF5F9F8),
    onBackground = Color(0xFF151D1C),
    surface = Color(0xFFF5F9F8),
    onSurface = Color(0xFF151D1C),
    surfaceVariant = Color(0xFFE3EEEC),
    onSurfaceVariant = Color(0xFF50605E),
    outline = Color(0xFF8A9A98)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF5EDBCB),
    onPrimary = Color(0xFF003732),
    primaryContainer = Color(0xFF00504A),
    onPrimaryContainer = Color(0xFFCCEFEA),
    background = Color(0xFF0E1514),
    onBackground = Color(0xFFDDE5E3),
    surface = Color(0xFF0E1514),
    onSurface = Color(0xFFDDE5E3),
    surfaceVariant = Color(0xFF1C2927),
    onSurfaceVariant = Color(0xFFA9B8B5),
    outline = Color(0xFF6B7B78)
)

@Composable
fun XentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}

fun Status.color(): Color = when (this) {
    Status.OK -> Color(0xFF16A34A)
    Status.WARN -> Color(0xFFD97706)
    Status.OVER -> Color(0xFFDC2626)
}

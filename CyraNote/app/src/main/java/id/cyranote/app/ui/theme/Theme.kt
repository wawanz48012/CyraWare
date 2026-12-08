package id.cyranote.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val CyraNoteColors = lightColorScheme(
    primary = Color(0xFF1B5E4B),
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color(0xFF1A1A1A),
    surface = Color.White,
    onSurface = Color(0xFF1A1A1A),
    surfaceVariant = Color(0xFFF2F2F2),
    onSurfaceVariant = Color(0xFF5A5A5A),
    outline = Color(0xFFD9D9D9)
)

@Composable
fun CyraNoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CyraNoteColors,
        content = content
    )
}

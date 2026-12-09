package id.rezky.tvkita.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Navy = Color(0xFF0B1020)
private val Surface = Color(0xFF161C2E)
private val Accent = Color(0xFF4DA3FF)
private val AccentSoft = Color(0xFF9CC8FF)
private val TextPrimary = Color(0xFFF2F5FA)

private val TvKitaColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF04122A),
    secondary = AccentSoft,
    background = Navy,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary
)

@Composable
fun TvKitaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(colorScheme = TvKitaColors, content = content)
}

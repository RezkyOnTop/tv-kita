package id.rezky.tvkita.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Background = Color(0xFF0A0E14)
private val Surface = Color(0xFF151B24)
private val SurfaceVariant = Color(0xFF1D2530)
private val Accent = Color(0xFF5AA9FF)
private val Favorite = Color(0xFFF2C14E)
private val TextPrimary = Color(0xFFF3F6FB)
private val TextMuted = Color(0xFFA7B0BF)
private val Outline = Color(0xFF2A3442)

private val TvKitaColors = darkColorScheme(
    primary = Accent,
    onPrimary = Color(0xFF06121F),
    secondary = Favorite,
    onSecondary = Color(0xFF1A1300),
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextMuted,
    outline = Outline
)

@Composable
fun TvKitaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = TvKitaColors, content = content)
}

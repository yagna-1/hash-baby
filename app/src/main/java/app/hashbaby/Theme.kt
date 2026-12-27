package app.hashbaby

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_heavy, FontWeight.ExtraBold)
)

private val Light = lightColorScheme(
    primary = Color(0xFF23483B), onPrimary = Color.White,
    primaryContainer = Color(0xFFE1EDE4), onPrimaryContainer = Color(0xFF142F25),
    secondary = Color(0xFFB4532F), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE6D9), onSecondaryContainer = Color(0xFF5C2812),
    background = Color(0xFFFAF6F0), onBackground = Color(0xFF23211D),
    surface = Color(0xFFFAF6F0), onSurface = Color(0xFF23211D),
    surfaceVariant = Color(0xFFF1EBE1), onSurfaceVariant = Color(0xFF6B665E),
    surfaceContainer = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFFFFFFF), outlineVariant = Color(0xFFE7E0D4),
    error = Color(0xFFB3382C), errorContainer = Color(0xFFFCE4E0), onErrorContainer = Color(0xFF5E150E)
)

private val Dark = darkColorScheme(
    primary = Color(0xFFA7D5BF), onPrimary = Color(0xFF0C3326),
    primaryContainer = Color(0xFF22443A), onPrimaryContainer = Color(0xFFDDEDE3),
    secondary = Color(0xFFF2A987), onSecondary = Color(0xFF4A1F0C),
    secondaryContainer = Color(0xFF4E2F20), onSecondaryContainer = Color(0xFFFFDCCB),
    background = Color(0xFF151412), surface = Color(0xFF151412),
    onBackground = Color(0xFFEDE8E0), onSurface = Color(0xFFEDE8E0),
    surfaceVariant = Color(0xFF2B2925), onSurfaceVariant = Color(0xFFB8B2A8),
    surfaceContainer = Color(0xFF201E1B), surfaceContainerLow = Color(0xFF201E1B),
    surfaceContainerHigh = Color(0xFF272521), outlineVariant = Color(0xFF38352F),
    errorContainer = Color(0xFF52201A), onErrorContainer = Color(0xFFFFDAD5)
)

private fun style(size: Int, line: Int, weight: FontWeight, spacing: Float = 0f) = TextStyle(
    fontFamily = Nunito, fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = spacing.sp)

private val Type = Typography(
    displayMedium = style(44, 50, FontWeight.ExtraBold, -0.5f),
    headlineLarge = style(30, 36, FontWeight.ExtraBold, -0.3f),
    headlineMedium = style(25, 31, FontWeight.ExtraBold, -0.2f),
    titleLarge = style(20, 26, FontWeight.ExtraBold),
    titleMedium = style(16, 22, FontWeight.Bold),
    bodyLarge = style(16, 25, FontWeight.Normal),
    bodyMedium = style(14, 21, FontWeight.Normal),
    bodySmall = style(12, 17, FontWeight.Normal),
    labelLarge = style(14, 20, FontWeight.Bold),
    labelMedium = style(12, 16, FontWeight.Bold, 0.3f),
    labelSmall = style(11, 15, FontWeight.Bold, 0.8f)
)

@Composable
fun LittleTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (dark) Dark else Light, typography = Type, content = content)

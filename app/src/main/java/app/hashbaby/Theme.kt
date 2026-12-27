package app.hashbaby

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Bright paint for toys and buttons. */
object Candy {
    val coral = Color(0xFFFF6B6B)
    val sky = Color(0xFF3BB6E8)
    val sun = Color(0xFFFFB020)
    val leaf = Color(0xFF35C08A)
    val grape = Color(0xFF7B61FF)
}

/** Soft card colours. Dark ink reads well on all of them. */
object Pastel {
    val pink = Color(0xFFFFE1EA)
    val yellow = Color(0xFFFFF0C2)
    val blue = Color(0xFFDCF1FF)
    val green = Color(0xFFDDF6E9)
    val violet = Color(0xFFEAE4FF)
    val orange = Color(0xFFFFE6D2)
    private val all = listOf(yellow, blue, pink, green, violet, orange)
    fun of(index: Int) = all[index.mod(all.size)]
}

private val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_heavy, FontWeight.ExtraBold)
)

private val Ink = Color(0xFF2E2545)
private val Cream = Color(0xFFFFF8EE)

private val Colors = lightColorScheme(
    primary = Color(0xFF5B45D6), onPrimary = Color.White,
    primaryContainer = Pastel.violet, onPrimaryContainer = Ink,
    secondary = Color(0xFF1E8C63), onSecondary = Color.White,
    secondaryContainer = Pastel.orange, onSecondaryContainer = Ink,
    background = Cream, onBackground = Ink,
    surface = Cream, onSurface = Ink,
    surfaceVariant = Color(0xFFF5ECDD), onSurfaceVariant = Color(0xFF6E6486),
    surfaceContainer = Color.White, surfaceContainerLow = Color.White,
    surfaceContainerHigh = Color.White, outlineVariant = Color(0xFFE9DFEF),
    error = Color(0xFFB3261E), errorContainer = Color(0xFFFFD9D9), onErrorContainer = Color(0xFF7A150F)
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

/** One bright look, day and night: the app is meant to feel like a child's room. */
@Composable
fun LittleTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = Colors, typography = Type, content = content)

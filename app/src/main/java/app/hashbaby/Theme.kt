package app.hashbaby

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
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
    primary = Color(0xFF1F5C4A), onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEFE4), onPrimaryContainer = Color(0xFF0C2E24),
    secondaryContainer = Color(0xFFFFE3C2), onSecondaryContainer = Color(0xFF4A2B05),
    background = Color(0xFFFBF7F0), onBackground = Color(0xFF1E2421),
    surface = Color(0xFFFBF7F0), onSurface = Color(0xFF1E2421),
    surfaceVariant = Color(0xFFF1EADF), onSurfaceVariant = Color(0xFF5F6661),
    surfaceContainer = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFFFFFFF),
    error = Color(0xFFB3382C), errorContainer = Color(0xFFFFE1DC), onErrorContainer = Color(0xFF5A130C)
)

private val Dark = darkColorScheme(
    primary = Color(0xFF9AD6BC), onPrimary = Color(0xFF00382A),
    primaryContainer = Color(0xFF1D4A3B), onPrimaryContainer = Color(0xFFDCEFE4),
    secondaryContainer = Color(0xFF5C3F17), onSecondaryContainer = Color(0xFFFFE3C2),
    background = Color(0xFF121513), surface = Color(0xFF121513),
    surfaceVariant = Color(0xFF272C29), surfaceContainer = Color(0xFF1C211E),
    surfaceContainerLow = Color(0xFF1C211E)
)

private fun type(): Typography {
    val base = Typography()
    fun androidx.compose.ui.text.TextStyle.n(w: FontWeight = FontWeight.Normal) = copy(fontFamily = Nunito, fontWeight = w)
    return Typography(
        displayMedium = base.displayMedium.n(FontWeight.ExtraBold),
        headlineLarge = base.headlineLarge.n(FontWeight.ExtraBold).copy(fontSize = 34.sp),
        headlineMedium = base.headlineMedium.n(FontWeight.ExtraBold),
        titleLarge = base.titleLarge.n(FontWeight.ExtraBold),
        titleMedium = base.titleMedium.n(FontWeight.Bold),
        bodyLarge = base.bodyLarge.n(),
        bodyMedium = base.bodyMedium.n(),
        bodySmall = base.bodySmall.n(),
        labelLarge = base.labelLarge.n(FontWeight.Bold),
        labelMedium = base.labelMedium.n(FontWeight.Bold),
        labelSmall = base.labelSmall.n(FontWeight.Bold)
    )
}

@Composable
fun HashBabyTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) Dark else Light, typography = type(), content = content)

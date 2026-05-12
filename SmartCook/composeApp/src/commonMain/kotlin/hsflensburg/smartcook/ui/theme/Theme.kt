package hsflensburg.smartcook.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.staticCompositionLocalOf

// --- M2 Colors (Light/Dark) ---
import androidx.compose.material.Colors
import androidx.compose.material.lightColors
import androidx.compose.material.darkColors
import androidx.compose.ui.Modifier
import androidx.compose.material.MaterialTheme as M2Theme
import androidx.compose.material.Shapes as M2Shapes
import androidx.compose.material.Typography as M2Typography


private val SmartCookShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small      = RoundedCornerShape(12.dp),
    medium     = RoundedCornerShape(16.dp),
    large      = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

private val LightColorsM2: Colors = lightColors(
    primary = ForestGreen,
    primaryVariant = MossGreen,
    secondary = SageGreen,
    background = SandBeigeBg,
    surface = SandBeigeSurf,
    onPrimary = OnLightInk,
    onSecondary = OnLightInk,
    onBackground = OnDarkInk,
    onSurface = OnDarkInk,
    error = Color(0xFFBA1A1A)
)

private val DarkColorsM2: Colors = darkColors(
    primary = SageGreen,
    primaryVariant = ForestGreen,
    secondary = SageGreen,
    background = NightBg,
    surface = NightSurf,
    onPrimary = Color(0xFF0E1511),
    onSecondary = Color(0xFF0E1511),
    onBackground = Color(0xFFE8E3DB),
    onSurface = Color(0xFFE8E3DB),
    error = Color(0xFFCF6679)
)

// Optionale M2-Shapes, damit es zu M3 passt
private val LegacyShapes = M2Shapes(
    small  = SmartCookShapes.small,
    medium = SmartCookShapes.medium,
    large  = SmartCookShapes.large
)

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = OnLightInk,
    primaryContainer = MossGreen,
    onPrimaryContainer = OnLightInk,

    secondary = SageGreen,
    onSecondary = OnLightInk,
    secondaryContainer = SageGreen.copy(alpha = .85f),
    onSecondaryContainer = OnLightInk,

    tertiary = WarmSand,
    onTertiary = Color(0xFF2D2209),

    background = SandBeigeBg,
    onBackground = OnDarkInk,

    surface = SandBeigeSurf,
    onSurface = OnDarkInk,

    surfaceVariant = CardBeige,
    onSurfaceVariant = OnDarkInk.copy(alpha = 0.8f),

    outline = OutlineBeige,
    surfaceTint = ForestGreen,
    error = Color(0xFFBA1A1A),
    onError = OnLightInk
)

private val DarkColors = darkColorScheme(
    primary = SageGreen,            // im Dark Mode etwas heller
    onPrimary = Color(0xFF0E1511),
    primaryContainer = ForestGreen,
    onPrimaryContainer = OnLightInk,

    secondary = SageGreen.copy(alpha = 0.9f),
    onSecondary = Color(0xFF0E1511),

    tertiary = WarmSand.copy(alpha = .85f),
    onTertiary = Color(0xFF1A1407),

    background = NightBg,
    onBackground = Color(0xFFE8E3DB),

    surface = NightSurf,
    onSurface = Color(0xFFE8E3DB),

    surfaceVariant = NightSurfVar,
    onSurfaceVariant = Color(0xFFD6CFC3),

    outline = NightOutline,
    surfaceTint = SageGreen
)

private val SmartCookTypography = Typography(
    // Du kannst später eine eigene Font einbinden – erstmal Systemfont:
    bodyLarge = Typography().bodyLarge.copy(fontFamily = FontFamily.Default),
    titleLarge = Typography().titleLarge.copy(fontFamily = FontFamily.Default),
    labelLarge = Typography().labelLarge.copy(fontFamily = FontFamily.Default),
)


@Composable
fun SmartCookTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val m3 = if (darkTheme) DarkColors else LightColors
    val m2 = if (darkTheme) DarkColorsM2 else LightColorsM2

    // Außen M3, innen M2 – beide bekommen die gleichen „Tokens“
    androidx.compose.material3.MaterialTheme(
        colorScheme = m3,
        typography = SmartCookTypography,
        shapes = SmartCookShapes
    ) {
        M2Theme(
            colors = m2,
            typography = M2Typography(),
            shapes = LegacyShapes,
            content = content
        )
    }
}

@Composable
fun SmartSurfaceCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.Surface(
        modifier = modifier,
        color = androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant, // CardBeige
        contentColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
        shape = SmartCookShapes.large,
        tonalElevation = 1.dp,
        shadowElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) { content() }
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    // M2-Button mit deinem Look
    androidx.compose.material.Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier,
        shape = SmartCookShapes.medium,
        colors = androidx.compose.material.ButtonDefaults.buttonColors(
            backgroundColor = androidx.compose.material.MaterialTheme.colors.primary,
            contentColor = OnLightInk
        )
    ) { androidx.compose.material.Text(text) }
}

@Composable expect fun ApplySystemBars()



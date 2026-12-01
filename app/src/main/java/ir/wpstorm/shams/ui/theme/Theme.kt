package ir.wpstorm.shams.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = Emerald400,
    onPrimary = Gray900,
    primaryContainer = Emerald900,
    onPrimaryContainer = Emerald100,
    secondary = Color(0xFFE4C27A),
    onSecondary = Gray900,
    secondaryContainer = Color(0xFF41351F),
    onSecondaryContainer = Color(0xFFF4E4BD),
    tertiary = Pink80,
    onTertiary = Gray900,
    background = Gray900,
    surface = Gray800,
    surfaceVariant = Color(0xFF26332B),
    onBackground = Color(0xFFEAF0EB),
    onSurface = Color(0xFFEAF0EB),
    onSurfaceVariant = Color(0xFFC1CCC4),
    outline = Gray600,
    outlineVariant = Gray700
)

private val LightColorScheme = lightColorScheme(
    primary = Emerald700,
    onPrimary = Color.White,
    primaryContainer = Emerald50,
    onPrimaryContainer = Emerald900,
    secondary = Color(0xFF80601E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF5EBD4),
    onSecondaryContainer = Color(0xFF44330F),
    tertiary = Pink40,
    onTertiary = Color.White,
    background = Gray50,
    surface = Color.White,
    surfaceVariant = Color(0xFFEEF2ED),
    onBackground = Gray900,
    onSurface = Gray900,
    onSurfaceVariant = Gray600,
    outline = Gray400,
    outlineVariant = Gray200
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShamsAlMaarifTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    textScale: Float = 1.0f,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    MaterialTheme(
        colorScheme = if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else if (darkTheme) {
            DarkColorScheme
        } else {
            LightColorScheme
        },
        typography = createTypography(textScale),
        shapes = AppShapes,
        content = content
    )
}

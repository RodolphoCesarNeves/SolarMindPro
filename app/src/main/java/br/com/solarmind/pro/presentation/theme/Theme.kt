package br.com.solarmind.pro.presentation.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
private val DarkColors = darkColorScheme(primary=SolarGreen, secondary=SolarCyan, tertiary=SolarAmber,
    background=DarkBackground, surface=DarkSurface, surfaceVariant=DarkSurfaceVariant)
private val LightColors = lightColorScheme(primary=SolarGreen, secondary=SolarCyan, tertiary=SolarAmber,
    background=LightBackground, surface=LightSurface, surfaceVariant=LightBackground)
@Composable fun SolarMindTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    MaterialTheme(colorScheme=if (darkTheme) DarkColors else LightColors, content=content)
}

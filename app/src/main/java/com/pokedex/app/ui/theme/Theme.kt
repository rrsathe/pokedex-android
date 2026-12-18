package com.pokedex.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PokedexLightScheme = lightColorScheme(
    primary = PokedexColors.CoralAccent,
    onPrimary = Color.White,
    background = PokedexColors.Background,
    onBackground = PokedexColors.Heading,
    surface = PokedexColors.Background,
    onSurface = PokedexColors.Heading,
    surfaceVariant = PokedexColors.SurfaceMuted,
    onSurfaceVariant = PokedexColors.MutedText
)

@Composable
fun PokedexTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PokedexLightScheme,
        typography = PokedexTypography,
        content = content
    )
}

package com.pokedex.app.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Adjust
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Hexagon
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SportsMma
import androidx.compose.material.icons.rounded.Terrain
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.ui.graphics.vector.ImageVector
import com.pokedex.app.domain.model.PokemonType

fun PokemonType.iconVector(): ImageVector = when (this) {
    PokemonType.NORMAL -> Icons.Rounded.Adjust
    PokemonType.FIRE -> Icons.Rounded.LocalFireDepartment
    PokemonType.WATER -> Icons.Rounded.WaterDrop
    PokemonType.ELECTRIC -> Icons.Rounded.Bolt
    PokemonType.GRASS -> Icons.Rounded.Eco
    PokemonType.ICE -> Icons.Rounded.AcUnit
    PokemonType.FIGHTING -> Icons.Rounded.SportsMma
    PokemonType.POISON -> Icons.Rounded.Science
    PokemonType.GROUND -> Icons.Rounded.Terrain
    PokemonType.FLYING -> Icons.Rounded.Air
    PokemonType.PSYCHIC -> Icons.Rounded.Psychology
    PokemonType.BUG -> Icons.Rounded.BugReport
    PokemonType.ROCK -> Icons.Rounded.Landscape
    PokemonType.GHOST -> Icons.Rounded.Visibility
    PokemonType.DRAGON -> Icons.Rounded.Pets
    PokemonType.DARK -> Icons.Rounded.DarkMode
    PokemonType.STEEL -> Icons.Rounded.Hexagon
    PokemonType.FAIRY -> Icons.Rounded.AutoAwesome
}

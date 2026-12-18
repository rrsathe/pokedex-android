package com.pokedex.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.pokedex.app.domain.model.PokemonType

object PokedexColors {
    val Background = Color(0xFFFFFFFF)
    val SurfaceMuted = Color(0xFFF2F2F2)
    val Heading = Color(0xFF17171B)
    val MutedText = Color(0xFF747476)
    val CoralAccent = Color(0xFFEA5D60)
    val HeightHighlight = Color(0xFFFFC567)
    val WeightHighlight = Color(0xFF99C24D)
}

data class PokemonTypePalette(
    val cardBg: Color,
    val badgeBg: Color
)

fun PokemonType.palette(): PokemonTypePalette = when (this) {
    PokemonType.NORMAL -> PokemonTypePalette(Color(0xFFB5B9C4), Color(0xFF8A8D91))
    PokemonType.FIRE -> PokemonTypePalette(Color(0xFFFFA756), Color(0xFFFD7D24))
    PokemonType.WATER -> PokemonTypePalette(Color(0xFF58ABF6), Color(0xFF4A90DA))
    PokemonType.ELECTRIC -> PokemonTypePalette(Color(0xFFF2CB55), Color(0xFFD9A71A))
    PokemonType.GRASS -> PokemonTypePalette(Color(0xFF8BBE8A), Color(0xFF62B957))
    PokemonType.ICE -> PokemonTypePalette(Color(0xFF91D8DF), Color(0xFF4FA9A0))
    PokemonType.FIGHTING -> PokemonTypePalette(Color(0xFFEB4971), Color(0xFFD04164))
    PokemonType.POISON -> PokemonTypePalette(Color(0xFF9F6E97), Color(0xFFA552CC))
    PokemonType.GROUND -> PokemonTypePalette(Color(0xFFF78551), Color(0xFFC86D3A))
    PokemonType.FLYING -> PokemonTypePalette(Color(0xFF83A2E3), Color(0xFF748FC9))
    PokemonType.PSYCHIC -> PokemonTypePalette(Color(0xFFFF6568), Color(0xFFEA5D60))
    PokemonType.BUG -> PokemonTypePalette(Color(0xFF8BD674), Color(0xFF7EA628))
    PokemonType.ROCK -> PokemonTypePalette(Color(0xFFD4C294), Color(0xFFA89C6D))
    PokemonType.GHOST -> PokemonTypePalette(Color(0xFF8571BE), Color(0xFF556AAE))
    PokemonType.DRAGON -> PokemonTypePalette(Color(0xFF7383B9), Color(0xFF0F6AC0))
    PokemonType.DARK -> PokemonTypePalette(Color(0xFF6F6E78), Color(0xFF58575F))
    PokemonType.STEEL -> PokemonTypePalette(Color(0xFF4C91B2), Color(0xFF417D9A))
    PokemonType.FAIRY -> PokemonTypePalette(Color(0xFFEBA8C3), Color(0xFFD66FB9))
}

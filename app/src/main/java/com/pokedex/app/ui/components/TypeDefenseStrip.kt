package com.pokedex.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pokedex.app.domain.logic.TypeChart
import com.pokedex.app.domain.logic.TypeChartCalculator
import com.pokedex.app.domain.model.PokemonType
import com.pokedex.app.ui.theme.PokedexColors
import com.pokedex.app.ui.theme.TabularNumberStyle

@Composable
fun TypeDefenseStrip(
    pokemonName: String,
    types: List<PokemonType>,
    chart: TypeChart,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val multipliers = TypeChartCalculator.getDefenseMultipliers(types, chart)
    val rows = PokemonType.entries.chunked(9)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Type Defenses",
            color = accentColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "The effectiveness of each type on $pokemonName.",
            fontSize = 14.sp,
            color = PokedexColors.MutedText,
            modifier = Modifier.padding(top = 6.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rows.forEach { rowTypes ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    rowTypes.forEach { type ->
                        val mult = multipliers[type] ?: 1.0
                        val label = TypeChartCalculator.formatMultiplier(mult)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TypeSquareBadge(type = type)
                            Text(
                                text = label,
                                style = TabularNumberStyle.copy(
                                    fontSize = 12.sp,
                                    fontWeight = when {
                                        mult >= 2.0 -> FontWeight.Bold
                                        mult == 0.0 -> FontWeight.SemiBold
                                        else -> FontWeight.Medium
                                    },
                                    color = when {
                                        mult >= 2.0 -> PokedexColors.CoralAccent
                                        mult == 0.0 -> PokedexColors.Heading
                                        else -> PokedexColors.MutedText
                                    }
                                ),
                                modifier = Modifier.height(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

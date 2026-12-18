package com.pokedex.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pokedex.app.domain.logic.StatCalculator
import com.pokedex.app.domain.model.StatValues
import com.pokedex.app.ui.theme.PokedexColors
import com.pokedex.app.ui.theme.TabularNumberStyle

@Composable
fun StatBarTable(
    pokemonId: Int,
    baseStats: StatValues,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val rows = StatCalculator.statRows(baseStats, pokemonId)
    val total = StatCalculator.statTotal(baseStats)

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Base Stats",
            color = accentColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = row.label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PokedexColors.Heading,
                        modifier = Modifier.width(64.dp)
                    )
                    Text(
                        text = row.base.toString(),
                        style = TabularNumberStyle.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = PokedexColors.MutedText,
                            textAlign = TextAlign.End
                        ),
                        modifier = Modifier.width(34.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(PokedexColors.SurfaceMuted)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(row.barFraction)
                                .clip(RoundedCornerShape(50))
                                .background(accentColor)
                        )
                    }
                    Text(
                        text = row.min.toString(),
                        style = TabularNumberStyle.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = PokedexColors.MutedText,
                            textAlign = TextAlign.End
                        ),
                        modifier = Modifier.width(34.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = row.max.toString(),
                        style = TabularNumberStyle.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = PokedexColors.MutedText,
                            textAlign = TextAlign.End
                        ),
                        modifier = Modifier.width(34.dp)
                    )
                }
            }

            // Total + Min/Max headers
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PokedexColors.Heading,
                    modifier = Modifier.width(64.dp)
                )
                Text(
                    text = total.toString(),
                    style = TabularNumberStyle.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = PokedexColors.Heading,
                        textAlign = TextAlign.End
                    ),
                    modifier = Modifier.width(34.dp)
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "Min",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PokedexColors.Heading,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(34.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Max",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PokedexColors.Heading,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(34.dp)
                )
            }
        }

        val footnote = buildString {
            append("The ranges shown on the right are for a level 100 Pokémon. Maximum values are based on a beneficial nature, 252 EVs, 31 IVs; minimum values are based on a hindering nature, 0 EVs, 0 IVs.")
            if (pokemonId == 292) {
                append(" Shedinja always has 1 HP regardless of EVs, IVs, or level.")
            }
        }
        Text(
            text = footnote,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = PokedexColors.MutedText,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

package com.pokedex.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.pokedex.app.domain.logic.StatCalculator
import com.pokedex.app.domain.model.PokemonEntry
import com.pokedex.app.ui.theme.PokedexColors
import com.pokedex.app.ui.theme.TabularNumberStyle
import com.pokedex.app.ui.theme.palette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PokemonCard(
    pokemon: PokemonEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = pokemon.types.first().palette()

    // Outer unclipped Box provides headroom so overlapping top-right artwork never clips
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 18.dp)
    ) {
        // Clipped colored card surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(116.dp)
                .shadow(
                    elevation = 10.dp,
                    shape = RoundedCornerShape(12.dp),
                    ambientColor = palette.cardBg.copy(alpha = 0.45f),
                    spotColor = palette.cardBg.copy(alpha = 0.45f)
                )
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardBg)
                .clickable(onClick = onClick)
        ) {
            DotGridTexture(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 94.dp, top = 6.dp)
                    .size(width = 64.dp, height = 32.dp),
                rows = 3,
                cols = 5
            )

            PokeballWatermark(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 18.dp, y = 18.dp)
                    .size(132.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 128.dp, top = 16.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = StatCalculator.formatDexNumber(pokemon.id),
                        style = TabularNumberStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = PokedexColors.Heading.copy(alpha = 0.58f)
                        )
                    )
                    Text(
                        text = pokemon.name,
                        color = Color.White,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    FlowRow(
                        modifier = Modifier.padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        pokemon.types.forEach { type ->
                            TypePillBadge(type = type)
                        }
                    }
                }
            }
        }

        // Overlapping official artwork anchored in outer unclipped Box
        AsyncImage(
            model = ImageRequest.Builder(LocalContext.current)
                .data(pokemon.spriteUrl)
                .crossfade(true)
                .build(),
            contentDescription = pokemon.name,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(end = 10.dp)
                .offset(y = (-22).dp)
                .size(124.dp)
        )
    }
}

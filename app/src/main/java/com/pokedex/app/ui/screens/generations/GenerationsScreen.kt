package com.pokedex.app.ui.screens.generations

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.pokedex.app.domain.model.GENERATIONS
import com.pokedex.app.domain.model.PokemonEntry
import com.pokedex.app.ui.components.DotGridTexture
import com.pokedex.app.ui.components.PokeballWatermark
import com.pokedex.app.ui.theme.PokedexColors

@Composable
fun GenerationsScreen(
    selectedGeneration: Int?,
    starterSpritesByGen: Map<Int, List<PokemonEntry>>,
    onSelectGeneration: (Int) -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PokedexColors.Background)
            .statusBarsPadding()
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = PokedexColors.Heading
            )
        }

        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = "Generations",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = PokedexColors.Heading
            )
            Text(
                text = "Use search for generations to explore your Pokémon!",
                fontSize = 15.sp,
                color = PokedexColors.MutedText,
                modifier = Modifier.padding(top = 6.dp)
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(
                start = 24.dp,
                end = 24.dp,
                top = 20.dp,
                bottom = 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            items(
                items = GENERATIONS,
                key = { it.number }
            ) { gen ->
                val isSelected = selectedGeneration == gen.number
                val starters = starterSpritesByGen[gen.number].orEmpty()

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isSelected) {
                                Modifier.shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(14.dp),
                                    ambientColor = PokedexColors.CoralAccent.copy(alpha = 0.45f),
                                    spotColor = PokedexColors.CoralAccent.copy(alpha = 0.45f)
                                )
                            } else {
                                Modifier
                            }
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            if (isSelected) PokedexColors.CoralAccent
                            else PokedexColors.SurfaceMuted
                        )
                        .clickable { onSelectGeneration(gen.number) }
                        .padding(horizontal = 12.dp, vertical = 18.dp)
                ) {
                    DotGridTexture(
                        color = if (isSelected) Color.White.copy(alpha = 0.35f)
                        else PokedexColors.MutedText.copy(alpha = 0.18f),
                        rows = 2,
                        cols = 4,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .size(width = 44.dp, height = 22.dp)
                    )

                    PokeballWatermark(
                        color = if (isSelected) Color.White.copy(alpha = 0.20f)
                        else Color.White.copy(alpha = 0.75f),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 22.dp, y = 22.dp)
                            .size(96.dp)
                    )

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            starters.forEach { starter ->
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(starter.spriteUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = starter.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(44.dp)
                                )
                            }
                        }

                        Text(
                            text = gen.label,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White else PokedexColors.Heading,
                            modifier = Modifier.padding(top = 10.dp)
                        )
                        Text(
                            text = gen.region,
                            fontSize = 11.sp,
                            color = if (isSelected) Color.White.copy(alpha = 0.85f) else PokedexColors.MutedText
                        )
                    }
                }
            }
        }
    }
}

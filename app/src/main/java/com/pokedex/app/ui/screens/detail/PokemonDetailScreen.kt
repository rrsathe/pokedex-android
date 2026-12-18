package com.pokedex.app.ui.screens.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.pokedex.app.domain.logic.TypeChart
import com.pokedex.app.domain.model.PokemonEntry
import com.pokedex.app.ui.components.DotGridTexture
import com.pokedex.app.ui.components.EvolutionChart
import com.pokedex.app.ui.components.PokeballWatermark
import com.pokedex.app.ui.components.StatBarTable
import com.pokedex.app.ui.components.TypeDefenseStrip
import com.pokedex.app.ui.components.TypePillBadge
import com.pokedex.app.ui.components.TypeSquareBadge
import com.pokedex.app.ui.theme.PokedexColors
import com.pokedex.app.ui.theme.TabularNumberStyle
import com.pokedex.app.ui.theme.palette
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PokemonDetailScreen(
    uiState: PokemonDetailUiState,
    onBack: () -> Unit,
    onOpenPokemon: (Int) -> Unit
) {
    if (uiState.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PokedexColors.Background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PokedexColors.CoralAccent)
        }
        return
    }

    val pokemon = uiState.pokemon
    if (pokemon == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PokedexColors.Background)
                .statusBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = uiState.error ?: "Pokémon not found",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = PokedexColors.Heading
                )
                IconButton(onClick = onBack, modifier = Modifier.padding(top = 12.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = PokedexColors.Heading
                    )
                }
            }
        }
        return
    }

    val palette = pokemon.types.first().palette()
    val tabs = listOf("About", "Stats", "Evolution")
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.cardBg)
    ) {
        // Colored Hero Header extending behind status bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            // Oversized translucent uppercase Pokémon name watermark
            Text(
                text = pokemon.name.uppercase(),
                fontSize = 74.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 4.sp,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
                color = Color.White.copy(alpha = 0.14f),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 24.dp)
            )

            DotGridTexture(
                rows = 5,
                cols = 5,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = (-36).dp)
                    .size(84.dp)
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.padding(start = 12.dp, top = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(pokemon.spriteUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = pokemon.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(126.dp)
                    )

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = StatCalculator.formatDexNumber(pokemon.id),
                            style = TabularNumberStyle.copy(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = PokedexColors.Heading.copy(alpha = 0.60f)
                            )
                        )
                        Text(
                            text = pokemon.name,
                            color = Color.White,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        FlowRow(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            pokemon.types.forEach { type ->
                                TypePillBadge(type = type)
                            }
                        }
                    }
                }

                // 3-tab row with Pokéball arc above active tab
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEachIndexed { index, title ->
                        val active = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    scope.launch { pagerState.animateScrollToPage(index) }
                                }
                                .padding(top = 8.dp, bottom = 14.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                PokeballWatermark(
                                    color = Color.White.copy(alpha = 0.16f),
                                    modifier = Modifier
                                        .offset(y = (-6).dp)
                                        .size(64.dp)
                                )
                            }
                            Text(
                                text = title,
                                fontSize = 15.sp,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                color = if (active) Color.White else Color.White.copy(alpha = 0.60f)
                            )
                        }
                    }
                }
            }
        }

        // White rounded-top content sheet
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                when (page) {
                    0 -> AboutTabContent(
                        pokemon = pokemon,
                        accentColor = palette.badgeBg
                    )
                    1 -> StatsTabContent(
                        pokemon = pokemon,
                        chart = uiState.typeChart,
                        accentColor = palette.badgeBg
                    )
                    2 -> EvolutionTabContent(
                        pokemon = pokemon,
                        accentColor = palette.badgeBg,
                        onOpenPokemon = onOpenPokemon
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AboutTabContent(
    pokemon: PokemonEntry,
    accentColor: Color
) {
    val normalAbilities = pokemon.abilities.filter { !it.isHidden }
    val hiddenAbilities = pokemon.abilities.filter { it.isHidden }
    val friendshipText = when (val f = pokemon.training.baseFriendship) {
        null -> "—"
        70 -> "70 (normal)"
        else -> f.toString()
    }
    val baseExpText = pokemon.training.baseExp?.toString() ?: "—"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Text(
            text = pokemon.flavorText,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            color = PokedexColors.MutedText
        )

        // Pokédex Data
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Pokédex Data",
                color = accentColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            DataRow(label = "Species", value = pokemon.genus.ifEmpty { "—" })
            DataRow(
                label = "Height",
                value = StatCalculator.formatHeight(pokemon.heightMeters),
                tabular = true
            )
            DataRow(
                label = "Weight",
                value = StatCalculator.formatWeight(pokemon.weightKg),
                tabular = true
            )

            Row(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Abilities",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PokedexColors.Heading,
                    modifier = Modifier.width(120.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    normalAbilities.forEachIndexed { idx, ability ->
                        Text(
                            text = "${idx + 1}. ${ability.name}",
                            fontSize = 14.sp,
                            color = PokedexColors.MutedText
                        )
                    }
                    hiddenAbilities.forEach { ability ->
                        Text(
                            text = "${ability.name} (hidden ability)",
                            fontSize = 12.sp,
                            color = PokedexColors.MutedText.copy(alpha = 0.85f)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weaknesses",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PokedexColors.Heading,
                    modifier = Modifier.width(120.dp)
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    pokemon.weaknesses.forEach { weakness ->
                        TypeSquareBadge(type = weakness)
                    }
                }
            }
        }

        // Training
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "Training",
                color = accentColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            DataRow(label = "EV Yield", value = pokemon.training.evYield)
            DataRow(
                label = "Catch Rate",
                value = StatCalculator.formatCatchRateDisplay(pokemon.training.catchRate),
                tabular = true
            )
            DataRow(label = "Base Friendship", value = friendshipText, tabular = true)
            DataRow(label = "Base Exp", value = baseExpText, tabular = true)
            DataRow(label = "Growth Rate", value = pokemon.training.growthRate)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun DataRow(
    label: String,
    value: String,
    tabular: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = PokedexColors.Heading,
            modifier = Modifier.width(120.dp)
        )
        Text(
            text = value,
            style = if (tabular) {
                TabularNumberStyle.copy(fontSize = 14.sp, color = PokedexColors.MutedText)
            } else {
                androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = PokedexColors.MutedText)
            }
        )
    }
}

@Composable
private fun StatsTabContent(
    pokemon: PokemonEntry,
    chart: TypeChart,
    accentColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        StatBarTable(
            pokemonId = pokemon.id,
            baseStats = pokemon.baseStats,
            accentColor = accentColor
        )
        TypeDefenseStrip(
            pokemonName = pokemon.name,
            types = pokemon.types,
            chart = chart,
            accentColor = accentColor
        )
    }
}

@Composable
private fun EvolutionTabContent(
    pokemon: PokemonEntry,
    accentColor: Color,
    onOpenPokemon: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 24.dp)
    ) {
        EvolutionChart(
            chain = pokemon.evolutionChain,
            currentId = pokemon.id,
            accentColor = accentColor,
            onSelectPokemon = { targetId ->
                if (targetId != pokemon.id) {
                    onOpenPokemon(targetId)
                }
            }
        )
    }
}

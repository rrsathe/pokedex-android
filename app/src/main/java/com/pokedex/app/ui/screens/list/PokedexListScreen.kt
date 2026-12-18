package com.pokedex.app.ui.screens.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pokedex.app.domain.model.GENERATIONS
import com.pokedex.app.domain.model.SortOption
import com.pokedex.app.ui.components.FilterBottomSheet
import com.pokedex.app.ui.components.PokeballWatermark
import com.pokedex.app.ui.components.PokemonCard
import com.pokedex.app.ui.components.SortBottomSheet
import com.pokedex.app.ui.theme.PokedexColors
import com.pokedex.app.ui.theme.TabularNumberStyle
import com.pokedex.app.ui.theme.palette

@Composable
fun PokedexListScreen(
    uiState: PokedexListUiState,
    viewModel: PokedexListViewModel,
    onOpenGenerations: () -> Unit,
    onOpenPokemon: (Int) -> Unit
) {
    var showSortSheet by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PokedexColors.Background)
    ) {
        // Faint Pokéball arc behind top header
        PokeballWatermark(
            color = PokedexColors.SurfaceMuted,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = (-110).dp)
                .size(260.dp)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top-right 3 action buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onOpenGenerations) {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = "Generations",
                        tint = PokedexColors.Heading
                    )
                }

                Box {
                    IconButton(onClick = { showSortSheet = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Sort,
                            contentDescription = "Sort",
                            tint = PokedexColors.Heading
                        )
                    }
                    if (uiState.filterState.sort != SortOption.ID_ASC) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 8.dp, end = 8.dp)
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(PokedexColors.CoralAccent)
                        )
                    }
                }

                Box {
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Filters",
                            tint = PokedexColors.Heading
                        )
                    }
                    if (uiState.activeFilterCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 4.dp, end = 4.dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(PokedexColors.CoralAccent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = uiState.activeFilterCount.toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Title & subtitle
            Column(modifier = Modifier.padding(horizontal = 24.dp)) {
                Text(
                    text = "Pokédex",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = PokedexColors.Heading
                )
                Text(
                    text = "Search for Pokémon by name or using the National Pokédex number.",
                    fontSize = 15.sp,
                    color = PokedexColors.MutedText,
                    lineHeight = 21.sp,
                    modifier = Modifier.padding(top = 6.dp)
                )

                // Rounded search input
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp)
                        .height(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(PokedexColors.SurfaceMuted)
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = PokedexColors.MutedText,
                        modifier = Modifier.size(20.dp)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        if (uiState.filterState.query.isEmpty()) {
                            Text(
                                text = "What Pokémon are you looking for?",
                                color = PokedexColors.MutedText,
                                fontSize = 15.sp
                            )
                        }
                        BasicTextField(
                            value = uiState.filterState.query,
                            onValueChange = viewModel::updateQuery,
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 15.sp,
                                color = PokedexColors.Heading
                            ),
                            cursorBrush = SolidColor(PokedexColors.CoralAccent),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (uiState.filterState.query.isNotEmpty()) {
                        IconButton(
                            onClick = { viewModel.updateQuery("") },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = PokedexColors.MutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Active filter chips
            if (uiState.activeFilterCount > 0) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    uiState.filterState.generation?.let { gen ->
                        val roman = GENERATIONS.firstOrNull { it.number == gen }?.roman ?: gen.toString()
                        ActiveChip(
                            label = "Gen $roman",
                            containerColor = PokedexColors.CoralAccent,
                            contentColor = Color.White,
                            onRemove = { viewModel.updateGeneration(null) }
                        )
                    }
                    uiState.filterState.selectedTypes.forEach { type ->
                        ActiveChip(
                            label = type.displayName,
                            containerColor = type.palette().badgeBg,
                            contentColor = Color.White,
                            onRemove = { viewModel.removeTypeFilter(type) }
                        )
                    }
                    uiState.filterState.selectedWeaknesses.forEach { w ->
                        ActiveChip(
                            label = "Weak: ${w.displayName}",
                            containerColor = PokedexColors.Heading,
                            contentColor = Color.White,
                            onRemove = { viewModel.removeWeaknessFilter(w) }
                        )
                    }
                    uiState.filterState.selectedHeights.forEach { h ->
                        ActiveChip(
                            label = "Height: ${h.label}",
                            containerColor = PokedexColors.SurfaceMuted,
                            contentColor = PokedexColors.Heading,
                            onRemove = { viewModel.removeHeightFilter(h) }
                        )
                    }
                    uiState.filterState.selectedWeights.forEach { w ->
                        ActiveChip(
                            label = "Weight: ${w.label}",
                            containerColor = PokedexColors.SurfaceMuted,
                            contentColor = PokedexColors.Heading,
                            onRemove = { viewModel.removeWeightFilter(w) }
                        )
                    }
                    if (uiState.filterState.idRange.first > 1 ||
                        uiState.filterState.idRange.last < uiState.catalogMaxId
                    ) {
                        ActiveChip(
                            label = "#${uiState.filterState.idRange.first}–${uiState.filterState.idRange.last}",
                            containerColor = PokedexColors.SurfaceMuted,
                            contentColor = PokedexColors.Heading,
                            onRemove = viewModel::resetIdRange
                        )
                    }

                    Text(
                        text = "Clear all",
                        color = PokedexColors.CoralAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clickable(onClick = viewModel::clearAllFilters)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PokedexColors.CoralAccent)
                    }
                }

                uiState.error != null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = uiState.error,
                            color = PokedexColors.CoralAccent,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                uiState.filteredPokemon.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "No Pokémon found",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PokedexColors.Heading
                        )
                        Text(
                            text = "Try clearing some filters or searching by a different name or number.",
                            fontSize = 14.sp,
                            color = PokedexColors.MutedText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Box(
                            modifier = Modifier
                                .padding(top = 20.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(PokedexColors.CoralAccent)
                                .clickable(onClick = viewModel::clearAllFilters)
                                .padding(horizontal = 24.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = "Reset filters",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                else -> {
                    Text(
                        text = "${uiState.filteredPokemon.size} Pokémon",
                        style = TabularNumberStyle.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PokedexColors.MutedText
                        ),
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 320.dp),
                        contentPadding = PaddingValues(
                            start = 24.dp,
                            end = 24.dp,
                            top = 4.dp,
                            bottom = 24.dp
                        ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                    ) {
                        items(
                            items = uiState.filteredPokemon,
                            key = { it.id }
                        ) { pokemon ->
                            PokemonCard(
                                pokemon = pokemon,
                                onClick = { onOpenPokemon(pokemon.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSortSheet) {
        SortBottomSheet(
            currentSort = uiState.filterState.sort,
            onSelectSort = viewModel::updateSort,
            onDismiss = { showSortSheet = false }
        )
    }

    if (showFilterSheet) {
        FilterBottomSheet(
            initialState = uiState.filterState,
            catalogMaxId = uiState.catalogMaxId,
            onApply = viewModel::applyAdvancedFilter,
            onDismiss = { showFilterSheet = false }
        )
    }
}

@Composable
private fun ActiveChip(
    label: String,
    containerColor: Color,
    contentColor: Color,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(containerColor)
            .clickable(onClick = onRemove)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
        Icon(
            imageVector = Icons.Rounded.Close,
            contentDescription = "Remove $label",
            tint = contentColor,
            modifier = Modifier.size(14.dp)
        )
    }
}

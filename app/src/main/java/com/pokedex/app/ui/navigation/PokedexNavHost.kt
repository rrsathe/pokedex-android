package com.pokedex.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.pokedex.app.PokedexApplication
import com.pokedex.app.ui.screens.detail.PokemonDetailScreen
import com.pokedex.app.ui.screens.detail.PokemonDetailViewModel
import com.pokedex.app.ui.screens.generations.GenerationsScreen
import com.pokedex.app.ui.screens.list.PokedexListScreen
import com.pokedex.app.ui.screens.list.PokedexListViewModel
import kotlinx.serialization.Serializable

@Serializable
sealed interface PokedexRoute {
    @Serializable
    data object List : PokedexRoute

    @Serializable
    data object Generations : PokedexRoute

    @Serializable
    data class Detail(val pokemonId: Int) : PokedexRoute
}

@Composable
fun PokedexNavHost() {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as PokedexApplication
    val listViewModel: PokedexListViewModel = viewModel(
        factory = PokedexListViewModel.factory(app.repository)
    )

    NavHost(
        navController = navController,
        startDestination = PokedexRoute.List
    ) {
        composable<PokedexRoute.List> {
            val uiState by listViewModel.uiState.collectAsStateWithLifecycle()
            PokedexListScreen(
                uiState = uiState,
                viewModel = listViewModel,
                onOpenGenerations = { navController.navigate(PokedexRoute.Generations) },
                onOpenPokemon = { id -> navController.navigate(PokedexRoute.Detail(id)) }
            )
        }

        composable<PokedexRoute.Generations> {
            val uiState by listViewModel.uiState.collectAsStateWithLifecycle()
            GenerationsScreen(
                selectedGeneration = uiState.filterState.generation,
                starterSpritesByGen = uiState.starterSpritesByGen,
                onSelectGeneration = { gen ->
                    listViewModel.updateGeneration(
                        if (uiState.filterState.generation == gen) null else gen
                    )
                    navController.popBackStack()
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable<PokedexRoute.Detail> { backStackEntry ->
            val route = backStackEntry.toRoute<PokedexRoute.Detail>()
            val detailViewModel: PokemonDetailViewModel = viewModel(
                key = "pokemon_${route.pokemonId}",
                factory = PokemonDetailViewModel.factory(route.pokemonId, app.repository)
            )
            val uiState by detailViewModel.uiState.collectAsStateWithLifecycle()
            PokemonDetailScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onOpenPokemon = { targetId ->
                    navController.navigate(PokedexRoute.Detail(targetId))
                }
            )
        }
    }
}

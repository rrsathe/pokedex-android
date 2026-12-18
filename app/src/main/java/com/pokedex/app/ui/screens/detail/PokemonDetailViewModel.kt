package com.pokedex.app.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pokedex.app.data.PokedexRepository
import com.pokedex.app.domain.logic.TypeChart
import com.pokedex.app.domain.model.PokemonEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PokemonDetailUiState(
    val isLoading: Boolean = true,
    val pokemon: PokemonEntry? = null,
    val typeChart: TypeChart = emptyMap(),
    val error: String? = null
)

class PokemonDetailViewModel(
    private val pokemonId: Int,
    private val repository: PokedexRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PokemonDetailUiState())
    val uiState: StateFlow<PokemonDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetail()
    }

    private fun loadDetail() {
        viewModelScope.launch {
            try {
                val entry = repository.getPokemonById(pokemonId)
                val chart = repository.getTypeChart()
                _uiState.value = PokemonDetailUiState(
                    isLoading = false,
                    pokemon = entry,
                    typeChart = chart,
                    error = if (entry == null) "Pokémon #$pokemonId not found" else null
                )
            } catch (t: Throwable) {
                _uiState.value = PokemonDetailUiState(
                    isLoading = false,
                    error = t.message ?: "Failed to load Pokémon details"
                )
            }
        }
    }

    companion object {
        fun factory(pokemonId: Int, repository: PokedexRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PokemonDetailViewModel(pokemonId, repository) as T
                }
            }
    }
}

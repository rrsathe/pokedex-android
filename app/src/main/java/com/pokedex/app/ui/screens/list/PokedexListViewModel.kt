package com.pokedex.app.ui.screens.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pokedex.app.data.PokedexRepository
import com.pokedex.app.domain.logic.PokemonFilterEngine
import com.pokedex.app.domain.model.FilterState
import com.pokedex.app.domain.model.GENERATIONS
import com.pokedex.app.domain.model.HeightBucket
import com.pokedex.app.domain.model.PokemonEntry
import com.pokedex.app.domain.model.PokemonType
import com.pokedex.app.domain.model.SortOption
import com.pokedex.app.domain.model.WeightBucket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokedexListUiState(
    val isLoading: Boolean = true,
    val filteredPokemon: List<PokemonEntry> = emptyList(),
    val filterState: FilterState = FilterState(),
    val activeFilterCount: Int = 0,
    val catalogMaxId: Int = 1025,
    val starterSpritesByGen: Map<Int, List<PokemonEntry>> = emptyMap(),
    val error: String? = null
)

class PokedexListViewModel(
    private val repository: PokedexRepository
) : ViewModel() {

    private var allPokemon: List<PokemonEntry> = emptyList()
    private val _uiState = MutableStateFlow(PokedexListUiState())
    val uiState: StateFlow<PokedexListUiState> = _uiState.asStateFlow()

    init {
        loadCatalog()
    }

    private fun loadCatalog() {
        viewModelScope.launch {
            try {
                val entries = repository.getAllPokemon()
                allPokemon = entries
                val maxId = entries.maxOfOrNull { it.id } ?: 1025
                val byId = entries.associateBy { it.id }
                val starters = GENERATIONS.associate { gen ->
                    gen.number to gen.starters.mapNotNull { byId[it] }
                }
                val initialFilter = FilterState(idRange = 1..maxId)
                _uiState.value = PokedexListUiState(
                    isLoading = false,
                    filteredPokemon = PokemonFilterEngine.filterAndSort(entries, initialFilter, maxId),
                    filterState = initialFilter,
                    activeFilterCount = 0,
                    catalogMaxId = maxId,
                    starterSpritesByGen = starters
                )
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(isLoading = false, error = t.message ?: "Failed to load Pokédex catalog")
                }
            }
        }
    }

    fun updateQuery(query: String) {
        applyFilter { it.copy(query = query) }
    }

    fun updateSort(sort: SortOption) {
        applyFilter { it.copy(sort = sort) }
    }

    fun updateGeneration(generation: Int?) {
        applyFilter { it.copy(generation = generation) }
    }

    fun applyAdvancedFilter(next: FilterState) {
        applyFilter { next }
    }

    fun removeTypeFilter(type: PokemonType) {
        applyFilter { it.copy(selectedTypes = it.selectedTypes - type) }
    }

    fun removeWeaknessFilter(type: PokemonType) {
        applyFilter { it.copy(selectedWeaknesses = it.selectedWeaknesses - type) }
    }

    fun removeHeightFilter(bucket: HeightBucket) {
        applyFilter { it.copy(selectedHeights = it.selectedHeights - bucket) }
    }

    fun removeWeightFilter(bucket: WeightBucket) {
        applyFilter { it.copy(selectedWeights = it.selectedWeights - bucket) }
    }

    fun resetIdRange() {
        applyFilter { it.copy(idRange = 1.._uiState.value.catalogMaxId) }
    }

    fun clearAllFilters() {
        val maxId = _uiState.value.catalogMaxId
        applyFilter { FilterState(idRange = 1..maxId) }
    }

    private fun applyFilter(transform: (FilterState) -> FilterState) {
        _uiState.update { current ->
            val nextFilter = transform(current.filterState)
            val filtered = PokemonFilterEngine.filterAndSort(
                items = allPokemon,
                state = nextFilter,
                catalogMaxId = current.catalogMaxId
            )
            current.copy(
                filterState = nextFilter,
                filteredPokemon = filtered,
                activeFilterCount = PokemonFilterEngine.activeFilterCount(
                    nextFilter,
                    current.catalogMaxId
                )
            )
        }
    }

    companion object {
        fun factory(repository: PokedexRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PokedexListViewModel(repository) as T
                }
            }
    }
}

package com.pokedex.app

import com.pokedex.app.domain.logic.PokemonFilterEngine
import com.pokedex.app.domain.model.EvolutionNode
import com.pokedex.app.domain.model.FilterState
import com.pokedex.app.domain.model.HeightBucket
import com.pokedex.app.domain.model.PokemonEntry
import com.pokedex.app.domain.model.PokemonType
import com.pokedex.app.domain.model.SortOption
import com.pokedex.app.domain.model.StatValues
import com.pokedex.app.domain.model.TrainingInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PokemonFilterEngineTest {

    private fun entry(
        id: Int,
        name: String,
        gen: Int,
        types: List<PokemonType>,
        weaknesses: List<PokemonType>,
        height: Double,
        weight: Double
    ) = PokemonEntry(
        id = id,
        slug = name.lowercase(),
        name = name,
        generation = gen,
        types = types,
        heightMeters = height,
        weightKg = weight,
        genus = "",
        flavorText = "",
        abilities = emptyList(),
        training = TrainingInfo("None", 45, 70, 64, "Medium Slow"),
        baseStats = StatValues(45, 49, 49, 65, 65, 45),
        weaknesses = weaknesses,
        spriteUrl = "https://example.com/$id.png",
        evolutionChainId = id,
        evolutionChain = EvolutionNode(id, name.lowercase(), name, "")
    )

    private val fixtures = listOf(
        entry(1, "Bulbasaur", 1, listOf(PokemonType.GRASS, PokemonType.POISON), listOf(PokemonType.FIRE, PokemonType.FLYING), 0.7, 6.9),
        entry(4, "Charmander", 1, listOf(PokemonType.FIRE), listOf(PokemonType.WATER, PokemonType.GROUND, PokemonType.ROCK), 0.6, 8.5),
        entry(6, "Charizard", 1, listOf(PokemonType.FIRE, PokemonType.FLYING), listOf(PokemonType.WATER, PokemonType.ELECTRIC, PokemonType.ROCK), 1.7, 90.5),
        entry(143, "Snorlax", 1, listOf(PokemonType.NORMAL), listOf(PokemonType.FIGHTING), 2.1, 460.0),
        entry(152, "Chikorita", 2, listOf(PokemonType.GRASS), listOf(PokemonType.FIRE), 0.9, 6.4)
    )

    @Test
    fun `matches Charmander via #4 004 4 and char`() {
        for (q in listOf("#4", "004", "4", "char")) {
            val res = PokemonFilterEngine.filterAndSort(fixtures, FilterState(query = q))
            assertTrue("Expected Charmander for query $q", res.any { it.id == 4 })
        }
    }

    @Test
    fun `swapped ID range clamps safely`() {
        assertEquals(10..100, PokemonFilterEngine.clampRange(100, 10, 1025))
        assertEquals(1..151, PokemonFilterEngine.clampRange(-5, 999, 151))
    }

    @Test
    fun `applies OR within height buckets and AND across facets`() {
        val res = PokemonFilterEngine.filterAndSort(
            fixtures,
            FilterState(
                selectedHeights = listOf(HeightBucket.SHORT, HeightBucket.TALL),
                selectedWeaknesses = listOf(PokemonType.FIGHTING, PokemonType.WATER)
            )
        )
        assertEquals(listOf(4, 143), res.map { it.id })
    }

    @Test
    fun `sorts deterministically across all 4 modes and counts active filters`() {
        assertEquals(
            listOf(152, 143, 6, 4, 1),
            PokemonFilterEngine.filterAndSort(fixtures, FilterState(sort = SortOption.ID_DESC)).map { it.id }
        )
        assertEquals(
            listOf("Bulbasaur", "Charizard", "Charmander", "Chikorita", "Snorlax"),
            PokemonFilterEngine.filterAndSort(fixtures, FilterState(sort = SortOption.NAME_ASC)).map { it.name }
        )
        assertEquals(
            listOf("Snorlax", "Chikorita", "Charmander", "Charizard", "Bulbasaur"),
            PokemonFilterEngine.filterAndSort(fixtures, FilterState(sort = SortOption.NAME_DESC)).map { it.name }
        )

        val state = FilterState(
            query = "char",
            sort = SortOption.NAME_ASC,
            generation = 1,
            selectedTypes = listOf(PokemonType.FIRE),
            idRange = 2..100
        )
        assertEquals(3, PokemonFilterEngine.activeFilterCount(state, 1025))
    }
}

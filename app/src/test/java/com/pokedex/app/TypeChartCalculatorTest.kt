package com.pokedex.app

import com.pokedex.app.domain.logic.TypeChart
import com.pokedex.app.domain.logic.TypeChartCalculator
import com.pokedex.app.domain.model.PokemonType
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class TypeChartCalculatorTest {

    private fun loadChart(): TypeChart {
        val candidates = listOf(
            File("src/main/assets/type_chart.json"),
            File("app/src/main/assets/type_chart.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("type_chart.json not found in ${File(".").absolutePath}")
        return Json.decodeFromString(file.readText(Charsets.UTF_8))
    }

    @Test
    fun `computes single type multipliers for Charmander fire`() {
        val chart = loadChart()
        val mult = TypeChartCalculator.getDefenseMultipliers(listOf(PokemonType.FIRE), chart)
        assertEquals(0.5, mult[PokemonType.BUG]!!, 0.001)
        assertEquals(0.5, mult[PokemonType.STEEL]!!, 0.001)
        assertEquals(0.5, mult[PokemonType.FIRE]!!, 0.001)
        assertEquals(0.5, mult[PokemonType.GRASS]!!, 0.001)
        assertEquals(0.5, mult[PokemonType.ICE]!!, 0.001)
        assertEquals(0.5, mult[PokemonType.FAIRY]!!, 0.001)
        assertEquals(2.0, mult[PokemonType.GROUND]!!, 0.001)
        assertEquals(2.0, mult[PokemonType.ROCK]!!, 0.001)
        assertEquals(2.0, mult[PokemonType.WATER]!!, 0.001)
        assertEquals(1.0, mult[PokemonType.NORMAL]!!, 0.001)
    }

    @Test
    fun `computes 4x 0_25x and 0x multipliers for Charizard fire flying`() {
        val chart = loadChart()
        val mult = TypeChartCalculator.getDefenseMultipliers(
            listOf(PokemonType.FIRE, PokemonType.FLYING),
            chart
        )
        assertEquals(4.0, mult[PokemonType.ROCK]!!, 0.001)
        assertEquals(0.0, mult[PokemonType.GROUND]!!, 0.001)
        assertEquals(0.25, mult[PokemonType.GRASS]!!, 0.001)
        assertEquals(0.25, mult[PokemonType.BUG]!!, 0.001)
    }

    @Test
    fun `keeps dual type immunities at 0x for Gengar ghost poison`() {
        val chart = loadChart()
        val mult = TypeChartCalculator.getDefenseMultipliers(
            listOf(PokemonType.GHOST, PokemonType.POISON),
            chart
        )
        assertEquals(0.0, mult[PokemonType.NORMAL]!!, 0.001)
        assertEquals(0.0, mult[PokemonType.FIGHTING]!!, 0.001)
    }

    @Test
    fun `formats multipliers concisely`() {
        assertEquals("0", TypeChartCalculator.formatMultiplier(0.0))
        assertEquals("¼", TypeChartCalculator.formatMultiplier(0.25))
        assertEquals("½", TypeChartCalculator.formatMultiplier(0.5))
        assertEquals("", TypeChartCalculator.formatMultiplier(1.0))
        assertEquals("2", TypeChartCalculator.formatMultiplier(2.0))
        assertEquals("4", TypeChartCalculator.formatMultiplier(4.0))
    }
}

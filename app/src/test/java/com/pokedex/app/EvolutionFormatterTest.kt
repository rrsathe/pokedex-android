package com.pokedex.app

import com.pokedex.app.domain.logic.EvolutionFormatter
import com.pokedex.app.domain.model.EvolutionCondition
import com.pokedex.app.domain.model.EvolutionNode
import com.pokedex.app.domain.model.PokemonEntry
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class EvolutionFormatterTest {

    private val json = Json { ignoreUnknownKeys = true }

    private fun loadPokedex(): List<PokemonEntry> {
        val candidates = listOf(
            File("src/main/assets/pokedex.json"),
            File("app/src/main/assets/pokedex.json")
        )
        val file = candidates.firstOrNull { it.exists() }
            ?: error("pokedex.json not found in ${File(".").absolutePath}")
        return json.decodeFromString(file.readText(Charsets.UTF_8))
    }

    @Test
    fun `flattens Bulbasaur 3-stage linear chain`() {
        val bulbasaur = loadPokedex().first { it.id == 1 }
        assertFalse(EvolutionFormatter.isSingleStage(bulbasaur.evolutionChain))
        val edges = EvolutionFormatter.flattenEvolutionEdges(bulbasaur.evolutionChain)
        assertEquals(2, edges.size)
        assertEquals("Bulbasaur", edges[0].from.name)
        assertEquals("Ivysaur", edges[0].to.name)
        assertEquals("Ivysaur", edges[1].from.name)
        assertEquals("Venusaur", edges[1].to.name)
    }

    @Test
    fun `handles Tauros single-stage Pokemon`() {
        val tauros = loadPokedex().first { it.id == 128 }
        assertTrue(EvolutionFormatter.isSingleStage(tauros.evolutionChain))
        assertTrue(EvolutionFormatter.flattenEvolutionEdges(tauros.evolutionChain).isEmpty())
    }

    @Test
    fun `flattens Eevee 8-branch fan-out`() {
        val eevee = loadPokedex().first { it.id == 133 }
        val edges = EvolutionFormatter.flattenEvolutionEdges(eevee.evolutionChain)
        assertEquals(8, edges.size)
        assertTrue(edges.all { it.from.dexNumber == 133 })
    }

    @Test
    fun `guards against cyclic nodes`() {
        val b = EvolutionNode(
            dexNumber = 9992,
            slug = "b",
            name = "B",
            spriteUrl = "",
            conditions = listOf(EvolutionCondition("Lv. 20", "level-up")),
            evolvesTo = listOf(EvolutionNode(9991, "a", "A", ""))
        )
        val a = EvolutionNode(9991, "a", "A", "", evolvesTo = listOf(b))
        val edges = EvolutionFormatter.flattenEvolutionEdges(a)
        assertEquals(2, edges.size)
    }
}

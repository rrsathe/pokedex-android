package com.pokedex.app.data

import android.content.Context
import com.pokedex.app.domain.logic.TypeChart
import com.pokedex.app.domain.model.PokemonEntry
import com.pokedex.app.domain.model.PokemonType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class PokedexRepository(private val appContext: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val loadMutex = Mutex()
    private var cachedEntries: List<PokemonEntry>? = null
    private var cachedById: Map<Int, PokemonEntry>? = null
    private var cachedTypeChart: TypeChart? = null

    suspend fun getAllPokemon(): List<PokemonEntry> {
        ensureLoaded()
        return cachedEntries ?: emptyList()
    }

    suspend fun getPokemonById(id: Int): PokemonEntry? {
        ensureLoaded()
        return cachedById?.get(id)
    }

    suspend fun getTypeChart(): TypeChart {
        ensureLoaded()
        return cachedTypeChart ?: emptyMap()
    }

    private suspend fun ensureLoaded() {
        if (cachedEntries != null && cachedTypeChart != null) return
        loadMutex.withLock {
            if (cachedEntries != null && cachedTypeChart != null) return@withLock
            withContext(Dispatchers.IO) {
                val pokedexJson = appContext.assets.open("pokedex.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }
                val chartJson = appContext.assets.open("type_chart.json")
                    .bufferedReader(Charsets.UTF_8)
                    .use { it.readText() }

                val entries = json.decodeFromString<List<PokemonEntry>>(pokedexJson)
                val chart = json.decodeFromString<Map<PokemonType, Map<PokemonType, Double>>>(chartJson)

                cachedEntries = entries
                cachedById = entries.associateBy { it.id }
                cachedTypeChart = chart
            }
        }
    }
}

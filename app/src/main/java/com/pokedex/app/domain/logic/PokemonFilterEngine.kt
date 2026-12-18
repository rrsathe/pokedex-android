package com.pokedex.app.domain.logic

import com.pokedex.app.domain.model.FilterState
import com.pokedex.app.domain.model.HeightBucket
import com.pokedex.app.domain.model.PokemonEntry
import com.pokedex.app.domain.model.SortOption
import com.pokedex.app.domain.model.WeightBucket

object PokemonFilterEngine {

    private val NUMERIC_QUERY_REGEX = Regex("^#?(\\d+)$")

    fun heightBucket(heightMeters: Double): HeightBucket = when {
        heightMeters < 1.0 -> HeightBucket.SHORT
        heightMeters <= 2.0 -> HeightBucket.MEDIUM
        else -> HeightBucket.TALL
    }

    fun weightBucket(weightKg: Double): WeightBucket = when {
        weightKg < 20.0 -> WeightBucket.LIGHT
        weightKg <= 100.0 -> WeightBucket.MEDIUM
        else -> WeightBucket.HEAVY
    }

    fun clampRange(start: Int, end: Int, catalogMaxId: Int): IntRange {
        val safeMax = catalogMaxId.coerceAtLeast(1)
        val a = start.coerceIn(1, safeMax)
        val b = end.coerceIn(1, safeMax)
        return if (a <= b) a..b else b..a
    }

    fun matchesQuery(entry: PokemonEntry, rawQuery: String): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return true
        if (entry.name.contains(q, ignoreCase = true)) return true

        val numMatch = NUMERIC_QUERY_REGEX.matchEntire(q) ?: return false
        val rawDigits = numMatch.groupValues[1]
        val parsed = rawDigits.toIntOrNull() ?: return false
        return if (rawDigits.startsWith("0")) {
            entry.id == parsed || entry.id.toString().padStart(3, '0').contains(rawDigits)
        } else {
            entry.id == parsed || entry.id.toString().contains(parsed.toString())
        }
    }

    fun filterAndSort(
        items: List<PokemonEntry>,
        state: FilterState,
        catalogMaxId: Int = 1025
    ): List<PokemonEntry> {
        val safeRange = clampRange(state.idRange.first, state.idRange.last, catalogMaxId)

        val filtered = items.filter { entry ->
            if (!matchesQuery(entry, state.query)) return@filter false
            if (state.generation != null && entry.generation != state.generation) return@filter false
            if (entry.id !in safeRange) return@filter false

            // Within-facet AND for types
            if (state.selectedTypes.isNotEmpty() &&
                !state.selectedTypes.all { it in entry.types }
            ) {
                return@filter false
            }

            // Within-facet OR for weaknesses
            if (state.selectedWeaknesses.isNotEmpty() &&
                !state.selectedWeaknesses.any { it in entry.weaknesses }
            ) {
                return@filter false
            }

            // Within-facet OR for height buckets
            if (state.selectedHeights.isNotEmpty() &&
                heightBucket(entry.heightMeters) !in state.selectedHeights
            ) {
                return@filter false
            }

            // Within-facet OR for weight buckets
            if (state.selectedWeights.isNotEmpty() &&
                weightBucket(entry.weightKg) !in state.selectedWeights
            ) {
                return@filter false
            }

            true
        }

        return when (state.sort) {
            SortOption.ID_ASC -> filtered.sortedBy { it.id }
            SortOption.ID_DESC -> filtered.sortedByDescending { it.id }
            SortOption.NAME_ASC -> filtered.sortedWith(
                compareBy<PokemonEntry> { it.name.lowercase() }.thenBy { it.id }
            )
            SortOption.NAME_DESC -> filtered.sortedWith(
                compareByDescending<PokemonEntry> { it.name.lowercase() }.thenBy { it.id }
            )
        }
    }

    fun activeFilterCount(state: FilterState, catalogMaxId: Int): Int {
        val safeMax = catalogMaxId.coerceAtLeast(1)
        val safeRange = clampRange(state.idRange.first, state.idRange.last, safeMax)
        var count = 0
        if (state.generation != null) count++
        count += state.selectedTypes.size
        count += state.selectedWeaknesses.size
        count += state.selectedHeights.size
        count += state.selectedWeights.size
        if (safeRange.first > 1 || safeRange.last < safeMax) count++
        return count
    }
}

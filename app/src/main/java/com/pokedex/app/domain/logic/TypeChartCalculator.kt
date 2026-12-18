package com.pokedex.app.domain.logic

import com.pokedex.app.domain.model.PokemonType

typealias TypeChart = Map<PokemonType, Map<PokemonType, Double>>

object TypeChartCalculator {

    fun getDefenseMultipliers(
        types: List<PokemonType>,
        chart: TypeChart
    ): Map<PokemonType, Double> {
        return PokemonType.entries.associateWith { atk ->
            var mult = 1.0
            for (def in types) {
                val factor = chart[atk]?.get(def) ?: 1.0
                if (factor == 0.0) {
                    mult = 0.0
                    break
                }
                mult *= factor
            }
            mult
        }
    }

    fun getWeaknesses(
        types: List<PokemonType>,
        chart: TypeChart
    ): List<PokemonType> {
        val multipliers = getDefenseMultipliers(types, chart)
        return PokemonType.entries.filter { (multipliers[it] ?: 1.0) > 1.0 }
    }

    fun formatMultiplier(multiplier: Double): String = when (multiplier) {
        0.0 -> "0"
        0.25 -> "¼"
        0.5 -> "½"
        1.0 -> ""
        2.0 -> "2"
        4.0 -> "4"
        else -> multiplier.toString()
    }
}

package com.pokedex.app.domain.logic

import com.pokedex.app.domain.model.StatValues
import java.util.Locale
import kotlin.math.floor
import kotlin.math.roundToInt

data class StatRow(
    val label: String,
    val base: Int,
    val min: Int,
    val max: Int,
    val barFraction: Float
)

object StatCalculator {

    fun calcLv100Hp(baseHp: Int, id: Int? = null): Pair<Int, Int> {
        if (baseHp == 1 || id == 292) return 1 to 1
        val min = 2 * baseHp + 110
        val max = 2 * baseHp + 204
        return min to max
    }

    fun calcLv100Stat(base: Int): Pair<Int, Int> {
        val min = floor((2 * base + 5) * 0.9).toInt()
        val max = floor((2 * base + 99) * 1.1).toInt()
        return min to max
    }

    fun statTotal(stats: StatValues): Int =
        stats.hp + stats.attack + stats.defense + stats.specialAttack + stats.specialDefense + stats.speed

    fun statRows(stats: StatValues, id: Int? = null): List<StatRow> {
        val (hpMin, hpMax) = calcLv100Hp(stats.hp, id)
        val entries = listOf(
            Triple("HP", stats.hp, hpMin to hpMax),
            Triple("Attack", stats.attack, calcLv100Stat(stats.attack)),
            Triple("Defense", stats.defense, calcLv100Stat(stats.defense)),
            Triple("Sp. Atk", stats.specialAttack, calcLv100Stat(stats.specialAttack)),
            Triple("Sp. Def", stats.specialDefense, calcLv100Stat(stats.specialDefense)),
            Triple("Speed", stats.speed, calcLv100Stat(stats.speed))
        )
        return entries.map { (label, base, range) ->
            StatRow(
                label = label,
                base = base,
                min = range.first,
                max = range.second,
                barFraction = (base / 180f).coerceIn(0f, 1f)
            )
        }
    }

    fun formatHeight(heightMeters: Double): String {
        val totalInches = (heightMeters * 39.3700787).roundToInt()
        val feet = totalInches / 12
        val inches = (totalInches % 12).toString().padStart(2, '0')
        return String.format(Locale.US, "%.1fm (%d'%s\")", heightMeters, feet, inches)
    }

    fun formatWeight(weightKg: Double): String {
        val lbs = weightKg * 2.20462262
        return String.format(Locale.US, "%.1fkg (%.1f lbs)", weightKg, lbs)
    }

    fun formatCatchRatePercent(catchRate: Int): String {
        // Uses simplified classic Pokédex display ratio (a / 255 with a = catchRate / 3)
        val pct = if (catchRate <= 0) 0.0 else ((catchRate / 3.0) / 255.0) * 100.0
        return String.format(Locale.US, "%.1f%%", pct)
    }

    fun formatCatchRateDisplay(catchRate: Int): String =
        "$catchRate (${formatCatchRatePercent(catchRate)} with PokéBall, full HP)"

    fun formatDexNumber(id: Int): String =
        "#${id.toString().padStart(3, '0')}"
}

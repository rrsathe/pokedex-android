package com.pokedex.app.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class PokemonType {
    @SerialName("normal") NORMAL,
    @SerialName("fire") FIRE,
    @SerialName("water") WATER,
    @SerialName("electric") ELECTRIC,
    @SerialName("grass") GRASS,
    @SerialName("ice") ICE,
    @SerialName("fighting") FIGHTING,
    @SerialName("poison") POISON,
    @SerialName("ground") GROUND,
    @SerialName("flying") FLYING,
    @SerialName("psychic") PSYCHIC,
    @SerialName("bug") BUG,
    @SerialName("rock") ROCK,
    @SerialName("ghost") GHOST,
    @SerialName("dragon") DRAGON,
    @SerialName("dark") DARK,
    @SerialName("steel") STEEL,
    @SerialName("fairy") FAIRY;

    val displayName: String
        get() = name.lowercase().replaceFirstChar { it.uppercaseChar() }
}

@Serializable
data class StatValues(
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val specialAttack: Int,
    val specialDefense: Int,
    val speed: Int
)

@Serializable
data class AbilityInfo(
    val name: String,
    val isHidden: Boolean,
    val slot: Int
)

@Serializable
data class TrainingInfo(
    val evYield: String,
    val catchRate: Int,
    val baseFriendship: Int? = null,
    val baseExp: Int? = null,
    val growthRate: String
)

@Serializable
data class EvolutionCondition(
    val label: String,
    val trigger: String
)

@Serializable
data class EvolutionNode(
    val dexNumber: Int,
    val slug: String,
    val name: String,
    val spriteUrl: String,
    val conditions: List<EvolutionCondition> = emptyList(),
    val evolvesTo: List<EvolutionNode> = emptyList()
)

@Serializable
data class PokemonEntry(
    val id: Int,
    val slug: String,
    val name: String,
    val generation: Int,
    val types: List<PokemonType>,
    val heightMeters: Double,
    val weightKg: Double,
    val genus: String,
    val flavorText: String,
    val abilities: List<AbilityInfo>,
    val training: TrainingInfo,
    val baseStats: StatValues,
    val weaknesses: List<PokemonType>,
    val spriteUrl: String,
    val evolutionChainId: Int,
    val evolutionChain: EvolutionNode
)

data class GenerationMeta(
    val number: Int,
    val roman: String,
    val label: String,
    val region: String,
    val starters: List<Int>
)

val GENERATIONS: List<GenerationMeta> = listOf(
    GenerationMeta(1, "I", "Generation I", "Kanto", listOf(1, 4, 7)),
    GenerationMeta(2, "II", "Generation II", "Johto", listOf(152, 155, 158)),
    GenerationMeta(3, "III", "Generation III", "Hoenn", listOf(252, 255, 258)),
    GenerationMeta(4, "IV", "Generation IV", "Sinnoh", listOf(387, 390, 393)),
    GenerationMeta(5, "V", "Generation V", "Unova", listOf(495, 498, 501)),
    GenerationMeta(6, "VI", "Generation VI", "Kalos", listOf(650, 653, 656)),
    GenerationMeta(7, "VII", "Generation VII", "Alola", listOf(722, 725, 728)),
    GenerationMeta(8, "VIII", "Generation VIII", "Galar & Hisui", listOf(810, 813, 816)),
    GenerationMeta(9, "IX", "Generation IX", "Paldea", listOf(906, 909, 912))
)

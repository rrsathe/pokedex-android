package com.pokedex.app.domain.model

enum class HeightBucket(val label: String, val hint: String) {
    SHORT("Short", "< 1m"),
    MEDIUM("Medium", "1–2m"),
    TALL("Tall", "> 2m")
}

enum class WeightBucket(val label: String, val hint: String) {
    LIGHT("Light", "< 20kg"),
    MEDIUM("Medium", "20–100kg"),
    HEAVY("Heavy", "> 100kg")
}

enum class SortOption(val label: String) {
    ID_ASC("Smallest number first"),
    ID_DESC("Highest number first"),
    NAME_ASC("A-Z"),
    NAME_DESC("Z-A")
}

data class FilterState(
    val query: String = "",
    val generation: Int? = null,
    val selectedTypes: List<PokemonType> = emptyList(),
    val selectedWeaknesses: List<PokemonType> = emptyList(),
    val selectedHeights: List<HeightBucket> = emptyList(),
    val selectedWeights: List<WeightBucket> = emptyList(),
    val idRange: IntRange = 1..1025,
    val sort: SortOption = SortOption.ID_ASC
)

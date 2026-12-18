package com.pokedex.tools

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration
import kotlin.math.min
import kotlin.random.Random

private const val POKEAPI_BASE = "https://pokeapi.co/api/v2"

private val STANDARD_TYPES = listOf(
    "normal", "fire", "water", "electric", "grass", "ice",
    "fighting", "poison", "ground", "flying", "psychic", "bug",
    "rock", "ghost", "dragon", "dark", "steel", "fairy"
)

private val json = Json {
    ignoreUnknownKeys = true
    isLenient = true
}

private val prettyJson = Json {
    prettyPrint = true
}

private val compactJson = Json {
    prettyPrint = false
}

// --- Raw PokéAPI DTOs ---

@Serializable
data class NamedRef(val name: String, val url: String = "")

@Serializable
data class RawTypeResponse(
    val name: String,
    @SerialName("damage_relations") val damageRelations: DamageRelations
) {
    @Serializable
    data class DamageRelations(
        @SerialName("double_damage_to") val doubleDamageTo: List<NamedRef> = emptyList(),
        @SerialName("half_damage_to") val halfDamageTo: List<NamedRef> = emptyList(),
        @SerialName("no_damage_to") val noDamageTo: List<NamedRef> = emptyList()
    )
}

@Serializable
data class RawSpeciesListResponse(val count: Int)

@Serializable
data class RawSpeciesResponse(
    val id: Int,
    val name: String,
    @SerialName("capture_rate") val captureRate: Int = 0,
    @SerialName("base_happiness") val baseHappiness: Int? = null,
    val generation: NamedRef,
    @SerialName("growth_rate") val growthRate: NamedRef,
    @SerialName("evolution_chain") val evolutionChain: UrlRef,
    val names: List<LocalizedName> = emptyList(),
    val genera: List<LocalizedGenus> = emptyList(),
    @SerialName("flavor_text_entries") val flavorTextEntries: List<FlavorTextEntry> = emptyList(),
    val varieties: List<Variety> = emptyList()
) {
    @Serializable
    data class UrlRef(val url: String)

    @Serializable
    data class LocalizedName(val language: NamedRef, val name: String)

    @Serializable
    data class LocalizedGenus(val language: NamedRef, val genus: String)

    @Serializable
    data class FlavorTextEntry(
        val language: NamedRef,
        @SerialName("flavor_text") val flavorText: String
    )

    @Serializable
    data class Variety(
        @SerialName("is_default") val isDefault: Boolean,
        val pokemon: NamedRef
    )
}

@Serializable
data class RawPokemonResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    @SerialName("base_experience") val baseExperience: Int? = null,
    val types: List<TypeSlot> = emptyList(),
    val abilities: List<AbilitySlot> = emptyList(),
    val stats: List<StatSlot> = emptyList(),
    val sprites: Sprites
) {
    @Serializable
    data class TypeSlot(val slot: Int, val type: NamedRef)

    @Serializable
    data class AbilitySlot(
        val slot: Int,
        @SerialName("is_hidden") val isHidden: Boolean,
        val ability: NamedRef
    )

    @Serializable
    data class StatSlot(
        @SerialName("base_stat") val baseStat: Int,
        val effort: Int,
        val stat: NamedRef
    )

    @Serializable
    data class Sprites(
        @SerialName("front_default") val frontDefault: String? = null,
        val other: OtherSprites? = null
    ) {
        @Serializable
        data class OtherSprites(
            @SerialName("official-artwork") val officialArtwork: Artwork? = null,
            val home: Artwork? = null
        )

        @Serializable
        data class Artwork(@SerialName("front_default") val frontDefault: String? = null)
    }
}

@Serializable
data class RawEvolutionDetail(
    val trigger: NamedRef? = null,
    @SerialName("min_level") val minLevel: Int? = null,
    val item: NamedRef? = null,
    @SerialName("held_item") val heldItem: NamedRef? = null,
    @SerialName("min_happiness") val minHappiness: Int? = null,
    @SerialName("min_affection") val minAffection: Int? = null,
    @SerialName("min_beauty") val minBeauty: Int? = null,
    @SerialName("time_of_day") val timeOfDay: String = "",
    @SerialName("known_move") val knownMove: NamedRef? = null,
    @SerialName("known_move_type") val knownMoveType: NamedRef? = null,
    val location: NamedRef? = null,
    val gender: Int? = null,
    @SerialName("needs_overworld_rain") val needsOverworldRain: Boolean = false,
    @SerialName("turn_upside_down") val turnUpsideDown: Boolean = false,
    @SerialName("relative_physical_stats") val relativePhysicalStats: Int? = null,
    @SerialName("party_species") val partySpecies: NamedRef? = null,
    @SerialName("party_type") val partyType: NamedRef? = null,
    @SerialName("trade_species") val tradeSpecies: NamedRef? = null
)

@Serializable
data class RawChainLink(
    val species: NamedRef,
    @SerialName("evolution_details") val evolutionDetails: List<RawEvolutionDetail> = emptyList(),
    @SerialName("evolves_to") val evolvesTo: List<RawChainLink> = emptyList()
)

@Serializable
data class RawEvolutionChainResponse(val id: Int, val chain: RawChainLink)

// --- Normalized Output Models ---

@Serializable
data class StatValuesOut(
    val hp: Int,
    val attack: Int,
    val defense: Int,
    val specialAttack: Int,
    val specialDefense: Int,
    val speed: Int
)

@Serializable
data class AbilityInfoOut(val name: String, val isHidden: Boolean, val slot: Int)

@Serializable
data class TrainingInfoOut(
    val evYield: String,
    val catchRate: Int,
    val baseFriendship: Int?,
    val baseExp: Int?,
    val growthRate: String
)

@Serializable
data class EvolutionConditionOut(val label: String, val trigger: String)

@Serializable
data class EvolutionNodeOut(
    val dexNumber: Int,
    val slug: String,
    val name: String,
    val spriteUrl: String,
    val conditions: List<EvolutionConditionOut>,
    val evolvesTo: List<EvolutionNodeOut>
)

@Serializable
data class PokemonEntryOut(
    val id: Int,
    val slug: String,
    val name: String,
    val generation: Int,
    val types: List<String>,
    val heightMeters: Double,
    val weightKg: Double,
    val genus: String,
    val flavorText: String,
    val abilities: List<AbilityInfoOut>,
    val training: TrainingInfoOut,
    val baseStats: StatValuesOut,
    val weaknesses: List<String>,
    val spriteUrl: String,
    val evolutionChainId: Int,
    val evolutionChain: EvolutionNodeOut
)

// --- Helpers ---

private data class CliOptions(
    val maxId: Int? = null,
    val concurrency: Int = 6,
    val refresh: Boolean = false
)

private fun parseCli(args: Array<String>): CliOptions {
    var maxId: Int? = null
    var concurrency = 6
    var refresh = false
    var i = 0
    while (i < args.size) {
        when (args[i]) {
            "--max-id" -> if (i + 1 < args.size) {
                maxId = args[++i].toIntOrNull()?.takeIf { it > 0 }
            }
            "--concurrency" -> if (i + 1 < args.size) {
                concurrency = args[++i].toIntOrNull()?.coerceIn(1, 20) ?: 6
            }
            "--refresh" -> refresh = true
        }
        i++
    }
    return CliOptions(maxId, concurrency, refresh)
}

private fun cacheFile(cacheDir: File, url: String): File {
    val key = url.removePrefix(POKEAPI_BASE).trimStart('/')
    val safe = key.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifEmpty { "root" }
    return File(cacheDir, "$safe.json")
}

private suspend inline fun <reified T> fetchJson(
    client: HttpClient,
    cacheDir: File,
    url: String,
    refresh: Boolean
): T {
    val file = cacheFile(cacheDir, url)
    if (!refresh && file.exists()) {
        return json.decodeFromString<T>(file.readText(Charsets.UTF_8))
    }

    val maxAttempts = 6
    var lastError: Throwable? = null
    for (attempt in 1..maxAttempts) {
        try {
            val req = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("User-Agent", "pokedex-android-seeder/1.0")
                .header("Accept", "application/json")
                .GET()
                .build()
            val res = client.send(req, HttpResponse.BodyHandlers.ofString(Charsets.UTF_8))
            val status = res.statusCode()
            if (status == 429 || status >= 500) {
                val retryAfter = res.headers().firstValue("retry-after").orElse(null)?.toLongOrNull()
                val baseMs = if (retryAfter != null) retryAfter * 1000L else min(30_000L, 600L shl (attempt - 1))
                delay(baseMs + Random.nextLong(350))
                continue
            }
            if (status !in 200..299) {
                error("HTTP $status for $url")
            }
            val body = res.body()
            file.writeText(body, Charsets.UTF_8)
            return json.decodeFromString<T>(body)
        } catch (t: Throwable) {
            lastError = t
            if (attempt < maxAttempts) {
                val backoff = min(20_000L, 500L shl (attempt - 1))
                delay(backoff + Random.nextLong(300))
            }
        }
    }
    throw IllegalStateException("Failed to fetch $url after $maxAttempts attempts", lastError)
}

private fun humanizeSlug(slug: String): String =
    slug.split("-")
        .filter { it.isNotEmpty() }
        .joinToString(" ") { part -> part.replaceFirstChar { it.uppercaseChar() } }

private fun parseGeneration(name: String): Int = when (name) {
    "generation-i" -> 1
    "generation-ii" -> 2
    "generation-iii" -> 3
    "generation-iv" -> 4
    "generation-v" -> 5
    "generation-vi" -> 6
    "generation-vii" -> 7
    "generation-viii" -> 8
    "generation-ix" -> 9
    else -> 1
}

private fun humanizeGrowthRate(slug: String): String = when (slug) {
    "slow" -> "Slow"
    "medium" -> "Medium Fast"
    "fast" -> "Fast"
    "medium-slow" -> "Medium Slow"
    "fast-then-very-slow" -> "Erratic"
    "slow-then-very-fast" -> "Fluctuating"
    else -> humanizeSlug(slug)
}

private fun cleanFlavorText(raw: String): String =
    raw.replace(Regex("\u00ad\n?"), "")
        .replace(Regex("[\u000c\n\r]+"), " ")
        .replace(Regex("\\s+"), " ")
        .replace(Regex("POK[eéÉ]MON"), "Pokémon")
        .trim()

private fun extractIdFromUrl(url: String): Int =
    Regex("/(\\d+)/?$").find(url)?.groupValues?.get(1)?.toIntOrNull() ?: 0

private fun formatEvolutionDetail(d: RawEvolutionDetail): EvolutionConditionOut {
    val trigger = d.trigger?.name ?: "level-up"
    val parts = mutableListOf<String>()

    when (trigger) {
        "level-up" -> when {
            d.minLevel != null -> parts.add("Lv. ${d.minLevel}")
            d.minHappiness != null -> parts.add("High Friendship")
            d.minAffection != null -> parts.add("High Affection")
            d.minBeauty != null -> parts.add("High Beauty")
            d.knownMove == null && d.knownMoveType == null && d.location == null && d.heldItem == null ->
                parts.add("Level up")
        }
        "use-item" -> if (d.item != null) parts.add(humanizeSlug(d.item.name))
        "trade" -> if (d.tradeSpecies != null) {
            parts.add("Trade for ${humanizeSlug(d.tradeSpecies.name)}")
        } else {
            parts.add("Trade")
        }
        "shed" -> parts.add("Lv. 20 (Empty party slot + Poké Ball)")
        "spin" -> parts.add("Spin holding Sweet")
        "tower-of-darkness" -> parts.add("Tower of Darkness")
        "tower-of-waters" -> parts.add("Tower of Waters")
        "three-critical-hits" -> parts.add("3 Critical Hits in 1 battle")
        "take-damage" -> parts.add("Take 49+ damage & walk under arch")
        else -> parts.add(humanizeSlug(trigger))
    }

    if (d.heldItem != null && trigger != "use-item") parts.add("holding ${humanizeSlug(d.heldItem.name)}")
    if (d.knownMove != null) parts.add("knowing ${humanizeSlug(d.knownMove.name)}")
    if (d.knownMoveType != null) parts.add("knowing ${humanizeSlug(d.knownMoveType.name)} move")
    if (d.location != null) parts.add("at ${humanizeSlug(d.location.name)}")
    if (d.timeOfDay.isNotBlank()) parts.add("(${humanizeSlug(d.timeOfDay)})")
    if (d.gender == 1) parts.add("(Female)") else if (d.gender == 2) parts.add("(Male)")
    if (d.needsOverworldRain) parts.add("(Rain)")
    if (d.turnUpsideDown) parts.add("(Upside Down)")
    when (d.relativePhysicalStats) {
        1 -> parts.add("(Atk > Def)")
        -1 -> parts.add("(Atk < Def)")
        0 -> parts.add("(Atk = Def)")
    }
    if (d.partySpecies != null) parts.add("with ${humanizeSlug(d.partySpecies.name)} in party")
    if (d.partyType != null) parts.add("with ${humanizeSlug(d.partyType.name)} type in party")

    val label = parts.joinToString(" ").trim().ifEmpty { humanizeSlug(trigger) }
    return EvolutionConditionOut(label = label, trigger = trigger)
}

fun main(args: Array<String>) = runBlocking {
    val opts = parseCli(args)
    val cacheDir = File(".cache/pokeapi").apply { mkdirs() }
    val assetsDir = File("app/src/main/assets").apply { mkdirs() }

    val client = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(15))
        .build()
    val sem = Semaphore(opts.concurrency)

    println("Fetching 18-type damage chart...")
    val typeChart = STANDARD_TYPES.associateWith {
        STANDARD_TYPES.associateWith { 1.0 }.toMutableMap()
    }
    val typeSet = STANDARD_TYPES.toSet()

    coroutineScope {
        STANDARD_TYPES.map { typeName ->
            async(Dispatchers.IO) {
                val raw = sem.withPermit {
                    fetchJson<RawTypeResponse>(client, cacheDir, "$POKEAPI_BASE/type/$typeName", opts.refresh)
                }
                val row = typeChart.getValue(typeName)
                raw.damageRelations.doubleDamageTo.forEach { if (it.name in typeSet) row[it.name] = 2.0 }
                raw.damageRelations.halfDamageTo.forEach { if (it.name in typeSet) row[it.name] = 0.5 }
                raw.damageRelations.noDamageTo.forEach { if (it.name in typeSet) row[it.name] = 0.0 }
            }
        }.awaitAll()
    }

    val listResp = fetchJson<RawSpeciesListResponse>(
        client, cacheDir, "$POKEAPI_BASE/pokemon-species?limit=0", opts.refresh
    )
    val maxId = opts.maxId?.let { min(it, listResp.count) } ?: listResp.count
    val ids = (1..maxId).toList()
    println("Seeding $maxId Pokémon species (concurrency=${opts.concurrency})...")

    val speciesMap = java.util.concurrent.ConcurrentHashMap<Int, RawSpeciesResponse>()
    val pokemonMap = java.util.concurrent.ConcurrentHashMap<Int, RawPokemonResponse>()
    val spriteMap = java.util.concurrent.ConcurrentHashMap<Int, String>()
    val chainIds = java.util.concurrent.ConcurrentHashMap.newKeySet<Int>()

    coroutineScope {
        ids.map { id ->
            async(Dispatchers.IO) {
                sem.withPermit {
                    val species = fetchJson<RawSpeciesResponse>(
                        client, cacheDir, "$POKEAPI_BASE/pokemon-species/$id", opts.refresh
                    )
                    val defaultUrl = species.varieties.firstOrNull { it.isDefault }?.pokemon?.url
                        ?: "$POKEAPI_BASE/pokemon/$id"
                    val pokemon = fetchJson<RawPokemonResponse>(client, cacheDir, defaultUrl, opts.refresh)

                    val sprite = pokemon.sprites.other?.officialArtwork?.frontDefault
                        ?: pokemon.sprites.other?.home?.frontDefault
                        ?: pokemon.sprites.frontDefault
                        ?: error("Missing sprite for #$id (${species.name})")

                    speciesMap[id] = species
                    pokemonMap[id] = pokemon
                    spriteMap[id] = sprite

                    val chainId = extractIdFromUrl(species.evolutionChain.url)
                    if (chainId > 0) chainIds.add(chainId)

                    if (id % 100 == 0 || id == maxId) {
                        println("  fetched $id/$maxId")
                    }
                }
            }
        }.awaitAll()
    }

    println("Fetching ${chainIds.size} evolution chains...")
    val chainMap = java.util.concurrent.ConcurrentHashMap<Int, RawEvolutionChainResponse>()
    coroutineScope {
        chainIds.map { cid ->
            async(Dispatchers.IO) {
                sem.withPermit {
                    val chain = fetchJson<RawEvolutionChainResponse>(
                        client, cacheDir, "$POKEAPI_BASE/evolution-chain/$cid", opts.refresh
                    )
                    chainMap[cid] = chain
                }
            }
        }.awaitAll()
    }

    fun buildEvolutionNode(link: RawChainLink, visited: Set<Int>): EvolutionNodeOut? {
        val dex = extractIdFromUrl(link.species.url)
        if (dex <= 0 || dex in visited || !speciesMap.containsKey(dex)) return null
        val nextVisited = visited + dex
        val species = speciesMap.getValue(dex)
        val displayName = species.names.firstOrNull { it.language.name == "en" }?.name
            ?: humanizeSlug(species.name)

        val seenLabels = HashSet<String>()
        val conditions = link.evolutionDetails
            .map(::formatEvolutionDetail)
            .filter { seenLabels.add(it.label) }

        val children = link.evolvesTo.mapNotNull { buildEvolutionNode(it, nextVisited) }
        return EvolutionNodeOut(
            dexNumber = dex,
            slug = species.name,
            name = displayName,
            spriteUrl = spriteMap.getValue(dex),
            conditions = conditions,
            evolvesTo = children
        )
    }

    val statLabels = mapOf(
        "hp" to "HP",
        "attack" to "Attack",
        "defense" to "Defense",
        "special-attack" to "Special Attack",
        "special-defense" to "Special Defense",
        "speed" to "Speed"
    )

    val entries = ids.map { id ->
        val species = speciesMap.getValue(id)
        val pokemon = pokemonMap.getValue(id)
        val spriteUrl = spriteMap.getValue(id)

        val displayName = species.names.firstOrNull { it.language.name == "en" }?.name
            ?: humanizeSlug(species.name)
        val genus = species.genera.firstOrNull { it.language.name == "en" }?.genus ?: ""
        val rawFlavor = species.flavorTextEntries.lastOrNull { it.language.name == "en" }?.flavorText ?: ""
        val flavorText = cleanFlavorText(rawFlavor)

        val types = pokemon.types.sortedBy { it.slot }.map { it.type.name }.take(2)
        val seenAbilities = HashSet<String>()
        val abilities = pokemon.abilities.sortedBy { it.slot }.mapNotNull { slot ->
            val name = humanizeSlug(slot.ability.name)
            if (seenAbilities.add(name)) {
                AbilityInfoOut(name = name, isHidden = slot.isHidden, slot = slot.slot)
            } else null
        }

        val statMap = pokemon.stats.associateBy { it.stat.name }
        val baseStats = StatValuesOut(
            hp = statMap["hp"]?.baseStat ?: 0,
            attack = statMap["attack"]?.baseStat ?: 0,
            defense = statMap["defense"]?.baseStat ?: 0,
            specialAttack = statMap["special-attack"]?.baseStat ?: 0,
            specialDefense = statMap["special-defense"]?.baseStat ?: 0,
            speed = statMap["speed"]?.baseStat ?: 0
        )
        val evYield = pokemon.stats
            .filter { it.effort > 0 && statLabels.containsKey(it.stat.name) }
            .joinToString(", ") { "${it.effort} ${statLabels.getValue(it.stat.name)}" }
            .ifEmpty { "None" }

        val weaknesses = STANDARD_TYPES.filter { atk ->
            var mult = 1.0
            for (def in types) mult *= typeChart.getValue(atk).getValue(def)
            mult > 1.0
        }

        val chainId = extractIdFromUrl(species.evolutionChain.url)
        val builtChain = chainMap[chainId]?.let { buildEvolutionNode(it.chain, emptySet()) }
            ?: EvolutionNodeOut(
                dexNumber = id,
                slug = species.name,
                name = displayName,
                spriteUrl = spriteUrl,
                conditions = emptyList(),
                evolvesTo = emptyList()
            )

        PokemonEntryOut(
            id = id,
            slug = species.name,
            name = displayName,
            generation = parseGeneration(species.generation.name),
            types = types,
            heightMeters = pokemon.height / 10.0,
            weightKg = pokemon.weight / 10.0,
            genus = genus,
            flavorText = flavorText,
            abilities = abilities,
            training = TrainingInfoOut(
                evYield = evYield,
                catchRate = species.captureRate,
                baseFriendship = species.baseHappiness,
                baseExp = pokemon.baseExperience,
                growthRate = humanizeGrowthRate(species.growthRate.name)
            ),
            baseStats = baseStats,
            weaknesses = weaknesses,
            spriteUrl = spriteUrl,
            evolutionChainId = chainId,
            evolutionChain = builtChain
        )
    }

    // Integrity check
    for (e in entries) {
        require(e.name.isNotBlank() && e.spriteUrl.isNotBlank() && e.types.isNotEmpty()) {
            "Invalid entry #${e.id}"
        }
        require(!Regex("[\u000c\n\r\u00ad]").containsMatchIn(e.flavorText)) {
            "Unclean flavorText for #${e.id}"
        }
    }

    File(assetsDir, "type_chart.json").writeText(prettyJson.encodeToString(typeChart), Charsets.UTF_8)
    File(assetsDir, "pokedex.json").writeText(compactJson.encodeToString(entries), Charsets.UTF_8)

    println("Done! Wrote ${entries.size} Pokémon to app/src/main/assets/pokedex.json")
}

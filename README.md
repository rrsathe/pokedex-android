<p align="center">
  <img src="docs/logo.svg" alt="Pokédex Android Logo" width="110" height="110" />
</p>

<h1 align="center">Pokédex (Android)</h1>

<p align="center">
  An offline-first native Android Pokédex application built with <strong>Kotlin</strong>, <strong>Jetpack Compose (Material 3)</strong>, and a bundled <strong>1,025-species Gen I–IX catalog</strong>.
</p>

<p align="center">
  <a href="https://github.com/rrsathe/pokedex-android/releases/latest">Download Latest APK</a>
</p>

---

## Highlights

- **Offline-First Catalog (Gen I–IX):** All 1,025 National Pokédex species and the 18×18 type effectiveness chart are bundled in `app/src/main/assets/` (`pokedex.json`, `type_chart.json`)—zero live API calls during search, filtering, sorting, or navigation.
- **Instant Search & Multi-Facet Filtering:** Search by name or National Pokédex number (`#4`, `004`, `4`, `char`), filter by Generation (I–IX), Types (AND), Weaknesses (OR), Height & Weight buckets, and ID range (`RangeSlider`), with draft-only filter sheet semantics (`Reset`, `Apply`, dismiss-to-discard).
- **4 Deterministic Sort Modes:** Smallest number first, Highest number first, A–Z, and Z–A.
- **Generations Hub:** Visual 2-column grid for Generations I–IX featuring each generation's starter trio.
- **Rich Pokémon Detail Screen:** Edge-to-edge type-colored hero with oversized name watermark, swipeable `HorizontalPager` tabs:
  - **About:** Pokédex flavor text, Species, Height (metric + imperial), Weight (metric + lbs), Abilities (including hidden abilities), Weaknesses, and Training data.
  - **Stats:** Base stat bars, Level 100 Min/Max ranges (including Shedinja `#292` 1 HP special case), Total, and 18-type **Type Defenses** multiplier strip (`0`, `¼`, `½`, `2`, `4`).
  - **Evolution:** Single-stage, linear, and branching evolution trees (e.g., Eevee's 8 branches) with condition labels and tap-to-navigate.

---

## Tech Stack & Architecture

- **UI:** Jetpack Compose (Material 3), Compose Navigation (type-safe `@Serializable` routes), `enableEdgeToEdge()`, Adaptive & Monochrome Launcher Icon (`mipmap-anydpi-v26`)
- **Images:** Coil 3 (`coil-compose` + `coil-network-okhttp`) with memory & disk caching
- **Architecture:** Unidirectional Data Flow (UDF) with `ViewModel` + `StateFlow`, pure Kotlin `domain/` layer (zero Android framework dependencies), and `kotlinx.serialization`
- **Build & Tooling:** Gradle 9.4.1 (Kotlin DSL + Version Catalog), AGP 9.1.0 (built-in Kotlin), Kotlin 2.3.21, JDK 17 bytecode target, `minSdk = 26`, `targetSdk = 36`

```text
tools/seed-pokedex/          # Pure Kotlin/JVM PokéAPI v2 seeder -> app/src/main/assets/*.json
app/src/main/
  assets/                    # Bundled pokedex.json (1,025 species) + type_chart.json
  java/com/pokedex/app/
    domain/                  # Pure Kotlin models + Stat, TypeChart, Filter, Evolution logic
    data/                    # PokedexRepository (assets loader + in-memory index)
    ui/                      # Material 3 theme, components, navigation, List/Generations/Detail screens
app/src/test/                # JVM unit tests (StatCalculator, TypeChartCalculator, FilterEngine, EvolutionFormatter)
```

---

## Build, Seed & Test

```powershell
# Run JVM unit tests
.\gradlew.bat :app:testDebugUnitTest

# Run Android Lint & assemble debug APK
.\gradlew.bat :app:lintDebug :app:assembleDebug

# Assemble release APK
.\gradlew.bat :app:assembleRelease

# Re-seed Pokédex data from PokéAPI v2 (optional smoke seed: --args="--max-id 151")
.\gradlew.bat :tools:seed-pokedex:run
```

> **Note:** To produce a signed release APK locally, create a gitignored `keystore.properties` in the project root pointing to your `.jks` keystore (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`).

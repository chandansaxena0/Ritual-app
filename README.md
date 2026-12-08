# Ritual

A minimal, offline-first Android habit tracker built with Kotlin, Jetpack Compose, Material 3, and Room.

## Concept

Each habit starts as a seed (`🌱`) and grows over 7 consecutive days:

- **Day 1:** 🌱 Seed
- **Day 3:** 🌿 Leafing
- **Day 5:** 🪴 Potted
- **Day 7:** 🌳 Blooming

Miss a day, and your plant wilts back one stage (`🌳 → 🪴 → 🌿 → 🌱`).

## Tech Stack

- Kotlin + Jetpack Compose + Material 3
- Built-in Compose animations (`animateFloatAsState`, `AnimatedVisibility`, `Crossfade`)
- Room Database (100% offline, no internet permission)
- ViewModel + StateFlow + Coroutines
- `minSdk 24`, `targetSdk 34`

## Building

```bash
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

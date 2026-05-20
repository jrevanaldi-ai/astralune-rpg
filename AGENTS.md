# Repository Guidelines

## Project Structure & Module Organization
This repository is an Android-first LibGDX Java project with two Gradle modules:
- `core/`: shared game logic (`core/src/main/java/com/astralune/mmorpg/core`) and runtime assets (`core/src/main/assets`).
- `android/`: Android launcher/app packaging (`android/src/main/java`, `android/src/main/res`, `android/src/main/AndroidManifest.xml`).

Asset intake and attribution files live in `third_party_assets/`, `tmp/`, and `ASSET_SOURCES.md`. Keep gameplay-ready assets in `core/src/main/assets/open_assets/...`.

## Build, Test, and Development Commands
Run commands from repo root:
- `./gradlew :android:assembleDebug`: build debug APK (`android/build/outputs/apk/debug/android-debug.apk`).
- `./gradlew :android:installDebug`: install debug build to a connected device/emulator.
- `./gradlew build`: run project build tasks for all modules.
- `./gradlew test`: run JVM/unit test tasks (`core:test`, Android unit-test variants when present).
- `./gradlew :android:lint`: run Android lint checks.
- `./gradlew clean`: remove Gradle build outputs.

## Coding Style & Naming Conventions
- Language level: Java 17 (configured in `core` and `android`).
- Indentation: 4 spaces; avoid tabs.
- Packages: lowercase (`com.astralune.mmorpg...`).
- Classes: `PascalCase` (`WorldScreen`), methods/fields: `camelCase`, constants: `UPPER_SNAKE_CASE`.
- Keep screen/gameplay logic in `core`; keep platform-specific code in `android`.
- Use descriptive asset names and folder grouping by type (example: `open_assets/icons/coin.png`).

## Testing Guidelines
No dedicated test suite is currently checked in. Minimum pre-PR quality gate is:
1. `./gradlew build`
2. `./gradlew :android:lint`

When adding non-trivial logic, create tests under `core/src/test/java` with class names ending in `Test` (example: `WorldGenerationTest`).

## Commit & Pull Request Guidelines
Git history is not available in this workspace snapshot, so no established commit pattern can be inferred. Use imperative, scoped commit subjects (for example, `core: adjust player collision bounds`).

For pull requests, include:
- What changed and why.
- Modules/paths touched.
- Validation performed (commands run, device/emulator tested).
- Screenshots or short video for visible gameplay/UI updates.

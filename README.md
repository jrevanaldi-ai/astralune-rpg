# Astralune MMORPG (Android-First Prototype)

Fresh Android-first LibGDX project in Java.

## Current Playable Slice

- Top-down pixel world with collision
- Handcrafted map layout (roads, plaza, cliffs, ruins)
- Rural/village map visual style (Mushroom Village CC0 tileset)
- Visible character sprite
- Touch joystick control
- Action button (interact/loot)
- Menu button (inventory panel toggle)
- Offline economy loop (`coin` / `crystal`)
- Open-source asset pack integration
- Environment props from user asset packs: trees, rocks, bushes

## Build APK

```bash
./gradlew :android:assembleDebug
```

APK output:

`android/build/outputs/apk/debug/android-debug.apk`

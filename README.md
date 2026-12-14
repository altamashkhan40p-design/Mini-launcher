# MiniLauncher

A starter Android project for a Minecraft Java launcher, written in Kotlin with Jetpack Compose.

## What works

- Fetches the official version list from Mojang (releases, snapshots, old versions)
- Downloads a version's client jar with a progress bar
- Verifies the SHA-1 checksum, skips files that are already installed
- Shows which versions are installed

## What is not included

The **Play** button calls `GameRuntime.launch()`, which is a stub (`StubRuntime`).
To actually start the game you need to add:

1. An ARM Android Java runtime (8 / 17 / 21)
2. A GL translation layer (gl4es, ANGLE or Zink)
3. An LWJGL port with touch input and audio
4. Library and asset downloads, classpath building, Microsoft account login

The simplest route is to integrate the runtime from an open-source launcher such as
PojavLauncher or ZalithLauncher. Check their licenses first (Pojav is LGPL-3.0).

## Build

1. Open this folder in Android Studio (Koala or newer).
2. Let Gradle sync, then run on a device or emulator (Android 8.0+).

Or from a terminal with the Gradle wrapper set up: `./gradlew assembleDebug`

## Notes

- Players need their own purchased Minecraft Java account. Do not bundle game files.
- The game files are stored in the app's external files folder under `minecraft/versions/`.

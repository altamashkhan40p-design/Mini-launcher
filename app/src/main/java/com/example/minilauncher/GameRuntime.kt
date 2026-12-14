package com.example.minilauncher

import java.io.File

/**
 * The hard part of a launcher like Pojav/Zalith lives behind this interface:
 *  - an ARM Android JRE (8 / 17 / 21)
 *  - a GL translation layer (gl4es / ANGLE / Zink)
 *  - an LWJGL port with touch input and Android audio
 *  - libraries + assets download, classpath building, Microsoft account login
 *
 * MiniLauncher ships only a stub. To make the game actually start, implement
 * [GameRuntime] using those components (for example by integrating the
 * open-source runtime from PojavLauncher or ZalithLauncher, mind their licenses).
 */
interface GameRuntime {
    fun isAvailable(): Boolean
    fun launch(version: McVersion, clientJar: File, gameDir: File)
}

object StubRuntime : GameRuntime {
    override fun isAvailable() = false

    override fun launch(version: McVersion, clientJar: File, gameDir: File) {
        throw UnsupportedOperationException(
            "No Java runtime or renderer is bundled yet. Implement GameRuntime to launch the game."
        )
    }
}

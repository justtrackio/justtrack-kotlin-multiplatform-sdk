package io.justtrack.kmp.example

import androidx.compose.runtime.mutableStateListOf

/**
 * The result lines of the example screen. Kept here rather than in the screen, so they survive it being
 * recreated. Thread-safe.
 */
internal object ExampleOutput {
    private val mutableLines = mutableStateListOf<String>()
    val lines: List<String> = mutableLines

    /** Adds [line] and writes it to the platform log too (Logcat, or the device log on iOS). */
    fun add(line: String) {
        mutableLines += line
        log(line)
    }
}

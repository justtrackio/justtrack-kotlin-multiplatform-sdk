package io.justtrack.kmp.example

import io.justtrack.kmp.JustTrackContext

/** Call it at app start, on the main thread. */
fun initializeSdk() {
    initializeSdk(JustTrackContext(), ExampleConfig.apiToken, ExampleConfig.serverUrl)
}

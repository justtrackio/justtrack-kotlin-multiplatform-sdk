package io.justtrack.kmp.example

import io.justtrack.kmp.JustTrackContext
import io.justtrack.kmp.JustTrackSdk
import io.justtrack.kmp.exceptions.JustTrackException

/** Initializes the SDK and adds the result to [ExampleOutput]. Without an [apiToken], that's the SDK's error for an empty one. */
internal fun initializeSdk(context: JustTrackContext, apiToken: String?, serverUrl: String?) {
    try {
        JustTrackSdk.initialize(context, apiToken.orEmpty(), loggingEnabled = true, serverUrl = serverUrl)
        ExampleOutput.add("initialize(): ${runningState()}")
    } catch (e: JustTrackException) {
        ExampleOutput.add("initialize() failed: $e")
    }
}

internal fun runningState(): String = "isRunning = ${JustTrackSdk.isRunning}"

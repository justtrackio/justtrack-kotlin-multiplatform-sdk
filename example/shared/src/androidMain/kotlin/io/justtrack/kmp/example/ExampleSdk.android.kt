package io.justtrack.kmp.example

import android.app.Application
import io.justtrack.kmp.JustTrackContext

/** Call it in [Application.onCreate]. */
fun initializeSdk(application: Application) {
    initializeSdk(JustTrackContext(application), ExampleConfig.apiToken, ExampleConfig.serverUrl)
}

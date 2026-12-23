package io.justtrack.kmp

import android.app.Application

/** Holds the app's [Application], which the SDK needs on Android. */
public actual class JustTrackContext(internal val application: Application)

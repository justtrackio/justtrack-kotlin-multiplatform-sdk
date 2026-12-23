package io.justtrack.kmp

import io.justtrack.kmp.events.Unit

/** The fields of an [AppEvent] that the bridges pass to the native SDKs. */
internal data class TrackedEvent(
    val name: String,
    val dimensions: Map<String, String> = emptyMap(),
    val value: Double = 0.0,
    val unit: Unit? = null,
    val currency: String? = null,
)

/** Tracks [event] with [JustTrackSdk] and returns what the bridge gets. */
internal fun tracked(event: AppEvent): TrackedEvent {
    val bridge = FakeNativeSdkBridge()
    JustTrackSdk.bridge = bridge
    try {
        JustTrackSdk.track(event)
    } finally {
        JustTrackSdk.bridge = null
    }
    return bridge.trackedEvents.single().run { TrackedEvent(name, dimensions.toMap(), value, unit, currency) }
}

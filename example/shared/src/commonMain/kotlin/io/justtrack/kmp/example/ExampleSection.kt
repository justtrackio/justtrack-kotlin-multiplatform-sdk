package io.justtrack.kmp.example

import io.justtrack.kmp.AppEvent
import io.justtrack.kmp.JustTrackSdk
import io.justtrack.kmp.ads.AdImpression
import io.justtrack.kmp.ads.AdUnit
import io.justtrack.kmp.config.JusttrackRemoteConfigSettings
import io.justtrack.kmp.events.Dimension
import io.justtrack.kmp.events.JtAdEvent
import io.justtrack.kmp.events.JtLoginEvent
import io.justtrack.kmp.events.JtProgressionEvent
import io.justtrack.kmp.events.JtPurchaseEvent
import io.justtrack.kmp.events.JtResourceEvent
import io.justtrack.kmp.events.Money
import io.justtrack.kmp.events.TimeUnitGroup

internal class ExampleSection(
    val title: String,
    val buttons: List<ExampleButton>,
)

/** The example screen's buttons, grouped like the tabs of the native iOS test app. */
internal val exampleSections =
    listOf(
        ExampleSection(
            "Info",
            listOf(
                ExampleButton("start()") {
                    JustTrackSdk.start()
                    runningState()
                },
                ExampleButton("stop()") {
                    JustTrackSdk.stop()
                    runningState()
                },
                ExampleButton("getAttribution()") { JustTrackSdk.getAttribution().toString() },
                ExampleButton("getInstallInstanceId()") { JustTrackSdk.getInstallInstanceId() },
                ExampleButton("getAdvertiserIdInfo()") { JustTrackSdk.getAdvertiserIdInfo().toString() },
                ExampleButton("setUserId()") {
                    JustTrackSdk.setUserId("kmp_example_user")
                    "done"
                },
            ),
        ),
        ExampleSection(
            "Publish",
            listOf(
                ExampleButton("track(AppEvent)") {
                    val event = AppEvent("kmp_example_event", mapOf("kmp_example_source" to "button"))
                        .addDimension(Dimension.JT_CONTEXT, "example")
                        .setValue(Money(value = 1.99, currency = "EUR"))
                    JustTrackSdk.track(event).await()
                    "sent"
                },
                ExampleButton("track(Jt…Event)") {
                    listOf(
                        JtAdEvent(
                            jtAction = "show",
                            jtAdBundleId = null,
                            jtAdInstanceName = null,
                            jtAdNetwork = "example_network",
                            jtAdPlacement = "example_placement",
                            jtAdSdk = null,
                            jtAdSegment = null,
                            jtAdUnit = "interstitial",
                            jtAdTestGroup = null,
                            duration = 1.5,
                            unit = TimeUnitGroup.SECONDS,
                        ),
                        JtLoginEvent("login", "email"),
                        JtProgressionEvent(JtProgressionEvent.Action.COMPLETE, "level_1", null, null),
                        JtPurchaseEvent(JtPurchaseEvent.Action.VIEW, "example_product", null, "example_type"),
                        JtResourceEvent("remove", "currency", "coins", null, count = 10.0),
                    ).map { JustTrackSdk.track(it.addDimension("kmp_example_source", "button")) }
                        .forEach { it.await() }
                    "sent 5 events"
                },
                ExampleButton("forwardAdImpression()") {
                    val adImpression = AdImpression(
                        unit = AdUnit.Rewarded,
                        sdkName = "kmp_example_sdk",
                        network = "example_network",
                        placement = "example_placement",
                        revenue = Money(value = 0.015, currency = "USD"),
                    )
                    JustTrackSdk.forwardAdImpression(adImpression).await()
                    "sent"
                },
                ExampleButton("setGlobalDimension0() to 2()") {
                    JustTrackSdk.setGlobalDimension0("kmp_example_0")
                    JustTrackSdk.setGlobalDimension1("kmp_example_1")
                    JustTrackSdk.setGlobalDimension2("kmp_example_2")
                    "set, the next events have them"
                },
                ExampleButton("setGlobalDimension0() to 2() to null") {
                    JustTrackSdk.setGlobalDimension0(null)
                    JustTrackSdk.setGlobalDimension1(null)
                    JustTrackSdk.setGlobalDimension2(null)
                    "removed"
                },
            ),
        ),
        ExampleSection(
            "Privacy",
            listOf(
                ExampleButton("anonymize()") {
                    JustTrackSdk.anonymize()
                    "done"
                },
                ExampleButton("requestTrackingAuthorization()") {
                    "authorized = ${JustTrackSdk.requestTrackingAuthorization()}"
                },
            ),
        ),
        ExampleSection(
            "Remote config",
            listOf(
                ExampleButton("setConfig(0 s)") {
                    JustTrackSdk.remoteConfig.setConfig(JusttrackRemoteConfigSettings(minimumFetchIntervalInSeconds = 0))
                    "set, fetch() always sends a request"
                },
                ExampleButton("setConfig(1 h)") {
                    JustTrackSdk.remoteConfig.setConfig(JusttrackRemoteConfigSettings(minimumFetchIntervalInSeconds = 3600))
                    "set"
                },
                ExampleButton("fetch()") {
                    JustTrackSdk.remoteConfig.fetch()
                    "${JustTrackSdk.remoteConfig.getAll().size} assignments"
                },
                ExampleButton("activate(all experiments)") {
                    val experiments = JustTrackSdk.remoteConfig.getAll().map { it.experimentId }.distinct()
                    JustTrackSdk.remoteConfig.activate(experiments)
                    "activated $experiments"
                },
                ExampleButton("fetchAndActivate()") {
                    JustTrackSdk.remoteConfig.fetchAndActivate()
                    "done"
                },
                ExampleButton("getAll()") { JustTrackSdk.remoteConfig.getAll().toString() },
                ExampleButton("get…() of every key") {
                    val remoteConfig = JustTrackSdk.remoteConfig
                    remoteConfig.getAll().joinToString { assignment ->
                        val key = assignment.configKey
                        "$key: boolean=${remoteConfig.getBoolean(key)} double=${remoteConfig.getDouble(key)} " +
                            "int=${remoteConfig.getInt(key)} long=${remoteConfig.getLong(key)} string=${remoteConfig.getString(key)}"
                    }
                },
            ),
        ),
    )

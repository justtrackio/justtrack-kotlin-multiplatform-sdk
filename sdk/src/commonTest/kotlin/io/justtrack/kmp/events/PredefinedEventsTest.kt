package io.justtrack.kmp.events

import io.justtrack.kmp.TrackedEvent
import io.justtrack.kmp.tracked
import kotlin.test.Test
import kotlin.test.assertEquals

class PredefinedEventsTest {
    @Test
    fun passesTheLoginEvent() {
        assertEquals(TrackedEvent("jt_login", mapOf("jt_action" to "action", "jt_method" to "method")), tracked(JtLoginEvent("action", "method")))
        assertEquals(TrackedEvent("jt_login", mapOf("jt_action" to "action")), tracked(JtLoginEvent("action", null)))
        assertEquals(TrackedEvent("jt_login", mapOf("jt_action" to "action")), tracked(JtLoginEvent("action", "")))
    }

    @Test
    fun passesTheAdEvent() {
        val dimensions = mapOf(
            "jt_action" to "action",
            "jt_ad_bundle_id" to "bundle id",
            "jt_ad_instance_name" to "instance name",
            "jt_ad_network" to "network",
            "jt_ad_placement" to "placement",
            "jt_ad_sdk" to "sdk",
            "jt_ad_segment" to "segment",
            "jt_ad_unit" to "unit",
            "jt_ad_test_group" to "test group",
        )
        assertEquals(
            TrackedEvent("jt_ad", dimensions),
            tracked(JtAdEvent("action", "bundle id", "instance name", "network", "placement", "sdk", "segment", "unit", "test group")),
        )
        assertEquals(
            TrackedEvent("jt_ad", dimensions, value = 1.5, unit = Unit.SECONDS),
            tracked(
                JtAdEvent(
                    "action",
                    "bundle id",
                    "instance name",
                    "network",
                    "placement",
                    "sdk",
                    "segment",
                    "unit",
                    "test group",
                    1.5,
                    TimeUnitGroup.SECONDS,
                ),
            ),
        )
        assertEquals(
            TrackedEvent("jt_ad", mapOf("jt_action" to "action"), value = 1.5, unit = Unit.MILLISECONDS),
            tracked(JtAdEvent("action", null, null, null, null, null, null, null, null, 1.5, TimeUnitGroup.MILLISECONDS)),
        )
        assertEquals(
            TrackedEvent("jt_ad", mapOf("jt_action" to "action")),
            tracked(JtAdEvent("action", null, null, null, null, null, null, null, null)),
        )
    }

    @Test
    fun passesTheProgressionEvent() {
        val progressions = mapOf("jt_progression_1" to "progression 1", "jt_progression_2" to "progression 2", "jt_progression_3" to "progression 3")
        mapOf(JtProgressionEvent.Action.START to "start", JtProgressionEvent.Action.COMPLETE to "complete", JtProgressionEvent.Action.FAIL to "fail")
            .forEach { (action, encodedName) ->
                val dimensions = mapOf("jt_action" to encodedName) + progressions
                assertEquals(
                    TrackedEvent("jt_progression", dimensions),
                    tracked(JtProgressionEvent(action, "progression 1", "progression 2", "progression 3")),
                )
                TimeUnitGroup.entries.forEach { unit ->
                    assertEquals(
                        TrackedEvent("jt_progression", dimensions, value = 1.5, unit = Unit.valueOf(unit.name)),
                        tracked(JtProgressionEvent(action, "progression 1", "progression 2", "progression 3", 1.5, unit)),
                    )
                }
            }
        val dimensions = mapOf("jt_action" to "action") + progressions
        assertEquals(
            TrackedEvent("jt_progression", dimensions),
            tracked(JtProgressionEvent("action", "progression 1", "progression 2", "progression 3")),
        )
        TimeUnitGroup.entries.forEach { unit ->
            assertEquals(
                TrackedEvent("jt_progression", dimensions, value = 1.5, unit = Unit.valueOf(unit.name)),
                tracked(JtProgressionEvent("action", "progression 1", "progression 2", "progression 3", 1.5, unit)),
            )
        }
        assertEquals(TrackedEvent("jt_progression", mapOf("jt_action" to "action")), tracked(JtProgressionEvent("action", null, null, null)))
    }

    @Test
    fun passesThePurchaseEvent() {
        val dimensions = mapOf("jt_product_id" to "product id", "jt_token" to "token", "jt_product_type" to "product type")
        mapOf(JtPurchaseEvent.Action.VIEW to "view", JtPurchaseEvent.Action.CLICK to "click").forEach { (action, value) ->
            assertEquals(
                TrackedEvent("jt_purchase", dimensions + ("jt_action" to value), value = 2.0, unit = Unit.COUNT),
                tracked(JtPurchaseEvent(action, "product id", "token", "product type", 2.0)),
            )
            assertEquals(
                TrackedEvent("jt_purchase", dimensions + ("jt_action" to value)),
                tracked(JtPurchaseEvent(action, "product id", "token", "product type")),
            )
        }
        assertEquals(
            TrackedEvent("jt_purchase", dimensions + ("jt_action" to "action"), value = 2.0, unit = Unit.COUNT),
            tracked(JtPurchaseEvent("action", "product id", "token", "product type", 2.0)),
        )
        assertEquals(
            TrackedEvent("jt_purchase", dimensions + ("jt_action" to "action")),
            tracked(JtPurchaseEvent("action", "product id", "token", "product type")),
        )
        assertEquals(
            TrackedEvent("jt_purchase", mapOf("jt_action" to "action", "jt_product_id" to "product id", "jt_product_type" to "product type")),
            tracked(JtPurchaseEvent("action", "product id", null, "product type")),
        )
    }

    @Test
    fun passesTheResourceEvent() {
        val dimensions = mapOf("jt_action" to "action", "jt_item_type" to "item type", "jt_item_name" to "item name", "jt_item_id" to "item id")
        assertEquals(
            TrackedEvent("jt_resource", dimensions, value = 2.0, unit = Unit.COUNT),
            tracked(JtResourceEvent("action", "item type", "item name", "item id", 2.0)),
        )
        assertEquals(TrackedEvent("jt_resource", dimensions), tracked(JtResourceEvent("action", "item type", "item name", "item id")))
        assertEquals(TrackedEvent("jt_resource", mapOf("jt_action" to "action")), tracked(JtResourceEvent("action", null, null, null)))
    }

    @Test
    fun passesCustomDimensions() {
        assertEquals(
            TrackedEvent("jt_login", mapOf("jt_action" to "action", "custom" to "value")),
            tracked(JtLoginEvent("action", null).addDimension("custom", "value")),
        )
    }
}

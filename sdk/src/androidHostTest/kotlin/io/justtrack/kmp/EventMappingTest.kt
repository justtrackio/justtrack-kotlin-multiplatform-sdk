package io.justtrack.kmp

import io.justtrack.kmp.events.Dimension
import io.justtrack.kmp.events.JtAdEvent
import io.justtrack.kmp.events.JtLoginEvent
import io.justtrack.kmp.events.JtProgressionEvent
import io.justtrack.kmp.events.JtPurchaseEvent
import io.justtrack.kmp.events.JtResourceEvent
import io.justtrack.kmp.events.Money
import io.justtrack.kmp.events.TimeUnitGroup
import io.justtrack.kmp.events.Unit
import kotlin.test.Test
import kotlin.test.assertEquals
import io.justtrack.AppEvent as NativeAppEvent
import io.justtrack.events.Dimension as NativeDimension
import io.justtrack.events.JtAdEvent as NativeJtAdEvent
import io.justtrack.events.JtLoginEvent as NativeJtLoginEvent
import io.justtrack.events.JtProgressionEvent as NativeJtProgressionEvent
import io.justtrack.events.JtPurchaseEvent as NativeJtPurchaseEvent
import io.justtrack.events.JtResourceEvent as NativeJtResourceEvent
import io.justtrack.events.Money as NativeMoney
import io.justtrack.events.TimeUnitGroup as NativeTimeUnitGroup
import io.justtrack.events.Unit as NativeUnit

class EventMappingTest {
    @Test
    fun buildsTheNativeCustomEvent() {
        assertEquals(NativeAppEvent("event"), AppEvent("event").toNative())
        val dimensions = mapOf("dimension_1" to "value 1", "dimension_2" to "value 2")
        assertEquals(NativeAppEvent("event", dimensions), AppEvent("event", dimensions).toNative())
        assertEquals(
            NativeAppEvent("event", NativeMoney(value = 0.99, currency = "EUR")),
            AppEvent("event", Money(value = 0.99, currency = "EUR")).toNative(),
        )
    }

    @Test
    fun buildsTheNativeValueInEachUnit() {
        Unit.entries.forEach { unit ->
            assertEquals(
                NativeAppEvent("event", value = 1.5, unit = NativeUnit.valueOf(unit.name)),
                AppEvent("event", value = 1.5, unit = unit).toNative(),
                unit.name,
            )
        }
    }

    @Test
    fun buildsTheNativeLoginEvent() {
        assertEquals(NativeJtLoginEvent("action", "method"), JtLoginEvent("action", "method").toNative())
        assertEquals(
            NativeJtLoginEvent("action", null).addDimension("custom", "value"),
            JtLoginEvent("action", null).addDimension("custom", "value").toNative(),
        )
    }

    @Test
    fun buildsTheNativeAdEvent() {
        assertEquals(
            NativeJtAdEvent("action", "bundle id", "instance name", "network", "placement", "sdk", "segment", "unit", "test group"),
            JtAdEvent("action", "bundle id", "instance name", "network", "placement", "sdk", "segment", "unit", "test group").toNative(),
        )
        TimeUnitGroup.entries.forEach { unit ->
            assertEquals(
                NativeJtAdEvent(
                    "action",
                    "bundle id",
                    "instance name",
                    "network",
                    "placement",
                    "sdk",
                    "segment",
                    "unit",
                    "test group",
                    duration = 1.5,
                    unit = NativeTimeUnitGroup.valueOf(unit.name),
                ),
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
                    duration = 1.5,
                    unit = unit,
                ).toNative(),
                unit.name,
            )
        }
        assertEquals(
            NativeJtAdEvent("action", null, null, null, null, null, null, null, null),
            JtAdEvent("action", null, null, null, null, null, null, null, null).toNative(),
        )
    }

    @Test
    fun buildsTheNativeProgressionEvent() {
        JtProgressionEvent.Action.entries.forEach { action ->
            val nativeAction = NativeJtProgressionEvent.Action.valueOf(action.name)
            assertEquals(
                NativeJtProgressionEvent(nativeAction, "progression 1", "progression 2", "progression 3"),
                JtProgressionEvent(action, "progression 1", "progression 2", "progression 3").toNative(),
                action.name,
            )
            TimeUnitGroup.entries.forEach { unit ->
                assertEquals(
                    NativeJtProgressionEvent(
                        nativeAction,
                        "progression 1",
                        "progression 2",
                        "progression 3",
                        duration = 1.5,
                        unit = NativeTimeUnitGroup.valueOf(unit.name),
                    ),
                    JtProgressionEvent(action, "progression 1", "progression 2", "progression 3", duration = 1.5, unit = unit).toNative(),
                    "${action.name} ${unit.name}",
                )
            }
        }
        TimeUnitGroup.entries.forEach { unit ->
            assertEquals(
                NativeJtProgressionEvent(
                    "action",
                    "progression 1",
                    "progression 2",
                    "progression 3",
                    duration = 1.5,
                    unit = NativeTimeUnitGroup.valueOf(unit.name),
                ),
                JtProgressionEvent("action", "progression 1", "progression 2", "progression 3", duration = 1.5, unit = unit).toNative(),
                unit.name,
            )
        }
        assertEquals(NativeJtProgressionEvent("action", null, null, null), JtProgressionEvent("action", null, null, null).toNative())
    }

    @Test
    fun buildsTheNativePurchaseEvent() {
        JtPurchaseEvent.Action.entries.forEach { action ->
            val nativeAction = NativeJtPurchaseEvent.Action.valueOf(action.name)
            assertEquals(
                NativeJtPurchaseEvent(nativeAction, "product id", "token", "product type", count = 2.0),
                JtPurchaseEvent(action, "product id", "token", "product type", count = 2.0).toNative(),
                action.name,
            )
            assertEquals(
                NativeJtPurchaseEvent(nativeAction, "product id", "token", "product type"),
                JtPurchaseEvent(action, "product id", "token", "product type").toNative(),
                action.name,
            )
        }
        assertEquals(
            NativeJtPurchaseEvent("action", "product id", "token", "product type", count = 2.0),
            JtPurchaseEvent("action", "product id", "token", "product type", count = 2.0).toNative(),
        )
        assertEquals(
            NativeJtPurchaseEvent("action", "product id", null, "product type"),
            JtPurchaseEvent("action", "product id", null, "product type").toNative(),
        )
    }

    @Test
    fun buildsTheNativeResourceEvent() {
        assertEquals(
            NativeJtResourceEvent("action", "item type", "item name", "item id", count = 2.0),
            JtResourceEvent("action", "item type", "item name", "item id", count = 2.0).toNative(),
        )
        assertEquals(NativeJtResourceEvent("action", null, null, null), JtResourceEvent("action", null, null, null).toNative())
    }

    @Test
    fun hasTheNativeDimensions() {
        assertEquals(NativeDimension.entries.associate { it.name to it.toString() }, Dimension.entries.associate { it.name to it.toString() })
    }

    @Test
    fun hasTheNativeUnits() {
        assertEquals(NativeUnit.entries.associate { it.name to it.toString() }, Unit.entries.associate { it.name to it.toString() })
    }
}

package io.justtrack.kmp

import io.justtrack.kmp.events.Dimension
import io.justtrack.kmp.events.Money
import io.justtrack.kmp.events.Unit
import kotlin.test.Test
import kotlin.test.assertEquals

class AppEventTest {
    @Test
    fun passesTheNameAndTheDimensions() {
        assertEquals(TrackedEvent("event"), tracked(AppEvent("event")))
        val dimensions = mapOf("dimension_1" to "value 1", "dimension_2" to "value 2")
        assertEquals(TrackedEvent("event", dimensions), tracked(AppEvent("event", dimensions)))
    }

    @Test
    fun passesTheValueWithItsUnit() {
        Unit.entries.forEach { unit ->
            assertEquals(TrackedEvent("event", value = 1.5, unit = unit), tracked(AppEvent("event", 1.5, unit)), unit.name)
        }
        assertEquals(TrackedEvent("event", value = 3.0, unit = Unit.COUNT), tracked(AppEvent("event").setCount(3.0)))
        assertEquals(TrackedEvent("event", value = 3.0, unit = Unit.SECONDS), tracked(AppEvent("event").setSeconds(3.0)))
        assertEquals(TrackedEvent("event", value = 3.0, unit = Unit.MILLISECONDS), tracked(AppEvent("event").setMilliseconds(3.0)))
    }

    @Test
    fun passesMoneyAsTheValueWithItsCurrency() {
        assertEquals(TrackedEvent("event", value = 0.99, currency = "EUR"), tracked(AppEvent("event", Money(0.99, "EUR"))))
    }

    @Test
    fun passesOnlyTheLastValue() {
        assertEquals(
            TrackedEvent("event", value = 0.99, currency = "EUR"),
            tracked(AppEvent("event", 1.5, Unit.SECONDS).setValue(Money(0.99, "EUR"))),
        )
        assertEquals(
            TrackedEvent("event", value = 1.5, unit = Unit.SECONDS),
            tracked(AppEvent("event", Money(0.99, "EUR")).setValue(1.5, Unit.SECONDS)),
        )
    }

    @Test
    fun passesTheDimensionsLeftAfterTheChanges() {
        val event = AppEvent("event", mapOf("removed" to "value", "set_to_null" to "value", "set_to_empty" to "value", "jt_detail" to "value"))
            .addDimension("custom", "value")
            .addDimension(Dimension.JT_ACTION, "action")
            .addDimension("set_to_null", null)
            .addDimension("set_to_empty", "")
            .addDimension("", "value")
            .removeDimension("removed")
            .removeDimension(Dimension.JT_DETAIL)
            .removeDimension("")
        assertEquals(TrackedEvent("event", mapOf("custom" to "value", "jt_action" to "action")), tracked(event))
    }
}

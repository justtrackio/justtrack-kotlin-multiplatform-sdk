package io.justtrack.kmp

import io.justtrack.kmp.events.Dimension
import io.justtrack.kmp.events.Money
import io.justtrack.kmp.events.Unit

/**
 * An event your user caused, for [JustTrackSdk.track]: a name, dimensions with more details and a value with a [Unit] or a
 * currency.
 *
 * The SDK checks the event only when you track it. It needs a name of 1 to 255 printable ISO 8859-1 characters, dimension
 * names of up to 255 lowercase letters, digits and `_`, dimension values of up to 4095 printable ISO 8859-1 characters
 * (any value for `jt_token`), at most 10 dimensions, a finite value and an uppercase 3-letter ISO 4217 currency.
 *
 * The setters change this event and return it, so you can chain them.
 */
public open class AppEvent(
    internal val name: String,
    dimensions: Map<String, String>,
) {
    private val mutableDimensions = dimensions.toMutableMap()
    internal val dimensions: Map<String, String> get() = mutableDimensions

    internal var value: Double = 0.0
        private set
    internal var unit: Unit? = null
        private set
    internal var currency: String? = null
        private set

    /** An event without dimensions and value. */
    public constructor(name: String) : this(name, emptyMap())

    /** An event with a [value] in [unit] and without dimensions. */
    public constructor(name: String, value: Double, unit: Unit) : this(name, emptyMap()) {
        setValue(value, unit)
    }

    /** An event with an amount of [money] and without dimensions. */
    public constructor(name: String, money: Money) : this(name, emptyMap()) {
        setValue(money)
    }

    /** Sets the value in [unit] and removes the currency. */
    public fun setValue(value: Double, unit: Unit): AppEvent {
        this.value = value
        this.unit = unit
        currency = null
        return this
    }

    /** Sets the value and currency to [money] and removes the unit. */
    public fun setValue(money: Money): AppEvent {
        value = money.value
        unit = null
        currency = money.currency
        return this
    }

    /** Sets the value to [count] in [Unit.COUNT]. */
    public fun setCount(count: Double): AppEvent = setValue(count, Unit.COUNT)

    /** Sets the value to [seconds] in [Unit.SECONDS]. */
    public fun setSeconds(seconds: Double): AppEvent = setValue(seconds, Unit.SECONDS)

    /** Sets the value to [milliseconds] in [Unit.MILLISECONDS]. */
    public fun setMilliseconds(milliseconds: Double): AppEvent = setValue(milliseconds, Unit.MILLISECONDS)

    /**
     * Sets the dimension [name] to [value], or removes it when [value] is null or empty. Does nothing when [name] is empty.
     */
    public fun addDimension(name: String, value: String?): AppEvent {
        if (name.isNotEmpty()) {
            if (value.isNullOrEmpty()) mutableDimensions.remove(name) else mutableDimensions[name] = value
        }
        return this
    }

    /** Sets the predefined dimension [name] to [value], or removes it when [value] is null or empty. */
    public fun addDimension(name: Dimension, value: String?): AppEvent = addDimension(name.toString(), value)

    /** Removes the dimension [name]. Does nothing when [name] is empty. */
    public fun removeDimension(name: String): AppEvent {
        if (name.isNotEmpty()) mutableDimensions.remove(name)
        return this
    }

    /** Removes the predefined dimension [name]. */
    public fun removeDimension(name: Dimension): AppEvent = removeDimension(name.toString())
}

package io.justtrack.kmp.events

/**
 * An amount of money.
 *
 * @property value the amount. It must be finite.
 * @property currency the currency as an uppercase 3-letter ISO 4217 code, for example `EUR`.
 */
public data class Money(
    val value: Double,
    val currency: String,
)

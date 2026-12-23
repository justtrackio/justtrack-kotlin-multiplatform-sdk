package io.justtrack.kmp.events

import io.justtrack.kmp.AppEvent

/**
 * How the user interacted with a product in the store, for example viewed it or added it to the cart. The SDK tracks
 * successful purchases and subscriptions itself. Takes custom dimensions too. Null or empty values leave their
 * dimension out.
 */
public class JtPurchaseEvent : AppEvent {
    /** The event with a [count] in [Unit.COUNT]. */
    public constructor(
        jtAction: String,
        jtProductId: String,
        jtToken: String?,
        jtProductType: String,
        count: Double,
    ) : this(jtAction, jtProductId, jtToken, jtProductType) {
        setValue(count, Unit.COUNT)
    }

    /** The event without a value. */
    public constructor(
        jtAction: String,
        jtProductId: String,
        jtToken: String?,
        jtProductType: String,
    ) : super(NAME) {
        addDimension(Dimension.JT_ACTION, jtAction)
        addDimension(Dimension.JT_PRODUCT_ID, jtProductId)
        addDimension(Dimension.JT_TOKEN, jtToken)
        addDimension(Dimension.JT_PRODUCT_TYPE, jtProductType)
    }

    /** The event for a predefined [jtAction], with a [count] in [Unit.COUNT]. */
    public constructor(
        jtAction: Action,
        jtProductId: String,
        jtToken: String?,
        jtProductType: String,
        count: Double,
    ) : this(jtAction.value, jtProductId, jtToken, jtProductType, count)

    /** The event for a predefined [jtAction], without a value. */
    public constructor(
        jtAction: Action,
        jtProductId: String,
        jtToken: String?,
        jtProductType: String,
    ) : this(jtAction.value, jtProductId, jtToken, jtProductType)

    /** The predefined actions of the user on a product. */
    public enum class Action(internal val value: String) {
        /** The user viewed the product. */
        VIEW("view"),

        /** The user clicked on the product. */
        CLICK("click"),
    }

    /** Constants of [JtPurchaseEvent]. */
    public companion object {
        /** The event name the SDK sends. */
        public const val NAME: String = "jt_purchase"
    }
}

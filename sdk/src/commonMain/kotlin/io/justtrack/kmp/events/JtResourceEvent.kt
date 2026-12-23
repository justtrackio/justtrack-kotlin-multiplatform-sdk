package io.justtrack.kmp.events

import io.justtrack.kmp.AppEvent

/**
 * Items added to or removed from the user's inventory, for example weapons or in-app currency. Takes custom dimensions
 * too. Null or empty values leave their dimension out.
 */
public class JtResourceEvent : AppEvent {
    /** The event with a [count] in [Unit.COUNT]. */
    public constructor(
        jtAction: String,
        jtItemType: String?,
        jtItemName: String?,
        jtItemId: String?,
        count: Double,
    ) : this(jtAction, jtItemType, jtItemName, jtItemId) {
        setValue(count, Unit.COUNT)
    }

    /** The event without a value. */
    public constructor(
        jtAction: String,
        jtItemType: String?,
        jtItemName: String?,
        jtItemId: String?,
    ) : super(NAME) {
        addDimension(Dimension.JT_ACTION, jtAction)
        addDimension(Dimension.JT_ITEM_TYPE, jtItemType)
        addDimension(Dimension.JT_ITEM_NAME, jtItemName)
        addDimension(Dimension.JT_ITEM_ID, jtItemId)
    }

    /** Constants of [JtResourceEvent]. */
    public companion object {
        /** The event name the SDK sends. */
        public const val NAME: String = "jt_resource"
    }
}

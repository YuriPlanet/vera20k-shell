package org.vera20k

/** A quantity changes only taps on eligible units. Long press is always
 * the ordinary hold/cancel command. */
internal enum class BuildQuantity {
    Single, Batch, Endless;

    // A freshly submitted order may still look idle until the next
    // snapshot. Always consume a long press on a tappable build row.
    fun canHold(canTap: Boolean, hasOrder: Boolean) = canTap || hasOrder

    fun available(enabled: Boolean, held: Boolean, atLimit: Boolean, repeating: Boolean): Boolean =
        when {
            this == Single -> enabled
            this == Endless && repeating -> true
            else -> enabled && !held && !atLimit
        }
}

package org.vera20k

import org.junit.Assert.*
import org.junit.Test

class BuildQuantityTest {
    @Test fun batchCannotResumeOrExceedTheLimit() {
        assertTrue(BuildQuantity.Batch.available(true, false, false, false))
        assertFalse(BuildQuantity.Batch.available(true, true, false, false))
        assertFalse(BuildQuantity.Batch.available(true, false, true, false))
        assertTrue(BuildQuantity.Single.available(true, true, true, false))
    }

    @Test fun endlessCanStopEvenIfAnotherCopyCannotStart() {
        assertTrue(BuildQuantity.Endless.available(false, true, true, true))
        assertFalse(BuildQuantity.Endless.available(false, false, false, false))
        assertFalse(BuildQuantity.Endless.available(true, false, true, false))
    }
}

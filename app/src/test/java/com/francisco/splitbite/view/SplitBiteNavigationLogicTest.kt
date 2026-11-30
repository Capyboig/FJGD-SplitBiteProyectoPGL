package com.francisco.splitbite.view

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SplitBiteNavigationLogicTest {

    @Test
    fun backNavigation_returnsExpectedDestination() {
        assertNull(previousScreenFor(SplitBiteScreen.SPLIT_BILL))
        assertEquals(SplitBiteScreen.SPLIT_BILL, previousScreenFor(SplitBiteScreen.MY_PAYMENT))
        assertEquals(SplitBiteScreen.SPLIT_BILL, previousScreenFor(SplitBiteScreen.PAYMENT_CONFIRMATION))
    }
}

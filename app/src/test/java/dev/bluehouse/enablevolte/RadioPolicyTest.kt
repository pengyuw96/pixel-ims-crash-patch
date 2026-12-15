package dev.bluehouse.enablevolte

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RadioPolicyTest {
    @Test
    fun modes() {
        assertArrayEquals(intArrayOf(1, 2), RadioPolicy.modes(true))
        assertArrayEquals(intArrayOf(), RadioPolicy.modes(false))
        assertTrue(RadioPolicy.hasBoth(intArrayOf(2, 1)))
        assertFalse(RadioPolicy.hasBoth(intArrayOf(1)))
        assertFalse(RadioPolicy.hasBoth(null))
    }
}

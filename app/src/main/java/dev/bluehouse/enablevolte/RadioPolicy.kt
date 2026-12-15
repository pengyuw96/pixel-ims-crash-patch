package dev.bluehouse.enablevolte

internal object RadioPolicy {
    // CarrierConfigManager NR_AVAILABILITY_NSA and NR_AVAILABILITY_SA.
    fun modes(enabled: Boolean): IntArray = if (enabled) intArrayOf(1, 2) else intArrayOf()

    fun hasBoth(modes: IntArray?): Boolean = modes != null && 1 in modes && 2 in modes
}

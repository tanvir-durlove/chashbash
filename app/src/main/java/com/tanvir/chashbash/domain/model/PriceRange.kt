package com.tanvir.chashbash.domain.model

/**
 * A cost/price estimate expressed as a range, never a single number.
 * Every planning figure in Chashbash must carry its source, date and
 * confidence alongside a range like this (see PRD data policy).
 */
data class PriceRange(
    val minBdt: Long,
    val maxBdt: Long,
) {
    init {
        require(minBdt >= 0) { "minBdt must not be negative" }
        require(maxBdt >= minBdt) { "maxBdt must be >= minBdt" }
    }

    /** Midpoint, for sorting/comparison only — never shown as a promise. */
    val midpointBdt: Long
        get() = minBdt + (maxBdt - minBdt) / 2
}

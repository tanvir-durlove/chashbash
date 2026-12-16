package com.tanvir.chashbash.domain.planning

/**
 * Livestock species the data model can represent. Only [CATTLE] is
 * enabled in the MVP; goat/poultry depth is Tanvir's pending scope
 * decision (docs/goat-poultry-scope-options.md). Disabled species must
 * never appear in UI, strings, or seed data until enabled with
 * researched prices and reviewed training/triage content.
 */
enum class LivestockSpecies(val enabledInMvp: Boolean) {
    CATTLE(enabledInMvp = true),
    GOAT(enabledInMvp = false),
    POULTRY(enabledInMvp = false),
    ;

    companion object {
        val enabled: List<LivestockSpecies> = entries.filter { it.enabledInMvp }
    }
}

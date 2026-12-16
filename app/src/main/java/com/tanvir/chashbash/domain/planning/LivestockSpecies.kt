package com.tanvir.chashbash.domain.planning

/**
 * Livestock species in the MVP. Tanvir decided 2026-12-15 that goat
 * and poultry are fully in the MVP (planning + training + triage),
 * backed by Dec 2026 price research
 * (research-goat-poultry-prices-v0.1.md, LOW confidence ranges).
 */
enum class LivestockSpecies(val enabledInMvp: Boolean) {
    CATTLE(enabledInMvp = true),
    GOAT(enabledInMvp = true),
    POULTRY(enabledInMvp = true),
    ;

    companion object {
        val enabled: List<LivestockSpecies> = entries.filter { it.enabledInMvp }
    }
}

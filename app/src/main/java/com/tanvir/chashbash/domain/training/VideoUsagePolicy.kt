package com.tanvir.chashbash.domain.training

/**
 * Cloudflare R2 free-tier guardrails (Tanvir, 2026-12-16: never cross the
 * free limit). Accounting for the approved 76-video batch:
 *
 * - Storage: 46.2 MB total vs 10 GB free  -> ~0.45% of the limit.
 * - Egress: free on R2, no charge at any volume.
 * - Class B operations (each download = 1 GET): 10M/month free.
 *   Even 100,000 users downloading all 76 videos = 7.6M ops, still free;
 *   ~131,000 full-batch users/month would reach the limit.
 *
 * Request minimisation in the app: a downloaded video is cached on device
 * and never re-downloaded (exact-size cache check, zero network), there are
 * no HEAD/polling requests, and the kill-switch flag below is fetched at
 * most once per [KILL_SWITCH_TTL_MS] per device.
 *
 * Kill-switch: `videos/_control.json` in the bucket,
 * `{"downloadsEnabled": false}` pauses new downloads (cached videos keep
 * playing offline). Strongest stop, no app update needed: disable public
 * access on the bucket in the Cloudflare dashboard. Monitoring runbook:
 * docs/training-videos.md.
 */
object VideoUsagePolicy {
    const val FREE_STORAGE_BYTES: Long = 10L * 1024 * 1024 * 1024
    const val FREE_CLASS_B_OPS_PER_MONTH: Long = 10_000_000L

    /** Warn/stop threshold: act before 80% of any free limit is used. */
    const val ACTION_THRESHOLD_FRACTION: Double = 0.8

    /** Kill-switch flag is re-fetched at most once a day per device. */
    const val KILL_SWITCH_TTL_MS: Long = 24L * 60 * 60 * 1000

    const val CONTROL_KEY: String = "videos/_control.json"

    fun totalCatalogBytes(specs: List<StepVideoSpec>): Long =
        specs.sumOf { it.sizeBytes }

    fun storageFraction(specs: List<StepVideoSpec>): Double =
        totalCatalogBytes(specs).toDouble() / FREE_STORAGE_BYTES

    /** Class B ops if [users] each download every video once in a month. */
    fun monthlyOps(users: Long, videosPerUser: Int): Long = users * videosPerUser

    fun opsFraction(users: Long, videosPerUser: Int): Double =
        monthlyOps(users, videosPerUser).toDouble() / FREE_CLASS_B_OPS_PER_MONTH

    /** True when usage is close enough to a free limit to act (pause/alert). */
    fun shouldAct(fractionOfLimit: Double): Boolean =
        fractionOfLimit >= ACTION_THRESHOLD_FRACTION

    /**
     * Parse the kill-switch body. Anything other than an explicit
     * `"downloadsEnabled": false` (missing file, malformed body, network
     * error handled by caller) leaves downloads enabled, so a control-file
     * mistake cannot break the app for everyone.
     */
    fun downloadsEnabled(controlJson: String?): Boolean {
        if (controlJson == null) return true
        val match = Regex(""""downloadsEnabled"\s*:\s*(true|false)""")
            .find(controlJson) ?: return true
        return match.groupValues[1] == "true"
    }

    /** Whether the cached kill-switch value is fresh enough to reuse. */
    fun killSwitchCacheFresh(fetchedAtMs: Long, nowMs: Long): Boolean =
        fetchedAtMs > 0 && nowMs - fetchedAtMs in 0 until KILL_SWITCH_TTL_MS
}

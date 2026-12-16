package com.tanvir.chashbash.domain.planning

/**
 * Estimates disclaimer policy (Tanvir decision 2026-12-15): expert sign-off
 * is not a launch gate; instead the app shows a clear disclaimer once before
 * the first planning result, and it stays viewable again from Home/settings.
 */
object DisclaimerPolicy {
    fun shouldShowOnPlanning(acknowledged: Boolean): Boolean = !acknowledged
}

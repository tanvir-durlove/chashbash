# Ads (AdMob)

Decision (Tanvir, 2026-12-16): the real AdMob account comes later, under
a different email. Until then the app ships Google's official **test**
app/ad-unit IDs (GMA Next-Gen SDK 1.7.0), so placements can be built and
verified with test ads — no revenue, no invalid-traffic risk.

## Placements

| Placement | Format | Trigger |
|---|---|---|
| Video download | Interstitial | Before a step-video download starts; download proceeds after dismiss/fail/cap |
| Lesson end | Interstitial | Check card completed; at most once per lesson per day |
| Planning result | Interstitial | A fresh cattle/goat/poultry/crop result appears |
| Home bottom | Anchored adaptive banner | Bottom of the Home screen, labelled "বিজ্ঞাপন / Advertisement" |

**Never:** triage/disease screens, urgent warnings, login, location
permission, beside planning figures, or on every lesson step. Enforced
in `domain/ads/AdPolicy.kt` (`AdPlacementPolicy`) with unit tests.

## Frequency cap

Interstitials across all placements: max **5 per day**, at least
**3 minutes** apart, lesson-end at most **once per lesson per day**
(`AdFrequencyCap`, persisted in the `ad_frequency` prefs, reset by data
wipe). An ad never blocks the user's action: refused/capped/not-loaded
means the action proceeds immediately.

## Going live later

1. Create the AdMob account (other email), app, and banner +
   interstitial ad units.
2. In `domain/ads/AdConfig.kt`: fill `REAL_APP_ID`,
   `REAL_BANNER_UNIT_ID`, `REAL_INTERSTITIAL_UNIT_ID` and set
   `USE_TEST_ADS = false`. That file is the only place ad IDs live.
3. Before Play release: privacy policy ads disclosure, Play Data
   safety (advertising ID), and UMP consent if targeting EEA/UK users.

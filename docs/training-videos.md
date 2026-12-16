# Training videos — Firebase-hosted, download to watch

Decision (Tanvir, 2026-12-15): training videos are NOT bundled in the APK.
They are hosted in Firebase Storage; the user downloads a lesson video once
and watches it offline from the on-device cache. This keeps the APK small.
The download/watch flow has an ad placement structure/placeholder ready;
AdMob account and SDK come later (no real ads yet). Ads never appear on
triage/help screens.

## Firebase Storage plan reality (checked 2026-12-15)

Source: official Firebase pricing page, https://firebase.google.com/pricing
(read 2026-12-15). Cloud Storage is **not available on the Spark (free)
plan** — every Cloud Storage row shows "Not applicable" for Spark. Storage
requires the Blaze (pay-as-you-go) plan, which still includes a no-cost
quota for the default `*.firebasestorage.app` bucket:

- Stored: no-cost up to 5 GB-months
- Downloaded: no-cost up to 100 GB/month
- Upload operations: no-cost up to 5K/month
- Download operations: no-cost up to 50K/month
- No-cost quotas only for buckets in `us-central1`, `us-west1`, `us-east1`
- Above the quota: Google Cloud Storage pricing

Implication: before publishing videos, the project must move to Blaze
(billing account required) and the bucket should be created in
`us-central1` to keep the no-cost quota. At ~15 MB per lesson video,
100 GB/month of downloads covers roughly 6,500 video downloads/month
at no cost; 5 GB storage holds roughly 330 such videos. Set a billing
budget alert when upgrading. Structure/code in this PR works either way;
downloads simply fail gracefully until Storage is enabled.

## Structure

- `domain/training/VideoCatalog.kt` — lesson -> video metadata
  (title bn/en, size, duration, storage path, version), download state,
  ad placement policy. Catalog is empty until Tanvir approves a batch.
- `data/VideoDownloadManager.kt` — Firebase Storage download to
  `filesDir/videos`, progress callbacks, cache check, delete.
- `feature/training/VideoDownloadSection.kt` — per-lesson UI: coming-soon
  state, size/duration, download with progress, offline watch (VideoView),
  delete download, clearly marked ad placeholder in download/watch flow.
- Storage path convention: `videos/<track>/<lesson>_v<version>.mp4`.

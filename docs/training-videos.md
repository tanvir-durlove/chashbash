# Training videos — remote-hosted, download to watch

Decision (Tanvir, 2026-12-15): training videos are NOT bundled in the APK.
The user downloads a lesson video once and watches it offline from the
on-device cache. This keeps the APK small. The download/watch flow has an
ad placement structure/placeholder ready; AdMob account and SDK come later
(no real ads yet). Ads never appear on triage/help screens.

## Hosting choice: easiest path first (compared 2026-12-15)

The app code only needs a public HTTPS URL per video
(`LessonVideo.remoteUrl`), so hosting can change without code changes.

| Option | Setup effort | Cost | Reliability |
|---|---|---|---|
| Google Drive (direct-download link) | Zero new accounts: upload to Drive, share "anyone with link", use `https://drive.usercontent.google.com/download?id=<FILE_ID>&export=download&confirm=t` | Free within Drive storage (15 GB shared) | Weakest at scale: per-file download quota can throttle/block popular files for ~24h; no CDN; link format can change. Fine for early/small user base. |
| Cloudflare R2 (public bucket) | New Cloudflare account + **payment card/PayPal required to activate R2 even on free tier** + bucket + public access/custom domain | Free tier 10 GB storage, egress always free; overage billed to card on file | Best: CDN-grade, no egress fees, stable URLs. |
| Firebase Storage | Requires Blaze billing plan (not on Spark) | No-cost quota on Blaze, then GCS pricing | Good, but billing account required — Tanvir declined Blaze. |

**Chosen now: Google Drive links** — zero setup, no card, works today for
APK testing and early users. **Move to R2 later** when user numbers grow or
Drive quota bites: create Cloudflare account, add payment method, create
bucket `chashbash-videos`, enable public access (r2.dev subdomain or custom
domain), upload `videos/<track>/<lesson>_v<version>.mp4`, and swap the
catalog URLs. No app code change needed.

No sample/real video is published until Tanvir approves a batch;
`VideoCatalog.videos` stays empty until then.

## Structure

- `domain/training/VideoCatalog.kt` — lesson -> video metadata
  (title bn/en, size, duration, remote HTTPS URL, version), download
  state, ad placement policy. Catalog empty until a batch is approved.
- `data/VideoDownloadManager.kt` — plain HTTPS download (HttpURLConnection,
  redirects followed, progress, cancel) to `filesDir/videos`, cache check,
  delete. No Firebase Storage dependency.
- `feature/training/VideoDownloadSection.kt` — per-lesson UI: coming-soon
  state, size/duration, download with progress, offline watch (VideoView),
  delete download, clearly marked ad placeholder in download/watch flow.

## Rule: research info also lives in lesson text (Tanvir, 2026-12-15)

Every video topic's research findings (measurements, ranges, costs,
warnings) must ALSO be written into the corresponding lesson's text
content in the শেখা (training) section, with source, date and
confidence — so the information is available without watching or
downloading the video. The video explains visually; the lesson text is
the reference. When a new video topic is researched, add its findings
to `Lesson.detailRes` strings (Bangla + English) in the same PR cycle.
First applied: cattle shed lesson (measurements from the shed
storyboard research, checked 2026-12-15).

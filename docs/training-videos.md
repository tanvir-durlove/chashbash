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

**Update 2026-12-16 (live):** All 76 step videos are uploaded to the
public R2 bucket `chashbash-videos` and `VideoCatalog.PUBLIC_BASE_URL`
points at its public domain
(`https://pub-5fb288f9523a48df96e383c2ca61b56c.r2.dev`); downloads are
enabled. Verified after upload: range GET returned 206 with an exact
size match for all 76 specs. Tanvir's decision: public R2 stays (no
Worker gateway); budget/usage alerts guard the free tier — see the
free-limit runbook below. Note: the R2 public domain rejects requests
with no User-Agent (403), so the app sends an explicit
`Chashbash/<version> (Android)` User-Agent. The kill-switch control file
`videos/_control.json` is not uploaded yet; a missing file leaves
downloads enabled (by design), upload it when pausing is needed.
Earlier easiest-path note below stands as fallback history.

**Chosen now: Google Drive links** — zero setup, no card, works today for
APK testing and early users. **Move to R2 later** when user numbers grow or
Drive quota bites: create Cloudflare account, add payment method, create
bucket `chashbash-videos`, enable public access (r2.dev subdomain or custom
domain), upload `videos/<track>/<lesson>_v<version>.mp4`, and swap the
catalog URLs. No app code change needed.

No sample/real video is published until Tanvir approves a batch;
`VideoCatalog.videos` stays empty until then.

## Structure

- `domain/training/VideoCatalog.kt` — 76 approved step-video specs +
  `PUBLIC_BASE_URL` switch, download state, ad placement policy.
- `data/VideoDownloadManager.kt` — plain HTTPS download (HttpURLConnection,
  redirects followed, progress, cancel) to `filesDir/videos`, cache check,
  delete. No Firebase Storage dependency.
- `feature/training/VideoDownloadSection.kt` — per-lesson UI: coming-soon
  state, size/duration, download with progress, offline watch (VideoView),
  delete download, clearly marked ad placeholder in download/watch flow.
  Step screen shows that step's poster (16:9, play button, duration chip);
  the check stage lists every step video of the lesson (T-16a) as
  96x54dp-thumbnail download rows, downloaded rows get a green tick.
- Poster thumbnails: Design's 76 JPEG posters (640x360, ~1.9 MB) converted
  to WebP quality 78 (~856 KB) and bundled base64-encoded under
  `app/src/main/assets/video-thumbnails/*.webp.b64` (the GitHub connector
  pushes UTF-8 text only; decoded at runtime). Regenerate with
  `tools/encode_video_thumbnails.py`. Coming-soon state shows the poster
  with a light overlay + "শীঘ্রই আসছে" chip.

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

## R2 free-tier accounting, monitoring, kill-switch (Tanvir, 2026-12-16)

Rule: **never cross the R2 free limit.** Bucket `chashbash-videos`, public
domain `https://pub-5fb288f9523a48df96e383c2ca61b56c.r2.dev`.

| Meter | Free limit | Our usage | Headroom |
|---|---|---|---|
| Storage | 10 GB | 76 videos = 46.2 MB (~0.45%) | ~216x the whole batch |
| Egress | Free, unlimited | — | No charge at any volume |
| Class B operations (GET/HEAD) | 10M/month | 1 op per video download | 100k users x all 76 videos = 7.6M ops, still free; limit reached only at ~131k full-batch users/month |

App-side request minimisation (`VideoUsagePolicy` + `VideoDownloadManager`):
downloaded videos are cached on device with an exact-size check and are
**never re-downloaded**; no HEAD/polling requests; incomplete downloads are
rejected so a truncated file cannot trigger repeat downloads; the
kill-switch flag is fetched at most once per day per device.

Kill-switch, in order of strength:
1. **Bucket public access off** (Cloudflare dashboard > R2 >
   `chashbash-videos` > Settings > Public access): instant, stops every
   download, no app update. Cached videos keep playing offline; lesson
   text still teaches everything.
2. **Control file**: set `videos/_control.json` to
   `{"downloadsEnabled": false}` — apps pause new downloads within a day
   (daily cached check) and show a "downloads paused" message.
3. App update emptying `VideoCatalog.PUBLIC_BASE_URL` (slowest).

Monitoring runbook (main chat / Tanvir, monthly or after any viral spike):
Cloudflare dashboard > R2 > `chashbash-videos` > Metrics — check storage
and Class B operations against the table above. **Act at 80% of any limit**
(8M Class B ops/month): flip the control file first; if usage keeps
climbing, disable public access and decide (paid R2 vs Drive fallback)
before re-enabling. Upload/verify tooling: `tools/r2_upload_videos.py`
(credentials via Secure Vault env only, never committed).

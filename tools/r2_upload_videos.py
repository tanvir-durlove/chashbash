#!/usr/bin/env python3
"""Upload the 76 approved step videos to Cloudflare R2 (bucket chashbash-videos)
and verify each public URL.

Credentials come from the environment only (Secure Vault injection / CI secret);
never hard-code or commit them:
  R2_ACCOUNT_ID          Cloudflare account id
  R2_ACCESS_KEY_ID       R2 S3 API token access key id
  R2_SECRET_ACCESS_KEY   R2 S3 API token secret

Usage:
  python3 tools/r2_upload_videos.py [--verify-only]

Source files: ~/workspace/krishi-app/video-research/steps/<lesson>/step-NN.mp4
Catalog:      ~/workspace/krishi-app/video-catalog-v0.1.json
Public base:  https://pub-5fb288f9523a48df96e383c2ca61b56c.r2.dev
Keys:         videos/<lesson>/step-NN.mp4  (root step-01..07 duplicates excluded)
"""
import hashlib
import hmac
import json
import os
import sys
import urllib.request
from datetime import datetime, timezone

BUCKET = "chashbash-videos"
PUBLIC_BASE = "https://pub-5fb288f9523a48df96e383c2ca61b56c.r2.dev"
CATALOG = os.path.expanduser("~/workspace/krishi-app/video-catalog-v0.1.json")
STEPS_DIR = os.path.expanduser("~/workspace/krishi-app/video-research/steps")


def _sign(key: bytes, msg: str) -> bytes:
    return hmac.new(key, msg.encode(), hashlib.sha256).digest()


def put_object(account: str, access: str, secret: str, key: str, data: bytes) -> int:
    host = f"{account}.r2.cloudflarestorage.com"
    now = datetime.now(timezone.utc)
    amz_date = now.strftime("%Y%m%dT%H%M%SZ")
    date = now.strftime("%Y%m%d")
    payload_hash = hashlib.sha256(data).hexdigest()
    headers = {
        "content-type": "application/json" if key.endswith(".json") else "video/mp4",
        "host": host,
        "x-amz-content-sha256": payload_hash,
        "x-amz-date": amz_date,
    }
    signed = ";".join(sorted(headers))
    canon_headers = "".join(f"{k}:{headers[k]}\n" for k in sorted(headers))
    canon_req = "\n".join(
        ["PUT", f"/{BUCKET}/{key}", "", canon_headers, signed, payload_hash]
    )
    scope = f"{date}/auto/s3/aws4_request"
    to_sign = "\n".join(
        ["AWS4-HMAC-SHA256", amz_date, scope,
         hashlib.sha256(canon_req.encode()).hexdigest()]
    )
    k = _sign(("AWS4" + secret).encode(), date)
    k = _sign(k, "auto")
    k = _sign(k, "s3")
    k = _sign(k, "aws4_request")
    signature = hmac.new(k, to_sign.encode(), hashlib.sha256).hexdigest()
    req = urllib.request.Request(
        f"https://{host}/{BUCKET}/{key}", data=data, method="PUT"
    )
    for name, value in headers.items():
        if name != "host":
            req.add_header(name, value)
    req.add_header(
        "Authorization",
        f"AWS4-HMAC-SHA256 Credential={access}/{scope}, "
        f"SignedHeaders={signed}, Signature={signature}",
    )
    with urllib.request.urlopen(req) as resp:
        return resp.status


def verify(key: str, size: int) -> bool:
    # Range GET, not HEAD: r2.dev may 403 HEAD from some clients.
    req = urllib.request.Request(f"{PUBLIC_BASE}/{key}")
    req.add_header("Range", "bytes=0-0")
    try:
        with urllib.request.urlopen(req) as resp:
            if resp.status == 206:
                total = resp.headers.get("Content-Range", "").rsplit("/", 1)[-1]
                return total.isdigit() and int(total) == size
            return resp.status == 200 and int(resp.headers["Content-Length"]) == size
    except Exception as exc:  # noqa: BLE001 - report and continue
        print(f"  verify failed {key}: {exc}")
        return False


def main() -> int:
    verify_only = "--verify-only" in sys.argv
    videos = json.load(open(CATALOG))["videos"]
    assert len(videos) == 76, len(videos)
    account = os.environ.get("R2_ACCOUNT_ID", "")
    access = os.environ.get("R2_ACCESS_KEY_ID", "")
    secret = os.environ.get("R2_SECRET_ACCESS_KEY", "")
    if not verify_only and not (account and access and secret):
        print("Missing R2_ACCOUNT_ID / R2_ACCESS_KEY_ID / R2_SECRET_ACCESS_KEY "
              "(provide via Secure Vault, never commit).")
        return 2
    ok = 0
    for v in videos:
        key, size = v["r2Key"], v["sizeBytes"]
        path = os.path.join(STEPS_DIR, key.removeprefix("videos/"))
        data = open(path, "rb").read()
        assert len(data) == size, (key, len(data), size)
        if not verify_only:
            status = put_object(account, access, secret, key, data)
            print(f"PUT {key} -> {status}")
        if verify(key, size):
            ok += 1
        else:
            print(f"  NOT VERIFIED: {key}")
    if not verify_only:
        # Kill-switch control file (VideoUsagePolicy): downloads on.
        # Flip to {"downloadsEnabled": false} to pause near the free limit.
        status = put_object(
            account, access, secret,
            "videos/_control.json", b'{"downloadsEnabled": true}',
        )
        print(f"PUT videos/_control.json -> {status}")
    print(f"verified {ok}/76")
    return 0 if ok == 76 else 1


if __name__ == "__main__":
    raise SystemExit(main())

#!/usr/bin/env python3
"""Regenerate bundled step-video poster thumbnails.

Source: Design's 76 JPEG posters (640x360) in
~/workspace/krishi-app/video-thumbnails/<lesson>/step-<NN>.jpg
Output: app/src/main/assets/video-thumbnails/<lesson>-step-<NN>.webp.b64

WebP quality 78 (~856 KB total vs ~1.9 MB JPEG). Base64 text because the
GitHub connector can only push UTF-8 files; the app decodes at runtime
(VideoDownloadSection). If a binary upload route becomes available,
replace the .b64 assets with plain .webp drawables and drop the decode.
Requires Pillow.
"""
import base64
import pathlib
import sys

from PIL import Image

SRC = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else (
    pathlib.Path.home() / "workspace/krishi-app/video-thumbnails"
)
DST = pathlib.Path(__file__).resolve().parent.parent / (
    "app/src/main/assets/video-thumbnails"
)


def main() -> None:
    DST.mkdir(parents=True, exist_ok=True)
    total = 0
    posters = sorted(SRC.glob("*/step-*.jpg"))
    for poster in posters:
        image = Image.open(poster)
        webp = DST / f"{poster.parent.name}-{poster.stem}.webp"
        image.save(webp, "WEBP", quality=78, method=6)
        encoded = base64.encodebytes(webp.read_bytes()).decode()
        pathlib.Path(str(webp) + ".b64").write_text(encoded)
        webp.unlink()
        total += len(encoded)
    print(f"{len(posters)} thumbnails, {total} base64 bytes -> {DST}")


if __name__ == "__main__":
    main()

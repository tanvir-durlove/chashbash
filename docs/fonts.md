# Bundled fonts

Display/headline type is **Noto Serif Bengali SemiBold**; title/body/label
type is **Hind Siliguri** (Regular, SemiBold, Bold). Wiring lives in
`ui/theme/FontLoader.kt` + `ui/theme/Theme.kt`.

## Why base64 assets, not res/font

The GitHub connector used to push this repo only carries UTF-8 text, so
binary TTFs cannot be pushed directly — the same constraint behind the
video thumbnails (`assets/video-thumbnails/*.webp.b64`). The fonts
therefore ship as base64 text in `app/src/main/assets/fonts/*.ttf.b64`
(76-column wrap). At runtime `FontLoader` decodes each asset once per
process into `cacheDir/fonts/<name>-v1.ttf` (temp file + rename, TTF
magic checked) and builds Compose `FontFamily`s from the files. Any
failure falls back to platform Serif/SansSerif, per family; a partially
decoded Hind Siliguri still loads with the weights that succeeded.
Decoding is synchronous on first composition (~760 KB of base64) to
avoid a fallback-font flash and layout shift; later calls hit the
process cache or the already-decoded cache files.

If the font bytes ever change, bump the `-v1` cache-file suffix in
`FontLoader.kt`, or existing installs keep using the old cached decode.

## Sources and license

Both families are SIL Open Font License 1.1, taken from the official
Google Fonts repository (`github.com/google/fonts`). Neither declares a
Reserved Font Name, so the subsetted fonts keep their original names.
The full license texts ship in the app assets as
`assets/fonts/OFL-NotoSerifBengali.txt` and
`assets/fonts/OFL-HindSiliguri.txt`, as OFL redistribution requires.

| Family | Upstream file | Version | Copyright |
|---|---|---|---|
| Noto Serif Bengali | `ofl/notoserifbengali/NotoSerifBengali[wdth,wght].ttf` (variable; instantiated `wght=600, wdth=100`) | 3.000 | The Noto Project Authors |
| Hind Siliguri | `ofl/hindsiliguri/HindSiliguri-{Regular,SemiBold,Bold}.ttf` | 1.001 | Indian Type Foundry |

Only SemiBold is bundled for Noto Serif Bengali because display/headline
styles are all SemiBold; a Bold or Normal request on the display family
matches to SemiBold, the closest bundled weight. Hind Siliguri Bold is
bundled because body-family text does request Bold (e.g. the Home avatar
initial).

## Subsetting

Each TTF is subset to Bengali + Latin with fontTools 4.46.0
(`python3 -m fontTools.subset`), keeping the default OpenType layout
features — which include the Bengali shaping features (`akhn`, `blwf`,
`half`/`pstf`, `pres`, `abvs`, `blws`, `psts`, `haln`, `rphf`, `nukt`,
…) — plus the full name table (copyright/license strings included):

```
--unicodes="U+0020-007E,U+00A0-00FF,U+0964-0965,U+0980-09FF,U+2000-206F,U+2212"
--name-IDs='*' --name-languages='*' --no-hinting
--drop-tables+=vhea,vmtx,STAT
```

That covers the full Bengali block (conjuncts, ৳ U+09F3, Bengali
digits), the danda । U+0964 the strings use heavily, basic Latin +
Latin-1 (° · × ÷), and general punctuation (– — • … ›, ZWJ/ZWNJ).
Hinting bytecode is dropped: it roughly halves Hind Siliguri and
Android renders at densities where it has little effect. The only
characters the app uses that these fonts never had (✓ and emoji) still
come from Android's system font fallback, exactly as before.

The Noto Serif Bengali instance's name table was corrected after
instancing (it still said "Regular" on a wght=600 font) to
"Noto Serif Bengali SemiBold", `usWeightClass` 600.

## Sizes

| Asset | Base64 bytes | Decoded TTF bytes | TTF sha256 |
|---|---:|---:|---|
| `noto-serif-bengali-semibold.ttf.b64` | 291,818 | 216,020 | `f96c9d8171da531891a6d8d008bcd78112c73d7a39b0938d8817a69bcd18de6e` |
| `hind-siliguri-regular.ttf.b64` | 156,481 | 115,836 | `058fe25ee2a6d1155b92e0fc4ee3e194c60c7007e643ab1d1e2c23da415bb950` |
| `hind-siliguri-semibold.ttf.b64` | 155,905 | 115,408 | `b22b174c0739f9f5e79f1d6f6dfb1ad5a6b19660d6b008f8246f5e3d1611740b` |
| `hind-siliguri-bold.ttf.b64` | 153,948 | 113,960 | `1190de7cbf0b2bb064b634d4645415310c7ce1d273607c39f3df547933cf0531` |
| **Total** | **758,152** | **561,224** | |

Plus the two OFL texts (4,383 + 4,371 bytes). Base64 inflates by a
third over the TTFs; the assets still compress inside the APK/AAB.
For scale, the bundled video thumbnails are ~1.3 MB of base64.

package com.tanvir.chashbash.ui.theme

import android.content.Context
import android.util.Base64
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import java.io.File

/**
 * Bundled Bangla fonts: Noto Serif Bengali SemiBold for display/headline,
 * Hind Siliguri Regular/SemiBold/Bold for body/UI. Both are SIL OFL 1.1;
 * see docs/fonts.md for sources, subsetting, and the license texts shipped
 * in assets/fonts/OFL-*.txt.
 *
 * The TTFs ship as base64 text assets (ttf.b64 files under assets/fonts),
 * the same workaround as the video thumbnails: the GitHub connector used
 * to push this repo only carries UTF-8 text, so binary font files cannot
 * be pushed
 * directly. On first use each asset is decoded once into cacheDir/fonts/
 * and handed to Compose as a file-backed [Font]. Any failure (missing
 * asset, bad base64, unwritable cache) falls back to the platform
 * Serif/SansSerif families, so text always renders.
 */
internal data class ChashbashFontFamilies(
    val display: FontFamily,
    val body: FontFamily,
)

private data class BundledFont(
    /** Asset path of the base64-encoded TTF. */
    val asset: String,
    /**
     * Decoded file name under cacheDir/fonts/. The -v1 suffix is the
     * cache version: bump it whenever the bundled font bytes change, or
     * existing installs keep decoding the old cached file forever.
     */
    val cacheFileName: String,
    val weight: FontWeight,
)

private val DisplayFonts = listOf(
    BundledFont(
        asset = "fonts/noto-serif-bengali-semibold.ttf.b64",
        cacheFileName = "noto-serif-bengali-semibold-v1.ttf",
        weight = FontWeight.SemiBold,
    ),
)

private val BodyFonts = listOf(
    BundledFont(
        asset = "fonts/hind-siliguri-regular.ttf.b64",
        cacheFileName = "hind-siliguri-regular-v1.ttf",
        weight = FontWeight.Normal,
    ),
    BundledFont(
        asset = "fonts/hind-siliguri-semibold.ttf.b64",
        cacheFileName = "hind-siliguri-semibold-v1.ttf",
        weight = FontWeight.SemiBold,
    ),
    BundledFont(
        asset = "fonts/hind-siliguri-bold.ttf.b64",
        cacheFileName = "hind-siliguri-bold-v1.ttf",
        weight = FontWeight.Bold,
    ),
)

private object ChashbashFontLoader {

    // Process-wide cache: decode + disk write happens once per process,
    // not once per activity or recomposition. Only a result where at
    // least one real family loaded is cached, so a transient failure
    // (both families on fallback) is retried on the next theme entry
    // instead of sticking for the whole process.
    @Volatile
    private var cached: ChashbashFontFamilies? = null

    fun load(context: Context): ChashbashFontFamilies {
        cached?.let { return it }
        return synchronized(this) {
            cached?.let { return@synchronized it }
            val families = ChashbashFontFamilies(
                display = loadFamily(context, DisplayFonts, FontFamily.Serif),
                body = loadFamily(context, BodyFonts, FontFamily.SansSerif),
            )
            if (families.display !== FontFamily.Serif ||
                families.body !== FontFamily.SansSerif
            ) {
                cached = families
            }
            families
        }
    }

    private fun loadFamily(
        context: Context,
        specs: List<BundledFont>,
        fallback: FontFamily,
    ): FontFamily {
        // Partial success still wins: e.g. Hind Regular decoded but
        // SemiBold failed gives a one-weight family and Compose matches
        // SemiBold requests to the closest available weight.
        val fonts = specs.mapNotNull { spec ->
            decodeFont(context, spec)?.let { file -> Font(file, spec.weight) }
        }
        return if (fonts.isEmpty()) fallback else FontFamily(fonts)
    }

    private fun decodeFont(context: Context, spec: BundledFont): File? =
        runCatching {
            val dir = File(context.cacheDir, "fonts").apply { mkdirs() }
            val target = File(dir, spec.cacheFileName)
            // The target only ever appears via the rename below, so a
            // non-empty file here is a complete decode from an earlier
            // launch; reuse it without touching the asset again.
            if (target.isFile && target.length() > 0L) return@runCatching target

            val encoded = context.assets.open(spec.asset)
                .bufferedReader()
                .use { it.readText() }
            val bytes = Base64.decode(encoded, Base64.DEFAULT)
            // TTF magic 0x00010000: reject anything that is not a font
            // before it reaches the typeface loader.
            require(
                bytes.size > 4 &&
                    bytes[0] == 0.toByte() && bytes[1] == 1.toByte() &&
                    bytes[2] == 0.toByte() && bytes[3] == 0.toByte(),
            ) { "Decoded asset ${spec.asset} is not a TTF" }

            // Write to a temp file, then rename, so a crash mid-write can
            // never leave a truncated font at the target path.
            val tmp = File(dir, spec.cacheFileName + ".tmp")
            tmp.writeBytes(bytes)
            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            target
        }.getOrNull()
}

/**
 * Loads (once per process) and remembers the bundled font families.
 * The first call does ~760 KB of base64 decode plus cache writes
 * synchronously on the composition thread; that is a deliberate trade:
 * loading asynchronously would flash fallback-font text and then shift
 * layout when the real families arrive. Later calls hit the process
 * cache and do no IO.
 */
@Composable
internal fun rememberChashbashFontFamilies(): ChashbashFontFamilies {
    val context = LocalContext.current.applicationContext
    return remember(context) { ChashbashFontLoader.load(context) }
}

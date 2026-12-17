plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    // Screenshot tests on Robolectric Native Graphics (docs/screenshot-tests.md)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "com.tanvir.chashbash"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.tanvir.chashbash"
        // Android 8.0 (API 26): covers the low-end phones common in Bangladesh
        // while keeping modern APIs (adaptive icons, notification channels).
        minSdk = 26
        targetSdk = 37
        // Bump versionCode on every Play upload; versionName is the
        // user-visible semver. See docs/release-checklist.md.
        versionCode = 3
        versionName = "0.3.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    // Google/Facebook login only works when the APK is signed with a key
    // whose SHA-1 is registered in Firebase/Meta. Locally that is the
    // default ~/.android/debug.keystore (already registered). CI runners
    // would otherwise generate a fresh debug key per run, so CI decodes
    // the same keystore from a GitHub Secret and points
    // CHASHBASH_DEBUG_KEYSTORE at it (see docs/auth-setup.md). The
    // keystore itself is never committed to this public repo. When the
    // env var is absent (local builds), the default debug signing applies.
    val ciDebugKeystore = System.getenv("CHASHBASH_DEBUG_KEYSTORE")
        ?.takeIf { it.isNotBlank() }
        ?.let { file(it) }
        ?.takeIf { it.exists() }

    // Release (upload) signing is plugged in purely through environment
    // variables so the keystore and its passwords never enter this public
    // repo or chat. Tanvir generates the upload keystore himself, stores
    // it in GitHub Secrets / Play App Signing, and CI/local release builds
    // export these four variables (see docs/release-checklist.md). When
    // they are absent the release build stays unsigned, which keeps CI
    // green and can never accidentally ship a debug-signed artifact.
    val releaseKeystore = System.getenv("CHASHBASH_RELEASE_KEYSTORE")
        ?.takeIf { it.isNotBlank() }
        ?.let { file(it) }
        ?.takeIf { it.exists() }
    val releaseStorePassword = System.getenv("CHASHBASH_RELEASE_STORE_PASSWORD")
        ?.takeIf { it.isNotBlank() }
    val releaseKeyAlias = System.getenv("CHASHBASH_RELEASE_KEY_ALIAS")
        ?.takeIf { it.isNotBlank() }
    val releaseKeyPassword = System.getenv("CHASHBASH_RELEASE_KEY_PASSWORD")
        ?.takeIf { it.isNotBlank() }
    val hasReleaseSigning = releaseKeystore != null &&
        releaseStorePassword != null && releaseKeyAlias != null &&
        releaseKeyPassword != null

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = releaseKeystore
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
                // APK Signature Schemes v2+v3 (v1/JAR only needed pre-API 24;
                // minSdk is 26). AAB uploads are re-signed by Play anyway.
                enableV1Signing = false
                enableV2Signing = true
                enableV3Signing = true
            }
        }
        if (ciDebugKeystore != null) {
            create("ciDebug") {
                storeFile = ciDebugKeystore
                // Standard Android debug credentials, not a secret.
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        debug {
            if (ciDebugKeystore != null) {
                signingConfig = signingConfigs.getByName("ciDebug")
            }
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            isDebuggable = false
            isJniDebuggable = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures {
        compose = true
    }
    // Play delivers AAB language splits by device locale, which would
    // strip Bangla or English resources and break the in-app language
    // switcher. Keep every language in the base module; density/ABI
    // splits stay on.
    bundle {
        language {
            enableSplit = false
        }
    }
    lint {
        abortOnError = true
        checkReleaseBuilds = true
    }
    testOptions {
        unitTests {
            // Robolectric screenshot tests render real resources (strings,
            // vector drawables) on the JVM.
            isIncludeAndroidResources = true
            all {
                // Roborazzi-recommended: hardware PixelCopy rendering is
                // closer to a real device than the software path.
                it.systemProperties["robolectric.pixelCopyRenderMode"] = "hardware"
                // Screenshot tests need the Robolectric sandbox + native
                // graphics before their Assume guard can skip; keep them
                // out of plain testDebugUnitTest entirely. They run only
                // under record/compare/verifyRoborazziDebug.
                val roborazziRun = gradle.startParameter.taskNames
                    .any { name -> name.contains("Roborazzi") }
                if (!roborazziRun) {
                    it.exclude("**/screenshot/**")
                }
            }
        }
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.animation)
    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)
    implementation(libs.androidx.credentials)
    implementation(libs.androidx.credentials.play.services.auth)
    implementation(libs.googleid)
    implementation(libs.facebook.login)
    implementation(libs.gma.next.gen.ads)
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    testImplementation(libs.org.json)
    // Screenshot tests (src/test/.../screenshot): Robolectric + Roborazzi
    // on the JVM, Compose test rule from the same BOM as the app UI.
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}


// GMA Next-Gen SDK replaces legacy play-services-ads; exclude the legacy
// modules everywhere so transitive deps cannot cause duplicate symbols.
configurations.configureEach {
    exclude(group = "com.google.android.gms", module = "play-services-ads")
    exclude(group = "com.google.android.gms", module = "play-services-ads-lite")
}

// Roborazzi screenshot tests (docs/screenshot-tests.md). Golden images are
// committed under src/test/screenshots so they survive `clean` and review
// in PRs; comparison diffs stay in build output.
roborazzi {
    outputDir.set(file("src/test/screenshots"))
    compare {
        outputDir.set(file("build/outputs/roborazzi-compare"))
    }
}

// Until the first goldens are recorded in CI and committed, verify must
// not fail the build: with no golden PNGs the task is skipped. Once
// goldens exist, verifyRoborazziDebug runs (and fails on diff) as usual.
// Plain testDebugUnitTest never verifies: all roborazzi.test.* modes
// default to false, and the screenshot tests additionally skip
// themselves unless a record/compare/verify mode is active.
val screenshotGoldenDir = file("src/test/screenshots")
tasks.matching { it.name == "verifyRoborazziDebug" }.configureEach {
    onlyIf("golden screenshots are committed") {
        screenshotGoldenDir.walkTopDown()
            .any { it.isFile && it.extension == "png" }
    }
}

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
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
        versionCode = 2
        versionName = "0.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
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
    implementation(libs.kotlinx.coroutines.android)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}

// TEMPORARY diagnostic (remove before merge): surface lint/test reports as
// GitHub Actions annotations because job logs are not accessible here.
tasks.register("printCiReports") {
    doLast {
        println("::error::CIREPORTS-RAN")
        val lint = layout.buildDirectory.file("reports/lint-results-debug.txt").get().asFile
        if (lint.exists()) {
            lint.readLines().filter { it.contains("Error:") || it.contains("error:") }
                .take(40).forEach { println("::error::LINT $it") }
        }
        val testDir = layout.buildDirectory.dir("test-results/testDebugUnitTest").get().asFile
        testDir.listFiles()?.filter { it.extension == "xml" }?.forEach { f ->
            val text = f.readText()
            if (text.contains("<failure") || text.contains("<error")) {
                println("::error::TEST ${f.name} ${text.take(1500)}")
            }
        }
    }
}
tasks.named("lintDebug") { finalizedBy("printCiReports") }
tasks.named("testDebugUnitTest") { finalizedBy("printCiReports") }
tasks.configureEach {
    if (name.startsWith("compile") && name.contains("Kotlin")) {
        finalizedBy("printCiReports")
    }
}

gradle.buildFinished {
    val failure = this.failure
    if (failure != null) {
        var e: Throwable? = failure
        var depth = 0
        while (e != null && depth < 6) {
            println("::error::BUILDFAIL ${e.javaClass.simpleName}: ${e.message?.take(1200)}")
            e = e.cause
            depth++
        }
    }
}

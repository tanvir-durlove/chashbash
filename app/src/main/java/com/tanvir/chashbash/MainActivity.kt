package com.tanvir.chashbash

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.tanvir.chashbash.data.LanguageStore
import com.tanvir.chashbash.feature.ads.AdsManager
import com.tanvir.chashbash.ui.AppShell
import com.tanvir.chashbash.ui.SplashScreen
import com.tanvir.chashbash.ui.theme.ChashbashMotion
import com.tanvir.chashbash.ui.theme.ChashbashTheme

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        // Bangla by default; English only when the user picks it in-app.
        super.attachBaseContext(LanguageStore.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The app is always light (cream), even in phone dark mode, so the
        // system bars always get the light style (dark icons) — never the
        // auto/dark variant enableEdgeToEdge() would pick by default.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        // AdMob test ads for now (AdConfig); init runs on a background thread.
        AdsManager.initialize(this)
        setContent {
            ChashbashTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    // Splash once per process entry; rememberSaveable keeps
                    // it from replaying on rotation. AppShell (and its
                    // onboarding flow) is untouched behind it.
                    var splashDone by rememberSaveable { mutableStateOf(false) }
                    AnimatedContent(
                        targetState = splashDone,
                        transitionSpec = {
                            fadeIn(ChashbashMotion.standard()) togetherWith
                                fadeOut(ChashbashMotion.standard())
                        },
                        label = "splashToApp",
                    ) { done ->
                        if (done) {
                            AppShell()
                        } else {
                            SplashScreen(tagline = stringResource(R.string.splash_tagline), onFinished = { splashDone = true })
                        }
                    }
                }
            }
        }
    }
}

package com.tanvir.chashbash

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.tanvir.chashbash.data.LanguageStore
import com.tanvir.chashbash.feature.ads.AdsManager
import com.tanvir.chashbash.ui.AppShell
import com.tanvir.chashbash.ui.theme.ChashbashTheme

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        // Bangla by default; English only when the user picks it in-app.
        super.attachBaseContext(LanguageStore.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // AdMob test ads for now (AdConfig); init runs on a background thread.
        AdsManager.initialize(this)
        setContent {
            ChashbashTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppShell()
                }
            }
        }
    }
}

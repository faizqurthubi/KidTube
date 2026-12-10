package com.faiz.kidtube

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.faiz.kidtube.data.CrashLog
import com.faiz.kidtube.ui.KidTubeViewModel
import com.faiz.kidtube.ui.PlayerScreen
import com.faiz.kidtube.ui.theme.KidTubeTheme

/**
 * Satu layar saja, fullscreen immersive, layar selalu menyala.
 * Tanpa tab / menu / navigasi lain.
 */
class MainActivity : ComponentActivity() {

    private val viewModel: KidTubeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Tangkap crash dan simpan laporannya sebelum app mati,
        // supaya penyebab force close bisa dibaca saat app dibuka lagi.
        CrashLog.install(this)

        // Layar selalu menyala selama app dibuka.
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        // Fullscreen immersive: sembunyikan status bar + nav bar.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val controller = WindowInsetsControllerCompat(window, window.decorView)
        controller.hide(WindowInsetsCompat.Type.systemBars())
        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        setContent {
            KidTubeTheme(darkTheme = true) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PlayerScreen(viewModel = viewModel)
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            // Jaga immersive tetap hidup setelah dialog SAF / bottom sheet ditutup.
            val controller = WindowInsetsControllerCompat(window, window.decorView)
            controller.hide(WindowInsetsCompat.Type.systemBars())
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }
}

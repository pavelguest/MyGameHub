package com.mygamehub

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewTreeObserver
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat

class SplashActivity : AppCompatActivity() {

    private val handler = Handler(Looper.getMainLooper())

    private val openApp = Runnable {
        startActivity(Intent(this, MainActivity::class.java))
        @Suppress("DEPRECATION")
        overridePendingTransition(R.anim.splash_fade_in, R.anim.splash_fade_out)
        finish()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Returning to a running app should not replay the opening animation.
        if (MainActivity.instance != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Let the animated scene extend under the status and navigation bars.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        disableSystemBarContrast()

        setContentView(R.layout.activity_splash)

        // Start counting only once the animated scene has actually been drawn.
        // On cold starts the Android 12+ system splash covers the activity for a
        // moment, and counting from onCreate would cut the animation short.
        val splashView = findViewById<View>(R.id.splash_background)
        splashView.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    splashView.viewTreeObserver.removeOnPreDrawListener(this)
                    handler.postDelayed(openApp, SPLASH_DURATION_MS)
                    return true
                }
            },
        )
    }

    @Suppress("DEPRECATION")
    private fun disableSystemBarContrast() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isStatusBarContrastEnforced = false
            window.isNavigationBarContrastEnforced = false
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(openApp)
        super.onDestroy()
    }

    private companion object {
        const val SPLASH_DURATION_MS = 1_200L
    }
}

package com.closet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.closet.core.navigation.ClosetApp
import com.closet.core.navigation.Routes
import com.closet.core.theme.ClosetTheme
import com.closet.data.repository.AuthRepositoryImpl
import com.closet.domain.model.UserStatus
import com.closet.feature.splash.ClosetVideoSplash
import kotlinx.coroutines.launch

/**
 * Single Activity — Netflix cold-start pattern.
 *
 * Flow: System splash (black, <16 ms) → VideoSplash → App navigation. Auth check happens in the
 * background while the video plays.
 */
class MainActivity : ComponentActivity() {
    private var appState by mutableStateOf<AppState>(AppState.FirstFrame)
    private var startRoute: String = Routes.AUTH

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Dismiss system splash immediately — we own the first frame
        splashScreen.setKeepOnScreenCondition { false }

        enableEdgeToEdge()

        // Draw a minimal black frame so Android releases the system splash in ~16 ms
        setContent { ClosetTheme { ClosetAppRoot(appState, startRoute) } }

        // After the first frame is on-screen, kick off the real flow
        window.decorView.post { startAppFlowAfterFirstFrame() }
    }

    private fun startAppFlowAfterFirstFrame() {
        appState = AppState.VideoSplash

        // Resolve auth route in the background while the video plays
        lifecycleScope.launch { startRoute = resolveStartRoute() }
    }

    /** Called by ClosetVideoSplash when the animation finishes or errors. */
    fun onVideoFinished() {
        appState = AppState.AppReady
    }
}

// ── State machine ────────────────────────────────────────────────────────────

private enum class AppState {
    FirstFrame, // Minimal black box — renders in <16 ms
    VideoSplash, // Brand animation playing
    AppReady // Real navigation tree
}

// ── Root composable ──────────────────────────────────────────────────────────

@Composable
private fun ClosetAppRoot(appState: AppState, startRoute: String) {
    when (appState) {
        AppState.FirstFrame -> {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black))
        }
        AppState.VideoSplash -> {
            val activity = LocalContext.current as? MainActivity
            ClosetVideoSplash(onAnimationFinished = { activity?.onVideoFinished() })
        }
        AppState.AppReady -> {
            ClosetApp(startDestination = startRoute)
        }
    }
}

// ── Auth route resolution ────────────────────────────────────────────────────

private suspend fun resolveStartRoute(): String {
    val repo = AuthRepositoryImpl()
    if (!repo.isUserAuthenticated()) return Routes.AUTH

    // Fetch full user data from Firestore to check status
    val user = repo.getCurrentUser()
    return when {
        user?.status == UserStatus.NEW || user?.gender == null ->
                Routes.AUTH // Incomplete: Back to auth
        else -> Routes.WARDROBE // Complete: Straight to wardrobe
    }
}

package com.closet.feature.splash

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.VideoView
import com.closet.R

/**
 * Video splash animation — Netflix cold-start pattern.
 * Plays animation.mp4 from res/raw, then calls onFinished.
 * Isolated in its own feature module for clean separation.
 */
@Composable
fun ClosetVideoSplash(onAnimationFinished: () -> Unit) {
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(320.dp),
            factory = {
                val videoUri = Uri.parse("android.resource://${context.packageName}/${R.raw.animation}")
                VideoView(it).apply {
                    setVideoURI(videoUri)
                    setOnPreparedListener { mediaPlayer ->
                        mediaPlayer.isLooping = false
                        start()
                    }
                    setOnCompletionListener { onAnimationFinished() }
                    setOnErrorListener { _, _, _ ->
                        onAnimationFinished()
                        true
                    }
                }
            }
        )
    }
}

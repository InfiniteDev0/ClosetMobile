package com.closet.core.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Checkroom
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.closet.core.theme.ClosetBlack
import com.closet.core.theme.ClosetGray200
import com.closet.core.theme.ClosetWhite
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Reusable orbiting circles animation.
 * Used on auth screen — can be reused anywhere branding is needed.
 */
@Composable
fun OrbitingCirclesAuth() {
    val outerRadius = 140.dp
    val innerRadius = 80.dp
    val density = LocalDensity.current
    val outerRadiusPx = with(density) { outerRadius.toPx() }
    val innerRadiusPx = with(density) { innerRadius.toPx() }

    val outerTransition = rememberInfiniteTransition(label = "outerOrbit")
    val outerAngle by outerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing)
        ),
        label = "outerAngle"
    )

    val innerTransition = rememberInfiniteTransition(label = "innerOrbit")
    val innerAngle by innerTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing)
        ),
        label = "innerAngle"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp),
        contentAlignment = Alignment.Center
    ) {
        // Orbit track lines
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color.Black.copy(alpha = 0.08f),
                radius = outerRadiusPx,
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = Color.Black.copy(alpha = 0.08f),
                radius = innerRadiusPx,
                style = Stroke(width = 2f)
            )
        }

        // Center logo
        Box(
            modifier = Modifier
                .size(80.dp)
                .background(ClosetWhite, RoundedCornerShape(40.dp))
                .border(2.dp, ClosetBlack, RoundedCornerShape(40.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Checkroom,
                contentDescription = null,
                tint = ClosetBlack,
                modifier = Modifier.size(36.dp)
            )
        }

        // Outer orbit — 3 icons, 120° apart
        OrbitingIcon(angle = outerAngle, radiusPx = outerRadiusPx, size = 48.dp) {
            Icon(Icons.Outlined.Checkroom, null, tint = ClosetBlack, modifier = Modifier.size(22.dp))
        }
        OrbitingIcon(angle = outerAngle + 120f, radiusPx = outerRadiusPx, size = 48.dp) {
            Icon(Icons.Outlined.ShoppingBag, null, tint = ClosetBlack, modifier = Modifier.size(22.dp))
        }
        OrbitingIcon(angle = outerAngle + 240f, radiusPx = outerRadiusPx, size = 48.dp) {
            Icon(Icons.Outlined.AutoAwesome, null, tint = ClosetBlack, modifier = Modifier.size(22.dp))
        }

        // Inner orbit — 2 icons, 180° apart, reverse direction
        OrbitingIcon(angle = innerAngle, radiusPx = innerRadiusPx, size = 40.dp) {
            Icon(Icons.Outlined.ContentCut, null, tint = ClosetBlack, modifier = Modifier.size(18.dp))
        }
        OrbitingIcon(angle = innerAngle + 180f, radiusPx = innerRadiusPx, size = 40.dp) {
            Icon(Icons.Outlined.FavoriteBorder, null, tint = ClosetBlack, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun OrbitingIcon(
    angle: Float,
    radiusPx: Float,
    size: Dp,
    content: @Composable () -> Unit
) {
    val radians = Math.toRadians(angle.toDouble())
    val x = (cos(radians) * radiusPx).roundToInt()
    val y = (sin(radians) * radiusPx).roundToInt()

    Box(
        modifier = Modifier
            .offset { IntOffset(x, y) }
            .size(size)
            .background(ClosetWhite, RoundedCornerShape(50))
            .border(1.dp, ClosetGray200, RoundedCornerShape(50)),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

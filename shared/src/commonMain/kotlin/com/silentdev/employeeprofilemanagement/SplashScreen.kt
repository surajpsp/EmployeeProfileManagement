package com.silentdev.employeeprofilemanagement

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import employeeprofilemanagement.shared.generated.resources.Res
import employeeprofilemanagement.shared.generated.resources.ic_users
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SplashScreen() {
    val gradient = remember {
        Brush.linearGradient(
            0.0f to Color(0xFFFFF8E7),
            0.65f to Color(0xFFF4F5F2),
            start = Offset.Zero,
            end = Offset(300f, Float.POSITIVE_INFINITY),
        )
    }

    val logoScale = remember { Animatable(0.72f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffsetDp = remember { Animatable(14f) }
    val bottomAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        // Run entry animations concurrently so the full splash assembles fast
        // (~500ms) and stays fully visible — no long staggered delays that could
        // race the dismiss timer.
        launch { logoAlpha.animateTo(1f, tween(260)) }
        launch {
            logoScale.animateTo(
                1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium)
            )
        }
        launch {
            delay(120)
            launch { textAlpha.animateTo(1f, tween(360)) }
            textOffsetDp.animateTo(0f, tween(360, easing = FastOutSlowInEasing))
        }
        launch {
            delay(220)
            bottomAlpha.animateTo(1f, tween(360))
        }
    }

    val spinTransition = rememberInfiniteTransition(label = "spin")
    val spinAngle by spinTransition.animateFloat(
        0f, 360f,
        infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "spinAngle",
    )

    val sparkle = rememberInfiniteTransition(label = "sparkle")
    val s1y by sparkle.animateFloat(
        -4f, 4f,
        infiniteRepeatable(tween(3400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "s1y",
    )
    val s2y by sparkle.animateFloat(
        3f, -3f,
        infiniteRepeatable(tween(4000, easing = FastOutSlowInEasing, delayMillis = 600), RepeatMode.Reverse),
        label = "s2y",
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        SparkleStar(
            modifier = Modifier
                .padding(start = 72.dp, top = 180.dp)
                .offset(y = s1y.dp),
            size = 20.dp,
            alpha = 0.5f,
        )
        SparkleStar(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 82.dp, bottom = 220.dp)
                .offset(y = s2y.dp),
            size = 14.dp,
            alpha = 0.35f,
        )

        // Logo + title centred
        Column(
            Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            Box(
                Modifier
                    .graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    }
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(26.dp),
                        ambientColor = Color(0x73FFC107),
                        spotColor = Color(0x73FFC107),
                    )
                    .size(92.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFFFFC107)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(Res.drawable.ic_users),
                    contentDescription = null,
                    modifier = Modifier.size(46.dp),
                    colorFilter = ColorFilter.tint(Color(0xFF191919)),
                )
            }

            Column(
                Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = textOffsetDp.value.dp.toPx()
                },
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "Roster",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 34.sp,
                    letterSpacing = (-0.34).sp,
                    color = Color(0xFF15181E),
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Your team, organized.",
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF565D6D),
                )
            }
        }

        // Bottom spinner + KMP label
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 56.dp)
                .graphicsLayer { alpha = bottomAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            SpinnerArc(spinAngle)
            Text(
                "Kotlin Multiplatform · Android · iOS",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.44.sp,
                color = Color(0xFF9DA3AF),
            )
        }
    }
}

@Composable
private fun SpinnerArc(angleDeg: Float) {
    Canvas(Modifier.size(28.dp)) {
        drawCircle(color = Color(0xFFE7E9ED), style = Stroke(3.dp.toPx()))
        drawArc(
            color = Color(0xFFFFC107),
            startAngle = angleDeg - 90f,
            sweepAngle = 80f,
            useCenter = false,
            style = Stroke(3.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
private fun SparkleStar(modifier: Modifier, size: Dp, alpha: Float) {
    Canvas(modifier.size(size)) {
        val r = this.size.minDimension / 2f
        val inner = r * 0.28f
        val path = Path()
        for (i in 0 until 8) {
            val angle = (i * PI / 4 - PI / 2).toFloat()
            val radius = if (i % 2 == 0) r else inner
            val x = center.x + radius * cos(angle)
            val y = center.y + radius * sin(angle)
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path, Color(0xFFFFC107), alpha = alpha)
    }
}

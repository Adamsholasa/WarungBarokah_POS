package com.budenita.pos.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.budenita.pos.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val CreamBg = Color(0xFFFBF7EC)
private val BrandGreen = Color(0xFF08543F)
private val BrandGold = Color(0xFFEE9D0B)

@Composable
fun BarokahSplashScreen(
    onFinished: () -> Unit
) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val starScale = remember { Animatable(0f) }
    val circleScale = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.72f) }
    val logoAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    val snappyEasing = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

    LaunchedEffect(Unit) {
        // Fase 1 (0.00 - 0.45 dtk): Bintang pop + Circle Zoom In
        launch {
            starScale.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 420f))
            starScale.animateTo(0f, tween(180))
        }
        delay(180)
        circleScale.animateTo(16f, tween(300, easing = FastOutSlowInEasing))

        // Fase 2 (0.48 - 1.25 dtk): Circle Zoom Out + Logo Reveal
        launch {
            circleScale.animateTo(0f, tween(380, easing = snappyEasing))
        }
        delay(140)
        launch { logoAlpha.animateTo(1f, tween(320)) }
        logoScale.animateTo(1f, spring(dampingRatio = 0.62f, stiffness = 300f))

        // Fase 3 & 4 (Hold singkat -> Exit mulus ke Dashboard/Login)
        delay(900)
        launch { exitScale.animateTo(1.06f, tween(320, easing = snappyEasing)) }
        exitAlpha.animateTo(0f, tween(320))
        currentOnFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBg)
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        // Circle Morph Layer (Zoom In / Zoom Out)
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (circleScale.value > 0.01f) {
                drawCircle(
                    color = BrandGreen,
                    radius = 36.dp.toPx() * circleScale.value,
                    center = center
                )
            }
            // Bintang 4-sudut intro
            if (starScale.value > 0.01f) {
                val r = 24.dp.toPx() * starScale.value
                val path = Path().apply {
                    moveTo(center.x, center.y - r)
                    quadraticTo(center.x, center.y, center.x + r, center.y)
                    quadraticTo(center.x, center.y, center.x, center.y + r)
                    quadraticTo(center.x, center.y, center.x - r, center.y)
                    quadraticTo(center.x, center.y, center.x, center.y - r)
                    close()
                }
                drawPath(path, color = BrandGold)
            }
        }

        // Logo Barokah - Bu'de Nita
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(logoAlpha.value)
                .scale(logoScale.value)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_barokah),
                contentDescription = "Logo Warung Barokah Bu'de Nita",
                modifier = Modifier.size(230.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "POINT OF SALE • KASIR",
                color = BrandGreen.copy(alpha = 0.65f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 2.sp
            )
        }
    }
}

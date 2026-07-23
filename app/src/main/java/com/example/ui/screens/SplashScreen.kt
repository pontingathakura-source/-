package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.LogoView
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.GoldDark
import com.example.ui.theme.GoldLight
import com.example.ui.theme.GoldPrimary
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun SplashScreen(
    isAutoLoggedIn: Boolean,
    onNavigateNext: (Boolean) -> Unit
) {
    // Pulse animation
    val infiniteTransition = rememberInfiniteTransition(label = "SplashPulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "LogoScale"
    )

    val alphaAnim = remember { Animatable(0f) }

    // Particles random positions
    val particles = remember {
        List(25) {
            Offset(Random.nextFloat(), Random.nextFloat())
        }
    }

    LaunchedEffect(Unit) {
        alphaAnim.animateTo(1f, animationSpec = tween(1000))
        delay(1800)
        onNavigateNext(isAutoLoggedIn)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF201B10), DarkBackground)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Soft Particle Animation Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            particles.forEach { p ->
                drawCircle(
                    color = GoldLight.copy(alpha = 0.25f),
                    radius = Random.nextFloat() * 4f + 2f,
                    center = Offset(p.x * size.width, p.y * size.height)
                )
            }
        }

        // Central Animated Logo
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(alphaAnim.value)
                .scale(scale)
        ) {
            LogoView(size = 96.dp, showTagline = false)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "CRAZY COLLECTION",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = GoldPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Premium Shopping • Mathura",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = GoldLight.copy(alpha = 0.8f),
                    letterSpacing = 1.sp
                )
            )
        }

        // Bottom Footer Tagline
        Text(
            text = "Dharmshala Wali Gali, Near Goverdhan Chauraha",
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 32.dp)
        )
    }
}

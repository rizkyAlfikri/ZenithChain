package com.alfikri.rizky.zenithchain.android.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alfikri.rizky.zenithchain.android.R
import com.alfikri.rizky.zenithchain.android.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onNavigateToHome: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(2000) // Show splash for 2 seconds
        onNavigateToHome()
    }

    // Animated pulsing effect for orbs
    val infiniteTransition = rememberInfiniteTransition(label = "orb_pulse")
    val orbAlpha by infiniteTransition.animateFloat(
        initialValue = 0.15f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orb_alpha"
    )

    // Animated dots bouncing
    val dotBounce1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot1"
    )

    val dotBounce2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing, delayMillis = 150),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot2"
    )

    val dotBounce3 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -10f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing, delayMillis = 300),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot3"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SplashGradientStart,
                        SplashGradientMid,
                        SplashGradientEnd
                    )
                )
            )
    ) {
        // Animated gradient orbs
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            // Top left orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GradientPurple.copy(alpha = orbAlpha),
                        GradientBlue.copy(alpha = orbAlpha / 2),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.2f, size.height * 0.15f),
                    radius = 300f
                ),
                center = Offset(size.width * 0.2f, size.height * 0.15f),
                radius = 300f
            )

            // Bottom right orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GradientBlue.copy(alpha = orbAlpha),
                        GradientCyan.copy(alpha = orbAlpha / 2),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.8f, size.height * 0.85f),
                    radius = 400f
                ),
                center = Offset(size.width * 0.8f, size.height * 0.85f),
                radius = 400f
            )
        }

        // Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo container with gradient border effect
            Box(
                modifier = Modifier.size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer glow effect
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                GradientBlue.copy(alpha = 0.5f),
                                GradientPurple.copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        ),
                        radius = size.minDimension * 0.6f
                    )
                }

                // Logo background
                Surface(
                    modifier = Modifier.size(120.dp),
                    shape = MaterialTheme.shapes.extraLarge,
                    color = SplashGradientMid,
                    tonalElevation = 8.dp,
                    shadowElevation = 16.dp
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // ZenithChain logo from SVG asset
                        Icon(
                            painter = painterResource(id = R.drawable.ic_zenith_chain_logo),
                            contentDescription = "ZenithChain Logo",
                            modifier = Modifier.size(80.dp),
                            tint = Color.Unspecified // Preserve gradient colors
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // App name with gradient effect
            Text(
                text = "ZenithChain",
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                style = MaterialTheme.typography.displayMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.version),
                fontSize = 14.sp,
                color = TextSecondaryDark,
                letterSpacing = 1.2.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Loading dots animation
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(32.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LoadingDot(
                    color = GradientBlue,
                    offsetY = dotBounce1
                )
                LoadingDot(
                    color = GradientPurple,
                    offsetY = dotBounce2
                )
                LoadingDot(
                    color = GradientCyan,
                    offsetY = dotBounce3
                )
            }
        }
    }
}

@Composable
private fun LoadingDot(
    color: Color,
    offsetY: Float
) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .offset(y = offsetY.dp)
            .background(color, shape = androidx.compose.foundation.shape.CircleShape)
    )
}

// ZenithChain logo is now loaded from SVG asset (ic_zenith_chain_logo.xml)
// Previously rendered using Canvas, now using vector drawable for better performance and scalability

package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxLogoEmblem
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    animationsEnabled: Boolean,
    onFinished: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    val logoScale = remember { Animatable(if (animationsEnabled) 0.78f else 1f) }
    val alphaAnim = remember { Animatable(if (animationsEnabled) 0f else 1f) }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (animationsEnabled) {
            alphaAnim.animateTo(1f, tween(550, easing = FastOutSlowInEasing))
            logoScale.animateTo(1f, tween(600, easing = FastOutSlowInEasing))
            progressAnim.animateTo(1f, tween(1150, easing = FastOutSlowInEasing))
        } else {
            progressAnim.snapTo(1f)
            delay(450)
        }
        onFinished()
    }

    CalcyxBackdrop(
        modifier = Modifier
            .fillMaxSize()
            .testTag("splash_screen")
            .clickable { onFinished() }
    ) {
        // Atmospheric misty mountain peaks matching the reference luxury identity
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .align(Alignment.BottomCenter)
        ) {
            val w = size.width
            val h = size.height
            val backPeak = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.58f)
                lineTo(w * 0.24f, h * 0.30f)
                lineTo(w * 0.46f, h * 0.54f)
                lineTo(w * 0.72f, h * 0.22f)
                lineTo(w, h * 0.46f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = backPeak,
                brush = Brush.verticalGradient(
                    listOf(ext.mistGlow.copy(alpha = 0.42f), ext.backdropStart)
                )
            )
            val frontPeak = Path().apply {
                moveTo(0f, h)
                lineTo(0f, h * 0.74f)
                lineTo(w * 0.34f, h * 0.48f)
                lineTo(w * 0.58f, h * 0.68f)
                lineTo(w * 0.88f, h * 0.38f)
                lineTo(w, h * 0.62f)
                lineTo(w, h)
                close()
            }
            drawPath(
                path = frontPeak,
                brush = Brush.verticalGradient(
                    listOf(Color(0xFF0A1912).copy(alpha = 0.85f), ext.backdropStart)
                )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp, vertical = 40.dp)
                .alpha(alphaAnim.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(modifier = Modifier.scale(logoScale.value)) {
                    CalcyxLogoEmblem(size = 132.dp)
                }
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "CALCYX",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 42.sp,
                    letterSpacing = 6.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Calculate Beyond Limits",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.goldAccent
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(196.dp)
                        .height(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(ext.glassSurfaceElevated)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progressAnim.value)
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(ext.keyAccentStart, ext.goldAccent)
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "Developed by Awais",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

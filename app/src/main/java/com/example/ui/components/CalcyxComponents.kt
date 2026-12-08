package com.example.ui.components

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BackgroundStyle
import com.example.ui.theme.KeypadFinish
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun CalcyxBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val ext = LocalCalcyxColors.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ext.backdropStart, ext.backdropMid, ext.backdropEnd)
                )
            )
    ) {
        if (ext.backgroundStyle != BackgroundStyle.MINIMAL_MATTE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ext.mistGlow.copy(alpha = if (ext.isDark) 0.34f else 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.82f, h * 0.14f),
                        radius = w * 0.78f
                    ),
                    center = Offset(w * 0.82f, h * 0.14f),
                    radius = w * 0.78f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            ext.mistGlow.copy(alpha = if (ext.isDark) 0.25f else 0.20f),
                            Color.Transparent
                        ),
                        center = Offset(w * 0.15f, h * 0.78f),
                        radius = w * 0.85f
                    ),
                    center = Offset(w * 0.15f, h * 0.78f),
                    radius = w * 0.85f
                )
                if (ext.backgroundStyle == BackgroundStyle.AURORA_RIBBONS ||
                    ext.backgroundStyle == BackgroundStyle.ATMOSPHERIC_MIST
                ) {
                    val ribbonPath = Path().apply {
                        moveTo(0f, h * 0.65f)
                        cubicTo(w * 0.32f, h * 0.56f, w * 0.66f, h * 0.76f, w, h * 0.60f)
                    }
                    drawPath(
                        path = ribbonPath,
                        brush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                ext.keyAccentStart.copy(alpha = 0.22f),
                                ext.goldAccent.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        ),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun CalcyxLogoEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp
) {
    val ext = LocalCalcyxColors.current
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)

        // Subtle halo
        drawCircle(
            brush = Brush.radialGradient(
                listOf(ext.keyAccentStart.copy(alpha = 0.28f), Color.Transparent)
            ),
            radius = w * 0.55f,
            center = center
        )

        // Gold 'C' outer ring arc
        drawArc(
            brush = Brush.linearGradient(
                listOf(ext.goldAccent, ext.goldAccent.copy(alpha = 0.65f))
            ),
            startAngle = 42f,
            sweepAngle = 276f,
            useCenter = false,
            topLeft = Offset(w * 0.12f, h * 0.12f),
            size = Size(w * 0.76f, h * 0.76f),
            style = Stroke(width = w * 0.13f, cap = StrokeCap.Round)
        )

        // Mini calculator card inside 'C'
        val cardLeft = w * 0.38f
        val cardTop = h * 0.32f
        val cardW = w * 0.36f
        val cardH = h * 0.38f
        drawRoundRect(
            color = ext.glassSurfaceElevated,
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f)
        )
        drawRoundRect(
            color = ext.goldAccent,
            topLeft = Offset(cardLeft, cardTop),
            size = Size(cardW, cardH),
            cornerRadius = CornerRadius(w * 0.06f, w * 0.06f),
            style = Stroke(width = w * 0.025f)
        )

        // Display bar
        drawRoundRect(
            color = ext.keyAccentStart.copy(alpha = 0.35f),
            topLeft = Offset(cardLeft + cardW * 0.15f, cardTop + cardH * 0.14f),
            size = Size(cardW * 0.70f, cardH * 0.20f),
            cornerRadius = CornerRadius(w * 0.02f, w * 0.02f)
        )

        // Equals accent key
        drawRoundRect(
            color = ext.keyAccentStart,
            topLeft = Offset(cardLeft + cardW * 0.58f, cardTop + cardH * 0.45f),
            size = Size(cardW * 0.25f, cardH * 0.38f),
            cornerRadius = CornerRadius(w * 0.025f, w * 0.025f)
        )

        // Emerald sweeping orbit ellipse
        val orbit = Path().apply {
            moveTo(w * 0.08f, h * 0.62f)
            cubicTo(w * 0.22f, h * 0.22f, w * 0.68f, h * 0.18f, w * 0.94f, h * 0.40f)
        }
        drawPath(
            path = orbit,
            brush = Brush.horizontalGradient(
                listOf(ext.keyAccentStart.copy(alpha = 0.2f), ext.keyAccentStart, Color.White.copy(alpha = 0.7f))
            ),
            style = Stroke(width = w * 0.04f, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    borderColor: Color? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val ext = LocalCalcyxColors.current
    val border = borderColor ?: ext.glassBorder
    Surface(
        modifier = modifier
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier.clickable(onClick = onClick, role = Role.Button)
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = ext.glassSurface,
        border = BorderStroke(1.dp, border),
        tonalElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ext.glassSurfaceElevated.copy(alpha = 0.55f),
                            ext.glassSurface
                        )
                    )
                )
                .padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun CalcyxTopBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val ext = LocalCalcyxColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("top_bar_back")
                    .clip(CircleShape)
                    .background(ext.glassSurface)
                    .border(1.dp, ext.glassBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = actions
        )
    }
}

enum class KeyRole { DIGIT, OPERATOR, UTILITY, GOLD_CLEAR, EQUALS }

@Composable
fun CalcyxKeyButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    role: KeyRole = KeyRole.DIGIT,
    hapticsEnabled: Boolean = true,
    soundEnabled: Boolean = false,
    fontSize: TextUnit = 22.sp,
    height: Dp = 62.dp,
    testTag: String? = null
) {
    val ext = LocalCalcyxColors.current
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    val (bgBrush, textColor, border) = when (role) {
        KeyRole.EQUALS -> Triple(
            Brush.linearGradient(listOf(ext.keyAccentStart, ext.keyAccentEnd)),
            if (ext.isDark) Color(0xFF05130B) else Color.White,
            ext.keyAccentStart
        )
        KeyRole.GOLD_CLEAR -> Triple(
            Brush.verticalGradient(listOf(ext.keyOperatorFill, ext.keyFill)),
            ext.goldAccent,
            ext.goldBorder
        )
        KeyRole.OPERATOR -> Triple(
            Brush.verticalGradient(listOf(ext.keyOperatorFill, ext.keyFill)),
            ext.keyAccentStart,
            ext.glassBorder
        )
        KeyRole.UTILITY -> Triple(
            Brush.verticalGradient(listOf(ext.keyOperatorFill, ext.keyFill)),
            ext.keySecondaryText,
            ext.glassBorder
        )
        KeyRole.DIGIT -> Triple(
            Brush.verticalGradient(listOf(ext.keyFill.copy(alpha = 0.96f), ext.keyFill)),
            ext.keyText,
            if (ext.keypadFinish == KeypadFinish.GOLD_TRIMMED) ext.goldBorder else ext.glassBorder
        )
    }

    val shape = ext.buttonShape

    Surface(
        modifier = modifier
            .height(height)
            .minimumInteractiveComponentSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(color = ext.keyAccentStart),
                role = Role.Button
            ) {
                if (hapticsEnabled) {
                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                }
                if (soundEnabled) {
                    playSoftKeyClick()
                }
                onClick()
            },
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            width = if (ext.keypadFinish == KeypadFinish.FLAT_MINIMAL && role == KeyRole.DIGIT) 0.5.dp else 1.dp,
            color = border
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = OutfitFontFamily,
                fontWeight = if (role == KeyRole.EQUALS || role == KeyRole.GOLD_CLEAR) FontWeight.Bold else FontWeight.SemiBold,
                fontSize = fontSize,
                color = textColor,
                maxLines = 1
            )
        }
    }
}

private fun playSoftKeyClick() {
    try {
        val tone = ToneGenerator(AudioManager.STREAM_SYSTEM, 25)
        tone.startTone(ToneGenerator.TONE_PROP_BEEP, 18)
        tone.release()
    } catch (_: Exception) {
        // Ignore on devices/Robolectric without audio hardware
    }
}

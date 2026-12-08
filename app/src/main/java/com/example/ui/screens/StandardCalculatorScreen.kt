package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalcyxSettings
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxKeyButton
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyRole
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import com.example.viewmodel.CalculatorUiState

@Composable
fun StandardCalculatorScreen(
    calcState: CalculatorUiState,
    settings: CalcyxSettings,
    onAppendToken: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onToggleSign: () -> Unit,
    onSmartParen: () -> Unit,
    onSquare: () -> Unit,
    onReciprocal: () -> Unit,
    onEvaluate: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onSwitchToScientific: () -> Unit,
    onOpenHistory: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val haptics = settings.themeState.hapticsEnabled
    val sound = settings.themeState.soundEnabled

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
                .testTag("standard_calculator_screen"),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Utility Row matching Reference Image
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillBadge(
                        label = settings.angleMode.name,
                        onClick = onToggleAngleMode,
                        testTag = "std_angle_toggle"
                    )
                    PillBadge(
                        label = "Scientific",
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = ext.keyAccentStart,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        onClick = onSwitchToScientific,
                        testTag = "switch_to_scientific"
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(calcState.result))
                            Toast.makeText(context, "Copied ${calcState.result}", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("std_copy_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy result",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = {
                            val shareText = if (calcState.expression.isNotBlank()) {
                                "${calcState.expression} = ${calcState.result} (via CALCYX)"
                            } else {
                                calcState.result
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Calculation"))
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("std_share_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share result",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onOpenHistory,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("std_history_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Calculation history",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Display Card
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                contentPadding = PaddingValues(18.dp),
                borderColor = ext.glassBorder
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.End
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = calcState.expression.ifBlank { "0" },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 22.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            maxLines = 1,
                            modifier = Modifier.testTag("std_expression_text")
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = calcState.errorMessage ?: calcState.result,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (calcState.errorMessage != null) 20.sp else 46.sp,
                        color = if (calcState.errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().testTag("std_result_text")
                    )
                    if (calcState.livePreview.isNotBlank() && calcState.errorMessage == null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Preview: ${calcState.livePreview}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = ext.keyAccentStart,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Quick Standard Advanced Operations Strip (x², √, 1/x, ( ))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalcyxKeyButton(
                    label = "x²",
                    onClick = onSquare,
                    role = KeyRole.UTILITY,
                    hapticsEnabled = haptics,
                    soundEnabled = sound,
                    height = 46.dp,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                    testTag = "key_square"
                )
                CalcyxKeyButton(
                    label = "√",
                    onClick = { onAppendToken("√(") },
                    role = KeyRole.UTILITY,
                    hapticsEnabled = haptics,
                    soundEnabled = sound,
                    height = 46.dp,
                    fontSize = 18.sp,
                    modifier = Modifier.weight(1f),
                    testTag = "key_sqrt"
                )
                CalcyxKeyButton(
                    label = "1/x",
                    onClick = onReciprocal,
                    role = KeyRole.UTILITY,
                    hapticsEnabled = haptics,
                    soundEnabled = sound,
                    height = 46.dp,
                    fontSize = 15.sp,
                    modifier = Modifier.weight(1f),
                    testTag = "key_reciprocal"
                )
                CalcyxKeyButton(
                    label = "( )",
                    onClick = onSmartParen,
                    role = KeyRole.UTILITY,
                    hapticsEnabled = haptics,
                    soundEnabled = sound,
                    height = 46.dp,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f),
                    testTag = "key_paren"
                )
            }

            // Main 5x4 Luxury Keypad matching Reference Image
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcyxKeyButton("C", onClear, Modifier.weight(1f), KeyRole.GOLD_CLEAR, haptics, sound, testTag = "key_clear")
                    CalcyxKeyButton("⌫", onBackspace, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, testTag = "key_backspace")
                    CalcyxKeyButton("%", { onAppendToken("%") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, testTag = "key_percent")
                    CalcyxKeyButton("÷", { onAppendToken("÷") }, Modifier.weight(1f), KeyRole.OPERATOR, haptics, sound, testTag = "key_div")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcyxKeyButton("7", { onAppendToken("7") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_7")
                    CalcyxKeyButton("8", { onAppendToken("8") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_8")
                    CalcyxKeyButton("9", { onAppendToken("9") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_9")
                    CalcyxKeyButton("×", { onAppendToken("×") }, Modifier.weight(1f), KeyRole.OPERATOR, haptics, sound, testTag = "key_mul")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcyxKeyButton("4", { onAppendToken("4") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_4")
                    CalcyxKeyButton("5", { onAppendToken("5") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_5")
                    CalcyxKeyButton("6", { onAppendToken("6") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_6")
                    CalcyxKeyButton("−", { onAppendToken("-") }, Modifier.weight(1f), KeyRole.OPERATOR, haptics, sound, testTag = "key_sub")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcyxKeyButton("1", { onAppendToken("1") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_1")
                    CalcyxKeyButton("2", { onAppendToken("2") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_2")
                    CalcyxKeyButton("3", { onAppendToken("3") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_3")
                    CalcyxKeyButton("+", { onAppendToken("+") }, Modifier.weight(1f), KeyRole.OPERATOR, haptics, sound, testTag = "key_add")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CalcyxKeyButton("0", { onAppendToken("0") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_0")
                    CalcyxKeyButton(".", { onAppendToken(".") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, testTag = "key_dot")
                    CalcyxKeyButton("+/−", onToggleSign, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 18.sp, testTag = "key_sign")
                    CalcyxKeyButton("=", onEvaluate, Modifier.weight(1f), KeyRole.EQUALS, haptics, sound, testTag = "key_equals")
                }
            }
        }
    }
}

@Composable
fun PillBadge(
    label: String,
    isActive: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    testTag: String? = null
) {
    val ext = LocalCalcyxColors.current
    Row(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(50))
            .background(if (isActive) ext.keyAccentStart.copy(alpha = 0.22f) else ext.glassSurface)
            .border(1.dp, if (isActive) ext.keyAccentStart else ext.glassBorder, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (icon != null) icon()
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (isActive) ext.keyAccentStart else MaterialTheme.colorScheme.onSurface
        )
    }
}

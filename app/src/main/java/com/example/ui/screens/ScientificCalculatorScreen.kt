package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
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
import com.example.math.MathEngine
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxKeyButton
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyRole
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import com.example.viewmodel.CalculatorUiState

@Composable
fun ScientificCalculatorScreen(
    calcState: CalculatorUiState,
    settings: CalcyxSettings,
    onAppendToken: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onEvaluate: () -> Unit,
    onToggleAngleMode: () -> Unit,
    onToggleInverse: () -> Unit,
    onToggleSciNotation: () -> Unit,
    onToggleFraction: () -> Unit,
    onSwitchToStandard: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    val haptics = settings.themeState.hapticsEnabled
    val sound = settings.themeState.soundEnabled
    val inv = calcState.inverseMode

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 12.dp)
                .testTag("scientific_calculator_screen"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mode Header matching Reference Image
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(ext.glassSurface)
                        .border(1.dp, ext.glassBorder, RoundedCornerShape(50))
                        .padding(3.dp)
                ) {
                    Text(
                        text = "Standard",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onSwitchToStandard)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                    Text(
                        text = "Scientific",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(ext.keyAccentStart)
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(calcState.result))
                            Toast.makeText(context, "Copied ${calcState.result}", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "${calcState.expression} = ${calcState.result}")
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Calculation"))
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = "Share result", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Scientific Mode Chips (DEG/RAD, INV, SCI, a/b)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PillBadge(
                    label = settings.angleMode.name,
                    isActive = true,
                    onClick = onToggleAngleMode,
                    testTag = "sci_angle_toggle"
                )
                PillBadge(
                    label = if (inv) "2nd ON" else "2nd",
                    isActive = inv,
                    onClick = onToggleInverse,
                    testTag = "sci_inv_toggle"
                )
                PillBadge(
                    label = "SCI",
                    isActive = calcState.scientificNotation,
                    onClick = onToggleSciNotation,
                    testTag = "sci_notation_toggle"
                )
                PillBadge(
                    label = "a/b",
                    isActive = calcState.showFraction,
                    onClick = onToggleFraction,
                    testTag = "sci_fraction_toggle"
                )
                PillBadge(
                    label = "Ans",
                    onClick = {
                        onAppendToken(MathEngine.formatNumber(calcState.lastAnswer, settings.decimalPrecision))
                    },
                    testTag = "sci_ans_btn"
                )
            }

            // Display Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.End) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = calcState.expression.ifBlank { "0" },
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            modifier = Modifier.testTag("sci_expression_text")
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = calcState.errorMessage ?: calcState.result,
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (calcState.errorMessage != null) 18.sp else 36.sp,
                        color = if (calcState.errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth().testTag("sci_result_text")
                    )
                    if (calcState.showFraction && calcState.fractionPreview != null && calcState.errorMessage == null) {
                        Text(
                            text = "Fraction: ${calcState.fractionPreview}",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 13.sp,
                            color = ext.goldAccent
                        )
                    }
                }
            }

            // Scientific Functions Keypad (compact mobile ergonomics)
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CalcyxKeyButton(
                        label = if (inv) "sin⁻¹" else "sin",
                        onClick = { onAppendToken(if (inv) "asin(" else "sin(") },
                        modifier = Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp, testTag = "key_sin"
                    )
                    CalcyxKeyButton(
                        label = if (inv) "cos⁻¹" else "cos",
                        onClick = { onAppendToken(if (inv) "acos(" else "cos(") },
                        modifier = Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp, testTag = "key_cos"
                    )
                    CalcyxKeyButton(
                        label = if (inv) "tan⁻¹" else "tan",
                        onClick = { onAppendToken(if (inv) "atan(" else "tan(") },
                        modifier = Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp, testTag = "key_tan"
                    )
                    CalcyxKeyButton(
                        label = if (inv) "10^x" else "log",
                        onClick = { onAppendToken(if (inv) "10^(" else "log(") },
                        modifier = Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp, testTag = "key_log"
                    )
                    CalcyxKeyButton(
                        label = if (inv) "e^x" else "ln",
                        onClick = { onAppendToken(if (inv) "exp(" else "ln(") },
                        modifier = Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp, testTag = "key_ln"
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CalcyxKeyButton("x²", { onAppendToken("^2") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp)
                    CalcyxKeyButton("x³", { onAppendToken("^3") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp)
                    CalcyxKeyButton(if (inv) "∛" else "√", { onAppendToken(if (inv) "cbrt(" else "√(") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 16.sp, height = 46.dp)
                    CalcyxKeyButton("xʸ", { onAppendToken("^") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp)
                    CalcyxKeyButton(if (inv) "ⁿ√" else "10ˣ", { onAppendToken(if (inv) "root(" else "10^") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 14.sp, height = 46.dp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CalcyxKeyButton("(", { onAppendToken("(") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 15.sp, height = 46.dp)
                    CalcyxKeyButton(")", { onAppendToken(")") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 15.sp, height = 46.dp)
                    CalcyxKeyButton("!", { onAppendToken("!") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 15.sp, height = 46.dp)
                    CalcyxKeyButton("π", { onAppendToken("π") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 16.sp, height = 46.dp, testTag = "key_pi")
                    CalcyxKeyButton("e", { onAppendToken("e") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 15.sp, height = 46.dp)
                }
            }

            // Numeric & Core Operators
            Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CalcyxKeyButton("7", { onAppendToken("7") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("8", { onAppendToken("8") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("9", { onAppendToken("9") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("C", onClear, Modifier.weight(1f), KeyRole.GOLD_CLEAR, haptics, sound, fontSize = 18.sp, height = 52.dp)
                    CalcyxKeyButton("⌫", onBackspace, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 18.sp, height = 52.dp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CalcyxKeyButton("4", { onAppendToken("4") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("5", { onAppendToken("5") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("6", { onAppendToken("6") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("×", { onAppendToken("×") }, Modifier.weight(1f), KeyRole.OPERATOR, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("÷", { onAppendToken("÷") }, Modifier.weight(1f), KeyRole.OPERATOR, haptics, sound, fontSize = 20.sp, height = 52.dp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CalcyxKeyButton("1", { onAppendToken("1") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("2", { onAppendToken("2") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("3", { onAppendToken("3") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("+", { onAppendToken("+") }, Modifier.weight(1f), KeyRole.OPERATOR, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton("−", { onAppendToken("-") }, Modifier.weight(1f), KeyRole.OPERATOR, haptics, sound, fontSize = 20.sp, height = 52.dp)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    CalcyxKeyButton("0", { onAppendToken("0") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton(".", { onAppendToken(".") }, Modifier.weight(1f), KeyRole.DIGIT, haptics, sound, fontSize = 20.sp, height = 52.dp)
                    CalcyxKeyButton(";", { onAppendToken(";") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 18.sp, height = 52.dp)
                    CalcyxKeyButton("%", { onAppendToken("%") }, Modifier.weight(1f), KeyRole.UTILITY, haptics, sound, fontSize = 18.sp, height = 52.dp)
                    CalcyxKeyButton("=", onEvaluate, Modifier.weight(1f), KeyRole.EQUALS, haptics, sound, fontSize = 22.sp, height = 52.dp, testTag = "sci_key_equals")
                }
            }
        }
    }
}

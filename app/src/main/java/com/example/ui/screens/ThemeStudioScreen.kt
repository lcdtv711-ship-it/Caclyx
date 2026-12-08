package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxKeyButton
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.components.KeyRole
import com.example.ui.theme.AccentOption
import com.example.ui.theme.BackgroundStyle
import com.example.ui.theme.ButtonShapeStyle
import com.example.ui.theme.CalcyxThemeState
import com.example.ui.theme.KeypadFinish
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.ThemePreset

@Composable
fun ThemeStudioScreen(
    themeState: CalcyxThemeState,
    onUpdateTheme: ((CalcyxThemeState) -> CalcyxThemeState) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("theme_studio_screen")
        ) {
            CalcyxTopBar(
                title = "Theme Studio",
                subtitle = "Customize Emerald Obsidian Luxury",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Live Keypad & Card Preview
                GlassCard(borderColor = ext.goldBorder) {
                    Text("Live Preview", style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "281.00",
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 34.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CalcyxKeyButton("C", {}, Modifier.weight(1f), KeyRole.GOLD_CLEAR, themeState.hapticsEnabled, themeState.soundEnabled, height = 50.dp)
                        CalcyxKeyButton("7", {}, Modifier.weight(1f), KeyRole.DIGIT, themeState.hapticsEnabled, themeState.soundEnabled, height = 50.dp)
                        CalcyxKeyButton("×", {}, Modifier.weight(1f), KeyRole.OPERATOR, themeState.hapticsEnabled, themeState.soundEnabled, height = 50.dp)
                        CalcyxKeyButton("=", {}, Modifier.weight(1f), KeyRole.EQUALS, themeState.hapticsEnabled, themeState.soundEnabled, height = 50.dp)
                    }
                }

                // Theme Presets
                GlassCard {
                    Text("Theme Presets", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemePreset.entries.forEach { preset ->
                            PillBadge(
                                label = preset.label,
                                isActive = themeState.preset == preset,
                                onClick = {
                                    onUpdateTheme {
                                        it.copy(preset = preset, isDarkTheme = preset.isDark)
                                    }
                                },
                                testTag = "preset_${preset.name}"
                            )
                        }
                    }
                }

                // Accent Color Selection
                GlassCard {
                    Text("Accent Color", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AccentOption.entries.forEach { opt ->
                            val selected = themeState.accent == opt
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { onUpdateTheme { it.copy(accent = opt) } }
                                    .padding(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(opt.color)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.onBackground else ext.glassBorder,
                                            shape = CircleShape
                                        )
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = opt.label.split(" ").last(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) ext.keyAccentStart else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Background Style
                GlassCard {
                    Text("Background Atmosphere", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BackgroundStyle.entries.forEach { bg ->
                            PillBadge(
                                label = bg.label,
                                isActive = themeState.backgroundStyle == bg,
                                onClick = { onUpdateTheme { it.copy(backgroundStyle = bg) } }
                            )
                        }
                    }
                }

                // Button Shapes
                GlassCard {
                    Text("Calculator Button Shape", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ButtonShapeStyle.entries.forEach { shape ->
                            PillBadge(
                                label = shape.label,
                                isActive = themeState.buttonShapeStyle == shape,
                                onClick = { onUpdateTheme { it.copy(buttonShapeStyle = shape) } }
                            )
                        }
                    }
                }

                // Keypad Finish
                GlassCard {
                    Text("Keypad Surface Finish", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        KeypadFinish.entries.forEach { finish ->
                            PillBadge(
                                label = finish.label,
                                isActive = themeState.keypadFinish == finish,
                                onClick = { onUpdateTheme { it.copy(keypadFinish = finish) } }
                            )
                        }
                    }
                }

                // Motion, Sound & Haptics
                GlassCard {
                    ToggleSettingRow(
                        title = "Smooth Animations",
                        subtitle = "Animated transitions and splash effects",
                        checked = themeState.animationsEnabled,
                        onCheckedChange = { enabled -> onUpdateTheme { it.copy(animationsEnabled = enabled) } }
                    )
                    Spacer(Modifier.height(8.dp))
                    ToggleSettingRow(
                        title = "Keypad Sound",
                        subtitle = "Soft acoustic key tone on press",
                        checked = themeState.soundEnabled,
                        onCheckedChange = { enabled -> onUpdateTheme { it.copy(soundEnabled = enabled) } }
                    )
                    Spacer(Modifier.height(8.dp))
                    ToggleSettingRow(
                        title = "Haptic Feedback",
                        subtitle = "Tactile vibration on keypad buttons",
                        checked = themeState.hapticsEnabled,
                        onCheckedChange = { enabled -> onUpdateTheme { it.copy(hapticsEnabled = enabled) } }
                    )
                }
            }
        }
    }
}

@Composable
fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

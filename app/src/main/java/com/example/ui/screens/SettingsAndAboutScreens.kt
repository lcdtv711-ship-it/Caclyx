package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalcyxSettings
import com.example.math.AngleMode
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxLogoEmblem
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: CalcyxSettings,
    historyCount: Int,
    onToggleDarkTheme: (Boolean) -> Unit,
    onSetDefaultMode: (String) -> Unit,
    onSetPrecision: (Int) -> Unit,
    onSetAngleMode: (AngleMode) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetLanguage: (String) -> Unit,
    onClearHistory: () -> Unit,
    onExportBackupJson: suspend () -> String,
    onImportBackupJson: suspend (String) -> Result<Int>,
    onOpenThemeStudio: () -> Unit,
    onOpenAbout: () -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showConfirmClear by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var backupStatus by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = onExportBackupJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                }.onSuccess {
                    backupStatus = "Backup saved successfully."
                    Toast.makeText(context, "CALCYX backup exported", Toast.LENGTH_SHORT).show()
                }.onFailure { e ->
                    backupStatus = "Export failed: ${e.message}"
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                        ?: error("Unable to read backup file")
                    onImportBackupJson(json).getOrThrow()
                }.onSuccess { count ->
                    backupStatus = "Restored $count records locally."
                    Toast.makeText(context, "Restored $count records", Toast.LENGTH_SHORT).show()
                }.onFailure { e ->
                    backupStatus = "Restore failed: ${e.message}"
                }
            }
        }
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("settings_screen")
        ) {
            CalcyxTopBar(
                title = "Settings",
                subtitle = "CALCYX Preferences & Data",
                onBack = onBack
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header Branding Card
                GlassCard(
                    borderColor = ext.goldBorder,
                    onClick = onOpenAbout
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CalcyxLogoEmblem(size = 54.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("CALCYX", fontFamily = OutfitFontFamily, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("Calculate Beyond Limits", style = MaterialTheme.typography.bodyMedium, color = ext.goldAccent)
                            Text("Developed by Awais", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null)
                    }
                }

                // Appearance
                GlassCard {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
                    Spacer(Modifier.height(8.dp))
                    ToggleSettingRow(
                        title = "Dark Luxury Theme",
                        subtitle = if (settings.themeState.isDarkTheme) "Emerald Obsidian Dark" else "Jade Ivory Light",
                        checked = settings.themeState.isDarkTheme,
                        onCheckedChange = onToggleDarkTheme
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onOpenThemeStudio,
                        modifier = Modifier.fillMaxWidth().testTag("settings_open_theme_studio")
                    ) {
                        Icon(Icons.Rounded.Palette, null, tint = ext.keyAccentStart)
                        Spacer(Modifier.width(8.dp))
                        Text("Open Theme Studio")
                    }
                }

                // Calculator Preferences
                GlassCard {
                    Text("Calculator Preferences", style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
                    Spacer(Modifier.height(10.dp))

                    Text("Default Calculator Mode", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillBadge("Standard", settings.defaultCalculatorMode == "Standard", onClick = { onSetDefaultMode("Standard") })
                        PillBadge("Scientific", settings.defaultCalculatorMode == "Scientific", onClick = { onSetDefaultMode("Scientific") })
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Angle Unit", style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PillBadge("DEG (Degrees)", settings.angleMode == AngleMode.DEG, onClick = { onSetAngleMode(AngleMode.DEG) })
                        PillBadge("RAD (Radians)", settings.angleMode == AngleMode.RAD, onClick = { onSetAngleMode(AngleMode.RAD) })
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("Decimal Precision: ${settings.decimalPrecision} digits", style = MaterialTheme.typography.titleSmall)
                    Slider(
                        value = settings.decimalPrecision.toFloat(),
                        onValueChange = { onSetPrecision(it.roundToInt()) },
                        valueRange = 2f..12f,
                        steps = 9
                    )
                }

                // Sounds & Haptics
                GlassCard {
                    Text("Sounds & Haptics", style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
                    Spacer(Modifier.height(8.dp))
                    ToggleSettingRow(
                        title = "Keypad Sound",
                        subtitle = "Soft audio feedback on key taps",
                        checked = settings.themeState.soundEnabled,
                        onCheckedChange = onSetSound
                    )
                    Spacer(Modifier.height(8.dp))
                    ToggleSettingRow(
                        title = "Haptic Feedback",
                        subtitle = "Vibration feedback on keypad buttons",
                        checked = settings.themeState.hapticsEnabled,
                        onCheckedChange = onSetHaptics
                    )
                }

                // History & Offline Backup/Restore
                GlassCard {
                    Text("Data, Backup & Restore", style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { exportLauncher.launch("calcyx_backup.json") },
                            modifier = Modifier.weight(1f).testTag("export_backup_btn")
                        ) {
                            Icon(Icons.Rounded.Backup, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Backup")
                        }
                        OutlinedButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                            modifier = Modifier.weight(1f).testTag("restore_backup_btn")
                        ) {
                            Icon(Icons.Rounded.Restore, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Restore")
                        }
                    }
                    if (!backupStatus.isNullOrBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(backupStatus!!, style = MaterialTheme.typography.labelMedium, color = ext.keyAccentStart)
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showConfirmClear = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.DeleteForever, null, tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text("Clear Calculation History ($historyCount)", color = MaterialTheme.colorScheme.error)
                    }
                }

                // Language, Privacy & About
                GlassCard(onClick = { showLanguageDialog = true }, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Language, null, tint = ext.keyAccentStart)
                            Column {
                                Text("Language & Region", style = MaterialTheme.typography.titleSmall)
                                Text(settings.language, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
                    }
                }

                GlassCard(onClick = { showPrivacyDialog = true }, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Security, null, tint = ext.keyAccentStart)
                            Column {
                                Text("Privacy Information", style = MaterialTheme.typography.titleSmall)
                                Text("100% offline, zero tracking", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
                    }
                }

                GlassCard(
                    onClick = onOpenAbout,
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier.testTag("settings_about_row")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Rounded.Info, null, tint = ext.goldAccent)
                            Column {
                                Text("About CALCYX", style = MaterialTheme.typography.titleSmall)
                                Text("Calculate Beyond Limits • Developed by Awais", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null)
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("CALCYX Privacy") },
            text = {
                Text(
                    "CALCYX operates 100% offline on your device.\n\n" +
                        "• Calculations, formulas, timelines, workspaces, and currency rates are stored strictly in your local device database.\n" +
                        "• Camera and Microphone permissions are requested only when you open Math Scanner or Voice Calculator, and processing remains on-device.\n" +
                        "• Zero ads, zero analytics, zero cloud accounts."
                )
            },
            confirmButton = { TextButton(onClick = { showPrivacyDialog = false }) { Text("OK") } }
        )
    }

    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("Select Language") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("English (US)", "English (UK)", "English (International)").forEach { lang ->
                        PillBadge(lang, settings.language == lang, onClick = {
                            onSetLanguage(lang)
                            showLanguageDialog = false
                        })
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguageDialog = false }) { Text("Close") } }
        )
    }

    if (showConfirmClear) {
        AlertDialog(
            onDismissRequest = { showConfirmClear = false },
            title = { Text("Clear Calculation History?") },
            text = { Text("All $historyCount saved calculation entries will be permanently removed.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearHistory()
                    showConfirmClear = false
                }) { Text("Clear", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun AboutCalcyxScreen(onBack: () -> Unit) {
    val ext = LocalCalcyxColors.current
    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("about_screen")
        ) {
            CalcyxTopBar(title = "About CALCYX", onBack = onBack)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Spacer(Modifier.height(12.dp))
                CalcyxLogoEmblem(size = 112.dp)
                Text(
                    text = "CALCYX",
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 36.sp,
                    letterSpacing = 4.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Calculate Beyond Limits",
                    style = MaterialTheme.typography.titleLarge,
                    color = ext.goldAccent
                )
                Text(
                    text = "Developed by Awais",
                    style = MaterialTheme.typography.titleMedium,
                    color = ext.keyAccentStart
                )

                GlassCard(borderColor = ext.goldBorder, modifier = Modifier.fillMaxWidth()) {
                    Text("Architecture & Capabilities", style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "• Safe pure-Kotlin recursive-descent mathematical expression parser (no eval).\n" +
                            "• Standard, Scientific, Multi-Function Graphing, 20 Smart Tools, 12-Category Unit Converter, and Offline Manual Currency Converter.\n" +
                            "• Multi-Calculate Workspaces, Formula Vault, Linked Calculation Timeline, and What-If Scenario Comparison.\n" +
                            "• On-device Camera Math Scanner & Voice Calculator with manual fallbacks.\n" +
                            "• Local Room SQLite & DataStore persistence with JSON Backup & Restore.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Version 1.0 • Emerald Obsidian Edition",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CurrencyRateEntity
import com.example.math.MathEngine
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun CurrencyConverterScreen(
    rates: List<CurrencyRateEntity>,
    precision: Int,
    onUpsertRate: (CurrencyRateEntity) -> Unit,
    onResetRates: () -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    var amountStr by remember { mutableStateOf("100") }
    var fromCode by remember { mutableStateOf("USD") }
    var toCode by remember { mutableStateOf("PKR") }
    var showFromMenu by remember { mutableStateOf(false) }
    var showToMenu by remember { mutableStateOf(false) }
    var editingRate by remember { mutableStateOf<CurrencyRateEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val fromRate = rates.find { it.code == fromCode } ?: rates.firstOrNull()
    val toRate = rates.find { it.code == toCode } ?: rates.getOrElse(1) { fromRate }

    val amount = amountStr.toDoubleOrNull()
    val convertedText = if (amount != null && fromRate != null && toRate != null && fromRate.rateToUsd > 0) {
        val usdVal = amount / fromRate.rateToUsd
        val targetVal = usdVal * toRate.rateToUsd
        "${toRate.symbol} ${MathEngine.formatNumber(targetVal, precision.coerceAtMost(4))}"
    } else {
        "Enter valid amount"
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("currency_converter_screen")
        ) {
            CalcyxTopBar(
                title = "Currency Converter",
                subtitle = "Offline manual exchange rates",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showAddDialog = true }, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add currency", tint = ext.keyAccentStart)
                    }
                    IconButton(onClick = onResetRates, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset rates", tint = ext.goldAccent)
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Mandatory Offline Disclaimer Banner
                item {
                    GlassCard(borderColor = ext.goldBorder, contentPadding = PaddingValues(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = ext.goldAccent)
                            Text(
                                text = "Offline Mode: Exchange rates are manually entered and stored locally. They do not fetch live market rates.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Conversion Card
                item {
                    GlassCard {
                        OutlinedTextField(
                            value = amountStr,
                            onValueChange = { amountStr = it },
                            label = { Text("Amount ($fromCode)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            modifier = Modifier.fillMaxWidth().testTag("currency_amount_input")
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                GlassCard(onClick = { showFromMenu = true }, contentPadding = PaddingValues(12.dp)) {
                                    Text("From", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$fromCode (${fromRate?.symbol ?: ""})", style = MaterialTheme.typography.titleMedium)
                                }
                                DropdownMenu(expanded = showFromMenu, onDismissRequest = { showFromMenu = false }) {
                                    rates.forEach { r ->
                                        DropdownMenuItem(
                                            text = { Text("${r.code} — ${r.name}") },
                                            onClick = {
                                                fromCode = r.code
                                                showFromMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    val tmp = fromCode
                                    fromCode = toCode
                                    toCode = tmp
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .background(ext.keyOperatorFill)
                                    .border(1.dp, ext.glassBorder, CircleShape)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap currencies", tint = ext.keyAccentStart)
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                GlassCard(onClick = { showToMenu = true }, contentPadding = PaddingValues(12.dp)) {
                                    Text("To", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("$toCode (${toRate?.symbol ?: ""})", style = MaterialTheme.typography.titleMedium)
                                }
                                DropdownMenu(expanded = showToMenu, onDismissRequest = { showToMenu = false }) {
                                    rates.forEach { r ->
                                        DropdownMenuItem(
                                            text = { Text("${r.code} — ${r.name}") },
                                            onClick = {
                                                toCode = r.code
                                                showToMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text("Converted Value", style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
                        Text(
                            text = convertedText,
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = ext.keyAccentStart,
                            modifier = Modifier.testTag("currency_converted_output")
                        )
                        if (fromRate != null && toRate != null && fromRate.rateToUsd > 0) {
                            val unitRate = toRate.rateToUsd / fromRate.rateToUsd
                            Text(
                                text = "1 $fromCode = ${MathEngine.formatNumber(unitRate, 4)} $toCode",
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                item {
                    Text(
                        text = "Manual Rates Table (per 1 USD) — Tap Edit to Customize",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(rates, key = { it.code }) { rate ->
                    GlassCard(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        onClick = { editingRate = rate }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${rate.code} (${rate.symbol}) — ${rate.name}",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = if (rate.isCustom) "Custom saved rate" else "Default offline reference",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (rate.isCustom) ext.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = MathEngine.formatNumber(rate.rateToUsd, 4),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 15.sp,
                                    color = ext.keyAccentStart
                                )
                                IconButton(onClick = { editingRate = rate }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit ${rate.code} rate", tint = ext.goldAccent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingRate?.let { target ->
        var newRateStr by remember(target.code) { mutableStateOf(target.rateToUsd.toString()) }
        AlertDialog(
            onDismissRequest = { editingRate = null },
            title = { Text("Edit ${target.code} Rate (per 1 USD)") },
            text = {
                OutlinedTextField(
                    value = newRateStr,
                    onValueChange = { newRateStr = it },
                    label = { Text("1 USD = ? ${target.code}") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = newRateStr.toDoubleOrNull()
                    if (v != null && v > 0) {
                        onUpsertRate(target.copy(rateToUsd = v, isCustom = true, updatedAt = System.currentTimeMillis()))
                        editingRate = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingRate = null }) { Text("Cancel") }
            }
        )
    }

    if (showAddDialog) {
        var code by remember { mutableStateOf("") }
        var name by remember { mutableStateOf("") }
        var symbol by remember { mutableStateOf("") }
        var rate by remember { mutableStateOf("1.0") }
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Add Custom Currency") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = code, onValueChange = { code = it.uppercase().take(5) }, label = { Text("Code (e.g. QAR)") }, singleLine = true)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Currency Name") }, singleLine = true)
                    OutlinedTextField(value = symbol, onValueChange = { symbol = it }, label = { Text("Symbol") }, singleLine = true)
                    OutlinedTextField(value = rate, onValueChange = { rate = it }, label = { Text("Rate per 1 USD") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val v = rate.toDoubleOrNull()
                    if (code.isNotBlank() && name.isNotBlank() && v != null && v > 0) {
                        onUpsertRate(CurrencyRateEntity(code.trim(), name.trim(), symbol.ifBlank { code.trim() }, v, isCustom = true))
                        showAddDialog = false
                    }
                }) { Text("Add") }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel") }
            }
        )
    }
}

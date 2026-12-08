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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.SwapHoriz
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
import com.example.data.ConversionHistoryEntity
import com.example.math.MathEngine
import com.example.tools.UnitConverterCatalog
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun UnitConverterScreen(
    precision: Int,
    conversionHistory: List<ConversionHistoryEntity>,
    onSaveConversion: (String, String, String, String, String) -> Unit,
    onToggleFavorite: (ConversionHistoryEntity) -> Unit,
    onClearConversions: () -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Length") }
    val units = remember(selectedCategory) { UnitConverterCatalog.unitsForCategory(selectedCategory) }
    var fromUnit by remember(selectedCategory) { mutableStateOf(units.first()) }
    var toUnit by remember(selectedCategory) { mutableStateOf(units.getOrElse(1) { units.first() }) }
    var inputValue by remember { mutableStateOf("100") }
    var showFromMenu by remember { mutableStateOf(false) }
    var showToMenu by remember { mutableStateOf(false) }
    var historyFilterFav by remember { mutableStateOf(false) }

    val numericInput = inputValue.toDoubleOrNull()
    val outputValue = if (numericInput != null) {
        MathEngine.formatNumber(UnitConverterCatalog.convert(numericInput, fromUnit, toUnit), precision)
    } else {
        "Invalid number"
    }

    val searchMatches = remember(search) {
        if (search.isBlank()) emptyList()
        else UnitConverterCatalog.allUnits.filter {
            it.name.contains(search, true) || it.symbol.contains(search, true) || it.category.contains(search, true)
        }
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("unit_converter_screen")
        ) {
            CalcyxTopBar(
                title = "Unit Converter",
                subtitle = "12 scientific & everyday categories",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search any unit (e.g. Mile, Celsius, GB)...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("unit_search_input")
                    )
                }

                if (searchMatches.isNotEmpty()) {
                    item {
                        GlassCard(contentPadding = PaddingValues(12.dp)) {
                            Text("Quick Unit Matches", style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                searchMatches.take(8).forEach { unit ->
                                    PillBadge(
                                        label = "${unit.name} (${unit.symbol})",
                                        onClick = {
                                            selectedCategory = unit.category
                                            val catUnits = UnitConverterCatalog.unitsForCategory(unit.category)
                                            fromUnit = unit
                                            toUnit = catUnits.firstOrNull { it.id != unit.id } ?: unit
                                            search = ""
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        UnitConverterCatalog.categories.forEach { cat ->
                            PillBadge(
                                label = cat,
                                isActive = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                }

                item {
                    GlassCard(borderColor = ext.goldBorder) {
                        OutlinedTextField(
                            value = inputValue,
                            onValueChange = { inputValue = it },
                            label = { Text("Value (${fromUnit.name})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = MaterialTheme.typography.headlineMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("unit_input_field")
                        )

                        Spacer(Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(modifier = Modifier.weight(1f)) {
                                GlassCard(
                                    onClick = { showFromMenu = true },
                                    contentPadding = PaddingValues(12.dp)
                                ) {
                                    Text("From", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${fromUnit.name} (${fromUnit.symbol})", style = MaterialTheme.typography.titleSmall)
                                }
                                DropdownMenu(expanded = showFromMenu, onDismissRequest = { showFromMenu = false }) {
                                    units.forEach { u ->
                                        DropdownMenuItem(
                                            text = { Text("${u.name} (${u.symbol})") },
                                            onClick = {
                                                fromUnit = u
                                                showFromMenu = false
                                            }
                                        )
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    val tmp = fromUnit
                                    fromUnit = toUnit
                                    toUnit = tmp
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("unit_swap_btn")
                                    .clip(CircleShape)
                                    .background(ext.keyOperatorFill)
                                    .border(1.dp, ext.glassBorder, CircleShape)
                            ) {
                                Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap units", tint = ext.keyAccentStart)
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                GlassCard(
                                    onClick = { showToMenu = true },
                                    contentPadding = PaddingValues(12.dp)
                                ) {
                                    Text("To", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${toUnit.name} (${toUnit.symbol})", style = MaterialTheme.typography.titleSmall)
                                }
                                DropdownMenu(expanded = showToMenu, onDismissRequest = { showToMenu = false }) {
                                    units.forEach { u ->
                                        DropdownMenuItem(
                                            text = { Text("${u.name} (${u.symbol})") },
                                            onClick = {
                                                toUnit = u
                                                showToMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Converted Result", style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
                                Text(
                                    text = "$outputValue ${toUnit.symbol}",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 30.sp,
                                    color = ext.keyAccentStart,
                                    modifier = Modifier.testTag("unit_output_result")
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (numericInput != null) {
                                        onSaveConversion(
                                            selectedCategory,
                                            fromUnit.symbol,
                                            toUnit.symbol,
                                            inputValue,
                                            outputValue
                                        )
                                    }
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(ext.keyAccentStart)
                                    .testTag("save_conversion_btn")
                            ) {
                                Icon(Icons.Rounded.BookmarkAdd, contentDescription = "Save conversion", tint = MaterialTheme.colorScheme.onPrimary)
                            }
                        }
                    }
                }

                // Recent & Favorite Conversions
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PillBadge("Recent", !historyFilterFav, onClick = { historyFilterFav = false })
                            PillBadge("Favorites", historyFilterFav, onClick = { historyFilterFav = true })
                        }
                        if (conversionHistory.isNotEmpty()) {
                            TextButton(onClick = onClearConversions) {
                                Text("Clear", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }

                val shownHistory = conversionHistory.filter { !historyFilterFav || it.isFavorite }
                if (shownHistory.isEmpty()) {
                    item {
                        GlassCard {
                            Text(
                                text = "Tap the bookmark icon above to save conversions to your offline history & favorites.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    items(shownHistory, key = { it.id }) { item ->
                        GlassCard(contentPadding = PaddingValues(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.category, style = MaterialTheme.typography.labelSmall, color = ext.goldAccent)
                                    Text(
                                        text = "${item.inputValue} ${item.fromUnit} = ${item.outputValue} ${item.toUnit}",
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 14.sp
                                    )
                                }
                                IconButton(onClick = { onToggleFavorite(item) }) {
                                    Icon(
                                        imageVector = if (item.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "Favorite conversion",
                                        tint = if (item.isFavorite) ext.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

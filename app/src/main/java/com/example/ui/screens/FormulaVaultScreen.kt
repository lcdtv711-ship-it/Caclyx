package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FormulaEntity
import com.example.math.AngleMode
import com.example.math.MathEngine
import com.example.math.MathResult
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily

@Composable
fun FormulaVaultScreen(
    formulas: List<FormulaEntity>,
    angleMode: AngleMode,
    precision: Int,
    onSaveFormula: (FormulaEntity) -> Unit,
    onDeleteFormula: (Long) -> Unit,
    onSaveCalculationToHistory: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var editingFormula by remember { mutableStateOf<FormulaEntity?>(null) }
    var runningFormula by remember { mutableStateOf<FormulaEntity?>(null) }

    val categories = remember(formulas) {
        listOf("All", "Favorites") + formulas.map { it.category }.distinct().sorted()
    }
    val filtered = remember(formulas, search, selectedCategory) {
        formulas.filter { f ->
            val catMatch = when (selectedCategory) {
                "All" -> true
                "Favorites" -> f.isFavorite
                else -> f.category == selectedCategory
            }
            val searchMatch = search.isBlank() ||
                f.name.contains(search, true) ||
                f.description.contains(search, true) ||
                f.expression.contains(search, true)
            catMatch && searchMatch
        }
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("formula_vault_screen")
        ) {
            CalcyxTopBar(
                title = "Formula Vault",
                subtitle = "${formulas.size} saved formulas",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            editingFormula = FormulaEntity(
                                name = "",
                                category = "Custom",
                                description = "",
                                expression = "",
                                variablesCsv = ""
                            )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("add_formula_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add formula", tint = ext.keyAccentStart)
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Search formulas...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        PillBadge(cat, selectedCategory == cat, onClick = { selectedCategory = cat })
                    }
                }

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(filtered, key = { it.id }) { f ->
                        GlassCard(
                            onClick = { runningFormula = f },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(f.category, style = MaterialTheme.typography.labelSmall, color = ext.goldAccent)
                                    Text(f.name, style = MaterialTheme.typography.titleMedium)
                                }
                                Row {
                                    IconButton(onClick = { onSaveFormula(f.copy(isFavorite = !f.isFavorite)) }) {
                                        Icon(
                                            imageVector = if (f.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = "Favorite formula",
                                            tint = if (f.isFavorite) ext.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { editingFormula = f }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit formula")
                                    }
                                    IconButton(onClick = { onDeleteFormula(f.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete formula", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            if (f.description.isNotBlank()) {
                                Text(f.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.height(6.dp))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = f.expression,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 14.sp,
                                    color = ext.keyAccentStart,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = { runningFormula = f }) {
                                    Icon(Icons.Rounded.PlayArrow, null)
                                    Text("Use")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingFormula?.let { initial ->
        var name by remember(initial.id) { mutableStateOf(initial.name) }
        var category by remember(initial.id) { mutableStateOf(initial.category) }
        var description by remember(initial.id) { mutableStateOf(initial.description) }
        var expression by remember(initial.id) { mutableStateOf(initial.expression) }
        var variables by remember(initial.id) { mutableStateOf(initial.variablesCsv) }

        AlertDialog(
            onDismissRequest = { editingFormula = null },
            title = { Text(if (initial.id == 0L) "New Formula" else "Edit Formula") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Formula Name") }, singleLine = true)
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, singleLine = true)
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
                    OutlinedTextField(
                        value = expression,
                        onValueChange = { expression = it },
                        label = { Text("Expression (e.g. a^2 + b^2)") },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily)
                    )
                    OutlinedTextField(
                        value = variables,
                        onValueChange = { variables = it },
                        label = { Text("Variables (comma-separated, e.g. a,b)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank() && expression.isNotBlank()) {
                        onSaveFormula(
                            initial.copy(
                                name = name.trim(),
                                category = category.ifBlank { "Custom" }.trim(),
                                description = description.trim(),
                                expression = expression.trim(),
                                variablesCsv = variables.trim()
                            )
                        )
                        editingFormula = null
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { editingFormula = null }) { Text("Cancel") }
            }
        )
    }

    runningFormula?.let { f ->
        val vars = remember(f.id, f.variablesCsv) {
            f.variablesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        }
        val varValues = remember(f.id) {
            mutableStateMapOf<String, String>().apply {
                vars.forEach { put(it, "1") }
            }
        }
        val numericMap = vars.associateWith { varValues[it]?.toDoubleOrNull() ?: 0.0 }
        val result = MathEngine.evaluate(f.expression, angleMode, numericMap, precision)

        AlertDialog(
            onDismissRequest = { runningFormula = null },
            title = { Text(f.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(f.expression, fontFamily = JetBrainsMonoFontFamily, color = ext.goldAccent)
                    vars.forEach { v ->
                        OutlinedTextField(
                            value = varValues[v] ?: "",
                            onValueChange = { varValues[v] = it },
                            label = { Text("Variable $v") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = when (result) {
                            is MathResult.Success -> "Result: ${result.formatted}"
                            is MathResult.Error -> result.message
                        },
                        fontFamily = OutfitFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = if (result is MathResult.Success) ext.keyAccentStart else MaterialTheme.colorScheme.error
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (result is MathResult.Success) {
                        val filled = vars.joinToString(", ") { "$it=${varValues[it]}" }
                        onSaveCalculationToHistory("${f.name} ($filled)", result.formatted, "Formula")
                    }
                    runningFormula = null
                }) { Text("Save to History") }
            },
            dismissButton = {
                TextButton(onClick = { runningFormula = null }) { Text("Close") }
            }
        )
    }
}

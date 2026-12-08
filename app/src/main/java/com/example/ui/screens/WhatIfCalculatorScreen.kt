package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.WhatIfScenarioEntity
import com.example.math.AngleMode
import com.example.math.MathEngine
import com.example.math.MathResult
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max

private data class ScenarioCase(
    val id: Int,
    val name: String,
    val values: Map<String, String>
)

@Composable
fun WhatIfCalculatorScreen(
    angleMode: AngleMode,
    precision: Int,
    savedScenarios: List<WhatIfScenarioEntity>,
    onSaveScenario: (WhatIfScenarioEntity) -> Unit,
    onDeleteScenario: (Long) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    var title by remember { mutableStateOf("Profit Projection") }
    var editingId by remember { mutableStateOf(0L) }
    var expression by remember { mutableStateOf("(price - cost) * units - fixed") }
    var variablesCsv by remember { mutableStateOf("price,cost,units,fixed") }
    var nextId by remember { mutableIntStateOf(4) }
    val cases = remember {
        mutableStateListOf(
            ScenarioCase(1, "Base Case", mapOf("price" to "120", "cost" to "70", "units" to "200", "fixed" to "3000")),
            ScenarioCase(2, "Optimistic", mapOf("price" to "135", "cost" to "65", "units" to "260", "fixed" to "3000")),
            ScenarioCase(3, "Conservative", mapOf("price" to "110", "cost" to "75", "units" to "150", "fixed" to "3000"))
        )
    }
    var showSavedDialog by remember { mutableStateOf(false) }

    val variables = remember(variablesCsv) {
        variablesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    val evaluated = cases.map { sc ->
        val numMap = variables.associateWith { sc.values[it]?.toDoubleOrNull() ?: 0.0 }
        sc to MathEngine.evaluate(expression, angleMode, numMap, precision)
    }
    val baseValue = (evaluated.firstOrNull()?.second as? MathResult.Success)?.value
    val maxMagnitude = evaluated.mapNotNull { (it.second as? MathResult.Success)?.value?.let(::abs) }.maxOrNull()?.coerceAtLeast(1.0) ?: 1.0

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("what_if_screen")
        ) {
            CalcyxTopBar(
                title = "What-If Mode",
                subtitle = "Compare multi-variable scenarios",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showSavedDialog = true }, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = "Open saved scenarios", tint = ext.goldAccent)
                    }
                    IconButton(
                        onClick = {
                            val arr = JSONArray()
                            cases.forEach { c ->
                                val obj = JSONObject()
                                obj.put("name", c.name)
                                val valsObj = JSONObject()
                                c.values.forEach { (k, v) -> valsObj.put(k, v) }
                                obj.put("values", valsObj)
                                arr.put(obj)
                            }
                            onSaveScenario(
                                WhatIfScenarioEntity(
                                    id = editingId,
                                    title = title.ifBlank { "What-If Model" },
                                    expression = expression,
                                    variablesCsv = variablesCsv,
                                    scenariosJson = arr.toString(),
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("save_what_if_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save scenario", tint = ext.keyAccentStart)
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    GlassCard {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Model Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = expression,
                            onValueChange = { expression = it },
                            label = { Text("Formula Expression") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = variablesCsv,
                            onValueChange = { variablesCsv = it },
                            label = { Text("Variables (comma-separated)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Visual Comparison Summary
                item {
                    GlassCard(borderColor = ext.goldBorder) {
                        Text("Scenario Comparison vs Base", style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
                        Spacer(Modifier.height(10.dp))
                        evaluated.forEachIndexed { idx, (sc, res) ->
                            val valNum = (res as? MathResult.Success)?.value
                            val diffText = if (idx == 0) "Baseline"
                            else if (valNum != null && baseValue != null) {
                                val diff = valNum - baseValue
                                val pct = if (abs(baseValue) > 1e-12) (diff / abs(baseValue)) * 100.0 else 0.0
                                "${if (diff >= 0) "+" else ""}${MathEngine.formatNumber(diff, 2)} (${if (pct >= 0) "+" else ""}${MathEngine.formatNumber(pct, 1)}%)"
                            } else "N/A"

                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(sc.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = if (res is MathResult.Success) "${res.formatted}  •  $diffText" else (res as MathResult.Error).message,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontSize = 13.sp,
                                        color = if (res is MathResult.Success) ext.keyAccentStart else MaterialTheme.colorScheme.error
                                    )
                                }
                                if (valNum != null) {
                                    Spacer(Modifier.height(4.dp))
                                    val ratio = max(0.04f, (abs(valNum) / maxMagnitude).toFloat())
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(ratio)
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(if (idx == 0) ext.goldAccent else ext.keyAccentStart)
                                    )
                                }
                            }
                        }
                    }
                }

                items(cases, key = { it.id }) { sc ->
                    val idx = cases.indexOfFirst { it.id == sc.id }
                    val res = evaluated.getOrNull(idx)?.second
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedTextField(
                                value = sc.name,
                                onValueChange = { if (idx >= 0) cases[idx] = sc.copy(name = it) },
                                label = { Text("Scenario Name") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (cases.size > 1) {
                                IconButton(onClick = { if (idx >= 0) cases.removeAt(idx) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove scenario")
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        variables.forEach { v ->
                            OutlinedTextField(
                                value = sc.values[v] ?: "0",
                                onValueChange = { newVal ->
                                    if (idx >= 0) {
                                        val updatedMap = sc.values.toMutableMap().apply { put(v, newVal) }
                                        cases[idx] = sc.copy(values = updatedMap)
                                    }
                                },
                                label = { Text(v) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = when (res) {
                                is MathResult.Success -> "Result: ${res.formatted}"
                                is MathResult.Error -> res.message
                                null -> ""
                            },
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = if (res is MathResult.Success) ext.keyAccentStart else MaterialTheme.colorScheme.error
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            val defaults = variables.associateWith { "0" }
                            cases.add(ScenarioCase(nextId, "Scenario $nextId", defaults))
                            nextId++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ext.keyOperatorFill, contentColor = ext.keyAccentStart),
                        modifier = Modifier.fillMaxWidth().testTag("add_what_if_case_btn")
                    ) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add Scenario")
                    }
                }
            }
        }
    }

    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = { showSavedDialog = false },
            title = { Text("Saved Scenarios (${savedScenarios.size})") },
            text = {
                if (savedScenarios.isEmpty()) {
                    Text("No saved What-If models yet.")
                } else {
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedScenarios, key = { it.id }) { item ->
                            GlassCard(
                                contentPadding = PaddingValues(10.dp),
                                onClick = {
                                    runCatching {
                                        title = item.title
                                        expression = item.expression
                                        variablesCsv = item.variablesCsv
                                        editingId = item.id
                                        val arr = JSONArray(item.scenariosJson)
                                        cases.clear()
                                        for (i in 0 until arr.length()) {
                                            val o = arr.getJSONObject(i)
                                            val valsObj = o.getJSONObject("values")
                                            val map = mutableMapOf<String, String>()
                                            valsObj.keys().forEach { k -> map[k] = valsObj.getString(k) }
                                            cases.add(ScenarioCase(nextId++, o.getString("name"), map))
                                        }
                                    }
                                    showSavedDialog = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onDeleteScenario(item.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete scenario", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSavedDialog = false }) { Text("Close") }
            }
        )
    }
}

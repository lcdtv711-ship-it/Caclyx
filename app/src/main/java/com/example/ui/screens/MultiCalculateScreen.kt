package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MultiWorkspaceEntity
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

private data class CalcPanel(val id: Int, val name: String, val expression: String)

@Composable
fun MultiCalculateScreen(
    angleMode: AngleMode,
    precision: Int,
    savedWorkspaces: List<MultiWorkspaceEntity>,
    onSaveWorkspace: (MultiWorkspaceEntity) -> Unit,
    onDeleteWorkspace: (Long) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    var workspaceTitle by remember { mutableStateOf("Budget vs Savings") }
    var editingWorkspaceId by remember { mutableStateOf(0L) }
    var nextId by remember { mutableIntStateOf(3) }
    val panels = remember {
        mutableStateListOf(
            CalcPanel(1, "Option A", "1250 * 12"),
            CalcPanel(2, "Option B", "1400 * 10 + 800")
        )
    }
    var showSavedDialog by remember { mutableStateOf(false) }

    val evaluated = panels.map { panel ->
        val res = MathEngine.evaluate(panel.expression, angleMode, precision = precision)
        panel to res
    }
    val validPairs = evaluated.mapNotNull { (p, r) ->
        if (r is MathResult.Success) p to r.value else null
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("multi_calculate_screen")
        ) {
            CalcyxTopBar(
                title = "Multi-Calculate",
                subtitle = "Parallel expressions & comparison",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = { showSavedDialog = true },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = "Open saved workspaces", tint = ext.goldAccent)
                    }
                    IconButton(
                        onClick = {
                            val arr = JSONArray()
                            panels.forEach { p ->
                                arr.put(JSONObject().apply {
                                    put("name", p.name)
                                    put("expression", p.expression)
                                })
                            }
                            onSaveWorkspace(
                                MultiWorkspaceEntity(
                                    id = editingWorkspaceId,
                                    title = workspaceTitle.ifBlank { "Workspace" },
                                    panelsJson = arr.toString(),
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("save_workspace_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save workspace", tint = ext.keyAccentStart)
                    }
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = workspaceTitle,
                        onValueChange = { workspaceTitle = it },
                        label = { Text("Workspace Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                items(panels, key = { it.id }) { panel ->
                    val idx = panels.indexOfFirst { it.id == panel.id }
                    val res = evaluated.getOrNull(idx)?.second
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            OutlinedTextField(
                                value = panel.name,
                                onValueChange = { newName ->
                                    if (idx >= 0) panels[idx] = panel.copy(name = newName)
                                },
                                label = { Text("Panel Label") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            if (panels.size > 1) {
                                IconButton(onClick = { if (idx >= 0) panels.removeAt(idx) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove panel")
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = panel.expression,
                            onValueChange = { newExpr ->
                                if (idx >= 0) panels[idx] = panel.copy(expression = newExpr)
                            },
                            label = { Text("Expression") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = when (res) {
                                is MathResult.Success -> "= ${res.formatted}"
                                is MathResult.Error -> res.message
                                null -> "0"
                            },
                            fontFamily = OutfitFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = if (res is MathResult.Success) ext.keyAccentStart else MaterialTheme.colorScheme.error
                        )
                    }
                }

                item {
                    Button(
                        onClick = {
                            panels.add(CalcPanel(nextId, "Panel $nextId", "0"))
                            nextId++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ext.keyOperatorFill, contentColor = ext.keyAccentStart),
                        modifier = Modifier.fillMaxWidth().testTag("add_multi_panel_btn")
                    ) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add Calculation Panel")
                    }
                }

                if (validPairs.size >= 2) {
                    item {
                        val maxItem = validPairs.maxBy { it.second }
                        val minItem = validPairs.minBy { it.second }
                        val sum = validPairs.sumOf { it.second }
                        val spread = maxItem.second - minItem.second
                        GlassCard(borderColor = ext.goldBorder) {
                            Text("Comparison Summary", style = MaterialTheme.typography.titleMedium, color = ext.goldAccent)
                            Spacer(Modifier.height(8.dp))
                            Text("Highest: ${maxItem.first.name} (${MathEngine.formatNumber(maxItem.second, precision)})")
                            Text("Lowest: ${minItem.first.name} (${MathEngine.formatNumber(minItem.second, precision)})")
                            Text("Difference: ${MathEngine.formatNumber(spread, precision)}", color = ext.keyAccentStart, fontWeight = FontWeight.SemiBold)
                            Text("Combined Total: ${MathEngine.formatNumber(sum, precision)}")
                        }
                    }
                }
            }
        }
    }

    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = { showSavedDialog = false },
            title = { Text("Saved Workspaces (${savedWorkspaces.size})") },
            text = {
                if (savedWorkspaces.isEmpty()) {
                    Text("No saved workspaces yet. Tap the Save icon to store your current panels.")
                } else {
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedWorkspaces, key = { it.id }) { ws ->
                            GlassCard(
                                contentPadding = PaddingValues(10.dp),
                                onClick = {
                                    runCatching {
                                        val arr = JSONArray(ws.panelsJson)
                                        panels.clear()
                                        for (i in 0 until arr.length()) {
                                            val o = arr.getJSONObject(i)
                                            panels.add(CalcPanel(nextId++, o.getString("name"), o.getString("expression")))
                                        }
                                        workspaceTitle = ws.title
                                        editingWorkspaceId = ws.id
                                    }
                                    showSavedDialog = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(ws.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onDeleteWorkspace(ws.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete workspace", tint = MaterialTheme.colorScheme.error)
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

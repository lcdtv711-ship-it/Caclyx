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
import com.example.data.TimelineEntity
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

private data class TimelineStep(
    val id: Int,
    val label: String,
    val expression: String,
    val note: String
)

@Composable
fun CalculationTimelineScreen(
    angleMode: AngleMode,
    precision: Int,
    savedTimelines: List<TimelineEntity>,
    onSaveTimeline: (TimelineEntity) -> Unit,
    onDeleteTimeline: (Long) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    var title by remember { mutableStateOf("Project Cost Chain") }
    var editingId by remember { mutableStateOf(0L) }
    var nextId by remember { mutableIntStateOf(4) }
    val steps = remember {
        mutableStateListOf(
            TimelineStep(1, "Base Cost", "450 * 8", "8 hours of materials"),
            TimelineStep(2, "With 15% Margin", "prev * 1.15", "Uses prev from step 1"),
            TimelineStep(3, "After Tax (10%)", "s2 + (s2 * 0.10)", "References s2 directly")
        )
    }
    var showSavedDialog by remember { mutableStateOf(false) }

    // Sequentially evaluate steps so every step automatically recalculates when any earlier step changes!
    val computedSteps: List<Pair<TimelineStep, MathResult>> = remember(steps.toList(), angleMode, precision) {
        val vars = mutableMapOf<String, Double>()
        var prevVal = 0.0
        steps.mapIndexed { idx, step ->
            vars["prev"] = prevVal
            val res = MathEngine.evaluate(step.expression, angleMode, vars, precision)
            if (res is MathResult.Success) {
                prevVal = res.value
                vars["s${idx + 1}"] = res.value
            }
            step to res
        }
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("timeline_screen")
        ) {
            CalcyxTopBar(
                title = "Calculation Timeline",
                subtitle = "Linked step-by-step chains (use prev or s1, s2...)",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showSavedDialog = true }, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = "Open saved timelines", tint = ext.goldAccent)
                    }
                    IconButton(
                        onClick = {
                            val arr = JSONArray()
                            steps.forEach { st ->
                                arr.put(JSONObject().apply {
                                    put("label", st.label)
                                    put("expression", st.expression)
                                    put("note", st.note)
                                })
                            }
                            onSaveTimeline(
                                TimelineEntity(
                                    id = editingId,
                                    title = title.ifBlank { "Timeline" },
                                    stepsJson = arr.toString(),
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                        },
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("save_timeline_btn")
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = "Save timeline", tint = ext.keyAccentStart)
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
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Timeline Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                items(computedSteps.size, key = { computedSteps[it].first.id }) { idx ->
                    val (step, res) = computedSteps[idx]
                    GlassCard(contentPadding = PaddingValues(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Step ${idx + 1} (var: s${idx + 1})",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.goldAccent
                            )
                            if (steps.size > 1) {
                                IconButton(onClick = { steps.removeAt(idx) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove step")
                                }
                            }
                        }
                        OutlinedTextField(
                            value = step.label,
                            onValueChange = { steps[idx] = step.copy(label = it) },
                            label = { Text("Step Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = step.expression,
                            onValueChange = { steps[idx] = step.copy(expression = it) },
                            label = { Text("Expression (prev, s1..s$idx)") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = step.note,
                            onValueChange = { steps[idx] = step.copy(note = it) },
                            label = { Text("Step Note") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = when (res) {
                                is MathResult.Success -> "Step Result: ${res.formatted}"
                                is MathResult.Error -> res.message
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
                            steps.add(TimelineStep(nextId, "Step $nextId", "prev + 10", ""))
                            nextId++
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ext.keyOperatorFill, contentColor = ext.keyAccentStart),
                        modifier = Modifier.fillMaxWidth().testTag("add_timeline_step_btn")
                    ) {
                        Icon(Icons.Rounded.Add, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Add Linked Step")
                    }
                }
            }
        }
    }

    if (showSavedDialog) {
        AlertDialog(
            onDismissRequest = { showSavedDialog = false },
            title = { Text("Saved Timelines (${savedTimelines.size})") },
            text = {
                if (savedTimelines.isEmpty()) {
                    Text("No saved timelines yet. Tap Save to store this calculation chain.")
                } else {
                    LazyColumn(modifier = Modifier.height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(savedTimelines, key = { it.id }) { tl ->
                            GlassCard(
                                contentPadding = PaddingValues(10.dp),
                                onClick = {
                                    runCatching {
                                        val arr = JSONArray(tl.stepsJson)
                                        steps.clear()
                                        for (i in 0 until arr.length()) {
                                            val o = arr.getJSONObject(i)
                                            steps.add(
                                                TimelineStep(
                                                    id = nextId++,
                                                    label = o.getString("label"),
                                                    expression = o.getString("expression"),
                                                    note = o.optString("note", "")
                                                )
                                            )
                                        }
                                        title = tl.title
                                        editingId = tl.id
                                    }
                                    showSavedDialog = false
                                }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(tl.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = { onDeleteTimeline(tl.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete timeline", tint = MaterialTheme.colorScheme.error)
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

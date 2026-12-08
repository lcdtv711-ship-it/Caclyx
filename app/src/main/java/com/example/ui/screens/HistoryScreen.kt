package com.example.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.CalculationHistoryEntity
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    history: List<CalculationHistoryEntity>,
    onToggleFavorite: (CalculationHistoryEntity) -> Unit,
    onUpdateNote: (CalculationHistoryEntity, String) -> Unit,
    onDeleteItem: (Long) -> Unit,
    onClearAll: () -> Unit,
    onReopenItem: (CalculationHistoryEntity) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("All") }
    var noteEditingItem by remember { mutableStateOf<CalculationHistoryEntity?>(null) }
    var confirmClear by remember { mutableStateOf(false) }

    val filters = listOf("All", "Favorites", "Standard", "Scientific", "Scanner", "Voice")
    val filtered = remember(history, search, filter) {
        history.filter { item ->
            val matchesFilter = when (filter) {
                "All" -> true
                "Favorites" -> item.isFavorite
                else -> item.mode.equals(filter, ignoreCase = true)
            }
            val matchesSearch = search.isBlank() ||
                item.expression.contains(search, ignoreCase = true) ||
                item.result.contains(search, ignoreCase = true) ||
                item.note.contains(search, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("history_screen")
        ) {
            CalcyxTopBar(
                title = "History",
                subtitle = "${history.size} saved entries",
                onBack = onBack,
                actions = {
                    if (history.isNotEmpty()) {
                        IconButton(
                            onClick = { confirmClear = true },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("clear_all_history_btn")
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear all history", tint = MaterialTheme.colorScheme.error)
                        }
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
                    placeholder = { Text("Search expressions, results, notes...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().testTag("history_search_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    filters.forEach { f ->
                        PillBadge(label = f, isActive = filter == f, onClick = { filter = f })
                    }
                }

                if (filtered.isEmpty()) {
                    GlassCard {
                        Text("No calculations found", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (history.isEmpty()) "Solve an expression in Standard, Scientific, Voice, or Scanner to save it here."
                            else "Try adjusting your search or filter.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 96.dp)
                    ) {
                        items(filtered, key = { it.id }) { item ->
                            val dateStr = remember(item.timestamp) {
                                SimpleDateFormat("MMM dd • hh:mm a", Locale.getDefault()).format(Date(item.timestamp))
                            }
                            GlassCard(contentPadding = PaddingValues(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.mode} • $dateStr",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.goldAccent
                                    )
                                    IconButton(onClick = { onToggleFavorite(item) }) {
                                        Icon(
                                            imageVector = if (item.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                            contentDescription = "Favorite calculation",
                                            tint = if (item.isFavorite) ext.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Text(
                                    text = item.expression,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "= ${item.result}",
                                    fontFamily = OutfitFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 24.sp,
                                    color = ext.keyAccentStart
                                )

                                if (item.note.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "Note: ${item.note}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    IconButton(onClick = { noteEditingItem = item }) {
                                        Icon(Icons.Rounded.EditNote, contentDescription = "Add note", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = {
                                        clipboard.setText(AnnotatedString(item.result))
                                        Toast.makeText(context, "Copied ${item.result}", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    IconButton(onClick = { onReopenItem(item) }) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = "Reopen & edit", tint = ext.keyAccentStart)
                                    }
                                    IconButton(onClick = { onDeleteItem(item.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete entry", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    noteEditingItem?.let { target ->
        var noteText by remember(target.id) { mutableStateOf(target.note) }
        AlertDialog(
            onDismissRequest = { noteEditingItem = null },
            title = { Text("Personal Note") },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text("Note for ${target.expression}") },
                    minLines = 2
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateNote(target, noteText.trim())
                    noteEditingItem = null
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { noteEditingItem = null }) { Text("Cancel") }
            }
        )
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Clear All History?") },
            text = { Text("This permanently deletes all saved calculation history entries.") },
            confirmButton = {
                TextButton(onClick = {
                    onClearAll()
                    confirmClear = false
                }) { Text("Clear All", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Cancel") }
            }
        )
    }
}

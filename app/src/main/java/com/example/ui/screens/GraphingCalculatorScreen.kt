package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.AngleMode
import com.example.math.MathEngine
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.GraphSeriesColors
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

private data class GraphFunctionItem(
    val id: Int,
    val expression: String,
    val color: Color,
    val visible: Boolean = true
)

@Composable
fun GraphingCalculatorScreen(
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    var newExpression by remember { mutableStateOf("x^2 - 4*x + 3") }
    var nextId by remember { mutableIntStateOf(2) }
    val functions = remember {
        mutableStateListOf(
            GraphFunctionItem(1, "x^2 - 4*x + 3", GraphSeriesColors[0], true)
        )
    }
    var selectedFunctionIndex by remember { mutableIntStateOf(0) }
    var centerX by remember { mutableDoubleStateOf(1.5) }
    var centerY by remember { mutableDoubleStateOf(0.5) }
    var spanX by remember { mutableDoubleStateOf(12.0) }
    var traceMode by remember { mutableStateOf(false) }
    var tracedX by remember { mutableStateOf<Double?>(null) }
    var angleMode by remember { mutableStateOf(AngleMode.RAD) }

    val activeFn = functions.getOrNull(selectedFunctionIndex) ?: functions.firstOrNull()
    val xMin = centerX - spanX / 2.0
    val xMax = centerX + spanX / 2.0
    val yMin = centerY - spanX / 2.0
    val yMax = centerY + spanX / 2.0

    val roots = remember(activeFn?.expression, xMin, xMax, angleMode) {
        activeFn?.let { MathEngine.findRoots(it.expression, xMin, xMax, angleMode) } ?: emptyList()
    }
    val yIntercept = remember(activeFn?.expression, angleMode) {
        activeFn?.let { MathEngine.evaluateRaw(it.expression, angleMode, mapOf("x" to 0.0)) }
    }
    val tracedY = remember(tracedX, activeFn?.expression, angleMode) {
        if (tracedX != null && activeFn != null) {
            MathEngine.evaluateRaw(activeFn.expression, angleMode, mapOf("x" to tracedX!!))
        } else null
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("graphing_screen")
        ) {
            CalcyxTopBar(
                title = "Graphing",
                subtitle = "Multi-function plotter & root finder",
                onBack = onBack,
                actions = {
                    PillBadge(
                        label = angleMode.name,
                        isActive = true,
                        onClick = {
                            angleMode = if (angleMode == AngleMode.RAD) AngleMode.DEG else AngleMode.RAD
                        }
                    )
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Function Input Bar
                GlassCard(contentPadding = PaddingValues(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = newExpression,
                            onValueChange = { newExpression = it },
                            label = { Text("f(x) =") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("graph_function_input")
                        )
                        IconButton(
                            onClick = {
                                if (newExpression.isNotBlank()) {
                                    val color = GraphSeriesColors[(nextId - 1) % GraphSeriesColors.size]
                                    functions.add(GraphFunctionItem(nextId++, newExpression.trim(), color, true))
                                    selectedFunctionIndex = functions.lastIndex
                                }
                            },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(14.dp))
                                .background(ext.keyAccentStart)
                                .testTag("graph_add_function_btn")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add function", tint = MaterialTheme.colorScheme.onPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("x^2 - 4*x + 3", "sin(x)", "cos(x)", "x^3 - 3*x", "1/x", "sqrt(abs(x))").forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ext.keyOperatorFill)
                                    .border(1.dp, ext.glassBorder, RoundedCornerShape(10.dp))
                                    .clickable { newExpression = preset }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(preset, fontFamily = JetBrainsMonoFontFamily, fontSize = 12.sp, color = ext.keyAccentStart)
                            }
                        }
                    }
                }

                // Function List Chips with Toggle Visibility & Delete
                if (functions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        functions.forEachIndexed { idx, fn ->
                            val isSelected = idx == selectedFunctionIndex
                            GlassCard(
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                borderColor = if (isSelected) fn.color else ext.glassBorder,
                                onClick = { selectedFunctionIndex = idx }
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(12.dp)
                                                .clip(CircleShape)
                                                .background(fn.color)
                                        )
                                        Spacer(modifier = Modifier.size(10.dp))
                                        Text(
                                            text = "f${idx + 1}(x) = ${fn.expression}",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Row {
                                        IconButton(
                                            onClick = {
                                                functions[idx] = fn.copy(visible = !fn.visible)
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = if (fn.visible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                                                contentDescription = "Toggle graph visibility",
                                                tint = if (fn.visible) fn.color else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                functions.removeAt(idx)
                                                if (selectedFunctionIndex >= functions.size) {
                                                    selectedFunctionIndex = max(0, functions.lastIndex)
                                                }
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Remove function",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Graph Canvas
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp),
                    contentPadding = PaddingValues(8.dp)
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("graph_canvas")
                            .pointerInput(traceMode, spanX, centerX, centerY) {
                                if (traceMode) {
                                    detectTapGestures { offset ->
                                        val xVal = xMin + (offset.x / size.width) * spanX
                                        tracedX = xVal
                                    }
                                } else {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        val dxWorld = (dragAmount.x / size.width) * spanX
                                        val dyWorld = (dragAmount.y / size.height) * spanX
                                        centerX -= dxWorld
                                        centerY += dyWorld
                                    }
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        val aspect = h / max(1f, w)
                        val curYRange = spanX * aspect
                        val curYMin = centerY - curYRange / 2.0
                        val curYMax = centerY + curYRange / 2.0

                        fun toScreenX(x: Double): Float = ((x - xMin) / (xMax - xMin) * w).toFloat()
                        fun toScreenY(y: Double): Float = (h - (y - curYMin) / (curYMax - curYMin) * h).toFloat()

                        // Grid step calculation
                        val rawStep = spanX / 8.0
                        val mag = Math.pow(10.0, floor(kotlin.math.log10(rawStep)))
                        val step = when {
                            rawStep / mag >= 5.0 -> 5.0 * mag
                            rawStep / mag >= 2.0 -> 2.0 * mag
                            else -> mag
                        }

                        val gridColor = ext.glassBorder.copy(alpha = 0.45f)
                        val axisColor = ext.goldAccent.copy(alpha = 0.78f)

                        // Vertical grid lines
                        var gx = ceil(xMin / step) * step
                        while (gx <= xMax) {
                            val sx = toScreenX(gx)
                            drawLine(gridColor, Offset(sx, 0f), Offset(sx, h), strokeWidth = 1f)
                            gx += step
                        }
                        // Horizontal grid lines
                        var gy = ceil(curYMin / step) * step
                        while (gy <= curYMax) {
                            val sy = toScreenY(gy)
                            drawLine(gridColor, Offset(0f, sy), Offset(w, sy), strokeWidth = 1f)
                            gy += step
                        }

                        // X and Y Axes
                        val zeroX = toScreenX(0.0)
                        val zeroY = toScreenY(0.0)
                        if (zeroY in 0f..h) {
                            drawLine(axisColor, Offset(0f, zeroY), Offset(w, zeroY), strokeWidth = 2.5f)
                        }
                        if (zeroX in 0f..w) {
                            drawLine(axisColor, Offset(zeroX, 0f), Offset(zeroX, h), strokeWidth = 2.5f)
                        }

                        // Axis numeric labels
                        val paint = android.graphics.Paint().apply {
                            color = android.graphics.Color.argb(190, 210, 225, 218)
                            textSize = 24f
                            isAntiAlias = true
                        }
                        var lx = ceil(xMin / step) * step
                        while (lx <= xMax) {
                            if (abs(lx) > step * 0.1) {
                                val sx = toScreenX(lx)
                                val labelY = zeroY.coerceIn(28f, h - 10f)
                                drawContext.canvas.nativeCanvas.drawText(
                                    MathEngine.formatNumber(lx, 2),
                                    sx + 4f,
                                    labelY - 6f,
                                    paint
                                )
                            }
                            lx += step
                        }

                        // Plot each visible function
                        val sampleCount = 280
                        functions.filter { it.visible }.forEach { fn ->
                            val path = Path()
                            var started = false
                            var prevScreenY: Float? = null

                            for (i in 0..sampleCount) {
                                val x = xMin + (i.toDouble() / sampleCount) * (xMax - xMin)
                                val y = MathEngine.evaluateRaw(fn.expression, angleMode, mapOf("x" to x))
                                if (y == null || y.isNaN() || y.isInfinite()) {
                                    started = false
                                    prevScreenY = null
                                    continue
                                }
                                val sx = toScreenX(x)
                                val sy = toScreenY(y)
                                val isJump = prevScreenY != null && abs(sy - prevScreenY!!) > h * 0.85f
                                if (!started || isJump) {
                                    path.moveTo(sx, sy)
                                    started = true
                                } else {
                                    path.lineTo(sx, sy)
                                }
                                prevScreenY = sy
                            }

                            drawPath(
                                path = path,
                                color = fn.color,
                                style = Stroke(width = 5f, cap = StrokeCap.Round)
                            )
                        }

                        // Highlight Roots on active function
                        roots.forEach { rx ->
                            val sx = toScreenX(rx)
                            val sy = toScreenY(0.0)
                            if (sx in 0f..w && sy in 0f..h) {
                                drawCircle(color = ext.goldAccent, radius = 8f, center = Offset(sx, sy))
                            }
                        }

                        // Highlight Traced point
                        if (tracedX != null && tracedY != null) {
                            val sx = toScreenX(tracedX!!)
                            val sy = toScreenY(tracedY)
                            if (sx in 0f..w && sy in 0f..h) {
                                drawLine(ext.goldAccent.copy(alpha = 0.5f), Offset(sx, 0f), Offset(sx, h), strokeWidth = 2f)
                                drawLine(ext.goldAccent.copy(alpha = 0.5f), Offset(0f, sy), Offset(w, sy), strokeWidth = 2f)
                                drawCircle(color = Color.White, radius = 10f, center = Offset(sx, sy))
                                drawCircle(color = ext.keyAccentStart, radius = 6f, center = Offset(sx, sy))
                            }
                        }
                    }
                }

                // Controls: Zoom In, Zoom Out, Trace, Reset
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PillBadge(
                        label = "Zoom +",
                        icon = { Icon(Icons.Rounded.ZoomIn, null, tint = ext.keyAccentStart, modifier = Modifier.size(16.dp)) },
                        onClick = { spanX = max(1.0, spanX * 0.7) },
                        modifier = Modifier.weight(1f).testTag("graph_zoom_in")
                    )
                    PillBadge(
                        label = "Zoom −",
                        icon = { Icon(Icons.Rounded.ZoomOut, null, tint = ext.keyAccentStart, modifier = Modifier.size(16.dp)) },
                        onClick = { spanX = min(200.0, spanX * 1.4) },
                        modifier = Modifier.weight(1f).testTag("graph_zoom_out")
                    )
                    PillBadge(
                        label = if (traceMode) "Trace ON" else "Trace",
                        isActive = traceMode,
                        onClick = { traceMode = !traceMode },
                        modifier = Modifier.weight(1f).testTag("graph_trace")
                    )
                    PillBadge(
                        label = "Reset",
                        icon = { Icon(Icons.Rounded.Refresh, null, tint = ext.goldAccent, modifier = Modifier.size(16.dp)) },
                        onClick = {
                            centerX = 1.5
                            centerY = 0.5
                            spanX = 12.0
                            tracedX = null
                        },
                        modifier = Modifier.weight(1f).testTag("graph_reset")
                    )
                }

                // Key Points Card matching Reference Image
                GlassCard(borderColor = ext.goldBorder) {
                    Text(
                        text = "Key Points & Analysis",
                        style = MaterialTheme.typography.titleMedium,
                        color = ext.goldAccent
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (activeFn != null) "Active: ${activeFn.expression}" else "Add a function above",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val rootsText = if (roots.isEmpty()) "None in current view"
                    else roots.joinToString(", ") { "(${MathEngine.formatNumber(it, 3)}, 0)" }
                    Text(
                        text = "• X-Intercepts (Roots): $rootsText",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "• Y-Intercept: ${yIntercept?.let { "(0, ${MathEngine.formatNumber(it, 4)})" } ?: "Undefined at x = 0"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (tracedX != null) {
                        Text(
                            text = "• Traced Point: (${MathEngine.formatNumber(tracedX!!, 3)}, ${tracedY?.let { MathEngine.formatNumber(it, 4) } ?: "Undefined"})",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = ext.keyAccentStart
                        )
                    } else {
                        Text(
                            text = "• Tip: Drag graph to pan, or enable Trace and tap curve for coordinates.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }
}

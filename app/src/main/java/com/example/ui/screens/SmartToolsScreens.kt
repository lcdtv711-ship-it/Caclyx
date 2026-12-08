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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.MathEngine
import com.example.tools.SmartToolDef
import com.example.tools.SmartToolsCatalog
import com.example.ui.components.CalcyxBackdrop
import com.example.ui.components.CalcyxTopBar
import com.example.ui.components.GlassCard
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LocalCalcyxColors
import com.example.ui.theme.OutfitFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
fun SmartToolsHubScreen(
    favoriteToolIds: List<String>,
    onSelectTool: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBack: () -> Unit
) {
    val ext = LocalCalcyxColors.current
    var search by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = listOf("All", "Finance", "Math", "Shopping", "Date & Time", "Geometry", "Everyday", "Physics", "Health", "Travel")
    val filtered = remember(search, selectedCategory) {
        SmartToolsCatalog.allTools.filter { tool ->
            (selectedCategory == "All" || tool.category == selectedCategory) &&
                (search.isBlank() || tool.title.contains(search, ignoreCase = true) ||
                    tool.subtitle.contains(search, ignoreCase = true))
        }
    }

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("smart_tools_hub")
        ) {
            CalcyxTopBar(
                title = "Smart Tools",
                subtitle = "${SmartToolsCatalog.allTools.size} precision calculators",
                onBack = onBack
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
                    placeholder = { Text("Search tools...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("smart_tools_search")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        PillBadge(
                            label = cat,
                            isActive = selectedCategory == cat,
                            onClick = { selectedCategory = cat }
                        )
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(filtered, key = { it.id }) { tool ->
                        val isFav = tool.id in favoriteToolIds
                        GlassCard(
                            modifier = Modifier
                                .height(132.dp)
                                .testTag("tool_card_${tool.id}"),
                            onClick = { onSelectTool(tool.id) },
                            contentPadding = PaddingValues(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ext.keyOperatorFill),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tool.icon,
                                        contentDescription = tool.title,
                                        tint = ext.keyAccentStart,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onToggleFavorite(tool.id) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                        contentDescription = "Favorite ${tool.title}",
                                        tint = if (isFav) ext.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            Text(
                                text = tool.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = tool.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SmartToolDetailScreen(
    toolId: String,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    val tool = SmartToolsCatalog.findById(toolId) ?: SmartToolsCatalog.allTools.first()
    val ext = LocalCalcyxColors.current

    CalcyxBackdrop {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .testTag("smart_tool_detail_$toolId")
        ) {
            CalcyxTopBar(
                title = tool.title,
                subtitle = tool.category,
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "Favorite tool",
                            tint = if (isFavorite) ext.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (tool.id) {
                    "percentage" -> PercentageToolBody()
                    "discount" -> DiscountToolBody()
                    "profit_loss" -> ProfitLossToolBody()
                    "tax" -> TaxToolBody()
                    "bill_splitter" -> BillSplitterToolBody()
                    "tip" -> TipToolBody()
                    "loan_emi" -> LoanEmiToolBody()
                    "simple_interest" -> SimpleInterestToolBody()
                    "compound_interest" -> CompoundInterestToolBody()
                    "ratio" -> RatioToolBody()
                    "average" -> AverageToolBody()
                    "age" -> AgeToolBody()
                    "date_diff" -> DateDiffToolBody()
                    "time_duration" -> TimeDurationToolBody()
                    "speed" -> SpeedToolBody()
                    "area" -> AreaToolBody()
                    "volume" -> VolumeToolBody()
                    "bmi" -> BmiToolBody()
                    "fuel" -> FuelToolBody()
                    "shopping" -> ShoppingToolBody()
                    else -> PercentageToolBody()
                }
            }
        }
    }
}

@Composable
private fun NumericField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Decimal
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun ResultMetricCard(title: String, primaryValue: String, details: List<Pair<String, String>> = emptyList()) {
    val ext = LocalCalcyxColors.current
    GlassCard(borderColor = ext.goldBorder) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = ext.goldAccent)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = primaryValue,
            fontFamily = OutfitFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 30.sp,
            color = ext.keyAccentStart,
            modifier = Modifier.testTag("tool_primary_result")
        )
        if (details.isNotEmpty()) {
            Spacer(modifier = Modifier.height(10.dp))
            details.forEach { (k, v) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(k, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(v, fontFamily = JetBrainsMonoFontFamily, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

private fun fmt(v: Double): String = MathEngine.formatNumber(v, 4)

@Composable
private fun PercentageToolBody() {
    var percent by remember { mutableStateOf("20") }
    var base by remember { mutableStateOf("500") }
    var fromVal by remember { mutableStateOf("120") }
    var toVal by remember { mutableStateOf("150") }

    val p = percent.toDoubleOrNull()
    val b = base.toDoubleOrNull()
    val f = fromVal.toDoubleOrNull()
    val t = toVal.toDoubleOrNull()

    GlassCard {
        Text("X% of Y", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        NumericField(percent, { percent = it }, "Percentage (%)")
        Spacer(Modifier.height(8.dp))
        NumericField(base, { base = it }, "Base Value")
    }
    if (p != null && b != null) {
        val part = (p / 100.0) * b
        ResultMetricCard(
            title = "Percentage Result",
            primaryValue = fmt(part),
            details = listOf(
                "$percent% added to $base" to fmt(b + part),
                "$percent% subtracted from $base" to fmt(b - part)
            )
        )
    } else {
        ResultMetricCard("Percentage Result", "Enter valid numbers")
    }

    GlassCard {
        Text("Percentage Change (From → To)", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        NumericField(fromVal, { fromVal = it }, "Initial Value")
        Spacer(Modifier.height(8.dp))
        NumericField(toVal, { toVal = it }, "Final Value")
        Spacer(Modifier.height(8.dp))
        if (f != null && t != null && abs(f) > 1e-12) {
            val change = ((t - f) / abs(f)) * 100.0
            Text(
                text = "Change: ${if (change >= 0) "+" else ""}${fmt(change)}%",
                style = MaterialTheme.typography.titleLarge,
                color = LocalCalcyxColors.current.keyAccentStart
            )
        } else {
            Text("Initial value must be non-zero", color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun DiscountToolBody() {
    var price by remember { mutableStateOf("2400") }
    var discount by remember { mutableStateOf("25") }
    var extraTax by remember { mutableStateOf("0") }
    val p = price.toDoubleOrNull()
    val d = discount.toDoubleOrNull()
    val tax = extraTax.toDoubleOrNull() ?: 0.0

    GlassCard {
        NumericField(price, { price = it }, "Original Price")
        Spacer(Modifier.height(8.dp))
        NumericField(discount, { discount = it }, "Discount (%)")
        Spacer(Modifier.height(8.dp))
        NumericField(extraTax, { extraTax = it }, "Sales Tax (%)")
    }
    if (p != null && d != null && p >= 0 && d in 0.0..100.0) {
        val saved = p * (d / 100.0)
        val afterDisc = p - saved
        val taxAmt = afterDisc * (tax / 100.0)
        ResultMetricCard(
            title = "Final Payable Price",
            primaryValue = fmt(afterDisc + taxAmt),
            details = listOf(
                "You Save" to fmt(saved),
                "Discounted Subtotal" to fmt(afterDisc),
                "Tax Amount" to fmt(taxAmt)
            )
        )
    } else {
        ResultMetricCard("Discount Error", "Enter valid price and 0-100% discount")
    }
}

@Composable
private fun ProfitLossToolBody() {
    var cost by remember { mutableStateOf("1000") }
    var sell by remember { mutableStateOf("1280") }
    val c = cost.toDoubleOrNull()
    val s = sell.toDoubleOrNull()

    GlassCard {
        NumericField(cost, { cost = it }, "Cost Price")
        Spacer(Modifier.height(8.dp))
        NumericField(sell, { sell = it }, "Selling Price")
    }
    if (c != null && s != null && c > 0) {
        val diff = s - c
        val pct = (diff / c) * 100.0
        val margin = if (s > 0) (diff / s) * 100.0 else 0.0
        val label = if (diff >= 0) "Net Profit" else "Net Loss"
        ResultMetricCard(
            title = label,
            primaryValue = "${fmt(abs(diff))} (${fmt(abs(pct))}%)",
            details = listOf(
                "Gross Margin" to "${fmt(margin)}%",
                "Cost" to fmt(c),
                "Revenue" to fmt(s)
            )
        )
    } else {
        ResultMetricCard("Profit & Loss", "Cost price must be > 0")
    }
}

@Composable
private fun TaxToolBody() {
    var amount by remember { mutableStateOf("5000") }
    var rate by remember { mutableStateOf("18") }
    var taxInclusive by remember { mutableStateOf(false) }
    val a = amount.toDoubleOrNull()
    val r = rate.toDoubleOrNull()

    GlassCard {
        NumericField(amount, { amount = it }, "Amount")
        Spacer(Modifier.height(8.dp))
        NumericField(rate, { rate = it }, "Tax Rate (%)")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PillBadge("Add Tax", !taxInclusive, onClick = { taxInclusive = false })
            PillBadge("Tax Included", taxInclusive, onClick = { taxInclusive = true })
        }
    }
    if (a != null && r != null && a >= 0 && r >= 0) {
        val net = if (taxInclusive) a / (1.0 + r / 100.0) else a
        val taxAmt = if (taxInclusive) a - net else a * (r / 100.0)
        val total = net + taxAmt
        ResultMetricCard(
            title = "Gross Total",
            primaryValue = fmt(total),
            details = listOf("Net Amount" to fmt(net), "Tax ($rate%)" to fmt(taxAmt))
        )
    } else {
        ResultMetricCard("Tax Calculator", "Enter non-negative values")
    }
}

@Composable
private fun BillSplitterToolBody() {
    var bill by remember { mutableStateOf("3600") }
    var tipPct by remember { mutableStateOf("10") }
    var people by remember { mutableStateOf("4") }
    val b = bill.toDoubleOrNull()
    val t = tipPct.toDoubleOrNull() ?: 0.0
    val n = people.toIntOrNull()

    GlassCard {
        NumericField(bill, { bill = it }, "Total Bill")
        Spacer(Modifier.height(8.dp))
        NumericField(tipPct, { tipPct = it }, "Tip (%)")
        Spacer(Modifier.height(8.dp))
        NumericField(people, { people = it }, "Number of People", keyboardType = KeyboardType.Number)
    }
    if (b != null && n != null && b >= 0 && n > 0) {
        val tipAmt = b * (t / 100.0)
        val total = b + tipAmt
        ResultMetricCard(
            title = "Per Person Share",
            primaryValue = fmt(total / n),
            details = listOf("Total With Tip" to fmt(total), "Total Tip" to fmt(tipAmt), "Split Ways" to "$n")
        )
    } else {
        ResultMetricCard("Bill Splitter", "People count must be >= 1")
    }
}

@Composable
private fun TipToolBody() {
    var bill by remember { mutableStateOf("120") }
    var tipPct by remember { mutableStateOf("15") }
    var split by remember { mutableStateOf("1") }
    val b = bill.toDoubleOrNull()
    val t = tipPct.toDoubleOrNull()
    val s = split.toIntOrNull()?.coerceAtLeast(1) ?: 1

    GlassCard {
        NumericField(bill, { bill = it }, "Bill Amount")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("10", "15", "18", "20").forEach { pct ->
                PillBadge("$pct%", tipPct == pct, onClick = { tipPct = pct })
            }
        }
        Spacer(Modifier.height(8.dp))
        NumericField(tipPct, { tipPct = it }, "Custom Tip (%)")
        Spacer(Modifier.height(8.dp))
        NumericField(split, { split = it }, "People", keyboardType = KeyboardType.Number)
    }
    if (b != null && t != null && b >= 0 && t >= 0) {
        val tipAmt = b * (t / 100.0)
        val total = b + tipAmt
        ResultMetricCard(
            title = "Total Bill + Tip",
            primaryValue = fmt(total),
            details = listOf("Tip Amount" to fmt(tipAmt), "Per Person" to fmt(total / s))
        )
    } else {
        ResultMetricCard("Tip Calculator", "Enter valid bill & tip %")
    }
}

@Composable
private fun LoanEmiToolBody() {
    var principal by remember { mutableStateOf("500000") }
    var annualRate by remember { mutableStateOf("11.5") }
    var months by remember { mutableStateOf("36") }
    val p = principal.toDoubleOrNull()
    val rAnnual = annualRate.toDoubleOrNull()
    val n = months.toIntOrNull()

    GlassCard {
        NumericField(principal, { principal = it }, "Loan Principal")
        Spacer(Modifier.height(8.dp))
        NumericField(annualRate, { annualRate = it }, "Annual Interest Rate (%)")
        Spacer(Modifier.height(8.dp))
        NumericField(months, { months = it }, "Tenure (Months)", keyboardType = KeyboardType.Number)
    }
    if (p != null && rAnnual != null && n != null && p > 0 && rAnnual >= 0 && n > 0) {
        val r = (rAnnual / 12.0) / 100.0
        val emi = if (r == 0.0) p / n else {
            val factor = (1.0 + r).pow(n)
            p * r * factor / (factor - 1.0)
        }
        val totalPayable = emi * n
        val totalInterest = totalPayable - p
        ResultMetricCard(
            title = "Monthly EMI",
            primaryValue = fmt(emi),
            details = listOf(
                "Total Interest" to fmt(totalInterest),
                "Total Payment" to fmt(totalPayable),
                "Principal Share" to "${fmt((p / totalPayable) * 100)}%"
            )
        )
    } else {
        ResultMetricCard("Loan & EMI", "Principal & months must be > 0")
    }
}

@Composable
private fun SimpleInterestToolBody() {
    var principal by remember { mutableStateOf("10000") }
    var rate by remember { mutableStateOf("8") }
    var years by remember { mutableStateOf("3") }
    val p = principal.toDoubleOrNull()
    val r = rate.toDoubleOrNull()
    val t = years.toDoubleOrNull()

    GlassCard {
        NumericField(principal, { principal = it }, "Principal (P)")
        Spacer(Modifier.height(8.dp))
        NumericField(rate, { rate = it }, "Annual Rate (%)")
        Spacer(Modifier.height(8.dp))
        NumericField(years, { years = it }, "Time (Years)")
    }
    if (p != null && r != null && t != null && p >= 0 && r >= 0 && t >= 0) {
        val si = (p * r * t) / 100.0
        ResultMetricCard(
            title = "Total Amount",
            primaryValue = fmt(p + si),
            details = listOf("Simple Interest" to fmt(si), "Principal" to fmt(p))
        )
    } else {
        ResultMetricCard("Simple Interest", "Enter valid non-negative inputs")
    }
}

@Composable
private fun CompoundInterestToolBody() {
    var principal by remember { mutableStateOf("10000") }
    var rate by remember { mutableStateOf("8") }
    var years by remember { mutableStateOf("5") }
    var freq by remember { mutableIntStateOf(12) }
    val p = principal.toDoubleOrNull()
    val r = rate.toDoubleOrNull()
    val t = years.toDoubleOrNull()

    GlassCard {
        NumericField(principal, { principal = it }, "Principal (P)")
        Spacer(Modifier.height(8.dp))
        NumericField(rate, { rate = it }, "Annual Rate (%)")
        Spacer(Modifier.height(8.dp))
        NumericField(years, { years = it }, "Time (Years)")
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(1 to "Yearly", 4 to "Quarterly", 12 to "Monthly", 365 to "Daily").forEach { (f, lbl) ->
                PillBadge(lbl, freq == f, onClick = { freq = f })
            }
        }
    }
    if (p != null && r != null && t != null && p >= 0 && r >= 0 && t >= 0) {
        val amount = p * (1.0 + (r / 100.0) / freq).pow(freq * t)
        val interest = amount - p
        ResultMetricCard(
            title = "Future Value",
            primaryValue = fmt(amount),
            details = listOf("Compound Interest" to fmt(interest), "Effective Multiplier" to "${fmt(if (p > 0) amount / p else 1.0)}x")
        )
    } else {
        ResultMetricCard("Compound Interest", "Enter valid non-negative inputs")
    }
}

@Composable
private fun RatioToolBody() {
    var a by remember { mutableStateOf("16") }
    var b by remember { mutableStateOf("9") }
    var c by remember { mutableStateOf("1920") }
    val av = a.toDoubleOrNull()
    val bv = b.toDoubleOrNull()
    val cv = c.toDoubleOrNull()

    GlassCard {
        Text("Proportion A : B = C : X", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        NumericField(a, { a = it }, "A")
        Spacer(Modifier.height(8.dp))
        NumericField(b, { b = it }, "B")
        Spacer(Modifier.height(8.dp))
        NumericField(c, { c = it }, "C")
    }
    if (av != null && bv != null && cv != null && abs(av) > 1e-12) {
        val x = (bv * cv) / av
        val gcdVal = gcd(av.toLong(), bv.toLong()).coerceAtLeast(1L)
        ResultMetricCard(
            title = "Solved X",
            primaryValue = fmt(x),
            details = listOf(
                "Simplified A:B" to "${av.toLong() / gcdVal} : ${bv.toLong() / gcdVal}",
                "Decimal Ratio A/B" to fmt(av / (if (bv != 0.0) bv else 1.0))
            )
        )
    } else {
        ResultMetricCard("Ratio Calculator", "A must be non-zero")
    }
}

private fun gcd(x: Long, y: Long): Long {
    var a = abs(x)
    var b = abs(y)
    while (b != 0L) {
        val t = a % b
        a = b
        b = t
    }
    return a
}

@Composable
private fun AverageToolBody() {
    var numbersInput by remember { mutableStateOf("12, 18, 25, 30, 45") }
    val nums = remember(numbersInput) {
        numbersInput.split(Regex("[,\\s]+")).mapNotNull { it.trim().toDoubleOrNull() }
    }

    GlassCard {
        OutlinedTextField(
            value = numbersInput,
            onValueChange = { numbersInput = it },
            label = { Text("Numbers (comma or space separated)") },
            minLines = 2,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
            modifier = Modifier.fillMaxWidth()
        )
    }
    if (nums.isNotEmpty()) {
        val sorted = nums.sorted()
        val sum = nums.sum()
        val mean = sum / nums.size
        val median = if (sorted.size % 2 == 0) {
            (sorted[sorted.size / 2 - 1] + sorted[sorted.size / 2]) / 2.0
        } else sorted[sorted.size / 2]
        ResultMetricCard(
            title = "Mean (Average)",
            primaryValue = fmt(mean),
            details = listOf(
                "Median" to fmt(median),
                "Sum" to fmt(sum),
                "Min / Max" to "${fmt(sorted.first())} / ${fmt(sorted.last())}",
                "Count" to "${nums.size}"
            )
        )
    } else {
        ResultMetricCard("Average & Stats", "Enter at least one number")
    }
}

@Composable
private fun AgeToolBody() {
    var birthDate by remember { mutableStateOf("1998-05-14") }
    var targetDate by remember {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        mutableStateOf(today)
    }
    GlassCard {
        NumericField(birthDate, { birthDate = it }, "Birth Date (YYYY-MM-DD)", keyboardType = KeyboardType.Ascii)
        Spacer(Modifier.height(8.dp))
        NumericField(targetDate, { targetDate = it }, "Target Date (YYYY-MM-DD)", keyboardType = KeyboardType.Ascii)
    }
    val parsed = remember(birthDate, targetDate) { computeDateSpan(birthDate, targetDate) }
    if (parsed != null) {
        ResultMetricCard(
            title = "Exact Age",
            primaryValue = "${parsed.years}y ${parsed.months}m ${parsed.days}d",
            details = listOf(
                "Total Days" to "${parsed.totalDays}",
                "Total Weeks" to "${parsed.totalDays / 7} w ${parsed.totalDays % 7} d",
                "Total Hours" to "${parsed.totalDays * 24}"
            )
        )
    } else {
        ResultMetricCard("Age Calculator", "Use YYYY-MM-DD format (Birth <= Target)")
    }
}

@Composable
private fun DateDiffToolBody() {
    var startDate by remember { mutableStateOf("2026-01-01") }
    var endDate by remember { mutableStateOf("2026-12-31") }
    GlassCard {
        NumericField(startDate, { startDate = it }, "Start Date (YYYY-MM-DD)", keyboardType = KeyboardType.Ascii)
        Spacer(Modifier.height(8.dp))
        NumericField(endDate, { endDate = it }, "End Date (YYYY-MM-DD)", keyboardType = KeyboardType.Ascii)
    }
    val span = remember(startDate, endDate) { computeDateSpan(startDate, endDate, allowSwap = true) }
    if (span != null) {
        ResultMetricCard(
            title = "Total Difference",
            primaryValue = "${span.totalDays} Days",
            details = listOf(
                "Breakdown" to "${span.years}y ${span.months}m ${span.days}d",
                "Weeks" to "${span.totalDays / 7} weeks, ${span.totalDays % 7} days"
            )
        )
    } else {
        ResultMetricCard("Date Difference", "Enter valid YYYY-MM-DD dates")
    }
}

private data class DateSpan(val years: Int, val months: Int, val days: Int, val totalDays: Long)

private fun computeDateSpan(d1Str: String, d2Str: String, allowSwap: Boolean = false): DateSpan? {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
    val d1 = runCatching { sdf.parse(d1Str.trim()) }.getOrNull() ?: return null
    val d2 = runCatching { sdf.parse(d2Str.trim()) }.getOrNull() ?: return null
    var startCal = Calendar.getInstance().apply { time = d1 }
    var endCal = Calendar.getInstance().apply { time = d2 }
    if (startCal.after(endCal)) {
        if (!allowSwap) return null
        val tmp = startCal
        startCal = endCal
        endCal = tmp
    }
    val totalDays = ((endCal.timeInMillis - startCal.timeInMillis) / (1000L * 60 * 60 * 24))
    var years = endCal.get(Calendar.YEAR) - startCal.get(Calendar.YEAR)
    var months = endCal.get(Calendar.MONTH) - startCal.get(Calendar.MONTH)
    var days = endCal.get(Calendar.DAY_OF_MONTH) - startCal.get(Calendar.DAY_OF_MONTH)
    if (days < 0) {
        months -= 1
        val prevMonth = (endCal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    if (months < 0) {
        years -= 1
        months += 12
    }
    return DateSpan(years, months, days, totalDays)
}

@Composable
private fun TimeDurationToolBody() {
    var startTime by remember { mutableStateOf("09:15") }
    var endTime by remember { mutableStateOf("17:45") }
    GlassCard {
        NumericField(startTime, { startTime = it }, "Start Time (HH:MM 24h)", keyboardType = KeyboardType.Ascii)
        Spacer(Modifier.height(8.dp))
        NumericField(endTime, { endTime = it }, "End Time (HH:MM 24h)", keyboardType = KeyboardType.Ascii)
    }
    val mins1 = parseHhMm(startTime)
    val mins2 = parseHhMm(endTime)
    if (mins1 != null && mins2 != null) {
        val diff = if (mins2 >= mins1) mins2 - mins1 else (24 * 60 - mins1) + mins2
        val hrs = diff / 60
        val rem = diff % 60
        ResultMetricCard(
            title = "Elapsed Duration",
            primaryValue = "${hrs}h ${rem}m",
            details = listOf(
                "Total Minutes" to "$diff min",
                "Decimal Hours" to fmt(diff / 60.0)
            )
        )
    } else {
        ResultMetricCard("Time Duration", "Use HH:MM 24-hour format (e.g. 09:15)")
    }
}

private fun parseHhMm(s: String): Int? {
    val parts = s.trim().split(":")
    if (parts.size != 2) return null
    val h = parts[0].toIntOrNull() ?: return null
    val m = parts[1].toIntOrNull() ?: return null
    if (h !in 0..23 || m !in 0..59) return null
    return h * 60 + m
}

@Composable
private fun SpeedToolBody() {
    var distanceKm by remember { mutableStateOf("120") }
    var timeHours by remember { mutableStateOf("1.5") }
    val d = distanceKm.toDoubleOrNull()
    val t = timeHours.toDoubleOrNull()
    GlassCard {
        NumericField(distanceKm, { distanceKm = it }, "Distance (km)")
        Spacer(Modifier.height(8.dp))
        NumericField(timeHours, { timeHours = it }, "Time (hours)")
    }
    if (d != null && t != null && d >= 0 && t > 0) {
        val kmh = d / t
        ResultMetricCard(
            title = "Average Speed",
            primaryValue = "${fmt(kmh)} km/h",
            details = listOf(
                "Meters / sec" to "${fmt(kmh / 3.6)} m/s",
                "Miles / hour" to "${fmt(kmh * 0.621371)} mph",
                "Pace" to "${fmt(60.0 / kmh)} min/km"
            )
        )
    } else {
        ResultMetricCard("Speed Calculator", "Time must be > 0")
    }
}

@Composable
private fun AreaToolBody() {
    var shape by remember { mutableStateOf("Rectangle") }
    var a by remember { mutableStateOf("12") }
    var b by remember { mutableStateOf("8") }
    var c by remember { mutableStateOf("6") }

    GlassCard {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Rectangle", "Circle", "Triangle", "Trapezoid").forEach { s ->
                PillBadge(s, shape == s, onClick = { shape = s })
            }
        }
        Spacer(Modifier.height(10.dp))
        when (shape) {
            "Rectangle" -> {
                NumericField(a, { a = it }, "Width")
                Spacer(Modifier.height(8.dp))
                NumericField(b, { b = it }, "Height")
            }
            "Circle" -> NumericField(a, { a = it }, "Radius (r)")
            "Triangle" -> {
                NumericField(a, { a = it }, "Base")
                Spacer(Modifier.height(8.dp))
                NumericField(b, { b = it }, "Height")
            }
            "Trapezoid" -> {
                NumericField(a, { a = it }, "Base 1")
                Spacer(Modifier.height(8.dp))
                NumericField(b, { b = it }, "Base 2")
                Spacer(Modifier.height(8.dp))
                NumericField(c, { c = it }, "Height")
            }
        }
    }
    val av = a.toDoubleOrNull()
    val bv = b.toDoubleOrNull()
    val cv = c.toDoubleOrNull()
    when (shape) {
        "Rectangle" -> if (av != null && bv != null && av >= 0 && bv >= 0) {
            ResultMetricCard("Rectangle Area", fmt(av * bv), listOf("Perimeter" to fmt(2 * (av + bv))))
        }
        "Circle" -> if (av != null && av >= 0) {
            ResultMetricCard("Circle Area", fmt(PI * av * av), listOf("Circumference" to fmt(2 * PI * av)))
        }
        "Triangle" -> if (av != null && bv != null && av >= 0 && bv >= 0) {
            ResultMetricCard("Triangle Area", fmt(0.5 * av * bv))
        }
        "Trapezoid" -> if (av != null && bv != null && cv != null && av >= 0 && bv >= 0 && cv >= 0) {
            ResultMetricCard("Trapezoid Area", fmt(0.5 * (av + bv) * cv))
        }
    }
}

@Composable
private fun VolumeToolBody() {
    var shape by remember { mutableStateOf("Box") }
    var a by remember { mutableStateOf("5") }
    var b by remember { mutableStateOf("4") }
    var c by remember { mutableStateOf("3") }

    GlassCard {
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Box", "Cylinder", "Sphere", "Cone").forEach { s ->
                PillBadge(s, shape == s, onClick = { shape = s })
            }
        }
        Spacer(Modifier.height(10.dp))
        when (shape) {
            "Box" -> {
                NumericField(a, { a = it }, "Length")
                Spacer(Modifier.height(8.dp))
                NumericField(b, { b = it }, "Width")
                Spacer(Modifier.height(8.dp))
                NumericField(c, { c = it }, "Height")
            }
            "Cylinder", "Cone" -> {
                NumericField(a, { a = it }, "Radius (r)")
                Spacer(Modifier.height(8.dp))
                NumericField(b, { b = it }, "Height (h)")
            }
            "Sphere" -> NumericField(a, { a = it }, "Radius (r)")
        }
    }
    val av = a.toDoubleOrNull()
    val bv = b.toDoubleOrNull()
    val cv = c.toDoubleOrNull()
    when (shape) {
        "Box" -> if (av != null && bv != null && cv != null && av >= 0 && bv >= 0 && cv >= 0) {
            ResultMetricCard("Box Volume", fmt(av * bv * cv), listOf("Surface Area" to fmt(2 * (av * bv + bv * cv + av * cv))))
        }
        "Cylinder" -> if (av != null && bv != null && av >= 0 && bv >= 0) {
            ResultMetricCard("Cylinder Volume", fmt(PI * av * av * bv), listOf("Surface Area" to fmt(2 * PI * av * (av + bv))))
        }
        "Sphere" -> if (av != null && av >= 0) {
            ResultMetricCard("Sphere Volume", fmt((4.0 / 3.0) * PI * av.pow(3)), listOf("Surface Area" to fmt(4 * PI * av * av)))
        }
        "Cone" -> if (av != null && bv != null && av >= 0 && bv >= 0) {
            val slant = sqrt(av * av + bv * bv)
            ResultMetricCard("Cone Volume", fmt((1.0 / 3.0) * PI * av * av * bv), listOf("Surface Area" to fmt(PI * av * (av + slant))))
        }
    }
}

@Composable
private fun BmiToolBody() {
    var weightKg by remember { mutableStateOf("70") }
    var heightCm by remember { mutableStateOf("175") }
    val w = weightKg.toDoubleOrNull()
    val h = heightCm.toDoubleOrNull()

    GlassCard {
        NumericField(weightKg, { weightKg = it }, "Weight (kg)")
        Spacer(Modifier.height(8.dp))
        NumericField(heightCm, { heightCm = it }, "Height (cm)")
    }
    if (w != null && h != null && w > 0 && h > 0) {
        val hm = h / 100.0
        val bmi = w / (hm * hm)
        val cat = when {
            bmi < 18.5 -> "Underweight"
            bmi < 25.0 -> "Normal Weight"
            bmi < 30.0 -> "Overweight"
            else -> "Obese"
        }
        val minIdeal = 18.5 * hm * hm
        val maxIdeal = 24.9 * hm * hm
        ResultMetricCard(
            title = "Body Mass Index",
            primaryValue = "${fmt(bmi)} ($cat)",
            details = listOf("Healthy Weight Range" to "${fmt(minIdeal)} – ${fmt(maxIdeal)} kg")
        )
    } else {
        ResultMetricCard("BMI Calculator", "Enter positive weight & height")
    }
}

@Composable
private fun FuelToolBody() {
    var distanceKm by remember { mutableStateOf("420") }
    var fuelLiters by remember { mutableStateOf("28") }
    var pricePerLiter by remember { mutableStateOf("265") }
    val d = distanceKm.toDoubleOrNull()
    val f = fuelLiters.toDoubleOrNull()
    val p = pricePerLiter.toDoubleOrNull() ?: 0.0

    GlassCard {
        NumericField(distanceKm, { distanceKm = it }, "Distance (km)")
        Spacer(Modifier.height(8.dp))
        NumericField(fuelLiters, { fuelLiters = it }, "Fuel Used (Liters)")
        Spacer(Modifier.height(8.dp))
        NumericField(pricePerLiter, { pricePerLiter = it }, "Price per Liter")
    }
    if (d != null && f != null && d > 0 && f > 0) {
        val lPer100 = (f / d) * 100.0
        val kmPerL = d / f
        val tripCost = f * p
        ResultMetricCard(
            title = "Fuel Economy",
            primaryValue = "${fmt(kmPerL)} km/L",
            details = listOf(
                "Consumption" to "${fmt(lPer100)} L/100km",
                "US MPG" to "${fmt(kmPerL * 2.35215)} mpg",
                "Total Fuel Cost" to fmt(tripCost),
                "Cost per km" to fmt(tripCost / d)
            )
        )
    } else {
        ResultMetricCard("Fuel Consumption", "Distance & fuel must be > 0")
    }
}

private data class ShoppingItem(val id: Int, val name: String, val qty: String, val price: String)

@Composable
private fun ShoppingToolBody() {
    val ext = LocalCalcyxColors.current
    var nextId by remember { mutableIntStateOf(3) }
    val items = remember {
        mutableStateListOf(
            ShoppingItem(1, "Notebook", "2", "350"),
            ShoppingItem(2, "Stylus Pen", "1", "1200")
        )
    }
    var discountPct by remember { mutableStateOf("5") }
    var taxPct by remember { mutableStateOf("0") }

    val subtotal = items.sumOf { (it.qty.toDoubleOrNull() ?: 0.0) * (it.price.toDoubleOrNull() ?: 0.0) }
    val disc = subtotal * ((discountPct.toDoubleOrNull() ?: 0.0) / 100.0)
    val afterDisc = (subtotal - disc).coerceAtLeast(0.0)
    val tax = afterDisc * ((taxPct.toDoubleOrNull() ?: 0.0) / 100.0)
    val grandTotal = afterDisc + tax

    items.forEachIndexed { idx, item ->
        GlassCard(contentPadding = PaddingValues(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Item #${idx + 1}", style = MaterialTheme.typography.titleSmall, color = ext.goldAccent)
                IconButton(onClick = { if (items.size > 1) items.removeAt(idx) }) {
                    Icon(Icons.Rounded.Delete, contentDescription = "Remove item", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            OutlinedTextField(
                value = item.name,
                onValueChange = { items[idx] = item.copy(name = it) },
                label = { Text("Item Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = item.qty,
                    onValueChange = { items[idx] = item.copy(qty = it) },
                    label = { Text("Qty") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = item.price,
                    onValueChange = { items[idx] = item.copy(price = it) },
                    label = { Text("Unit Price") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1.5f)
                )
            }
        }
    }

    Button(
        onClick = { items.add(ShoppingItem(nextId++, "Item $nextId", "1", "0")) },
        colors = ButtonDefaults.buttonColors(containerColor = ext.keyOperatorFill, contentColor = ext.keyAccentStart),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(Icons.Rounded.Add, contentDescription = null)
        Spacer(Modifier.size(8.dp))
        Text("Add Item")
    }

    GlassCard {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = discountPct,
                onValueChange = { discountPct = it },
                label = { Text("Discount %") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = taxPct,
                onValueChange = { taxPct = it },
                label = { Text("Tax %") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.weight(1f)
            )
        }
    }

    ResultMetricCard(
        title = "Cart Grand Total",
        primaryValue = fmt(grandTotal),
        details = listOf(
            "Subtotal (${items.size} items)" to fmt(subtotal),
            "Discount" to "-${fmt(disc)}",
            "Tax" to fmt(tax)
        )
    )
}

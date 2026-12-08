package com.example.tools

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AttachMoney
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Percent
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SquareFoot
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.ui.graphics.vector.ImageVector

data class SmartToolDef(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val icon: ImageVector
)

object SmartToolsCatalog {
    val allTools: List<SmartToolDef> = listOf(
        SmartToolDef("percentage", "Percentage Calculator", "Percent of value & % change", "Math", Icons.Rounded.Percent),
        SmartToolDef("discount", "Discount Calculator", "Final price & total savings", "Shopping", Icons.Rounded.LocalOffer),
        SmartToolDef("profit_loss", "Profit & Loss", "Margin, markup & net gain", "Finance", Icons.Rounded.TrendingUp),
        SmartToolDef("tax", "Tax Calculator", "Subtotal, tax & gross total", "Finance", Icons.Rounded.ReceiptLong),
        SmartToolDef("bill_splitter", "Bill Splitter", "Split check with tip evenly", "Everyday", Icons.Rounded.Payments),
        SmartToolDef("tip", "Tip Calculator", "Quick gratuity & per-person", "Everyday", Icons.Rounded.AttachMoney),
        SmartToolDef("loan_emi", "Loan & EMI", "Monthly payment & interest", "Finance", Icons.Rounded.AccountBalance),
        SmartToolDef("simple_interest", "Simple Interest", "Principal, rate & duration", "Finance", Icons.Rounded.Savings),
        SmartToolDef("compound_interest", "Compound Interest", "Periodic compounding growth", "Finance", Icons.Rounded.TrendingUp),
        SmartToolDef("ratio", "Ratio Calculator", "Solve proportions & simplify", "Math", Icons.Rounded.Balance),
        SmartToolDef("average", "Average & Stats", "Mean, median, min & max", "Math", Icons.Rounded.Functions),
        SmartToolDef("age", "Age Calculator", "Exact years, months & days", "Date & Time", Icons.Rounded.Cake),
        SmartToolDef("date_diff", "Date Difference", "Days & weeks between dates", "Date & Time", Icons.Rounded.CalendarMonth),
        SmartToolDef("time_duration", "Time Duration", "Elapsed hours & minutes", "Date & Time", Icons.Rounded.Schedule),
        SmartToolDef("speed", "Speed Calculator", "Velocity from distance & time", "Physics", Icons.Rounded.Speed),
        SmartToolDef("area", "Area Calculator", "2D shapes area & perimeter", "Geometry", Icons.Rounded.SquareFoot),
        SmartToolDef("volume", "Volume Calculator", "3D solids volume & surface", "Geometry", Icons.Rounded.ViewInAr),
        SmartToolDef("bmi", "BMI Calculator", "Body mass index & category", "Health", Icons.Rounded.MonitorWeight),
        SmartToolDef("fuel", "Fuel Consumption", "Mileage, L/100km & trip cost", "Travel", Icons.Rounded.DirectionsCar),
        SmartToolDef("shopping", "Shopping List Calc", "Itemized cart with tax", "Shopping", Icons.Rounded.ShoppingCart)
    )

    fun findById(id: String): SmartToolDef? = allTools.find { it.id == id }
}

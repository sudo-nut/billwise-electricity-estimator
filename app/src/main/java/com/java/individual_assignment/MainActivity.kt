package com.java.individual_assignment

import android.app.AlertDialog
import android.os.Bundle
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.BaseAdapter
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.view.View
import android.view.ViewGroup
import android.graphics.drawable.GradientDrawable
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.java.individual_assignment.ui.theme.Individual_AssignmentTheme
import java.math.RoundingMode
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

private class HistoryAdapter(
    context: Context,
    private val bills: List<Bill>,
    private val surfaceColor: Int,
    private val textColor: Int,
    private val accentColor: Int,
    private val borderColor: Int
) : BaseAdapter() {
    private val appContext = context
    private val density = context.resources.displayMetrics.density
    private fun dp(value: Int) = (value * density).toInt()
    override fun getCount() = bills.size
    override fun getItem(position: Int) = bills[position]
    override fun getItemId(position: Int) = bills[position].id
    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val row: LinearLayout
        val monthView: TextView
        val costView: TextView
        if (convertView == null) {
            row = LinearLayout(appContext).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = android.view.Gravity.CENTER_VERTICAL
                setPadding(dp(18), dp(16), dp(18), dp(16))
                background = GradientDrawable().apply {
                    setColor(surfaceColor)
                    cornerRadius = dp(16).toFloat()
                    setStroke(dp(1), borderColor)
                }
                elevation = dp(1).toFloat()
            }
            monthView = TextView(appContext).apply {
                textSize = 16f
                setTextColor(textColor)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
            }
            costView = TextView(appContext).apply {
                textSize = 16f
                setTextColor(accentColor)
                typeface = android.graphics.Typeface.DEFAULT_BOLD
                gravity = android.view.Gravity.END
            }
            row.addView(monthView, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
            row.addView(costView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            row.tag = arrayOf(monthView, costView)
        } else {
            row = convertView as LinearLayout
            val views = row.tag as Array<*>
            monthView = views[0] as TextView
            costView = views[1] as TextView
        }
        val bill = getItem(position)
        monthView.text = bill.month
        costView.text = money(bill.finalCost)
        row.contentDescription = "${bill.month}, ${money(bill.finalCost)}"
        return row
    }
}

private val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
private fun money(value: BigDecimal) = "RM " + NumberFormat.getNumberInstance(Locale.US).apply { minimumFractionDigits = 2; maximumFractionDigits = 2 }.format(value.setScale(2, RoundingMode.HALF_UP))
private enum class AppScreen { CALCULATOR, HISTORY, DETAILS, ABOUT }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        title = getString(R.string.app_name)
        setContent { Individual_AssignmentTheme { ElectricityApp() } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun ElectricityApp() {
    val context = LocalContext.current
    val db = remember { BillDatabase(context) }
    var page by rememberSaveable { mutableStateOf(AppScreen.CALCULATOR) }
    var selectedBillId by rememberSaveable { mutableStateOf<Long?>(null) }
    var refresh by remember { mutableIntStateOf(0) }
    var month by rememberSaveable { mutableStateOf(months[0]) }
    var kwhText by rememberSaveable { mutableStateOf("") }
    var rebate by rememberSaveable { mutableIntStateOf(0) }
    var error by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf<Bill?>(null) }
    var editMode by rememberSaveable { mutableStateOf(false) }
    val selectedBill = remember(selectedBillId, refresh) { selectedBillId?.let(db::get) }
    val scroll = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp)

    fun cancelEditing() {
        selectedBill?.let { bill ->
            month = bill.month
            kwhText = bill.kwh.toString()
            rebate = bill.rebate
            saved = bill
        }
        error = ""
        editMode = false
        page = if (selectedBill == null) AppScreen.CALCULATOR else AppScreen.DETAILS
    }

    BackHandler(enabled = page != AppScreen.CALCULATOR || editMode) {
        if (editMode) cancelEditing()
        else page = when (page) {
            AppScreen.DETAILS -> AppScreen.HISTORY
            AppScreen.HISTORY, AppScreen.ABOUT -> AppScreen.CALCULATOR
            AppScreen.CALCULATOR -> AppScreen.CALCULATOR
        }
    }

    Column(Modifier.fillMaxSize()) {
            Surface(color = MaterialTheme.colorScheme.primary, modifier = Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 76.dp).padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    BillwiseLogo(Modifier.size(48.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Billwise", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                        Text("Monthly electricity bill estimator", color = Color.White.copy(alpha = 0.92f), style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            val activeTab = when (page) { AppScreen.HISTORY, AppScreen.DETAILS -> 1; AppScreen.ABOUT -> 2; else -> 0 }
            TabRow(selectedTabIndex = activeTab) {
                listOf("Calculator", "History", "About").forEachIndexed { index, label ->
                    Tab(selected = activeTab == index, onClick = {
                        if (index != 0 && editMode) cancelEditing()
                        page = listOf(AppScreen.CALCULATOR, AppScreen.HISTORY, AppScreen.ABOUT)[index]
                        if (index == 1) refresh++
                    }, text = { Text(label) })
                }
            }
            when (page) {
                AppScreen.CALCULATOR -> Column(scroll, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Estimate your bill", style = MaterialTheme.typography.headlineSmall)
                        Text("Enter your monthly usage and choose an eligible rebate.", style = MaterialTheme.typography.bodyMedium)
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Bill details", style = MaterialTheme.typography.titleMedium)
                            Text("Billing month", style = MaterialTheme.typography.labelLarge)
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                OutlinedButton(onClick = { expanded = true }) { Text(month) }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    months.forEach { DropdownMenuItem(text = { Text(it) }, onClick = { month = it; saved = null; expanded = false }) }
                                }
                            }
                            OutlinedTextField(value = kwhText, onValueChange = { kwhText = it.filter(Char::isDigit).take(4); error = ""; saved = null }, label = { Text("Usage (kWh)") }, supportingText = { Text("Enter a whole number from 1 to 1000") }, isError = error.isNotEmpty(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            Text("Rebate · $rebate%", style = MaterialTheme.typography.labelLarge)
                            Slider(value = rebate.toFloat(), onValueChange = { rebate = it.toInt(); saved = null }, valueRange = 0f..5f, steps = 4)
                        }
                    }
                    if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = {
                        val usage = kwhText.toIntOrNull()
                        if (usage == null || usage !in 1..1000) error = "Enter electricity usage from 1 to 1000 kWh."
                        else {
                            error = ""
                            val ch = Tariff.charges(usage)
                            val bill = Bill(month = month, kwh = usage, rebate = rebate, charges = ch, finalCost = Tariff.finalCost(ch, rebate))
                            try {
                                if (editMode && selectedBill != null) {
                                    val updated = bill.copy(id = selectedBill!!.id)
                                    if (db.update(updated)) saved = updated
                                    else error = "That saved bill could not be found. Refresh History and try again."
                                } else {
                                    val id = db.save(bill)
                                    saved = bill.copy(id = id)
                                }
                                if (error.isEmpty()) { editMode = false; refresh++ }
                            } catch (_: Exception) {
                                error = "Could not save this bill. Please try again."
                            }
                        }
                    }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(if (editMode) "Save changes" else "Calculate and save") }
                    if (editMode) OutlinedButton(onClick = { cancelEditing() }, modifier = Modifier.heightIn(min = 52.dp)) { Text("Cancel") }
                    }
                    saved?.let { Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Your estimate", style = MaterialTheme.typography.titleMedium)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Total charges"); Text(money(it.charges), style = MaterialTheme.typography.bodyLarge) }
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Final cost", style = MaterialTheme.typography.titleMedium); Text(money(it.finalCost), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
                        }
                    } }
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Text("Tariff note: the listed rates make 150 kWh RM32.70. This differs from the RM32 example in the assignment brief.", Modifier.padding(14.dp), style = MaterialTheme.typography.bodySmall)
                    }
                }
                AppScreen.HISTORY -> Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp)) {
                    Text("Your bills", style = MaterialTheme.typography.headlineSmall)
                    Text("Saved privately on this device", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(16.dp))
                    val records = remember(refresh) { db.all() }
                    if (records.isEmpty()) {
                        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                            Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("No bills saved yet", style = MaterialTheme.typography.titleMedium)
                                Text("Your estimates will appear here after you calculate and save one.", style = MaterialTheme.typography.bodyMedium)
                                Button(onClick = { page = AppScreen.CALCULATOR }, modifier = Modifier.heightIn(min = 48.dp)) { Text("Create an estimate") }
                            }
                        }
                    } else {
                        Text("${records.size} saved ${if (records.size == 1) "bill" else "bills"} · Tap a row for details", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        val colors = MaterialTheme.colorScheme
                        val historyAdapter = remember(records, colors.surface, colors.onSurface, colors.primary, colors.outlineVariant) {
                            HistoryAdapter(context, records, colors.surface.toArgb(), colors.onSurface.toArgb(), colors.primary.toArgb(), colors.outlineVariant.toArgb())
                        }
                        AndroidView(factory = { ctx ->
                            ListView(ctx).apply {
                                divider = null
                                dividerHeight = dpToPx(ctx, 10)
                                setPadding(dpToPx(ctx, 2), dpToPx(ctx, 4), dpToPx(ctx, 2), dpToPx(ctx, 8))
                                clipToPadding = false
                                adapter = historyAdapter
                                setOnItemClickListener { _, _, position, _ -> selectedBillId = records[position].id; page = AppScreen.DETAILS }
                            }
                        }, update = { if (it.adapter !== historyAdapter) it.adapter = historyAdapter }, modifier = Modifier.fillMaxWidth().weight(1f))
                    }
                }
                AppScreen.DETAILS -> {
                    val billToShow = selectedBill
                    if (billToShow != null) Column(scroll, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Bill details", style = MaterialTheme.typography.headlineSmall)
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("${billToShow.month} bill", style = MaterialTheme.typography.titleLarge)
                            HorizontalDivider()
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Usage"); Text("${billToShow.kwh} kWh") }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Total charges"); Text(money(billToShow.charges)) }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Rebate"); Text("${billToShow.rebate}%") }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Final cost", style = MaterialTheme.typography.titleMedium); Text(money(billToShow.finalCost), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { month = billToShow.month; kwhText = billToShow.kwh.toString(); rebate = billToShow.rebate; saved = null; editMode = true; page = AppScreen.CALCULATOR }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Edit bill") }
                        OutlinedButton(onClick = { AlertDialog.Builder(context).setTitle("Delete calculation?").setMessage("This record will be permanently deleted.").setNegativeButton("Cancel", null).setPositiveButton("Delete") { _, _ -> if (db.delete(billToShow.id)) { selectedBillId = null; refresh++; page = AppScreen.HISTORY } }.show() }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Delete") }
                    }
                    TextButton(onClick = { page = AppScreen.HISTORY }) { Text("Back to history") }
                }
                }
                AppScreen.ABOUT -> Column(scroll, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("About Billwise", style = MaterialTheme.typography.headlineSmall)
                    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                        Row(Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            androidx.compose.foundation.Image(painter = androidx.compose.ui.res.painterResource(R.drawable.student_photo_placeholder), contentDescription = "Photo of Muhammad Muslim Bin Nordin", modifier = Modifier.size(104.dp).clip(CircleShape).border(BorderStroke(3.dp, MaterialTheme.colorScheme.surface), CircleShape))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Muhammad Muslim Bin Nordin", style = MaterialTheme.typography.titleMedium)
                                Text("Student ID  ·  2023683472", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Course", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text("ICT602 – Mobile Technology and Development", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("How to use Billwise", style = MaterialTheme.typography.titleMedium)
                            InstructionStep("1", "Choose a month", "Select the billing month from the month picker.")
                            InstructionStep("2", "Enter usage", "Type whole-number electricity usage from 1 to 1000 kWh.")
                            InstructionStep("3", "Set a rebate", "Move the slider to choose a rebate from 0% to 5%.")
                            InstructionStep("4", "Calculate", "Tap Calculate and save to see charges before rebate and your final cost.")
                            InstructionStep("5", "Manage history", "Open History and tap a bill to see its details. Edit to update it, or Delete and confirm to remove it.")
                            Text("Your calculations stay on this device. You can save multiple bills for the same month.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Project website", style = MaterialTheme.typography.titleMedium)
                            Text("View the app source and project information.", style = MaterialTheme.typography.bodyMedium)
                            Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.application_website)))) }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) { Text("Open GitHub project") }
                        }
                    }
                    Text("© 2026 Muhammad Muslim Bin Nordin. All rights reserved.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
    }
}

@Composable
private fun InstructionStep(number: String, title: String, description: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = androidx.compose.ui.Alignment.Top) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp)) {
            Box(contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(number, color = Color.White, style = MaterialTheme.typography.labelMedium)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BillwiseLogo(modifier: Modifier = Modifier) {
    val teal = MaterialTheme.colorScheme.primary
    Canvas(modifier) {
        drawCircle(color = Color.White)
        val bolt = Path().apply {
            moveTo(size.width * 0.56f, size.height * 0.13f)
            lineTo(size.width * 0.31f, size.height * 0.55f)
            lineTo(size.width * 0.48f, size.height * 0.55f)
            lineTo(size.width * 0.42f, size.height * 0.87f)
            lineTo(size.width * 0.71f, size.height * 0.43f)
            lineTo(size.width * 0.53f, size.height * 0.43f)
            close()
        }
        drawPath(path = bolt, color = teal)
    }
}

private fun dpToPx(context: Context, value: Int) =
    (value * context.resources.displayMetrics.density + 0.5f).toInt()

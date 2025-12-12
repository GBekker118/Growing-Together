package com.example.growingtogether.pages

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.model.BabyWeightEntries
import com.example.growingtogether.viewmodel.BabyInfoViewModel
import com.example.growingtogether.viewmodel.BabyViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BabyWeightScreen(
    navController: NavController,
    babyViewModel: BabyViewModel,
    babyInfoViewModel: BabyInfoViewModel,
    loginViewModel: LoginViewModel
) {
    val username = loginViewModel.loggedInUsername ?: ""
    val babiesList by babyViewModel.babies.collectAsState()
    val babyToUpdate = babiesList.firstOrNull()

    var babyID by remember(babyToUpdate) { mutableStateOf(babyToUpdate?.babyID ?: "") }
    var name by remember(babyToUpdate) { mutableStateOf(babyToUpdate?.name ?: "") }
    var weight by remember(babyToUpdate) { mutableStateOf(babyToUpdate?.babyWeight?.toString() ?: "") }

    var showEditDialog by remember { mutableStateOf(false) }
    var newWeight by remember { mutableStateOf(weight) }

    val updateResult by babyInfoViewModel.updateBabyResult.observeAsState()
    val errorMessage by babyInfoViewModel.errorBabyMessage.observeAsState()
    var localMessage by remember { mutableStateOf<String?>(null) }

    val weightEntries by babyViewModel.babyWeightEntries.collectAsState(initial = emptyList())

    // Refresh data after an update is made
    LaunchedEffect(babyID, updateResult) {
        if (username.isNotBlank()) {
            babyViewModel.getBaby(username)
            if (username.isNotBlank() && babyID.isNotBlank()) {
                babyViewModel.getBabyWeightEntries(username, babyID)
            }
        }
    }

    // Handle messages
    errorMessage?.let { msg -> LaunchedEffect(msg) { localMessage = msg } }
    updateResult?.let { LaunchedEffect(it) { localMessage = "Baby info updated successfully" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Card: Baby Weight
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 10.dp,
            shadowElevation = 5.dp,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.padding(10.dp).shadow(70.dp, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(20.dp))
                    .padding(16.dp).fillMaxWidth()
            ) {
                Text(
                    text = "${if (name.isNotEmpty()) name else "Baby"}'s Weight Screen",
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "$weight kg",
                        fontSize = 30.sp,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { newWeight = weight; showEditDialog = true }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Weight",
                            tint = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(10.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }

        // Weight update dialog
        if (showEditDialog) {
            AlertDialog(
                onDismissRequest = { showEditDialog = false },
                title = { Text("Update Baby Weight") },
                text = {
                    OutlinedTextField(
                        value = newWeight,
                        onValueChange = { newWeight = it },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        val weightFloat = newWeight.toFloatOrNull()
                        when {
                            newWeight.isBlank() -> localMessage = "Please enter a weight"
                            weightFloat == null -> localMessage = "Weight must be a number"
                            babyToUpdate == null -> localMessage = "No baby found to update"
                            else -> {
                                val updatedBaby = babyToUpdate.copy(babyWeight = weightFloat)
                                babyInfoViewModel.updateBabyInfo(username, updatedBaby)
                                weight = newWeight
                                showEditDialog = false
                                localMessage = "Updating..."
                            }
                        }
                    }) { Text("Save") }
                },
                dismissButton = { Button(onClick = { showEditDialog = false }) { Text("Cancel") } }
            )
        }

        // Show update messages
        localMessage?.let { msg ->
            Text(
                text = msg,
                color = if (msg.contains("successfully")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Auto-clear message after 3 seconds
            LaunchedEffect(msg) {
                kotlinx.coroutines.delay(3000)
                localMessage = null
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        // Weight chart Card
        Column(
            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(20.dp))
                .fillMaxWidth()
        ) {
            Text(
                text = "Weight Tracker",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 10.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            MonthlyWeightCharts(weightEntries)
        }

        // Weight Difference Card
        Spacer(modifier = Modifier.height(16.dp))
        BabyWeightDifferenceCard(weightEntries)
    }
}

// ========================== LINE GRAPH/CHART LOGIC ==========================

// Displays Monthly weight charts in a horizontal scroll view
@Composable
fun MonthlyWeightCharts(weightEntries: List<BabyWeightEntries>) {
    if (weightEntries.isEmpty()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("No weight data yet.", modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        return
    }

    fun parseDate(dateString: String): Date? = try {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).parse(dateString)
    } catch (e: Exception) { null }

    fun getMonthKey(date: Date): String {
        val cal = Calendar.getInstance().apply { time = date }
        return "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH) + 1}"
    }

    fun getMonthNameYear(date: Date): String {
        val sdf = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        return sdf.format(date)
    }

    val monthGroups = weightEntries.mapNotNull { entry ->
        parseDate(entry.dateUpdated)?.let { date -> entry to date }
    }.groupBy { getMonthKey(it.second) }

    val currentMonth = getMonthKey(Date())
    val sortedMonths = monthGroups.keys.sortedDescending().toMutableList()
    if (currentMonth in sortedMonths) {
        sortedMonths.remove(currentMonth)
        sortedMonths.add(0, currentMonth)
    }

    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(15.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        sortedMonths.forEach { monthKey ->
            val entriesForMonth = monthGroups[monthKey]!!.map { it.first }
            val anyDate = parseDate(entriesForMonth.first().dateUpdated)
            val displayTitle = anyDate?.let { getMonthNameYear(it) } ?: monthKey

            Surface(
                shape = RoundedCornerShape(16.dp),
                tonalElevation = 4.dp,
                shadowElevation = 4.dp,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(370.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = displayTitle,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    WeightLineChart(entriesForMonth)
                }
            }
        }
    }
}

// Line Graph Chart to show weight progress/changes
@Composable
fun WeightLineChart(weightEntries: List<BabyWeightEntries>) {
    if (weightEntries.isEmpty()) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Text("No weight data yet.", modifier = Modifier.align(Alignment.CenterHorizontally))
        }
        return
    }

    // Capture theme colors outside Canvas
    val axisColor = MaterialTheme.colorScheme.onBackground
    val lineColor = MaterialTheme.colorScheme.primary
    val pointColor = MaterialTheme.colorScheme.primary
    val textColor = MaterialTheme.colorScheme.onBackground

    fun parseDate(dateString: String): Date? = try {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).parse(dateString)
    } catch (e: Exception) { null }

    val sortedEntries = weightEntries.mapNotNull { entry ->
        parseDate(entry.dateUpdated)?.let { date -> date to entry }
    }.sortedBy { it.first }

    val maxWeight = weightEntries.maxOf { it.babyWeight }
    val paddingLeft = 80f
    val paddingBottom = 80f

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Canvas(modifier = Modifier.fillMaxWidth().height(250.dp)) {
            val chartWidth = size.width - paddingLeft
            val chartHeight = size.height - paddingBottom

            // Y-axis
            drawLine(axisColor, start = androidx.compose.ui.geometry.Offset(paddingLeft, 0f),
                end = androidx.compose.ui.geometry.Offset(paddingLeft, chartHeight), strokeWidth = 3f)
            // X-axis
            drawLine(axisColor, start = androidx.compose.ui.geometry.Offset(paddingLeft, chartHeight),
                end = androidx.compose.ui.geometry.Offset(size.width, chartHeight), strokeWidth = 3f)

            val yRange = maxWeight.takeIf { it > 0f } ?: 1f
            // Y-axis labels
            for (i in 0..5) {
                val yValue = i * (yRange / 5f)
                val yPos = chartHeight - (yValue / yRange) * chartHeight
                drawContext.canvas.nativeCanvas.drawText(
                    "%.1f".format(yValue), 0f, yPos + 5f,
                    android.graphics.Paint().apply {
                        color = textColor.toArgb()
                        textSize = 30f
                        isFakeBoldText = true
                    }
                )
            }

            // X-axis labels (weeks)
            for (i in 0 until 4) {
                val xPos = paddingLeft + i * (chartWidth / 4f) + chartWidth / 8f
                drawContext.canvas.nativeCanvas.drawText(
                    "Week ${i + 1}", xPos - 20f, chartHeight + 40f,
                    android.graphics.Paint().apply {
                        color = textColor.toArgb()
                        textSize = 30f
                        isFakeBoldText = true
                    }
                )
            }

            // Plot points (Dots)
            val points = mutableListOf<androidx.compose.ui.geometry.Offset>()
            sortedEntries.forEach { (date, entry) ->
                val cal = Calendar.getInstance().apply { time = date }
                val dayOfMonth = cal.get(Calendar.DAY_OF_MONTH)
                val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                val px = paddingLeft + (dayOfMonth - 1) / (daysInMonth - 1).toFloat() * chartWidth
                val py = chartHeight - (entry.babyWeight / yRange) * chartHeight
                val point = androidx.compose.ui.geometry.Offset(px, py)
                points.add(point)
                drawCircle(pointColor, radius = 12f, center = point)
            }

            // Connect points(dots) with lines
            for (i in 0 until points.size - 1) {
                drawLine(lineColor, start = points[i], end = points[i + 1], strokeWidth = 5f)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Baby weight for the month",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

// ========================== BABY WEIGHT DIFFERENCE CARD ==========================

// Card to display the difference between current and previous weight
@Composable
fun BabyWeightDifferenceCard(weightEntries: List<BabyWeightEntries>) {
    // Need to have at least 2 entries to compare
    if (weightEntries.size < 2) return

    // Sort entries by date descending
    val sortedEntries = weightEntries.sortedByDescending {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).parse(it.dateUpdated)
    }

    val lastWeight = sortedEntries[0].babyWeight
    val previousWeight = sortedEntries[1].babyWeight
    val difference = lastWeight - previousWeight
    val differenceText = "%.1f kg".format(kotlin.math.abs(difference))
    val label = if (difference > 0) "Gained" else "Lossed"

    Surface(
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 10.dp,
        shadowElevation = 5.dp,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Baby Weight Change",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Current entry: ${lastWeight} kg",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Previous entry: ${previousWeight} kg",
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$label: $differenceText",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = if (difference >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}


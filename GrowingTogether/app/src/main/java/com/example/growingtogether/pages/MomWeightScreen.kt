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
import com.example.growingtogether.model.MomWeightEntries
import com.example.growingtogether.model.Users
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.UserProfileViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MomWeightScreen(
    navController: NavController,
    userProfileViewModel: UserProfileViewModel,
    loginViewModel: LoginViewModel
) {
    val username = loginViewModel.loggedInUsername ?: ""
    val momWeights by userProfileViewModel.momWeightEntries.collectAsState()
    val user by userProfileViewModel.user.collectAsState()

    var weight by remember(user) { mutableStateOf(user?.weight?.toString() ?: "") }
    var showEditDialog by remember { mutableStateOf(false) }
    var newWeight by remember { mutableStateOf(weight) }

    val updateResult by userProfileViewModel.updateResult.observeAsState()
    val errorMessage by userProfileViewModel.errorMessage.observeAsState()
    var localMessage by remember { mutableStateOf<String?>(null) }

    // Refresh mom weight entries
    LaunchedEffect(username, updateResult) {
        if (username.isNotBlank()) {
            userProfileViewModel.getUser(username)
            userProfileViewModel.getMomWeightEntries(username)
        }
    }

    // Handle messages
    errorMessage?.let { msg -> LaunchedEffect(msg) { localMessage = msg } }
    updateResult?.let { LaunchedEffect(it) { localMessage = "Profile updated successfully" } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(8.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Card: Mom Weight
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
                    text = "Mom's Weight",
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
                title = { Text("Update Mom Weight") },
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
                            else -> {
                                val currentUser = user
                                if (currentUser != null) {
                                    val newEntry = Users(
                                        username = currentUser.username,
                                        email = currentUser.email,
                                        password = currentUser.password ?: "",
                                        relations = currentUser.relations,
                                        firstName = currentUser.firstName,
                                        lastName = currentUser.lastName,
                                        weight = weightFloat
                                    )
                                    userProfileViewModel.updateUserProfile(username, newEntry)
                                }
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

        // Show messages
        localMessage?.let { msg ->
            Text(
                text = msg,
                color = if (msg.contains("successfully")) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            LaunchedEffect(msg) { kotlinx.coroutines.delay(3000); localMessage = null }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Mom weight chart Card
        Column(
            modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(20.dp))
                .fillMaxWidth()
        ) {
            Text(
                text = "Weight Tracker",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 10.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            MonthlyMomWeightChart(momWeights)
        }

        // Weight Difference Card
        Spacer(modifier = Modifier.height(16.dp))
        MomWeightDifferenceCard(momWeights)
    }
}

// ========================== LINE GRAPH/CHART LOGIC ==========================

// Displays Monthly weight charts in a horizontal scroll view
@Composable
fun MonthlyMomWeightChart(weightEntries: List<MomWeightEntries>) {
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
                    MomWeightLineChart(entriesForMonth)
                }
            }
        }
    }
}

// Line Graph Chart to show weight progress/changes
@Composable
fun MomWeightLineChart(weightEntries: List<MomWeightEntries>) {
    if (weightEntries.isEmpty()) return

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

    val maxWeight = weightEntries.maxOf { it.weight }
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
                val py = chartHeight - (entry.weight / yRange) * chartHeight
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
            text = "Mom weight for the month",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

// ========================== MOM WEIGHT DIFFERENCE CARD ==========================

// Card to display the difference between current and previous weight
@Composable
fun MomWeightDifferenceCard(weightEntries: List<MomWeightEntries>) {
    // Need to have at least 2 entries to compare
    if (weightEntries.size < 2) return

    // Sort entries by date descending
    val sortedEntries = weightEntries.sortedByDescending {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).parse(it.dateUpdated)
    }

    val lastWeight = sortedEntries[0].weight
    val previousWeight = sortedEntries[1].weight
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
                text = "Weight Change",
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
                color = if (difference >= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
            )
        }
    }
}

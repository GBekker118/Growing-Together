package com.example.growingtogether.pages

import android.annotation.SuppressLint
import android.app.TimePickerDialog
import android.widget.TimePicker
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTimeFilled
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.growingtogether.R
import com.example.growingtogether.model.Event
import com.example.growingtogether.viewmodel.EventViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.annotation.RequiresApi
import android.os.Build

// Event Calendar Page (View/Layout)
@RequiresApi(Build.VERSION_CODES.O)
@SuppressLint("SimpleDateFormat")
@Composable
fun EventCalendarScreen(
    eventViewModel: EventViewModel,
    loginViewModel: LoginViewModel
) {
    val username = loginViewModel.loggedInUsername ?: "User"
    val events by eventViewModel.events.collectAsState()
    var selectedDate by remember { mutableStateOf(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())) }
    var showForm by remember { mutableStateOf(false) }

    val context = LocalContext.current

    // Fetch events when page loads
    LaunchedEffect(Unit) {
        eventViewModel.fetchEvents(username)
    }

    val calendar = Calendar.getInstance()
    calendar.time = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate)!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- Month Selector ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            // --- Previous Month ---
            IconButton(onClick = {
                calendar.add(Calendar.MONTH, -1)
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            }) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Previous month")
            }

            Text(
                text = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time),
                modifier = Modifier.background(Color.LightGray).padding(8.dp)
            )

            // --- Next Month ---
            IconButton(onClick = {
                calendar.add(Calendar.MONTH, 1)
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)
            }) {
                Icon(Icons.Default.ArrowForward, contentDescription = "Next month")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Month Calendar ---
        key(events.size, selectedDate) {
            MonthCalendar(
                selectedDate = selectedDate,
                events = events,
                onDateSelected = { selectedDate = it }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Button to add event ---
        Button(
            onClick = { showForm = true },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            val displayDate = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                .format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate))
            Text(stringResource(R.string.create_event_on_date, displayDate))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Filter today's events ---
        val todaysEvents by remember(events, selectedDate) {
            derivedStateOf {
                events.filter { event ->
                    convertUtcToLocalDate(event.date ?: "") == selectedDate
                }
            }
        }

        Text(
            stringResource(R.string.events_on_date, SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate))),
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (todaysEvents.isEmpty()) {
            Text(stringResource(R.string.no_events_today))
        } else {
            LazyColumn {
                items(todaysEvents, key = { it.eventID ?: it.hashCode().toString() }) { event ->
                    EventCard(
                        event = event,
                        onDelete = { eventId ->
                            eventViewModel.deleteEvent(username, eventId, context) { result ->
                                // Optionally show a Toast or log the result
                                println(result)
                            }
                        }
                    )
                }
            }
        }
    }

    // --- Popup form for new event ---
    if (showForm) {
        EventForm(
            date = selectedDate,
            onDismiss = { showForm = false },
            onSave = { title, description, time, category ->
                try {
                    val sdfLocal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val localDate = sdfLocal.parse(selectedDate)!!

                    val calendar = Calendar.getInstance()
                    calendar.time = localDate

                    // Set to noon to prevent shifting to previous day
                    calendar.set(Calendar.HOUR_OF_DAY, 12)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)

                    val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                    sdfUtc.timeZone = TimeZone.getTimeZone("UTC")
                    val isoDate = sdfUtc.format(calendar.time)

                    val newEvent = Event(
                        eventID = UUID.randomUUID().toString(),
                        title = title,
                        description = description,
                        date = isoDate,
                        time = time,
                        category = category,
                        username = username
                    )

                    eventViewModel.addEvent(newEvent, context)
                    showForm = false
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        )
    }
}

// --- Helper function: convert UTC to local date string ---
@SuppressLint("SimpleDateFormat")
fun convertUtcToLocalDate(utcDateString: String): String {
    return try {
        val sdfUtc = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
        sdfUtc.timeZone = TimeZone.getTimeZone("UTC")
        val date = sdfUtc.parse(utcDateString)

        val sdfLocal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        sdfLocal.timeZone = TimeZone.getDefault()
        sdfLocal.format(date!!)
    } catch (e: Exception) {
        utcDateString
    }
}


// Function for monthly calendar
@SuppressLint("SimpleDateFormat")
@Composable
fun MonthCalendar(
    selectedDate: String,
    events: List<Event>,
    onDateSelected: (String) -> Unit
) {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val date = sdf.parse(selectedDate)!!
    val calendar = Calendar.getInstance()
    calendar.time = date

    val firstOfMonth = calendar.clone() as Calendar
    firstOfMonth.set(Calendar.DAY_OF_MONTH, 1)
    val startDayOffset = (firstOfMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Sunday = 0

    val daysList = mutableListOf<String?>()
    repeat(startDayOffset) { daysList.add(null) }
    val maxDay = firstOfMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    for (day in 1..maxDay) {
        val d = Calendar.getInstance()
        d.time = firstOfMonth.time
        d.set(Calendar.DAY_OF_MONTH, day)
        daysList.add(sdf.format(d.time))
    }

    // Days of week column headings
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
            Text(day, style = MaterialTheme.typography.bodyMedium)
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    LazyVerticalGrid(
        columns = GridCells.Fixed(7),
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(4.dp)
    ) {
        items(daysList) { day ->
            if (day != null) {
                val sdfEvent = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.getDefault())
                sdfEvent.timeZone = TimeZone.getTimeZone("UTC")
                val sdfCompare = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

                val hasEvent = events.any { event ->
                    val eventDate = try { sdfCompare.format(sdfEvent.parse(event.date)!!) } catch (e: Exception) { null }
                    eventDate == day
                }

                Box(
                    modifier = Modifier
                        .padding(4.dp)
                        .size(48.dp)
                        .background(
                            when {
                                day == selectedDate -> Color(0xFF1976D2)
                                hasEvent -> MaterialTheme.colorScheme.primary
                                else -> Color.LightGray
                            },
                            shape = CircleShape
                        )
                        .clickable { onDateSelected(day) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = Calendar.getInstance().apply { time = sdf.parse(day)!! }.get(Calendar.DAY_OF_MONTH).toString(),
                        color = if (day == selectedDate) Color.White else Color.Black
                    )
                }
            } else {
                Box(modifier = Modifier.size(48.dp)) {}
            }
        }
    }
}

// Function for Event Details Card
@Composable
fun EventCard(event: Event, onDelete: (String) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(event.title ?: "Untitled", style = MaterialTheme.typography.titleMedium)
            Text(event.description ?: "", style = MaterialTheme.typography.bodySmall)
            Text("Time: ${event.time ?: "N/A"}")
            Text("Type: ${event.category ?: "General"}")

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Button(onClick = { onDelete(event.eventID ?: "") }) {
                    Text("Delete")
                }
            }
        }
    }
}

// Function for popup form to add an event
@SuppressLint("SimpleDateFormat")
@Composable
fun EventForm(
    date: String,
    onDismiss: () -> Unit,
    onSave: (title: String, description: String, time: String, category: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    AlertDialog(
        containerColor = MaterialTheme.colorScheme.surfaceVariant,
        onDismissRequest = onDismiss,
        title = {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create Your Event ",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        },
        text = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = MaterialTheme.shapes.medium,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Title Field
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            showError = false
                        },
                        label = { Text("Title *") },
                        isError = showError && title.isBlank()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Description Field
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Time Field with TimePicker
                    OutlinedTextField(
                        value = time,
                        onValueChange = { },
                        readOnly = true,
                        label = { Text("Time *") },
                        trailingIcon = {
                            Box(
                                modifier = Modifier
                                    .height(56.dp)
                                    .clickable {
                                        val timePicker = TimePickerDialog(
                                            context,
                                            { _: TimePicker, hour: Int, minute: Int ->
                                                time = String.format("%02d:%02d", hour, minute)
                                                showError = false
                                            },
                                            calendar.get(Calendar.HOUR_OF_DAY),
                                            calendar.get(Calendar.MINUTE),
                                            true
                                        )
                                        timePicker.show()
                                    },
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Icon(Icons.Default.AccessTimeFilled, contentDescription = "Select time")
                            }
                        },
                        isError = showError && time.isBlank()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category Field
                    OutlinedTextField(
                        value = category,
                        onValueChange = { category = it },
                        label = { Text("Category *") },
                        isError = showError && category.isBlank()
                    )

                    // Error message
                    if (showError) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Please fill in all required fields (*)",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                if (title.isBlank() || time.isBlank() || category.isBlank()) {
                    showError = true
                } else {
                    onSave(title, description, time, category)
                }
            },
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant))
            { Text("Save") }
        },
        dismissButton = {
            Button(
                onClick = onDismiss,
                modifier = Modifier.background(MaterialTheme.colorScheme.surfaceVariant))
            { Text("Cancel") }
        }
    )
}



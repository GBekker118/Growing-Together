
package com.example.growingtogether.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.growingtogether.R
import com.example.growingtogether.model.Contraction
import com.example.growingtogether.viewmodel.CounterViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ContractionTrackerScreen(viewModel: CounterViewModel, loginViewModel: LoginViewModel) {
    val username = loginViewModel.loggedInUsername ?: "User"

    val session by viewModel.session.collectAsState()
    val sessionStats by viewModel.sessionStats.collectAsState()
    val currentContraction by viewModel.currentContraction.collectAsState()
    val totalContractions by viewModel.totalContractions.collectAsState()
    val message by viewModel.contractionMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(username) {
        viewModel.getActiveSession(username)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = stringResource(R.string.contraction_tracker),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(session?.sessionId?.let { stringResource(R.string.active_session, it) } ?: stringResource(R.string.no_active_session))

                Spacer(Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = {
                            if (session == null) viewModel.startSession(username)
                            else session?.sessionId?.let { viewModel.endSession(it, username) }
                        },
                        enabled = !isLoading
                    ) {
                        Text(if (session == null) stringResource(R.string.start_session) else stringResource(R.string.end_session))
                    }

                    Button(
                        onClick = { session?.sessionId?.let { viewModel.startContraction(it, username) } },
                        enabled = session != null && !isLoading
                    ) {
                        Text(stringResource(R.string.start_contraction))
                    }
                }

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = { session?.sessionId?.let { viewModel.endContraction(it, username) } },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = session != null && currentContraction != null && !isLoading
                ) {
                    Text(stringResource(R.string.end_contraction))
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        Text(stringResource(R.string.total_contractions, totalContractions), fontSize = 18.sp)

        Spacer(Modifier.height(12.dp))

        currentContraction?.let { current ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.last_contraction), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("${stringResource(R.string.start)}: ${current.startTime?.let { formatDateTime(it) } ?: "-"}")
                    Text("${stringResource(R.string.end)}: ${current.endTime?.let { formatDateTime(it) } ?: "-"}")
                    Text(stringResource(R.string.duration_seconds, current.durationSeconds?.toInt() ?: 0))
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        message?.let {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(it, modifier = Modifier.padding(14.dp))
            }
        }

        Spacer(Modifier.height(20.dp))

        sessionStats?.let { stats ->
            Text(stringResource(R.string.session_statistics), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(10.dp))

            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(stats.contractions) { contraction ->
                    ContractionItem(contraction)
                }
            }
        }
    }
}

@Composable
fun ContractionItem(contraction: Contraction) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            // Title
            Text(
                stringResource(R.string.contraction_item_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            )

            Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f))

            // Start Time
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${stringResource(R.string.start)}: ${formatDateTime(contraction.startTime ?: "-")}",
                    fontSize = 18.sp
                )
            }

            // End Time
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Stop,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${stringResource(R.string.end)}: ${formatDateTime(contraction.endTime ?: "-")}",
                    fontSize = 18.sp
                )
            }

            // Duration
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "${stringResource(R.string.duration)}: ${formatDurationPretty(contraction.durationSeconds)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

fun formatDurationPretty(seconds: Double?): String {
    if (seconds == null) return "-"

    return when {
        seconds < 60 -> "$seconds seconds"
        else -> "${seconds / 60} min ${seconds % 60} sec"
    }
}

// Date formatter
fun formatDateTime(dateTimeString: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val date = parser.parse(dateTimeString)
        val formatter = SimpleDateFormat("d MMM yyyy - HH:mm", Locale.getDefault())
        formatter.format(date ?: Date())
    } catch (e: Exception) {
        dateTimeString
    }
}
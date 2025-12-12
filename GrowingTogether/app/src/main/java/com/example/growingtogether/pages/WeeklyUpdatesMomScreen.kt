package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.R
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.WeeklyUpdateMomViewModel

@Composable
fun WeeklyUpdateMomScreen(
    viewModel: WeeklyUpdateMomViewModel,
    loginViewModel: LoginViewModel,
    navController: NavController
) {
    val updateState = viewModel.update.collectAsState()
    val username = loginViewModel.loggedInUsername ?: "User"
    var currentWeek by remember { mutableStateOf(0) }

    // Fetch data initially
    LaunchedEffect(username) {
        viewModel.fetchWeeklyUpdate(username)
    }

    // Update week number when new data arrives
    updateState.value?.let { update ->
        currentWeek = update.week ?: currentWeek
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        updateState.value?.let { update ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Title
                Text(
                    text = stringResource(R.string.week_title, update.week ?: 0, update.title ?: stringResource(R.string.loading_update)),
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                // Info sections
                InfoBlock(
                    title = stringResource(R.string.overview),
                    content = update.overview ?: stringResource(R.string.no_overview),
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                )

                InfoBlock(
                    title = stringResource(R.string.physical_changes),
                    content = update.physicalChanges ?: stringResource(R.string.no_physical_changes),
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                )

                InfoBlock(
                    title = stringResource(R.string.tips_hints),
                    content = update.hints ?: stringResource(R.string.no_tips),
                    backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Navigation buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = {
                            if (currentWeek > 1) {
                                viewModel.fetchWeeklyUpdatePrevious(currentWeek)
                            }
                        },
                        enabled = currentWeek > 1,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    ) {
                        Text(stringResource(R.string.previous_week))
                    }

                    Button(
                        onClick = {
                            viewModel.fetchWeeklyUpdateNext(currentWeek)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        Text(stringResource(R.string.next_week))
                    }
                }
            }
        } ?: run {
            // Loading State
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.loading_update),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
fun InfoBlock(title: String, content: String, backgroundColor: Color) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.WeeklyUpdateBabyViewModel

@Composable
fun WeeklyUpdateBabyScreen (viewModel: WeeklyUpdateBabyViewModel, loginViewModel: LoginViewModel, navController: NavController) {
        val updateState = viewModel.update.collectAsState()
        val username = loginViewModel.loggedInUsername ?: "User"

        var currentWeek by remember { mutableStateOf(0) }

        // Fetch data initially
        LaunchedEffect(username) {
            viewModel.fetchWeeklyUpdate(username)
        }

        // Update the current week when new data arrives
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
                        text = "Week ${update.week}: ${update.title}",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2C3E50),
                        modifier = Modifier.padding(bottom = 20.dp)
                    )

                    // Content blocks
                    InfoBlockBaby(
                        title = "Overview 🍼",
                        content = update.overview ?: "No overview available.",
                        backgroundColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Navigation Buttons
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
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5DADE2))
                        ) {
                            Text(text = "⬅️ Previous Week", color = Color.White)
                        }

                        Button(
                            onClick = {
                                viewModel.fetchWeeklyUpdateNext(currentWeek) // modify this later if you implement week-specific retrieval
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text(text = "Next Week ➡️", color = MaterialTheme.colorScheme.onPrimary)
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
                    CircularProgressIndicator(color = Color(0xFF2C3E50))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Loading weekly update...",
                        color = Color(0xFF2C3E50),
                        fontSize = 16.sp
                    )
                }
            }
        }
    }

    @Composable
    fun InfoBlockBaby(title: String, content: String, backgroundColor: Color) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = content,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
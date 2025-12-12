package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.growingtogether.R
import com.example.growingtogether.viewmodel.CounterViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.UserProfileViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KickCounterScreen(
    counterViewModel: CounterViewModel = viewModel(),
    userProfileViewModel: UserProfileViewModel,
    viewModel: LoginViewModel
) {
    val username = viewModel.loggedInUsername ?: "User"
    val scope = rememberCoroutineScope()

    // Fetch user profile details
    val user by userProfileViewModel.user.collectAsState()
    var relation by remember(user) { mutableStateOf(user?.relations ?: "") }

    // Retrieve current kick count
    val kickEntry by counterViewModel.kick.collectAsState()
    val kickCount = kickEntry?.totalKicks ?: 0
    val message by counterViewModel.kickMessage.collectAsState()

    // Fetch user and today's kick counter when screen loads
    LaunchedEffect(username) {
        if (username.isNotBlank()) {
            userProfileViewModel.getUser(username)
            counterViewModel.getKickCounter(username)
        }
    }

    // Only mothers can access this screen
    if (relation.lowercase() != "mother") {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = stringResource(R.string.only_mothers_kick_access),
                fontSize = 18.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp)
            )
        }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.kick_counter), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        },
        content = { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Today's Date
                    val todayDateFormatted = remember {
                        SimpleDateFormat("d MMMM yyyy", Locale.getDefault()).format(Date())
                    }
                    Text(
                        text = "$todayDateFormatted",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF444B54)
                    )
                    // Title
                    Text(
                        text = stringResource(R.string.todays_kicks),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF444B54)
                    )

                    // Number of Kicks
                    Text(
                        text = "$kickCount",
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    // Increase Kick Counter Button
                    Button(
                        onClick = {
                            scope.launch {
                                counterViewModel.incrementKick(username)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(60.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.add_kick),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }

                    // Message
                    if (!message.isNullOrEmpty()) {
                        Text(
                            text = message ?: "",
                            color = Color.Red,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    )
}

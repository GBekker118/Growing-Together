package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.viewmodel.BabyViewModel
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.UserProfileViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Invite User Page (View/Layout)
@Composable
fun InviteUserScreen(
    babyViewModel: BabyViewModel,
    loginViewModel: LoginViewModel,
    userProfileViewModel: UserProfileViewModel,
    navController: NavController
) {
    val user by userProfileViewModel.user.collectAsState()
    val username = loginViewModel.loggedInUsername ?: "User"
    var message by remember { mutableStateOf("") }
    var generatedCode by remember { mutableStateOf("") }
    val coroutineScope = rememberCoroutineScope()

    // Observe baby list
    val babyList by babyViewModel.babies.collectAsState()
    val babyID = babyList.firstOrNull()?.babyID ?: ""
    val email = user?.email ?: ""

    val invite = babyViewModel.invite.observeAsState()

    // Dialog state
    var showInviteDialog by remember { mutableStateOf(false) }

    // Load baby info and invite
    LaunchedEffect(username, email) {
        if (babyList.isEmpty() && username.isNotBlank()) {
            babyViewModel.getBaby(username)
        }
        if (username.isNotBlank()) {
            userProfileViewModel.getUser(username)
        }
        if (email.isNotBlank()) {
            babyViewModel.fetchInvite(email)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        Text(
            text = "Link Accounts",
            fontSize = 25.sp,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Invite a partner or accept an invite using a code.",
            fontSize = 17.sp,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ===== Invite Button =====
        Button(
            onClick = { showInviteDialog = true },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(15.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text("Invite a User", fontSize = 25.sp, fontWeight = FontWeight.Bold)
        }

        // ===== Display Invite Code & Accept =====
        val displayCode = generatedCode.ifEmpty { invite.value?.inviteCode ?: "" }
        val inviteMatchesEmail = invite.value?.receiverEmail == email

        if (displayCode.isNotEmpty() && inviteMatchesEmail) {
            Spacer(modifier = Modifier.height(24.dp))
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "You have been invited to link a baby profile. Please enter the below invite code:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = displayCode,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    var inviteCode by remember { mutableStateOf("") }
                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = { inviteCode = it },
                        label = { Text("Enter Invite Code") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp) // spacing between buttons
                    ) {
                        // Accept Button
                        Button(
                            onClick = {
                                if (inviteCode.isNotBlank()) {
                                    babyViewModel.acceptInvite(inviteCode, email) { result ->
                                        message = result
                                        if (!result.contains("Error", true)) navController.navigate(
                                            "settings"
                                        )
                                        babyViewModel.fetchInvite(email)
                                    }
                                } else message = "Please enter a valid code."
                            },
                            modifier = Modifier.weight(1f).height(45.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) { Text("Accept", fontWeight = FontWeight.SemiBold) }

                        // Decline Button
                        Button(
                            onClick = {
                                message = "Invite declined."
                                babyViewModel.clearInvite(email)

                                // Run cleanup in a coroutine
                                coroutineScope.launch(Dispatchers.IO) {
                                    try {
                                        val response = RetrofitClient.instance.cleanupExpiredInvites()
                                        if (response.isSuccessful) {
                                            println("Cleanup successful")
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(45.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) { Text("Decline", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }

        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = message,
                color = if (message.contains(
                        "Error",
                        true
                    )
                ) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    // ===== Invite Dialog =====
    if (showInviteDialog) {
        var receiverEmail by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { showInviteDialog = false }) {
            Surface(
                shape = RoundedCornerShape(25.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                tonalElevation = 8.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column {
                    // Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp)
                            )
                            .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Invite a User",
                            fontWeight = FontWeight.Bold,
                            fontSize = 25.sp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }

                    // Body
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Who would you like to invite:",
                            fontSize = 18.sp,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = receiverEmail,
                            onValueChange = { receiverEmail = it },
                            label = { Text("Receiver's Email") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }

                    // Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { showInviteDialog = false },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) { Text("Cancel", fontWeight = FontWeight.SemiBold) }

                        Spacer(modifier = Modifier.width(12.dp))

                        Button(
                            onClick = {
                                if (babyID.isNotBlank() && receiverEmail.isNotBlank()) {
                                    babyViewModel.sendInvite(
                                        babyID,
                                        receiverEmail,
                                        username
                                    ) { response ->
                                        generatedCode = response
                                        message = "Invite sent successfully."
                                        babyViewModel.fetchInvite(email)
                                    }
                                } else message = "Please fill in all fields."
                                showInviteDialog = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) { Text("Send", fontWeight = FontWeight.SemiBold) }
                    }
                }
            }
        }
    }
}
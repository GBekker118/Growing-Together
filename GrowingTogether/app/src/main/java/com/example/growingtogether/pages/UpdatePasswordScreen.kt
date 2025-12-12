package com.example.growingtogether.pages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.model.Users
import com.example.growingtogether.viewmodel.LoginViewModel
import com.example.growingtogether.viewmodel.UserProfileViewModel

// User Profile Page (View/Layout)
@Composable
fun UpdatePasswordScreen(
    navController: NavController,
    userProfileViewModel: UserProfileViewModel,
    loginViewModel: LoginViewModel
) {
    val scope = rememberCoroutineScope()

    // Get currently logged-in username
    val currentUsername = loginViewModel.loggedInUsername ?: ""

    // Local state for input fields
    var password by remember { mutableStateOf("") }
    var confirmNewPassword by remember { mutableStateOf("") }
    var localMessage by remember { mutableStateOf<String?>(null) }
    var passwordUpdated by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    // Observe update result and error messages from ViewModel
    val updateResult by userProfileViewModel.updatePasswordResult.observeAsState()
    val errorMessage by userProfileViewModel.errorPasswordMessage.observeAsState()

    // Show a simple alert/log if error occurs
    errorMessage?.let { msg ->
        LaunchedEffect(msg) {
            println("Error: $msg")
        }
    }

    // Show success message
    updateResult?.let { result ->
        LaunchedEffect(result) {
            println("Profile updated: ${result.getOrNull()}")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 10.dp,
            shadowElevation = 5.dp,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier.padding(10.dp)
                .shadow(
                    70.dp,
                    shape = RoundedCornerShape(20.dp),
                    clip = false
                ),
        ) {
            Column(
                modifier = Modifier

                    .background(
                        MaterialTheme.colorScheme.surfaceVariant,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(16.dp)
            ) {
                Text("Change Password",
                    style = MaterialTheme.typography.titleLarge,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Password Input
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("New Password", style = TextStyle(fontSize = 18.sp)) },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 18.sp),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (passwordVisible)
                            Icons.Filled.Visibility
                        else
                            Icons.Filled.VisibilityOff
                        Icon(
                            imageVector = image,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                        )
                    }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Confirm Password Input
                OutlinedTextField(
                    value = confirmNewPassword,
                    onValueChange = { confirmNewPassword = it },
                    label = { Text("Confirm Password", style = TextStyle(fontSize = 18.sp)) },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(fontSize = 18.sp),
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        val image = if (confirmPasswordVisible)
                            Icons.Filled.Visibility
                        else
                            Icons.Filled.VisibilityOff
                        Icon(
                            imageVector = image,
                            contentDescription = if (confirmPasswordVisible) "Hide password" else "Show password",
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.clickable {
                                confirmPasswordVisible = !confirmPasswordVisible
                            }
                        )
                    }
                )

                Spacer(modifier = Modifier.height(15.dp))

                // Save changes button
                Button(
                    onClick = {
                        localMessage = when {
                            password.isBlank() || confirmNewPassword.isBlank() -> "Please fill in all fields!"
                            password != confirmNewPassword -> "Password don't match!"
                            else -> {
                                // Update user password via ViewModel
                                userProfileViewModel.updateUserPassword(currentUsername, password)
                                passwordUpdated = true
                                "Password updated successfully"
                            }
                        }

                    },
                    modifier = Modifier.fillMaxWidth(0.8f)
                        .align(Alignment.CenterHorizontally)
                ) {
                    Text("Save Changes",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(8.dp))

            }
        }
        localMessage?.let { msg ->
            Text(
                text = msg,
                color = if (msg.contains("successfully")) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                fontSize = 18.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }

        if (passwordUpdated) {
            LaunchedEffect(Unit) {
                navController.navigate("settings") {
                    popUpTo(0) // clears backstack
                }
            }
        }
    }
}
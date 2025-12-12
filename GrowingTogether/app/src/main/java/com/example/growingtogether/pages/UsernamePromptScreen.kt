package com.example.growingtogether.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.R
import com.example.growingtogether.navigation.Routes
import com.example.growingtogether.viewmodel.LoginViewModel
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsernamePromptScreen(
    navController: NavController,
    loginViewModel: LoginViewModel,
    userEmail: String,
    userDisplayName: String?
) {
    var username by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("family") } // Add role state
    var isRoleDropdownExpanded by remember { mutableStateOf(false) } // Dropdown state
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Available roles
    val availableRoles = listOf("mother", "father", "family")

    // Suggest a username based on email or display name
    val suggestedUsername = remember {
        userDisplayName?.replace(" ", "_")?.lowercase()
            ?: userEmail.substringBefore("@").lowercase()
    }

    LaunchedEffect(Unit) {
        username = suggestedUsername
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top image with heading
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
        ) {
            // Background image
            Image(
                painter = painterResource(id = R.drawable.loginscreen),
                contentDescription = "Top Wave Image",
                modifier = Modifier
                    .fillMaxSize()
                    .clip(GenericShape { size, _ ->
                        val amplitude = 40f
                        moveTo(0f, 0f)
                        lineTo(0f, size.height - amplitude)

                        val waveLength = size.width / 1 // 1 wave
                        var x = 0f
                        while (x <= size.width) {
                            val y = amplitude * sin(2 * Math.PI * x / waveLength).toFloat()
                            lineTo(x, size.height - amplitude + y)
                            x += 1f
                        }

                        lineTo(size.width, size.height - amplitude)
                        lineTo(size.width, 0f)
                        close()
                    }),
                contentScale = ContentScale.Crop
            )

            // Heading
            Text(
                text = "Choose Username",
                color = MaterialTheme.colorScheme.onPrimary,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(25.dp)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "Welcome! Please choose a username for your account.",
                fontSize = 18.sp,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Text(
                text = "Signed in as: $userEmail",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            OutlinedTextField(
                value = username,
                onValueChange = {
                    username = it.lowercase().replace(" ", "")
                    errorMessage = null
                },
                label = { Text("Username", fontWeight = FontWeight.Bold) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                supportingText = {
                    Text(
                        text = "Username must be at least 3 characters and contain only letters, numbers, and underscores",
                        fontSize = 12.sp
                    )
                },
                isError = errorMessage != null
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Role selection dropdown
            ExposedDropdownMenuBox(
                expanded = isRoleDropdownExpanded,
                onExpandedChange = { isRoleDropdownExpanded = !isRoleDropdownExpanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedRole.replaceFirstChar { it.uppercase() },
                    onValueChange = {},
                    label = { Text("Select your relation", fontWeight = FontWeight.Bold) },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    colors = TextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.primary,
                        focusedLabelColor = MaterialTheme.colorScheme.primary,
                        unfocusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(
                            expanded = isRoleDropdownExpanded
                        )
                    }
                )

                ExposedDropdownMenu(
                    expanded = isRoleDropdownExpanded,
                    onDismissRequest = { isRoleDropdownExpanded = false }
                ) {
                    availableRoles.forEach { role ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = role.replaceFirstChar { it.uppercase() },
                                    fontWeight = if (role == selectedRole) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                selectedRole = role
                                isRoleDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    // Validate username
                    val trimmedUsername = username.trim()
                    when {
                        trimmedUsername.length < 3 -> {
                            errorMessage = "Username must be at least 3 characters"
                        }
                        trimmedUsername.length > 30 -> {
                            errorMessage = "Username cannot be longer than 30 characters"
                        }
                        !trimmedUsername.matches(Regex("^[a-zA-Z0-9_]+$")) -> {
                            errorMessage = "Username can only contain letters, numbers, and underscores"
                        }
                        trimmedUsername.startsWith("_") || trimmedUsername.endsWith("_") -> {
                            errorMessage = "Username cannot start or end with an underscore"
                        }
                        trimmedUsername.contains("__") -> {
                            errorMessage = "Username cannot contain consecutive underscores"
                        }
                        else -> {
                            // Additional logging and validation before sending to backend
                            println("Username validation passed for: '$trimmedUsername'")
                            println("Username length: ${trimmedUsername.length}")
                            println("Selected role: '$selectedRole'")

                            isLoading = true
                            loginViewModel.registerSSOUserWithUsername(
                                username = trimmedUsername,
                                email = userEmail,
                                displayName = userDisplayName,
                                role = selectedRole, // Pass the selected role
                                onSuccess = {
                                    navController.navigate(Routes.DASHBOARD) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                onError = { error ->
                                    errorMessage = error
                                    isLoading = false
                                }
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        text = "Continue",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Error message
            errorMessage?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 16.dp)
                )
            }
        }
    }
}

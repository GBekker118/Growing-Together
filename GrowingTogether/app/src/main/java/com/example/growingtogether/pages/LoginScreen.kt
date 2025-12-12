package com.example.growingtogether.pages

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.growingtogether.R
import com.example.growingtogether.auth.GoogleSignInButton
import com.example.growingtogether.navigation.Routes
import com.example.growingtogether.viewmodel.LoginViewModel
import kotlin.math.sin
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign

// Login Page (View/Layout)
@Composable
fun LoginScreen(navController: NavController, viewModel: LoginViewModel) {
    val context = LocalContext.current
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var localMessage by remember { mutableStateOf<String?>(null) } // local messages for empty fields

    val loginMessage by viewModel.loginMessage.collectAsState()
    val authState by viewModel.authState.collectAsState()

    // Only navigate on explicit login success message, not on automatic auth state changes
    LaunchedEffect(loginMessage) {
        if (loginMessage?.contains("successfully logged in", ignoreCase = true) == true) {
            // Manual login - navigate directly to dashboard
            navController.navigate(Routes.DASHBOARD) {
                popUpTo(Routes.LOGIN) { inclusive = true }
            }
        } else if (loginMessage?.contains("Successfully signed in with Google", ignoreCase = true) == true) {
            // SSO login - check if user already exists before showing username prompt
            val currentUser = viewModel.getCurrentFirebaseUser()
            if (currentUser != null) {
                viewModel.handleSSOSignInWithExistingUserCheck(
                    email = currentUser.email ?: "",
                    displayName = currentUser.displayName,
                    onUserExists = { username ->
                        // User already registered - go directly to dashboard
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onNewUser = {
                        // New user - show username prompt
                        navController.navigate("${Routes.USERNAME_PROMPT}/${currentUser.email}/${currentUser.displayName ?: ""}") {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top,
        modifier = Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top image with heading over it
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.5f)
        ) {
            // Background image
            Image(
                painter = painterResource(id = R.drawable.loginscreen),
                contentDescription = "Top Wave Image",
                modifier = Modifier
                    .fillMaxHeight(0.9f)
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

            // Login Heading
            Text(
                text = stringResource(R.string.login),
                color = Color.White,
                fontSize = 50.sp,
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
                .padding(start = 15.dp, end = 15.dp)
        ) {

            // Google Sign-In Button
            GoogleSignInButton(
                loginViewModel = viewModel,
                modifier = Modifier.fillMaxWidth(),
                onSignInSuccess = {
                    // Navigation is handled by LaunchedEffect above
                },
                onSignInFailure = { error ->
                    localMessage = error
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // OR divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Divider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = " ${stringResource(R.string.or)} ",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Divider(
                    modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text(stringResource(R.string.email), fontWeight = FontWeight.Bold) },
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
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text(stringResource(R.string.password), fontWeight = FontWeight.Bold) },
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
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    val image = if (passwordVisible)
                        Icons.Filled.Visibility
                    else
                        Icons.Filled.VisibilityOff
                    Icon(
                        imageVector = image,
                        contentDescription = if (passwordVisible) stringResource(R.string.hide_password) else stringResource(R.string.show_password),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.clickable { passwordVisible = !passwordVisible }
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    // Field validation
                    localMessage = when {
                        email.isBlank() && password.isBlank() -> context.getString(R.string.please_enter_email_and_password)
                        email.isBlank() -> context.getString(R.string.please_enter_email)
                        password.isBlank() -> context.getString(R.string.please_enter_password)
                        else -> {
                            viewModel.login(email, password)
                            null
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text(text = stringResource(R.string.login), fontWeight = FontWeight.Bold, fontSize = 25.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            TextButton(onClick = { navController.navigate(Routes.REGISTER) }) {
                Text(
                    text = stringResource(R.string.dont_have_account),
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        textDecoration = TextDecoration.Underline,
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            TextButton(onClick = { navController.navigate("forgot_password") }) {
                Text(
                    text = stringResource(R.string.forgot_password),
                    style = TextStyle(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        textDecoration = TextDecoration.Underline,
                        color = MaterialTheme.colorScheme.primary
                    ),
                    textAlign = TextAlign.Center
                )
            }

            val messageToShow = localMessage ?: run {
                val msg = loginMessage
                when {
                    msg == null -> null
                    msg.contains("successfully logged in") -> null
                    msg.contains("Successfully signed in with Google") -> null
                    msg.contains("Opening Google Sign-In") -> null
                    msg.contains("Signing in") -> null
                    msg.contains("Switching to traditional") -> null
                    msg.contains("Login failed") || msg.contains("HTTP error") || msg.contains("Network error") -> "Invalid Credentials!"
                    else -> null
                }
            }

            messageToShow?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
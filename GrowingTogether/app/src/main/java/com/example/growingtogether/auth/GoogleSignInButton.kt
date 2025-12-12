package com.example.growingtogether.auth

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.growingtogether.viewmodel.LoginViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoogleSignInButton(
    loginViewModel: LoginViewModel,
    modifier: Modifier = Modifier,
    onSignInSuccess: () -> Unit = {},
    onSignInFailure: (String) -> Unit = {}
) {
    val authState by loginViewModel.authState.collectAsState()
    val loginMessage by loginViewModel.loginMessage.collectAsState()
    // Force traditional sign-in to always show account picker for testing
    var useTraditionalSignIn by remember { mutableStateOf(true) }

    // One Tap sign-in launcher
    val oneTapLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        loginViewModel.handleGoogleSignInResult(result.data)
    }

    // Traditional sign-in launcher
    val traditionalLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        loginViewModel.handleTraditionalGoogleSignInResult(result.data)
    }

    // Handle auth state changes
    LaunchedEffect(authState) {
        val currentState = authState
        when (currentState) {
            is AuthState.Authenticated -> {
                onSignInSuccess()
            }
            is AuthState.Error -> {
                if (currentState.message.contains("SHA-1") || currentState.message.contains("configuration")) {
                    // Switch to traditional sign-in for configuration errors
                    useTraditionalSignIn = true
                }
                onSignInFailure(currentState.message)
            }
            else -> {
                // Handle other states
            }
        }
    }

    // Auto-switch to traditional sign-in if One Tap fails
    LaunchedEffect(loginMessage) {
        if (loginMessage?.contains("Switching to traditional") == true) {
            useTraditionalSignIn = true
            loginViewModel.signInWithGoogleTraditional(traditionalLauncher)
        }
    }

    OutlinedButton(
        onClick = {
            // Always use traditional sign-in to show account picker
            loginViewModel.signInWithGoogleTraditional(traditionalLauncher)
        },
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp),
        enabled = authState !is AuthState.Loading,
        border = BorderStroke(1.dp, Color.Gray),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = Color.Black
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Signing in...",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            } else {
                // Google logo placeholder
                Box(
                    modifier = Modifier.size(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "G",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF4285F4)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (useTraditionalSignIn) "Sign in with Google" else "Continue with Google",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun GoogleSignInCard(
    loginViewModel: LoginViewModel,
    modifier: Modifier = Modifier,
    onSignInSuccess: () -> Unit = {},
    onSignInFailure: (String) -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Sign in with Google",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Use your Google account to continue",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            GoogleSignInButton(
                loginViewModel = loginViewModel,
                onSignInSuccess = onSignInSuccess,
                onSignInFailure = onSignInFailure
            )
        }
    }
}

package com.example.growingtogether.pages

import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.growingtogether.biometrics.BiometricPromptManager

@Composable
fun BiometricScreen(
    navController: NavController
) {
    val context = LocalContext.current
    val activity = context as? FragmentActivity
    val promptManager = activity?.let { BiometricPromptManager(it) }

    val enrollLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
        onResult = { /* handle enrollment result if needed */ }
    )

    // Track whether we already triggered the prompt
    var hasPrompted by remember { mutableStateOf(false) }

    // Trigger prompt only once
    LaunchedEffect(Unit) {
        if (!hasPrompted) {
            hasPrompted = true
            promptManager?.showBiometricPrompt(
                title = "Login with Fingerprint",
                description = "Authenticate using your fingerprint or device credential"
            )
        }

        promptManager?.promptResults?.collect { result ->
            when (result) {
                is BiometricPromptManager.BiometricResult.AuthenticationSuccess -> {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                        launchSingleTop = true
                    }
                }

                is BiometricPromptManager.BiometricResult.AuthenticationNotSet -> {
                    if (Build.VERSION.SDK_INT >= 30) {
                        val enrollIntent = Intent(Settings.ACTION_BIOMETRIC_ENROLL).apply {
                            putExtra(
                                Settings.EXTRA_BIOMETRIC_AUTHENTICATORS_ALLOWED,
                                BIOMETRIC_STRONG or DEVICE_CREDENTIAL
                            )
                        }
                        enrollLauncher.launch(enrollIntent)
                    }
                }

                else -> { /* handle failed/error/unavailable if needed */ }
            }
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("Authenticating...", style = MaterialTheme.typography.titleMedium)
        }
    }
}

package com.example.growingtogether.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.growingtogether.R
import com.example.growingtogether.utils.FirebaseOfflineHelper
import kotlinx.coroutines.delay

/**
 * Displays an offline/online indicator banner at the top of the screen
 * Shows when user is offline and when data is syncing
 */
@Composable
fun OfflineIndicator(
    modifier: Modifier = Modifier,
    showWhenOnline: Boolean = false
) {
    val context = LocalContext.current
    var isOnline by remember { mutableStateOf(FirebaseOfflineHelper.isNetworkAvailable(context)) }
    var isSyncing by remember { mutableStateOf(false) }

    // Check connection status periodically
    LaunchedEffect(Unit) {
        while (true) {
            val wasOnline = isOnline
            isOnline = FirebaseOfflineHelper.isNetworkAvailable(context)

            // If just came back online, show syncing state
            if (!wasOnline && isOnline) {
                isSyncing = true
                delay(3000) // Show "Syncing..." for 3 seconds
                isSyncing = false
            }

            delay(2000) // Check every 2 seconds
        }
    }

    AnimatedVisibility(
        visible = !isOnline || isSyncing || showWhenOnline,
        enter = slideInVertically() + fadeIn(),
        exit = slideOutVertically() + fadeOut(),
        modifier = modifier
    ) {
        Surface(
            color = when {
                !isOnline -> MaterialTheme.colorScheme.errorContainer
                isSyncing -> Color(0xFFFFA726) // Orange for syncing
                else -> Color(0xFF4CAF50) // Green for online
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = when {
                        !isOnline -> Icons.Default.CloudOff
                        isSyncing -> Icons.Default.CloudQueue
                        else -> Icons.Default.CloudDone
                    },
                    contentDescription = if (isOnline) stringResource(R.string.online_mode) else stringResource(R.string.offline_mode),
                    tint = when {
                        !isOnline -> MaterialTheme.colorScheme.onErrorContainer
                        isSyncing -> Color.White
                        else -> Color.White
                    },
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = when {
                        !isOnline -> stringResource(R.string.offline_status)
                        isSyncing -> stringResource(R.string.syncing)
                        else -> stringResource(R.string.online_status)
                    },
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = when {
                        !isOnline -> MaterialTheme.colorScheme.onErrorContainer
                        isSyncing -> Color.White
                        else -> Color.White
                    }
                )

                if (!isOnline) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "• " + stringResource(R.string.data_cached),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

/**
 * Compact offline indicator (icon only)
 * Can be placed in TopAppBar or anywhere in the UI
 */
@Composable
fun CompactOfflineIndicator(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isOnline by remember { mutableStateOf(FirebaseOfflineHelper.isNetworkAvailable(context)) }

    // Check connection status periodically
    LaunchedEffect(Unit) {
        while (true) {
            isOnline = FirebaseOfflineHelper.isNetworkAvailable(context)
            delay(3000) // Check every 3 seconds
        }
    }

    if (!isOnline) {
        Icon(
            imageVector = Icons.Default.CloudOff,
            contentDescription = stringResource(R.string.offline_mode),
            tint = MaterialTheme.colorScheme.error,
            modifier = modifier.size(20.dp)
        )
    }
}

/**
 * Shows a snackbar when user performs an action offline
 * Informs them that data will sync when back online
 */
@Composable
fun OfflineActionSnackbar(
    showSnackbar: Boolean,
    onDismiss: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
) {
    val context = LocalContext.current

    LaunchedEffect(showSnackbar) {
        if (showSnackbar && !FirebaseOfflineHelper.isNetworkAvailable(context)) {
            snackbarHostState.showSnackbar(
                message = context.getString(R.string.offline_status) + " - " + context.getString(R.string.data_cached),
                duration = SnackbarDuration.Short
            )
            onDismiss()
        }
    }

    SnackbarHost(hostState = snackbarHostState)
}


package com.example.growingtogether.auth

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.gms.auth.api.identity.BeginSignInRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.auth.api.identity.SignInClient
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await

class FirebaseAuthManager(private val context: Context) {

    private val auth = FirebaseAuth.getInstance()
    private val oneTapClient: SignInClient = Identity.getSignInClient(context)

    // Traditional Google Sign-In client as fallback
    private val googleSignInClient: GoogleSignInClient by lazy {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken("212193220653-om0tqhpi1lcp7iufll71hltb1dm5t157.apps.googleusercontent.com")
            .requestEmail()
            .build()

        GoogleSignIn.getClient(context, gso)
    }

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _currentUser = MutableStateFlow<FirebaseUser?>(null)
    val currentUser: StateFlow<FirebaseUser?> = _currentUser.asStateFlow()

    init {
        // Initialize auth state
        _currentUser.value = auth.currentUser
        _authState.value = if (auth.currentUser != null) {
            AuthState.Authenticated(auth.currentUser!!)
        } else {
            AuthState.Unauthenticated
        }

        // Listen for auth state changes
        auth.addAuthStateListener { firebaseAuth ->
            val user = firebaseAuth.currentUser
            _currentUser.value = user
            _authState.value = if (user != null) {
                AuthState.Authenticated(user)
            } else {
                AuthState.Unauthenticated
            }
        }
    }

    // Create comprehensive Google Sign-In request with multiple credential options
    fun createGoogleSignInRequest(): BeginSignInRequest {
        return BeginSignInRequest.builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setServerClientId("212193220653-om0tqhpi1lcp7iufll71hltb1dm5t157.apps.googleusercontent.com")
                    .setFilterByAuthorizedAccounts(false) // Show all accounts
                    .build()
            )
            .setPasswordRequestOptions(
                BeginSignInRequest.PasswordRequestOptions.builder()
                    .setSupported(true)
                    .build()
            )
            .setAutoSelectEnabled(false) // Always show account picker
            .build()
    }

    // Alternative configuration focusing on existing accounts - MODIFIED to show account picker
    fun createAuthorizedAccountsRequest(): BeginSignInRequest {
        return BeginSignInRequest.builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setServerClientId("212193220653-om0tqhpi1lcp7iufll71hltb1dm5t157.apps.googleusercontent.com")
                    .setFilterByAuthorizedAccounts(false) // Changed to false to show all accounts
                    .build()
            )
            .setAutoSelectEnabled(false) // Changed to false to always show picker
            .build()
    }

    // Minimal configuration request
    fun createMinimalSignInRequest(): BeginSignInRequest {
        return BeginSignInRequest.builder()
            .setGoogleIdTokenRequestOptions(
                BeginSignInRequest.GoogleIdTokenRequestOptions.builder()
                    .setSupported(true)
                    .setServerClientId("212193220653-om0tqhpi1lcp7iufll71hltb1dm5t157.apps.googleusercontent.com")
                    .setFilterByAuthorizedAccounts(false) // Always show all accounts
                    .build()
            )
            .setAutoSelectEnabled(false) // Always show account picker
            .build()
    }

    // Start Google Sign-In - try One Tap first, fallback to traditional
    suspend fun beginGoogleSignIn(launcher: ActivityResultLauncher<IntentSenderRequest>): Boolean {
        return try {
            _authState.value = AuthState.Loading

            val result = oneTapClient.beginSignIn(createGoogleSignInRequest()).await()
            val intentSenderRequest = IntentSenderRequest.Builder(result.pendingIntent.intentSender).build()
            launcher.launch(intentSenderRequest)
            true
        } catch (e: Exception) {
            // Log the specific error for debugging
            val errorMessage = when {
                e.message?.contains("16") == true -> {
                    "One Tap unavailable - using traditional sign-in"
                }
                e.message?.contains("SIGN_IN_FAILED") == true -> {
                    "One Tap failed - using traditional sign-in"
                }
                else -> {
                    "One Tap error: ${e.message?.take(30)} - using traditional sign-in"
                }
            }
            _authState.value = AuthState.Error(errorMessage)
            false
        }
    }

    // Ultra-aggressive One Tap sign-in with all possible configurations
    suspend fun beginGoogleSignInEnhanced(launcher: ActivityResultLauncher<IntentSenderRequest>): Boolean {
        return try {
            _authState.value = AuthState.Loading

            // First try: Authorized accounts only (existing signed-in users)
            try {
                val result = oneTapClient.beginSignIn(createAuthorizedAccountsRequest()).await()
                val intentSenderRequest = IntentSenderRequest.Builder(result.pendingIntent.intentSender).build()
                launcher.launch(intentSenderRequest)
                return true
            } catch (firstAttempt: Exception) {
                // Second try: All accounts with password support
                try {
                    val result = oneTapClient.beginSignIn(createGoogleSignInRequest()).await()
                    val intentSenderRequest = IntentSenderRequest.Builder(result.pendingIntent.intentSender).build()
                    launcher.launch(intentSenderRequest)
                    return true
                } catch (secondAttempt: Exception) {
                    // Third try: Minimal configuration
                    try {
                        val result = oneTapClient.beginSignIn(createMinimalSignInRequest()).await()
                        val intentSenderRequest = IntentSenderRequest.Builder(result.pendingIntent.intentSender).build()
                        launcher.launch(intentSenderRequest)
                        return true
                    } catch (thirdAttempt: Exception) {
                        throw thirdAttempt
                    }
                }
            }
        } catch (e: Exception) {
            val errorMessage = "One Tap unavailable (tried 3 configs): ${e.message?.take(30)}"
            _authState.value = AuthState.Error(errorMessage)
            false
        }
    }

    // Handle Google Sign-In result (One Tap)
    suspend fun handleGoogleSignInResult(data: Intent?): Result<FirebaseUser> {
        return try {
            _authState.value = AuthState.Loading

            if (data == null) {
                _authState.value = AuthState.Error("No sign-in data received")
                return Result.failure(Exception("No sign-in data received"))
            }

            val credential = oneTapClient.getSignInCredentialFromIntent(data)
            val idToken = credential.googleIdToken

            if (idToken == null) {
                _authState.value = AuthState.Error("No ID token received")
                return Result.failure(Exception("No ID token received"))
            }

            val firebaseCredential = GoogleAuthProvider.getCredential(idToken, null)
            val authResult = auth.signInWithCredential(firebaseCredential).await()
            val user = authResult.user

            if (user != null) {
                _authState.value = AuthState.Authenticated(user)
                _currentUser.value = user
                Result.success(user)
            } else {
                _authState.value = AuthState.Error("Authentication failed")
                Result.failure(Exception("Authentication failed"))
            }
        } catch (e: Exception) {
            _authState.value = AuthState.Error("One Tap sign-in failed: ${e.message}")
            Result.failure(e)
        }
    }

    // Traditional Google Sign-In method - NOW FORCES ACCOUNT PICKER
    fun getTraditionalSignInIntent(): Intent {
        // Sign out from Google client first to force account picker
        googleSignInClient.signOut()
        return googleSignInClient.signInIntent
    }

    // Handle traditional Google Sign-In result
    suspend fun handleTraditionalSignInResult(data: Intent?): Result<FirebaseUser> {
        return try {
            _authState.value = AuthState.Loading

            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = task.getResult(ApiException::class.java)

            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            val authResult = auth.signInWithCredential(credential).await()
            val user = authResult.user

            if (user != null) {
                _authState.value = AuthState.Authenticated(user)
                _currentUser.value = user
                Result.success(user)
            } else {
                _authState.value = AuthState.Error("Authentication failed")
                Result.failure(Exception("Authentication failed"))
            }
        } catch (e: Exception) {
            _authState.value = AuthState.Error("Traditional sign-in failed: ${e.message}")
            Result.failure(e)
        }
    }

    // Sign out
    suspend fun signOut(): Result<Unit> {
        return try {
            _authState.value = AuthState.Loading

            // Sign out from Firebase
            auth.signOut()

            // Sign out from Google
            oneTapClient.signOut().await()

            _authState.value = AuthState.Unauthenticated
            _currentUser.value = null

            Result.success(Unit)
        } catch (e: Exception) {
            _authState.value = AuthState.Error("Sign-out failed: ${e.message}")
            Result.failure(e)
        }
    }

    // Check if user is signed in
    fun isSignedIn(): Boolean {
        return auth.currentUser != null
    }

    // Get current user ID
    fun getCurrentUserId(): String? {
        return auth.currentUser?.uid
    }

    // Get current user email
    fun getCurrentUserEmail(): String? {
        return auth.currentUser?.email
    }

    // Get current user display name
    fun getCurrentUserDisplayName(): String? {
        return auth.currentUser?.displayName
    }

    // Get current user photo URL
    fun getCurrentUserPhotoUrl(): String? {
        return auth.currentUser?.photoUrl?.toString()
    }

    // Helper function to provide SHA-1 hint
    private fun getCurrentSHA1Hint(): String {
        return "73:F8:19:DA:E1:E2:B3:72:23:D9:BE:32:90:BE:BD:08:1C:58:39:F2"
    }
}

// Auth state sealed class
sealed class AuthState {
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val user: FirebaseUser) : AuthState()
    data class Error(val message: String) : AuthState()
}
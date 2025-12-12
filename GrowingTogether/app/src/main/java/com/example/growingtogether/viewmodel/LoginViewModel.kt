package com.example.growingtogether.viewmodel

import android.content.Context
import android.content.Intent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.api.RetrofitClient
import com.example.growingtogether.auth.AuthState
import com.example.growingtogether.auth.FirebaseAuthManager
import com.example.growingtogether.model.Users
import com.example.growingtogether.utils.SessionManager
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.ResponseBody
import retrofit2.HttpException
import java.io.IOException

// Login (viewmodel/controller)
class LoginViewModel(context: Context) : ViewModel() {

    // Firebase Auth Manager
    private val authManager = FirebaseAuthManager(context)

    // Session Manager for persistent login
    private val sessionManager = SessionManager(context)

    // Expose auth state from Firebase Auth Manager
    val authState: StateFlow<AuthState> = authManager.authState
    val currentUser: StateFlow<FirebaseUser?> = authManager.currentUser

    // Stores the login message from the API (for traditional login)
    private val _loginMessage = MutableStateFlow<String?>(null)
    val loginMessage: StateFlow<String?> = _loginMessage

    // Stores the username of the person who logged in
    var loggedInUsername: String? = null
        private set  // only this ViewModel can change it

    init {
        // Check if user was previously logged in
        if (sessionManager.isLoggedIn()) {
            loggedInUsername = sessionManager.getUsername()
        }
    }

    // Function to log in a user (traditional email/password login)
    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                // Call the API to log in
                val response: ResponseBody =
                    RetrofitClient.instance.loginUser(email, password)

                // Read the API response as a string
                val message = response.string()
                _loginMessage.value = message

                // If login is successful, get the username from the message
                if (message.contains("successfully logged in")) {
                    val parts = message.split(" ")
                    loggedInUsername = if (parts.size >= 2) parts[1] else "User"

                    // Save session data
                    sessionManager.saveUserSession(loggedInUsername ?: "User", email)
                }

            } catch (e: IOException) {
                _loginMessage.value = "Network error: ${e.message}"
            } catch (e: HttpException) {
                _loginMessage.value = "HTTP error: ${e.message}"
            } catch (e: Exception) {
                _loginMessage.value = "Login failed: ${e.message}"
            }
        }
    }

    // Firebase Google SSO Functions

    // Start Google Sign-In process (with fallback)
    fun signInWithGoogle(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        viewModelScope.launch {
            val success = authManager.beginGoogleSignIn(launcher)
            if (!success) {
                // If One Tap fails, we'll use traditional sign-in
                _loginMessage.value = "Switching to traditional Google Sign-In..."
            }
        }
    }

    // Start traditional Google Sign-In as fallback
    fun signInWithGoogleTraditional(launcher: ActivityResultLauncher<Intent>) {
        viewModelScope.launch {
            _loginMessage.value = "Opening Google Sign-In..."
            val signInIntent = authManager.getTraditionalSignInIntent()
            launcher.launch(signInIntent)
        }
    }

    // Enhanced Google Sign-In with multiple One Tap attempts
    fun signInWithGoogleEnhanced(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        viewModelScope.launch {
            val success = authManager.beginGoogleSignInEnhanced(launcher)
            if (!success) {
                // If enhanced One Tap fails, we'll use traditional sign-in
                _loginMessage.value = "No Google accounts found on device - using traditional sign-in..."
            }
        }
    }

    // Handle Google Sign-In result
    fun handleGoogleSignInResult(data: Intent?) {
        viewModelScope.launch {
            val result = authManager.handleGoogleSignInResult(data)
            result.onSuccess { user ->
                // Don't set loggedInUsername yet - wait for username prompt
                _loginMessage.value = "Successfully signed in with Google"
                // Navigation to username prompt will be handled by LoginScreen
            }.onFailure { exception ->
                _loginMessage.value = "Google Sign-In failed: ${exception.message}"
            }
        }
    }

    // Handle traditional Google Sign-In result
    fun handleTraditionalGoogleSignInResult(data: Intent?) {
        viewModelScope.launch {
            val result = authManager.handleTraditionalSignInResult(data)
            result.onSuccess { user ->
                // Don't set loggedInUsername yet - wait for username prompt
                _loginMessage.value = "Successfully signed in with Google"
                // Navigation to username prompt will be handled by LoginScreen
            }.onFailure { exception ->
                _loginMessage.value = "Google Sign-In failed: ${exception.message}"
            }
        }
    }

    // Register SSO user with custom username (called from UsernamePromptScreen)
    fun registerSSOUserWithUsername(
        username: String,
        email: String,
        displayName: String?,
        role: String, // Add role parameter
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // Create a Users object for SSO user with custom username
                val ssoUser = Users(
                    username = username,
                    email = email,
                    password = "", // SSO users don't have passwords
                    relations = role, // Use the selected role instead of hardcoded "family"
                    firstName = displayName?.split(" ")?.firstOrNull() ?: "",
                    lastName = displayName?.split(" ")?.drop(1)?.joinToString(" ") ?: "",
                    weight = null
                )

                // Try to register the user with backend
                try {
                    println("Attempting to register SSO user with backend:")
                    println("Username: '$username'")
                    println("Email: '$email'")
                    println("DisplayName: '$displayName'")
                    println("Role/Relations: '$role'")
                    println("FirstName: '${ssoUser.firstName}'")
                    println("LastName: '${ssoUser.lastName}'")

                    RetrofitClient.instance.registerUser(ssoUser)
                    loggedInUsername = username // Set username after successful registration

                    // Save session data for SSO users
                    sessionManager.saveUserSession(username, email)

                    println("SSO user registered successfully with backend: $username")
                    onSuccess()
                } catch (e: HttpException) {
                    val errorBody = e.response()?.errorBody()?.string()
                    println("HTTP Error Body: $errorBody")
                    when (e.code()) {
                        409 -> onError("Username '$username' is already taken. Please choose a different one.")
                        400 -> onError("Invalid username format. Please try a different username.")
                        else -> onError("Registration failed: ${e.message()}")
                    }
                    println("Failed to register SSO user with backend: ${e.code()} - ${e.message()}")
                } catch (e: Exception) {
                    onError("Registration failed: ${e.message}")
                    println("Error registering SSO user with backend: ${e.message}")
                }
            } catch (e: Exception) {
                onError("Registration failed: ${e.message}")
                println("Error in SSO backend registration: ${e.message}")
            }
        }
    }

    // Check if current user is SSO and needs username setup
    fun getCurrentFirebaseUser(): FirebaseUser? {
        return authManager.currentUser.value
    }

    // Sign out from Firebase
    fun signOut() {
        viewModelScope.launch {
            val result = authManager.signOut()
            result.onSuccess {
                loggedInUsername = null
                _loginMessage.value = "Successfully signed out"
                // Clear session data
                sessionManager.clearSession()
            }.onFailure { exception ->
                _loginMessage.value = "Sign out failed: ${exception.message}"
            }
        }
    }

    // Check if user is signed in
    fun isSignedIn(): Boolean {
        return authManager.isSignedIn()
    }

    // Get current Firebase user info
    fun getCurrentUserId(): String? = authManager.getCurrentUserId()
    fun getCurrentUserEmail(): String? = authManager.getCurrentUserEmail()
    fun getCurrentUserDisplayName(): String? = authManager.getCurrentUserDisplayName()
    fun getCurrentUserPhotoUrl(): String? = authManager.getCurrentUserPhotoUrl()

    // Clear login message
    fun clearLoginMessage() {
        _loginMessage.value = null
    }

    // Clear all cached login data (for logout)
    fun clearAllLoginData() {
        _loginMessage.value = null
        loggedInUsername = null
    }

    // Check if SSO user already exists in backend
    private suspend fun checkSSOUserExists(email: String): Boolean {
        return try {
            // Try to get user info using the existing API
            // We'll use the getAllUsers endpoint and check if email exists
            val allUsers = RetrofitClient.instance.getUsers()
            allUsers.any { it.email.equals(email, ignoreCase = true) }
        } catch (e: Exception) {
            println("Error checking if SSO user exists: ${e.message}")
            false // If we can't check, assume user doesn't exist and show username prompt
        }
    }

    // Enhanced SSO sign-in that checks if user already exists
    fun handleSSOSignInWithExistingUserCheck(
        email: String,
        displayName: String?,
        onUserExists: (String) -> Unit, // Called with username if user already exists
        onNewUser: () -> Unit // Called if user needs to choose username
    ) {
        viewModelScope.launch {
            try {
                println("Checking if SSO user already exists: $email")
                val userExists = checkSSOUserExists(email)

                if (userExists) {
                    // User already exists, find their username
                    try {
                        val allUsers = RetrofitClient.instance.getUsers()
                        val existingUser = allUsers.find { it.email.equals(email, ignoreCase = true) }
                        if (existingUser != null) {
                            loggedInUsername = existingUser.username

                            // Save session data for existing SSO users
                            sessionManager.saveUserSession(existingUser.username, email)

                            println("SSO user already registered with username: ${existingUser.username}")
                            onUserExists(existingUser.username)
                        } else {
                            println("User exists but couldn't find username, showing username prompt")
                            onNewUser()
                        }
                    } catch (e: Exception) {
                        println("Error getting existing user details: ${e.message}")
                        onNewUser()
                    }
                } else {
                    println("SSO user not found in backend, showing username prompt")
                    onNewUser()
                }
            } catch (e: Exception) {
                println("Error in SSO user check: ${e.message}")
                onNewUser() // If anything fails, show username prompt as fallback
            }
        }
    }

    // Function to log out a user
    fun logout() {
        loggedInUsername = null
        _loginMessage.value = null
        // Clear session data
        sessionManager.clearSession()
    }
}
package com.example.growingtogether.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class ChatbotViewModel : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isTyping = MutableStateFlow(false)
    val isTyping: StateFlow<Boolean> = _isTyping.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    // Translation support
    private var userLanguage: String = TranslateLanguage.ENGLISH
    private var translator: Translator? = null
    private var isLanguageSet = false

    // Knowledge base for troubleshooting
    private val troubleshootingKnowledge = mapOf(
        // Account & Login Issues
        "login" to """
            Login Issues - Troubleshooting Steps:
            
            1. Check your credentials: Ensure your email and password are correct
            2. Reset password: Use the 'Forgot Password' option if needed
            3. Internet connection: Verify you have a stable internet connection
            4. Clear app cache: Go to Settings → Apps → Growing Together → Clear Cache
            5. Update the app: Make sure you have the latest version
            
            Still having issues? Try signing in with Google for a faster experience!
        """.trimIndent(),

        "password" to """
            Password Issues:
            
            • Forgot Password: Click 'Forgot Password' on the login screen
            • Reset Password: Go to Settings → Account Info → Change Password
            • Password Requirements: At least 8 characters, include letters and numbers
            • Password not working: Make sure Caps Lock is off and try copying/pasting
            
            For security, we recommend changing your password every 90 days.
        """.trimIndent(),

        "account" to """
            Account Management:
            
            • Update Profile: Settings → Account Info
            • Change Email: Settings → Account Info → Email
            • Profile Picture: Settings → Account Info → Upload Photo
            • Delete Account: Contact support (this action is permanent)
            • Privacy Settings: Settings → Privacy Policy
            
            Your account data is encrypted and secure with Firebase!
        """.trimIndent(),

        // Baby Information Issues
        "baby" to """
            Baby Information Help:
            
            • Add Baby: Go to Dashboard → Add Baby
            • Update Baby Info: Settings → Baby Settings → Update Baby Info
            • Multiple Babies: You can add multiple children to track
            • Baby Photos: Tap on baby card to upload/change photo
            • Growth Tracking: Weekly updates available in Dashboard
            • Milestones: Track developmental milestones in baby overview
            
            All baby data is private and only visible to invited family members!
        """.trimIndent(),

        "tracking" to """
            Tracking Features:
            
            • Growth Charts: Monitor height, weight, and head circumference
            • Feeding Schedule: Track feeding times and amounts
            • Sleep Patterns: Log sleep duration and quality
            • Diaper Changes: Keep count for health monitoring
            • Milestones: Document important developmental achievements
            • Weekly Updates: Get personalized pregnancy/baby updates
            
            Tip: Regular tracking helps identify patterns and share info with pediatrician!
        """.trimIndent(),

        // App Features & Navigation
        "blog" to """
            Blog & Community Features:
            
            • View Blogs: Navigate to Blogs tab to see community posts
            • Create Post: Tap '+' button to share your experience
            • Add Comments: Click on any blog to read and comment
            • My Blogs: Settings → View My Blogs
            • Edit/Delete: Long press on your blog post
            • Privacy: Choose who can see your posts (public/private)
            
            Share tips, ask questions, and connect with other parents!
        """.trimIndent(),

        "navigation" to """
            App Navigation Guide:
            
            Main Tabs:
            • Dashboard: Home screen with quick actions
            • Baby Overview: Detailed baby information and tracking
            • Blogs: Community posts and discussions
            • Settings: Account and app preferences
            
            Quick Actions:
            • Bottom navigation bar for main sections
            • '+' buttons for adding content
            • Back button to return to previous screen
            
            Lost? The Dashboard is always your home base!
        """.trimIndent(),

        // Technical Issues
        "crash" to """
            App Crashing or Freezing:
            
            Immediate Fixes:
            1. Force close the app and restart
            2. Restart your device
            3. Clear app cache: Settings → Apps → Growing Together → Clear Cache
            4. Free up device storage (need at least 500MB free)
            5. Update to latest version from Play Store
            
            Still crashing?
            • Uninstall and reinstall the app (your data is saved in the cloud)
            • Check if your Android OS needs updating
            • Contact support with error details
        """.trimIndent(),

        "slow" to """
            App Running Slow:
            
            Performance Tips:
            • Close other apps running in background
            • Clear app cache regularly
            • Ensure stable internet connection (WiFi recommended)
            • Free up device storage
            • Reduce number of photos in galleries
            
            Network Issues:
            • Switch between WiFi/mobile data
            • Restart router if on WiFi
            • Check if firewall/VPN is blocking connection
            
            The app works best on WiFi with 10+ Mbps speed!
        """.trimIndent(),

        "notification" to """
            Notification Issues:
            
            Enable Notifications:
            1. Device Settings → Apps → Growing Together → Notifications → ON
            2. In-app: Settings → Notifications → Enable
            
            Not receiving reminders:
            • Check Do Not Disturb mode is off
            • Ensure battery optimization isn't limiting the app
            • Verify notification categories are enabled
            
            Notification Types:
            • Baby feeding reminders
            • Milestone alerts
            • Blog comments
            • Weekly updates
        """.trimIndent(),

        // Data & Sync Issues
        "sync" to """
            Data Syncing Issues:
            
            Troubleshooting:
            • Check internet connection
            • Pull down to refresh on main screens
            • Logout and login again
            • Verify Google account is connected
            
            Data Not Saving:
            • Don't force close while saving
            • Check storage permissions
            • Ensure you're logged in
            
            All data syncs automatically with cloud when online!
        """.trimIndent(),

        "backup" to """
            Data Backup & Recovery:
            
            Automatic Backup:
            • All data automatically backed up to Firebase
            • Photos stored in secure cloud storage
            • No manual backup needed
            
            Restore Data:
            • Login with same account on any device
            • Data automatically syncs
            • Photos may take a few moments to download
            
            Lost Data:
            • Check if logged in with correct account
            • Contact support for recovery assistance
            
            Your precious memories are safe with us! 💙
        """.trimIndent(),

        // Privacy & Security
        "privacy" to """
            Privacy & Security:
            
            Your Data is Protected:
            • End-to-end encryption
            • Secure Firebase authentication
            • GDPR compliant
            • No data sold to third parties
            
            Control Your Privacy:
            • Settings → Privacy Policy (read our commitment)
            • Choose who sees your blogs
            • Invite only trusted family members
            • Delete account anytime (Settings → Contact Support)
            
            Security Tips:
            • Use strong, unique password
            • Enable two-factor authentication
            • Don't share login credentials
            • Logout on shared devices
        """.trimIndent(),

        // Language & Themes
        "language" to """
            Language Settings:
            
            Change Language:
            1. Go to Settings
            2. Tap "Languages"
            3. Select your preferred language
            4. App will reload automatically
            
            Available Languages:
            • English
            • Spanish (Español)
            • French (Français)
            • German (Deutsch)
            • And more!
            
            Content is automatically translated using ML Kit!
        """.trimIndent(),

        "theme" to """
            Theme Customization:
            
            Change Theme:
            1. Settings → Themes
            2. Choose from available themes
            3. Preview before applying
            
            Theme Options:
            • Light Mode (default)
            • Dark Mode (battery friendly)
            • Custom color schemes
            • Automatic (matches system)
            
            Personalize your app experience!
        """.trimIndent(),

        // Family & Sharing
        "invite" to """
            Invite Family Members:
            
            How to Invite:
            1. Settings → Invite User
            2. Enter their email address
            3. They'll receive an invitation
            4. Once accepted, they can view baby info
            
            Manage Access:
            • View who has access
            • Revoke access anytime
            • Set permission levels
            
            Family Features:
            • Shared baby updates
            • Collaborative milestone tracking
            • Group photo albums
            
            Growing together as a family! 👨‍👩‍👧‍👦
        """.trimIndent(),

        // General Help
        "help" to """
            General Help:
            
            Common Actions:
            • "login issues" - Fix login problems
            • "add baby" - Learn about baby features
            • "blogs" - Community and posting help
            • "notifications" - Enable and manage alerts
            • "slow app" - Performance troubleshooting
            • "sync" - Fix data syncing issues
            • "privacy" - Security and privacy info
            
            Contact Support:
            • Email: support@growingtogether.com
            • Response time: 24-48 hours
            • Include screenshots for faster help
            
            What can I help you with today?
        """.trimIndent(),

        "contact" to """
            Contact Support:
            
            Email Support:
            📧 support@growingtogether.com
            
            Response Time: 24-48 hours
            
            Before Contacting:
            • Try troubleshooting steps above
            • Note error messages
            • Take screenshots if applicable
            • Include device model and Android version
            
            What to Include:
            • Your username/email
            • Description of the issue
            • Steps to reproduce the problem
            • What you've already tried
            
            We're here to help! 💚
        """.trimIndent()
    )

    init {
        // Welcome message (will be translated when language is set)
        _messages.value = listOf(
            ChatMessage(
                text = """
                    👋 Welcome to Growing Together Support!
                    
                    I'm here to help you with common issues and questions.
                    
                    Quick Help Topics:
                    • Login & Account Issues
                    • Baby Information & Tracking
                    • App Features & Navigation
                    • Technical Problems
                    • Privacy & Security
                    
                    Just type your question or choose a topic like:
                    "login help", "add baby", "app is slow", "notifications", etc.
                    
                    How can I assist you today?
                """.trimIndent(),
                isUser = false
            )
        )
    }

    // Convert app language code to ML Kit language code
    private fun convertToMLKitLanguage(appLanguageCode: String): String {
        return when (appLanguageCode) {
            "en" -> TranslateLanguage.ENGLISH
            "af" -> TranslateLanguage.AFRIKAANS
            "es" -> TranslateLanguage.SPANISH
            "fr" -> TranslateLanguage.FRENCH
            "de" -> TranslateLanguage.GERMAN
            "pt" -> TranslateLanguage.PORTUGUESE
            "nl" -> TranslateLanguage.DUTCH
            "it" -> TranslateLanguage.ITALIAN
            "ru" -> TranslateLanguage.RUSSIAN
            else -> TranslateLanguage.ENGLISH
        }
    }

    fun setAppLanguage(languageCode: String) {
        if (isLanguageSet) return // Only set once
        isLanguageSet = true

        val mlKitLanguage = convertToMLKitLanguage(languageCode)

        if (mlKitLanguage != TranslateLanguage.ENGLISH) {
            userLanguage = mlKitLanguage
            _isTranslating.value = true

            viewModelScope.launch {
                try {
                    // Initialize translator
                    val options = TranslatorOptions.Builder()
                        .setSourceLanguage(TranslateLanguage.ENGLISH)
                        .setTargetLanguage(mlKitLanguage)
                        .build()
                    translator = Translation.getClient(options)

                    // Download model and translate welcome message
                    translator?.downloadModelIfNeeded()?.await()

                    // Translate welcome message
                    val welcomeMessage = _messages.value.firstOrNull()
                    if (welcomeMessage != null && !welcomeMessage.isUser) {
                        val translatedText = translator?.translate(welcomeMessage.text)?.await() ?: welcomeMessage.text
                        _messages.value = listOf(
                            ChatMessage(text = translatedText, isUser = false)
                        )
                    }
                } catch (e: Exception) {
                    Log.e("ChatbotViewModel", "Failed to set app language", e)
                } finally {
                    _isTranslating.value = false
                }
            }
        }
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return

        // Add user message
        _messages.value = _messages.value + ChatMessage(userMessage, isUser = true)

        // Simulate typing
        _isTyping.value = true

        // Generate response after a short delay (simulate thinking)
        viewModelScope.launch {
            delay(800)

            // Detect user's language from their first message (only if not already set from app settings)
            if (!isLanguageSet && _messages.value.size == 2) { // First user message
                detectAndSetLanguage(userMessage)
            }

            val response = generateResponse(userMessage)

            // Translate response if user is not using English
            val translatedResponse = if (userLanguage != TranslateLanguage.ENGLISH) {
                translateText(response, TranslateLanguage.ENGLISH, userLanguage)
            } else {
                response
            }

            _messages.value = _messages.value + ChatMessage(translatedResponse, isUser = false)
            _isTyping.value = false
        }
    }

    private suspend fun detectAndSetLanguage(text: String) {
        try {
            val languageIdentifier = com.google.mlkit.nl.languageid.LanguageIdentification.getClient()
            val detectedLanguage = languageIdentifier.identifyLanguage(text).await()

            if (detectedLanguage != "und") { // "und" means undetermined
                userLanguage = detectedLanguage
                Log.d("ChatbotViewModel", "Detected user language: $detectedLanguage")

                // Initialize translator for this language
                val options = TranslatorOptions.Builder()
                    .setSourceLanguage(TranslateLanguage.ENGLISH)
                    .setTargetLanguage(detectedLanguage)
                    .build()
                translator = Translation.getClient(options)
                translator?.downloadModelIfNeeded()?.await()
            }
        } catch (e: Exception) {
            Log.e("ChatbotViewModel", "Language detection failed", e)
            // Default to English if detection fails
            userLanguage = TranslateLanguage.ENGLISH
        }
    }

    private suspend fun translateText(text: String, sourceLanguage: String, targetLanguage: String): String {
        return try {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceLanguage)
                .setTargetLanguage(targetLanguage)
                .build()
            val tempTranslator = Translation.getClient(options)

            // Download model if needed
            tempTranslator.downloadModelIfNeeded().await()

            // Split by lines to preserve bullet points and formatting
            val lines = text.split("\n")
            val translatedLines = mutableListOf<String>()

            for (line in lines) {
                if (line.isNotBlank()) {
                    val translatedLine = tempTranslator.translate(line.trim()).await()
                    translatedLines.add(translatedLine)
                } else {
                    // Preserve empty lines for paragraph spacing
                    translatedLines.add("")
                }
            }

            val translatedText = translatedLines.joinToString("\n")
            tempTranslator.close()

            translatedText
        } catch (e: Exception) {
            Log.e("ChatbotViewModel", "Translation failed", e)
            // Return original text if translation fails
            text
        }
    }

    private fun generateResponse(message: String): String {
        val lowerMessage = message.lowercase()

        // Search for matching keywords in the knowledge base
        val matchedResponses = troubleshootingKnowledge.entries
            .filter { (key, _) -> lowerMessage.contains(key) }
            .map { it.value }

        return when {
            matchedResponses.isNotEmpty() -> matchedResponses.first()

            lowerMessage.contains("thank") -> """
                You're welcome! 😊
                
                Is there anything else I can help you with?
                
                If you need further assistance, don't hesitate to contact support at support@growingtogether.com
            """.trimIndent()

            lowerMessage.contains("hi") || lowerMessage.contains("hello") -> """
                Hello! 👋 How can I assist you today?
                
                I can help with:
                • Login & account issues
                • Baby tracking features
                • App navigation
                • Technical problems
                • Privacy & security questions
                
                What would you like to know?
            """.trimIndent()

            else -> """
                I'm not sure I understand that question. Let me help you!
                
                Common Topics I Can Help With:
                
                Account & Login:
                Type: "login", "password", or "account"
                
                Baby Features:
                Type: "baby", "tracking", or "milestones"
                
                App Features:
                Type: "blog", "navigation", or "invite"
                
                Technical Issues:
                Type: "crash", "slow", "sync", or "notification"
                
                Privacy & Settings:
                Type: "privacy", "theme", or "language"
                
                Still Need Help?
                Type: "contact" for support information
                
                Please try rephrasing your question or pick a topic above!
            """.trimIndent()
        }
    }

    fun clearChat() {
        _messages.value = listOf(
            ChatMessage(
                text = "Chat cleared! How can I help you?",
                isUser = false
            )
        )
    }

    override fun onCleared() {
        super.onCleared()
        translator?.close()
    }
}


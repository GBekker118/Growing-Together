package com.example.growingtogether.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.growingtogether.pages.FAQItem
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FAQViewModel : ViewModel() {

    private val _faqs = MutableStateFlow<List<FAQItem>>(emptyList())
    val faqs: StateFlow<List<FAQItem>> = _faqs.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private var userLanguage: String = TranslateLanguage.ENGLISH
    private var translator: Translator? = null

    // Original FAQs in English
    private val originalFaqs = listOf(
        FAQItem(
            question = "How do I create an account?",
            answer = "To create an account, open the app and click 'Register' on the login screen. Enter your email, username, and password, then click 'Create Account'. You can also sign up quickly using your Google account."
        ),
        FAQItem(
            question = "How do I add my baby's information?",
            answer = "Go to the Dashboard and tap the 'Add Baby' button. Fill in your baby's name, date of birth, gender, and other details. You can also upload a photo. Once saved, your baby's profile will appear on the Dashboard."
        ),
        FAQItem(
            question = "Can I track multiple babies?",
            answer = "Yes! Growing Together allows you to add and track multiple children. Simply go to the Dashboard and add each baby separately. You can switch between babies to view their individual information and milestones."
        ),
        FAQItem(
            question = "How do I invite family members to view my baby's information?",
            answer = "Go to Settings → Invite User. Enter the email address of the family member you want to invite. They'll receive an invitation to join and view your baby's information. You can manage access and revoke invitations anytime."
        ),
        FAQItem(
            question = "What tracking features are available?",
            answer = "Growing Together offers comprehensive tracking including: growth charts (height, weight, head circumference), feeding schedules, sleep patterns, diaper changes, milestones, kick counter for pregnancy, contraction tracker, and weekly pregnancy/baby updates."
        ),
        FAQItem(
            question = "How do I use the blog feature?",
            answer = "Navigate to the Blogs tab to see community posts from other parents. Tap the '+' button to create your own post and share your experiences. You can read, comment on, and like other posts. Access your own blogs through Settings → View My Blogs."
        ),
        FAQItem(
            question = "How do I change the app language?",
            answer = "Go to Settings → Languages. Select your preferred language from the available options (English, Afrikaans, Spanish, French, German, etc.). The app will automatically reload with your selected language."
        ),
        FAQItem(
            question = "Can I change the app theme?",
            answer = "Yes! Go to Settings → Themes to customize your app appearance. Choose from Light Mode, Dark Mode, custom color schemes, or set it to Automatic to match your device's system settings."
        ),
        FAQItem(
            question = "How do I reset my password?",
            answer = "On the login screen, click 'Forgot Password'. Enter your registered email address and follow the instructions sent to your email to reset your password. You can also change your password from Settings → Account Info → Change Password when logged in."
        ),
        FAQItem(
            question = "Is my data secure and private?",
            answer = "Absolutely! All your data is encrypted and securely stored using Firebase authentication. We are GDPR compliant and never sell your data to third parties. You control who sees your information through privacy settings and family invitations."
        ),
        FAQItem(
            question = "How do I use the kick counter?",
            answer = "The kick counter helps you track your baby's movements during pregnancy. Access it from the Dashboard. Tap the button each time you feel a kick. The app will record the time and count. Regular tracking helps monitor your baby's activity patterns."
        ),
        FAQItem(
            question = "What is the contraction tracker?",
            answer = "The contraction tracker helps you time contractions during labor. When a contraction starts, tap 'Start'. When it ends, tap 'Stop'. The app tracks duration, frequency, and intervals between contractions, helping you know when to go to the hospital."
        ),
        FAQItem(
            question = "How do weekly updates work?",
            answer = "Growing Together provides personalized weekly updates for pregnancy and baby development. Access them from the Dashboard. Updates include information about your baby's development, size comparisons, tips for parents, and what to expect each week."
        ),
        FAQItem(
            question = "Can I use the app offline?",
            answer = "Some features work offline, but internet connection is required for syncing data, uploading photos, accessing blogs, and downloading translation models. Your data automatically syncs when you reconnect to the internet."
        ),
        FAQItem(
            question = "How do I delete my account?",
            answer = "To delete your account permanently, go to Settings → Contact Support and request account deletion. Note that this action is permanent and will remove all your data including baby information, photos, and blog posts."
        ),
        FAQItem(
            question = "What should I do if the app crashes?",
            answer = "Try these steps: 1) Force close and restart the app, 2) Restart your device, 3) Clear app cache in device settings, 4) Ensure you have at least 500MB free storage, 5) Update to the latest version. If issues persist, contact support at support@growingtogether.com"
        ),
        FAQItem(
            question = "How do I enable notifications?",
            answer = "Go to your device Settings → Apps → Growing Together → Notifications and turn them ON. You can also manage notification preferences within the app under Settings → Notifications. Enable reminders for feeding, milestones, and weekly updates."
        ),
        FAQItem(
            question = "Can I export or backup my data?",
            answer = "All your data is automatically backed up to Firebase cloud storage. You can access your data from any device by logging in with the same account. Photos and information sync automatically when you're online."
        ),
        FAQItem(
            question = "What if I have twins or multiples?",
            answer = "You can add each baby as a separate profile. Track their individual growth, milestones, and information separately. The app supports tracking multiple babies simultaneously."
        ),
        FAQItem(
            question = "How do I contact customer support?",
            answer = "You can reach our support team at support@growingtogether.com. Include your username, device model, and a description of your issue. We typically respond within 24-48 hours. For immediate help, try the Support Assistant chatbot in Settings → Contact Support."
        )
    )

    init {
        // Initialize with English FAQs
        _faqs.value = originalFaqs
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
            else -> TranslateLanguage.ENGLISH
        }
    }

    fun setAppLanguage(languageCode: String) {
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

                    // Download model first
                    translator?.downloadModelIfNeeded()?.await()

                    // Translate all FAQs using the same translator instance
                    val translatedFaqs = originalFaqs.map { faq ->
                        FAQItem(
                            question = translator?.translate(faq.question)?.await() ?: faq.question,
                            answer = translator?.translate(faq.answer)?.await() ?: faq.answer
                        )
                    }
                    _faqs.value = translatedFaqs
                } catch (e: Exception) {
                    Log.e("FAQViewModel", "Failed to translate FAQs", e)
                    // Keep English version if translation fails
                    _faqs.value = originalFaqs
                } finally {
                    _isTranslating.value = false
                }
            }
        } else {
            _faqs.value = originalFaqs
        }
    }


    override fun onCleared() {
        super.onCleared()
        translator?.close()
    }
}


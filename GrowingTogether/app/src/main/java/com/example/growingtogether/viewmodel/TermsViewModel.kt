package com.example.growingtogether.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class TermsViewModel : ViewModel() {

    private val _termsText = MutableStateFlow("")
    val termsText: StateFlow<String> = _termsText.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private var translator: Translator? = null

    private val originalTermsText = """
TERMS AND CONDITIONS

Last Updated: November 1, 2025

1. ACCEPTANCE OF TERMS

By accessing and using the Growing Together mobile application ("App"), you agree to be bound by these Terms and Conditions. If you do not agree to these terms, please do not use the App.

2. DESCRIPTION OF SERVICE

Growing Together is a comprehensive baby tracking and pregnancy companion application that provides:
• Baby growth and milestone tracking
• Pregnancy weekly updates
• Community blog and discussion features
• Feeding, sleep, and diaper tracking
• Kick counter and contraction timer
• Family sharing capabilities
• Multi-language support

3. USER ACCOUNTS

3.1 Registration
You must create an account to use the App. You agree to:
• Provide accurate, current information
• Maintain the security of your password
• Update your information promptly if it changes
• Accept responsibility for all activities under your account

3.2 Account Security
You are responsible for maintaining the confidentiality of your account credentials. Notify us immediately of any unauthorized use of your account.

3.3 Age Requirement
You must be at least 13 years old to use this App. Users under 18 should use the App with parental consent.

4. USER CONTENT

4.1 Your Content
You retain ownership of all content you create, post, or share through the App, including:
• Baby information and photos
• Blog posts and comments
• Personal data and tracking information

4.2 License Grant
By posting content, you grant Growing Together a non-exclusive, worldwide, royalty-free license to use, display, and distribute your content solely for the purpose of providing the App services.

4.3 Content Guidelines
You agree not to post content that:
• Violates any laws or regulations
• Infringes on intellectual property rights
• Contains hateful, threatening, or harassing material
• Contains explicit or inappropriate content
• Promotes violence or illegal activities
• Contains spam or commercial solicitations

5. PROHIBITED USES

You may not:
• Use the App for any unlawful purpose
• Attempt to gain unauthorized access to our systems
• Interfere with or disrupt the App's functionality
• Collect user information without permission
• Impersonate others or misrepresent your identity
• Upload viruses or malicious code
• Use automated systems to access the App

6. PRIVACY AND DATA PROTECTION

6.1 Data Collection
We collect and process personal information as described in our Privacy Policy. By using the App, you consent to such processing.

6.2 GDPR Compliance
For European users, we comply with the General Data Protection Regulation (GDPR). You have rights to access, correct, delete, and export your data.

6.3 Data Security
We implement industry-standard security measures to protect your data, including encryption and secure cloud storage via Firebase.

7. INTELLECTUAL PROPERTY

7.1 App Ownership
The App, including all content, features, and functionality, is owned by Growing Together and protected by copyright, trademark, and other intellectual property laws.

7.2 Trademarks
"Growing Together" and associated logos are trademarks. You may not use our trademarks without prior written permission.

8. THIRD-PARTY SERVICES

The App integrates with third-party services including:
• Firebase (Authentication and Database)
• Google Sign-In
• ML Kit Translation
• Cloud Storage Services

Your use of these services is subject to their respective terms and conditions.

9. DISCLAIMER OF WARRANTIES

THE APP IS PROVIDED "AS IS" WITHOUT WARRANTIES OF ANY KIND, EXPRESS OR IMPLIED. WE DO NOT WARRANT THAT:
• The App will be uninterrupted or error-free
• Defects will be corrected
• The App is free of viruses or harmful components
• Results from using the App will be accurate or reliable

10. LIMITATION OF LIABILITY

TO THE MAXIMUM EXTENT PERMITTED BY LAW, GROWING TOGETHER SHALL NOT BE LIABLE FOR:
• Indirect, incidental, or consequential damages
• Loss of profits, data, or business opportunities
• Personal injury or property damage
• Any damages exceeding the amount paid by you (if any) to use the App

11. MEDICAL DISCLAIMER

The App is for informational and tracking purposes only. It does not provide medical advice, diagnosis, or treatment. Always consult qualified healthcare professionals for medical decisions. Do not disregard professional medical advice based on information from this App.

12. USER RESPONSIBILITY

You acknowledge that:
• You are responsible for monitoring your own health and your baby's health
• The App's tracking features are tools, not medical devices
• You should always consult healthcare providers for medical concerns
• Emergency situations require immediate medical attention

13. MODIFICATIONS TO SERVICE

We reserve the right to:
• Modify or discontinue the App at any time
• Change features or functionality
• Update these Terms and Conditions
• Suspend or terminate accounts for violations

We will notify users of material changes when reasonably possible.

14. TERMINATION

14.1 By You
You may delete your account at any time through the App settings or by contacting support.

14.2 By Us
We may suspend or terminate your account if:
• You violate these Terms and Conditions
• You engage in fraudulent or illegal activity
• We are required to do so by law
• The App is discontinued

14.3 Effect of Termination
Upon termination, your right to use the App ceases. We may delete your data according to our data retention policies.

15. COMMUNITY GUIDELINES

When using blog and community features:
• Be respectful and supportive
• Share experiences constructively
• Protect privacy (yours and others')
• Report inappropriate content
• Do not engage in bullying or harassment

16. INDEMNIFICATION

You agree to indemnify and hold harmless Growing Together from any claims, damages, or expenses arising from:
• Your use of the App
• Your violation of these Terms
• Your violation of any rights of others
• Content you post or share

17. DISPUTE RESOLUTION

17.1 Informal Resolution
Before filing a claim, contact us to resolve the dispute informally.

17.2 Governing Law
These Terms are governed by the laws of South Africa, without regard to conflict of law provisions.

17.3 Arbitration
Disputes will be resolved through binding arbitration, except where prohibited by law.

18. CHILDREN'S PRIVACY

While the App is designed for parents and caregivers, we do not knowingly collect personal information from children under 13 without parental consent.

19. INTERNATIONAL USERS

The App is operated from South Africa. If you access the App from other locations, you are responsible for compliance with local laws.

20. SEVERABILITY

If any provision of these Terms is found unenforceable, the remaining provisions will continue in full force and effect.

21. ENTIRE AGREEMENT

These Terms, along with our Privacy Policy, constitute the entire agreement between you and Growing Together regarding the App.

22. CONTACT INFORMATION

For questions about these Terms and Conditions:
Email: support@growingtogether.com
Response Time: 24-48 hours

23. ACKNOWLEDGMENT

BY USING THE APP, YOU ACKNOWLEDGE THAT YOU HAVE READ, UNDERSTOOD, AND AGREE TO BE BOUND BY THESE TERMS AND CONDITIONS.
    """.trimIndent()

    init {
        _termsText.value = originalTermsText
    }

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
            _isTranslating.value = true

            viewModelScope.launch {
                try {
                    val options = TranslatorOptions.Builder()
                        .setSourceLanguage(TranslateLanguage.ENGLISH)
                        .setTargetLanguage(mlKitLanguage)
                        .build()
                    translator = Translation.getClient(options)

                    translator?.downloadModelIfNeeded()?.await()

                    // Split text by paragraphs to preserve formatting
                    val paragraphs = originalTermsText.split("\n\n")
                    val translatedParagraphs = mutableListOf<String>()

                    for (paragraph in paragraphs) {
                        if (paragraph.isNotBlank()) {
                            // If paragraph is still too long (>4000 chars), split by lines
                            if (paragraph.length > 4000) {
                                val lines = paragraph.split("\n")
                                val translatedLines = mutableListOf<String>()
                                for (line in lines) {
                                    if (line.isNotBlank()) {
                                        val translatedLine = translator?.translate(line)?.await() ?: line
                                        translatedLines.add(translatedLine)
                                    } else {
                                        translatedLines.add("")
                                    }
                                }
                                translatedParagraphs.add(translatedLines.joinToString("\n"))
                            } else {
                                val translatedParagraph = translator?.translate(paragraph)?.await() ?: paragraph
                                translatedParagraphs.add(translatedParagraph)
                            }
                        } else {
                            translatedParagraphs.add("")
                        }
                    }

                    _termsText.value = translatedParagraphs.joinToString("\n\n")
                } catch (e: Exception) {
                    Log.e("TermsViewModel", "Failed to translate terms", e)
                    _termsText.value = originalTermsText
                } finally {
                    _isTranslating.value = false
                }
            }
        } else {
            _termsText.value = originalTermsText
        }
    }

    override fun onCleared() {
        super.onCleared()
        translator?.close()
    }
}


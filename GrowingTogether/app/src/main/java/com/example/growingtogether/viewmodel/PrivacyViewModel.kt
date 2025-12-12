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

class PrivacyViewModel : ViewModel() {

    private val _privacyText = MutableStateFlow("")
    val privacyText: StateFlow<String> = _privacyText.asStateFlow()

    private val _isTranslating = MutableStateFlow(false)
    val isTranslating: StateFlow<Boolean> = _isTranslating.asStateFlow()

    private var translator: Translator? = null

    private val originalPrivacyText = """
PRIVACY POLICY

Last Updated: November 1, 2025

Growing Together ("we," "our," or "us") is committed to protecting your privacy. This Privacy Policy explains how we collect, use, disclose, and safeguard your information when you use our mobile application.

1. INFORMATION WE COLLECT

1.1 Personal Information
We collect information that you provide directly to us:
• Name and email address
• Username and password
• Profile photo
• Baby information (name, date of birth, gender, photos)
• Pregnancy and health tracking data
• Blog posts and comments
• Family member email addresses (for invitations)

1.2 Automatically Collected Information
• Device information (model, OS version)
• App usage data and analytics
• IP address and location data
• Crash reports and error logs
• Language preferences

1.3 Information from Third Parties
• Google account information (if using Google Sign-In)
• Profile data from authentication providers

2. HOW WE USE YOUR INFORMATION

We use your information to:
• Provide and maintain the App services
• Create and manage your account
• Track baby growth and milestones
• Provide pregnancy updates and information
• Enable family sharing features
• Send notifications and reminders
• Improve app functionality and user experience
• Respond to your support requests
• Ensure security and prevent fraud
• Comply with legal obligations
• Translate content to your preferred language

3. DATA STORAGE AND SECURITY

3.1 Cloud Storage
Your data is securely stored using Firebase Cloud Services:
• Firebase Authentication for account security
• Firebase Realtime Database for data storage
• Firebase Cloud Storage for photos and media
• Industry-standard encryption (AES-256)

3.2 Security Measures
We implement security safeguards including:
• End-to-end encryption for sensitive data
• Secure HTTPS connections
• Regular security audits
• Access controls and authentication
• Automatic backups

3.3 Data Retention
• Active accounts: Data retained while account is active
• Deleted accounts: Data permanently deleted within 30 days
• Backup copies: Removed within 90 days
• Legal requirements: Data retained as required by law

4. INFORMATION SHARING AND DISCLOSURE

4.1 With Your Consent
We share information with:
• Family members you explicitly invite
• Users you choose to share blog posts with
• Third-party services you authorize

4.2 Service Providers
We share data with trusted third parties who assist us:
• Firebase (Google) - Cloud hosting and authentication
• ML Kit - Language translation services
• Analytics providers - App improvement
• Customer support tools - Support services

4.3 Legal Requirements
We may disclose information if required to:
• Comply with legal obligations
• Protect our rights and property
• Prevent fraud or security issues
• Respond to lawful requests from authorities

4.4 Business Transfers
In the event of a merger, acquisition, or sale, your information may be transferred with proper notice.

4.5 We Do Not Sell Your Data
We never sell your personal information to third parties for marketing purposes.

5. YOUR RIGHTS AND CHOICES

5.1 Access and Control
You have the right to:
• Access your personal information
• Update or correct your data
• Delete your account and data
• Export your data (data portability)
• Restrict processing of your data
• Object to data processing

5.2 Communication Preferences
You can control:
• Push notification settings
• Email communication preferences
• Blog visibility (public/private)
• Family sharing permissions

5.3 Exercising Your Rights
To exercise your rights, contact us at support@growingtogether.com

6. GDPR COMPLIANCE (European Users)

For users in the European Economic Area (EEA):

6.1 Legal Basis for Processing
We process your data based on:
• Your consent
• Contract performance
• Legal obligations
• Legitimate interests

6.2 Your GDPR Rights
• Right to access
• Right to rectification
• Right to erasure ("right to be forgotten")
• Right to restrict processing
• Right to data portability
• Right to object
• Right to withdraw consent

6.3 Data Protection Officer
Contact our Data Protection Officer: dpo@growingtogether.com

7. CHILDREN'S PRIVACY

7.1 Age Restrictions
The App is intended for adults (18+) or minors with parental consent. We do not knowingly collect information from children under 13.

7.2 Parental Controls
Parents can:
• Manage their children's data
• Request deletion of children's information
• Control family sharing settings

7.3 Baby Information
Information about babies and children is controlled by parent/guardian accounts and subject to the same protections as adult user data.

8. INTERNATIONAL DATA TRANSFERS

8.1 Global Services
Your data may be transferred to and processed in countries other than your own, including South Africa and countries where Firebase operates.

8.2 Data Protection Standards
We ensure appropriate safeguards are in place when transferring data internationally, complying with GDPR and other privacy regulations.

9. COOKIES AND TRACKING

9.1 What We Use
• Session cookies for authentication
• Analytics cookies for app improvement
• Preference cookies for language and settings

9.2 Third-Party Tracking
Google Analytics and Firebase Analytics may use cookies and tracking technologies. You can opt out through device settings.

10. THIRD-PARTY LINKS AND SERVICES

The App may contain links to third-party websites or services. We are not responsible for their privacy practices. Please review their privacy policies.

11. CALIFORNIA PRIVACY RIGHTS (CCPA)

For California residents:

11.1 Rights Under CCPA
• Right to know what information is collected
• Right to delete personal information
• Right to opt-out of sale (we don't sell data)
• Right to non-discrimination

11.2 Verification
We verify your identity before fulfilling requests to protect your privacy.

12. DATA BREACH NOTIFICATION

In the event of a data breach affecting your personal information:
• We will notify you within 72 hours
• We will inform relevant authorities
• We will provide details and remediation steps
• We will take immediate action to secure data

13. CHANGES TO THIS PRIVACY POLICY

13.1 Updates
We may update this Privacy Policy periodically. Changes will be posted in the App with the "Last Updated" date.

13.2 Material Changes
For significant changes, we will:
• Send email notification
• Display prominent in-app notice
• Request renewed consent where required

13.3 Continued Use
Continued use of the App after changes constitutes acceptance of the updated Privacy Policy.

14. YOUR CONSENT

By using the App, you consent to:
• Collection and use of information as described
• Transfer of data to service providers
• Processing of data for stated purposes
• Receiving communications from us

You can withdraw consent at any time by deleting your account.

15. DO NOT TRACK SIGNALS

We currently do not respond to Do Not Track (DNT) browser signals but respect your privacy settings and choices.

16. DATA ACCURACY

We rely on you to ensure accuracy of your information. Please update your profile if information changes.

17. AUTOMATED DECISION MAKING

We do not use automated decision-making or profiling that produces legal or significant effects.

18. SPECIAL CATEGORIES OF DATA

Health-related information (pregnancy tracking, baby health data) is treated as sensitive and given additional protection.

19. CONTACT INFORMATION

For privacy-related questions or concerns:

Email: privacy@growingtogether.com
Support: support@growingtogether.com
Data Protection Officer: dpo@growingtogether.com

Response Time: 24-48 hours

20. COMPLAINTS AND DISPUTES

20.1 Internal Resolution
Contact us first to resolve privacy concerns.

20.2 Regulatory Authorities
EU users can file complaints with their local Data Protection Authority.

20.3 South African Users
Contact the Information Regulator of South Africa for privacy complaints.

21. TRANSPARENCY COMMITMENT

We are committed to transparency about our data practices. This Privacy Policy is designed to help you understand:
• What information we collect
• Why we collect it
• How we use and protect it
• Your rights and choices

22. ACKNOWLEDGMENT

BY USING THE GROWING TOGETHER APP, YOU ACKNOWLEDGE THAT YOU HAVE READ AND UNDERSTOOD THIS PRIVACY POLICY AND AGREE TO ITS TERMS.

Thank you for trusting Growing Together with your information. We take your privacy seriously and are committed to protecting your data.
    """.trimIndent()

    init {
        _privacyText.value = originalPrivacyText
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
                    val paragraphs = originalPrivacyText.split("\n\n")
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

                    _privacyText.value = translatedParagraphs.joinToString("\n\n")
                } catch (e: Exception) {
                    Log.e("PrivacyViewModel", "Failed to translate privacy policy", e)
                    _privacyText.value = originalPrivacyText
                } finally {
                    _isTranslating.value = false
                }
            }
        } else {
            _privacyText.value = originalPrivacyText
        }
    }

    override fun onCleared() {
        super.onCleared()
        translator?.close()
    }
}


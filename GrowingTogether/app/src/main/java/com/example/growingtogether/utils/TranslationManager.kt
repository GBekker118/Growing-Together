package com.example.growingtogether.utils

import android.content.Context
import android.util.Log
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.Translator
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.tasks.await

class TranslationManager(private val context: Context) {

    private var currentTranslator: Translator? = null

    companion object {
        private const val TAG = "TranslationManager"
    }

    /**
     * Get the current app language from locale
     */
    private fun getCurrentLanguageCode(): String {
        val langCode = context.resources.configuration.locales[0].language
        val result = when (langCode) {
            "af" -> TranslateLanguage.AFRIKAANS
            "ru" -> TranslateLanguage.RUSSIAN
            else -> TranslateLanguage.ENGLISH
        }
        Log.d(TAG, "Current locale language: $langCode -> ML Kit code: $result")
        return result
    }

    /**
     * Translate text to the current app language
     * @param text The text to translate
     * @param sourceLanguage The source language code (auto-detect if null)
     * @return Translated text or original text if translation fails
     */
    suspend fun translateText(
        text: String,
        sourceLanguage: String? = null
    ): Result<String> {
        return try {
            val targetLanguage = getCurrentLanguageCode()
            Log.d(TAG, "Target language: $targetLanguage")

            // Detect source language if not provided
            val detectedSource = sourceLanguage ?: detectLanguage(text)
            Log.d(TAG, "Source language: $detectedSource")

            // If source and target are the same, return original text
            if (detectedSource == targetLanguage) {
                Log.d(TAG, "Source and target are the same, returning original text")
                return Result.success(text)
            }

            // Create translator
            Log.d(TAG, "Creating translator: $detectedSource -> $targetLanguage")
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(detectedSource)
                .setTargetLanguage(targetLanguage)
                .build()

            val translator = Translation.getClient(options)
            currentTranslator = translator

            // Download model if needed
            Log.d(TAG, "Checking/downloading translation model...")
            val conditions = DownloadConditions.Builder()
                .build()

            try {
                translator.downloadModelIfNeeded(conditions).await()
                Log.d(TAG, "Model download check complete")
            } catch (e: Exception) {
                Log.e(TAG, "Model download failed", e)
                return Result.failure(Exception("Failed to download translation model. Please check your internet connection and try again.", e))
            }

            // Translate
            Log.d(TAG, "Translating text...")
            val translatedText = translator.translate(text).await()
            Log.d(TAG, "Translation successful")

            Result.success(translatedText)
        } catch (e: Exception) {
            Log.e(TAG, "Translation failed", e)
            // Return detailed error message
            Result.failure(Exception("Translation error: ${e.message}", e))
        }
    }

    /**
     * Detect the language of the given text
     * Returns English as default if detection fails
     */
    private fun detectLanguage(text: String): String {
        // Simple heuristic: check for common words
        val result = when {
            text.contains(Regex("[а-яА-ЯёЁ]")) -> TranslateLanguage.RUSSIAN
            text.contains(Regex("\\b(die|en|van|jou|is)\\b", RegexOption.IGNORE_CASE)) -> TranslateLanguage.AFRIKAANS
            else -> TranslateLanguage.ENGLISH
        }
        Log.d(TAG, "Detected language: $result")
        return result
    }

    /**
     * Check if translation models are downloaded
     */
    suspend fun isModelDownloaded(sourceLanguage: String, targetLanguage: String): Boolean {
        return try {
            val options = TranslatorOptions.Builder()
                .setSourceLanguage(sourceLanguage)
                .setTargetLanguage(targetLanguage)
                .build()

            val translator = Translation.getClient(options)
            // This will return true if model is already downloaded
            translator.downloadModelIfNeeded().await()
            true
        } catch (e: Exception) {
            Log.e(TAG, "Model check failed: ${e.message}")
            false
        }
    }

    /**
     * Pre-download all translation models for offline use
     * Call this when the app has internet connection
     */
    suspend fun downloadAllModels(onProgress: (String) -> Unit = {}): Result<Boolean> {
        return try {
            val languages = listOf(
                TranslateLanguage.ENGLISH,
                TranslateLanguage.AFRIKAANS,
                TranslateLanguage.RUSSIAN
            )

            val conditions = DownloadConditions.Builder()
                .requireWifi() // Only download on WiFi to save data
                .build()

            // Download models for all language pairs
            var totalDownloaded = 0
            for (source in languages) {
                for (target in languages) {
                    if (source != target) {
                        onProgress("Downloading $source -> $target model...")
                        val options = TranslatorOptions.Builder()
                            .setSourceLanguage(source)
                            .setTargetLanguage(target)
                            .build()

                        val translator = Translation.getClient(options)
                        translator.downloadModelIfNeeded(conditions).await()
                        totalDownloaded++
                        Log.d(TAG, "Downloaded model: $source -> $target")
                    }
                }
            }

            Log.d(TAG, "All $totalDownloaded translation models downloaded successfully")
            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to download models: ${e.message}", e)
            Result.failure(e)
        }
    }

    /**
     * Clean up resources
     */
    fun close() {
        currentTranslator?.close()
        currentTranslator = null
    }
}

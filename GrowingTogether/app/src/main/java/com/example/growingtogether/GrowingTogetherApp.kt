package com.example.growingtogether

import android.app.Application
import android.content.Context
import android.util.Log
import com.example.growingtogether.utils.LocaleHelper
import com.google.firebase.FirebaseApp
import com.google.firebase.database.FirebaseDatabase

class GrowingTogetherApp : Application() {

    companion object {
        private const val TAG = "GrowingTogetherApp"
    }

    override fun onCreate() {
        super.onCreate()

        // Initialize Firebase
        FirebaseApp.initializeApp(this)

        // Enable Firebase Realtime Database offline persistence
        enableRealtimeDatabaseOffline()

        // Enable Firestore offline persistence (uncomment after Gradle sync)
        // enableFirestoreOffline()

        Log.d(TAG, "Firebase offline persistence enabled")
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleHelper.setLocale(base, LocaleHelper.getLanguage(base)))
    }

    /**
     * Enable Firebase Realtime Database offline persistence
     */
    private fun enableRealtimeDatabaseOffline() {
        try {
            val database = FirebaseDatabase.getInstance()
            database.setPersistenceEnabled(true)

            // Optional: Set cache size (default is 10MB)
            database.setPersistenceCacheSizeBytes(20L * 1024L * 1024L) // 20MB

            // Keep data synced even when offline
            // You can call this on specific references you want to keep synced
            // Example: database.reference.child("blogs").keepSynced(true)

            Log.d(TAG, "Realtime Database offline persistence enabled with 20MB cache")
        } catch (e: Exception) {
            Log.e(TAG, "Error enabling Realtime Database offline persistence", e)
        }
    }

    /**
     * Enable Firestore offline persistence
     * Uncomment this after running Gradle sync to enable Firestore offline mode
     */
    /*
    private fun enableFirestoreOffline() {
        try {
            val firestore = FirebaseFirestore.getInstance()

            val settings = FirebaseFirestoreSettings.Builder()
                .setPersistentCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(100L * 1024L * 1024L) // 100MB cache
                        .build()
                )
                .build()

            firestore.firestoreSettings = settings

            Log.d(TAG, "Firestore offline persistence enabled")
        } catch (e: Exception) {
            Log.e(TAG, "Error enabling Firestore offline persistence", e)
        }
    }
    */
}


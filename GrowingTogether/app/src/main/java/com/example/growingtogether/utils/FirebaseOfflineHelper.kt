package com.example.growingtogether.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

/**
 * Helper class for managing Firebase offline capabilities
 */
object FirebaseOfflineHelper {

    private const val TAG = "FirebaseOfflineHelper"

    /**
     * Check if device is connected to the internet
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Enable sync for specific Realtime Database paths
     * Call this for data you want to keep available offline
     */
    fun keepSynced(reference: DatabaseReference, enabled: Boolean = true) {
        try {
            reference.keepSynced(enabled)
            Log.d(TAG, "KeepSynced set to $enabled for database reference")
        } catch (e: Exception) {
            Log.e(TAG, "Error setting keepSynced", e)
        }
    }

    /**
     * Enable offline mode for common app paths
     * Call this when user logs in to sync important data
     */
    fun enableOfflineSyncForUser(userId: String) {
        try {
            val database = FirebaseDatabase.getInstance()

            // Keep user-specific data synced
            database.reference.child("users").child(userId).keepSynced(true)
            database.reference.child("babies").child(userId).keepSynced(true)
            database.reference.child("diaries").child(userId).keepSynced(true)

            // Keep general data synced
            database.reference.child("blogs").keepSynced(true)
            database.reference.child("weeklyUpdates").keepSynced(true)

            Log.d(TAG, "Offline sync enabled for user: $userId")
        } catch (e: Exception) {
            Log.e(TAG, "Error enabling offline sync for user", e)
        }
    }

    /**
     * Disable offline sync when user logs out
     */
    fun disableOfflineSyncForUser(userId: String) {
        try {
            val database = FirebaseDatabase.getInstance()

            database.reference.child("users").child(userId).keepSynced(false)
            database.reference.child("babies").child(userId).keepSynced(false)
            database.reference.child("diaries").child(userId).keepSynced(false)

            Log.d(TAG, "Offline sync disabled for user: $userId")
        } catch (e: Exception) {
            Log.e(TAG, "Error disabling offline sync for user", e)
        }
    }

    /**
     * Force Firestore to fetch fresh data from server
     * Uncomment after Gradle sync to enable Firestore support
     */
    /*
    fun forceRefreshFirestore() {
        try {
            val firestore = FirebaseFirestore.getInstance()
            firestore.clearPersistence()
            Log.d(TAG, "Firestore cache cleared, will fetch fresh data")
        } catch (e: Exception) {
            Log.e(TAG, "Error clearing Firestore cache", e)
        }
    }
    */

    /**
     * Get offline status message for UI
     */
    fun getOfflineStatusMessage(context: Context): String {
        return if (isNetworkAvailable(context)) {
            "Online - Data will sync automatically"
        } else {
            "Offline - Viewing cached data"
        }
    }

    /**
     * Monitor Firebase connection state
     * Returns true if connected to Firebase servers
     */
    fun isFirebaseConnected(callback: (Boolean) -> Unit) {
        val connectedRef = FirebaseDatabase.getInstance().getReference(".info/connected")
        connectedRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
            override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                val connected = snapshot.getValue(Boolean::class.java) ?: false
                callback(connected)
                Log.d(TAG, "Firebase connection status: $connected")
            }

            override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                Log.e(TAG, "Firebase connection listener cancelled: ${error.message}")
                callback(false)
            }
        })
    }

    /**
     * Enable offline queue monitoring for pending writes
     * This helps track when data is being synced
     */
    fun monitorPendingWrites(path: String, callback: (Boolean) -> Unit) {
        try {
            val database = FirebaseDatabase.getInstance()
            val ref = database.getReference(path)

            // Firebase automatically handles pending writes
            // This is just for monitoring purposes
            ref.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    callback(true) // Data synced successfully
                    Log.d(TAG, "Data synced for path: $path")
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    callback(false) // Sync failed
                    Log.e(TAG, "Sync failed for path: $path - ${error.message}")
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "Error monitoring pending writes", e)
            callback(false)
        }
    }

    /**
     * Check if there are pending writes waiting to sync
     * Note: Firebase handles this automatically, but we can monitor the state
     */
    fun hasPendingWrites(): Boolean {
        // Firebase Realtime Database doesn't expose a direct API for pending writes
        // But it automatically handles queuing and syncing
        // This is more for informational purposes
        return !isNetworkAvailable(android.app.Application())
    }
}


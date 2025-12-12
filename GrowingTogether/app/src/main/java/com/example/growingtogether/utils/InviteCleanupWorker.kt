package com.example.growingtogether.utils

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.growingtogether.api.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody

class InviteCleanupWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return withContext(Dispatchers.IO) {
            try {
                val response: ResponseBody = RetrofitClient.instance.cleanupExpiredInvites().body()!!
                // You can also log or save response.string() if needed
                Result.success()
            } catch (e: Exception) {
                e.printStackTrace()
                Result.retry()  // Retry later if failed
            }
        }
    }
}

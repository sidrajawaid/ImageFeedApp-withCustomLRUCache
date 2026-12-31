package com.example.imagefeedapp.data.loader

import android.graphics.BitmapFactory
import android.os.SystemClock
import android.util.Log
import android.util.Log.w
import com.example.imagefeedapp.data.cache.LRUCache
import com.example.imagefeedapp.domain.model.BitmapResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class BitmapLoader @Inject constructor(
    private val okHttpClient: OkHttpClient,
    private val lruImageCache: LRUCache
) {
    companion object {
        private const val TAG = "BitmapLoader"
    }
    suspend fun loadBitmap(url: String, sequenceNumber: Int): BitmapResult? {

        val cached = lruImageCache.getBitmap(url)
        if (cached != null) {
            return BitmapResult(cached, true, "<1ms")
        } else {

            return withContext(Dispatchers.IO) {
                val startTime = SystemClock.elapsedRealtime()
                val request = Request.Builder().url(url).build()
                try {
                    val response = okHttpClient.newCall(request).execute()
                    if (!response.isSuccessful) {
                        Log.w(TAG, "Image load failed: HTTP ${response.code} for $url")
                        response.close()
                        return@withContext null
                    }
                    response.body.use { body ->
                        val bitmap = BitmapFactory.decodeStream(body.byteStream())
                        if (bitmap != null) {
                            lruImageCache.addUrlEntry(url, bitmap, sequenceNumber)
                            val elapsedMillis = SystemClock.elapsedRealtime() - startTime
                            BitmapResult(bitmap, false, "~${elapsedMillis}ms")
                        } else {
                            null
                        }
                    }
                } catch (e: IOException) {
                    w(TAG, "Image load error for \$url", e)
                    null
                }
            }

        }
    }
}
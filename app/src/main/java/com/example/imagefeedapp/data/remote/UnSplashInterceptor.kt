package com.example.imagefeedapp.data.remote

import com.example.imagefeedapp.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response

class UnsplashAuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()

        if (original.url.host != "api.unsplash.com") {
            return chain.proceed(original)
        }

        val request = original.newBuilder()
            .header("Authorization", "Client-ID ${BuildConfig.UNSPLASH_ACCESS_KEY}")
            .build()

        return chain.proceed(request)
    }
}
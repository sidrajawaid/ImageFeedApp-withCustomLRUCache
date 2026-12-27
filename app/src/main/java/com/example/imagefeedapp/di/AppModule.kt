package com.example.imagefeedapp.di

import android.content.Context
import com.example.imagefeedapp.BuildConfig
import com.example.imagefeedapp.data.cache.LRUCache
import com.example.imagefeedapp.data.loader.BitmapLoader
import com.example.imagefeedapp.data.remote.PicsumApiService
import com.example.imagefeedapp.data.network.NetworkMonitor
import com.example.imagefeedapp.data.remote.UnsplashApiService
import com.example.imagefeedapp.data.remote.UnsplashAuthInterceptor
import com.example.imagefeedapp.data.repository.ImageRepositoryImpl
import com.example.imagefeedapp.domain.repository.ImageRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideLruImageCache(): LRUCache {
        val maxMemory = Runtime.getRuntime().maxMemory()
        val cacheSize = (maxMemory / 8).toInt()
        return LRUCache(cacheSize)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        val builder = OkHttpClient.Builder()
            .addInterceptor(UnsplashAuthInterceptor())

        if (BuildConfig.DEBUG) {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
                redactHeader("Authorization")
            }
            builder.addInterceptor(logging)
        }

        return builder.build()
    }


    // moving to another location()
    //the new service has to be changed
    @UnsplashApi
    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl("https://api.unsplash.com/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun providePicsumApiService(retrofit: Retrofit): PicsumApiService {
        return retrofit.create(PicsumApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideUnsplashApiService(retrofit: Retrofit): UnsplashApiService {
        return retrofit.create(UnsplashApiService::class.java)
    }

    @Provides
    @Singleton
    fun provideImageRepository(impl: ImageRepositoryImpl): ImageRepository {
        return impl
    }

}

annotation class UnsplashApi

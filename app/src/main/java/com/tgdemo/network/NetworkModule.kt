package com.tgdemo.network

import com.google.gson.GsonBuilder
import com.tgUI.DynamicUIApi
import com.tgdemo.BuildConfig
//import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.converter.scalars.ScalarsConverterFactory


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    fun provideRetrofit(): Retrofit {
        val json = Json { ignoreUnknownKeys = true }
        val contentType = "application/json".toMediaType()
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)

        val httpClient = OkHttpClient.Builder().also {
            it.connectTimeout(2, java.util.concurrent.TimeUnit.MINUTES)
            it.readTimeout(2, java.util.concurrent.TimeUnit.MINUTES)
            it.writeTimeout(2, java.util.concurrent.TimeUnit.MINUTES)
        }

        httpClient.addInterceptor(logging)
        return Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL) // not used because full URL is given
            .baseUrl(BuildConfig.BASE_URL) // not used because full URL is given
            .addConverterFactory(ScalarsConverterFactory.create())
            .addConverterFactory(
                GsonConverterFactory.create(
                    GsonBuilder().setLenient()
                        .create()
                )
            )
            .client(httpClient.build())
            .build()
    }

    @Provides
    fun provideDynamicUIApi(retrofit: Retrofit): DynamicUIApi =
        retrofit.create(DynamicUIApi::class.java)
}


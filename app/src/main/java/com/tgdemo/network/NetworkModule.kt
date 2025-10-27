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


/**
 * Dagger Hilt module for providing network-related dependencies.
 */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    /**
     * Provides a configured [Retrofit] instance.
     *
     * This setup includes:
     * - An [OkHttpClient] with a body-level logging interceptor.
     * - Timeouts for connect, read, and write operations set to 2 minutes.
     * - Converters for scalars and lenient Gson.
     */
    @Provides
    fun provideRetrofit(): Retrofit {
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

    /**
     * Provides an implementation of the [DynamicUIApi] interface.
     * @param retrofit The [Retrofit] instance to use for creating the API service.
     * @return An instance of [DynamicUIApi].
     */
    @Provides
    fun provideDynamicUIApi(retrofit: Retrofit): DynamicUIApi =
        retrofit.create(DynamicUIApi::class.java)
}


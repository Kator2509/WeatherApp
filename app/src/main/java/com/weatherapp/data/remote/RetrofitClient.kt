package com.weatherapp.data.remote

import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val CITY_BASE_URL = "https://api.api-ninjas.com/"

    private const val WEATHER_BASE_URL = "https://api.open-meteo.com/"

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .addInterceptor { chain ->
            val request = chain.request()
            Log.d("FINAL_HEADERS", "URL: ${request.url}")
            request.headers.forEach { (name, value) ->
                Log.d("FINAL_HEADERS", "$name: $value")
            }
            chain.proceed(request)
        }
        .build()

    val cityApi: CityApi by lazy {
        Retrofit.Builder()
            .baseUrl(CITY_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CityApi::class.java)
    }

    val weatherApi: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl(WEATHER_BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(WeatherApi::class.java)
    }
}
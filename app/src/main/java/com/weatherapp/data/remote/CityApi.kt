package com.weatherapp.data.remote

import com.weatherapp.data.model.City
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface CityApi {
    @GET("v1/city")
    suspend fun getCity(
        @Query("name") name: String,
        @Header("X-Api-Key") apiKey: String
    ): List<City>
}
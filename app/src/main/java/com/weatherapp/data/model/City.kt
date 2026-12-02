package com.weatherapp.data.model

import com.google.gson.annotations.SerializedName

data class City(
    @SerializedName("name") val name: String,
    @SerializedName("latitude") val latitude: Double,
    @SerializedName("longitude") val longitude: Double,
    @SerializedName("country") val country: String,
    @SerializedName("population") val population: Long? = null,
    @SerializedName("is_capital") val isCapital: Boolean? = null
)
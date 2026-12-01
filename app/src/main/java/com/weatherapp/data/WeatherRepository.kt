package com.weatherapp.data

import com.weatherapp.data.model.City
import com.weatherapp.data.model.CityWeather
import com.weatherapp.data.remote.CityApi
import com.weatherapp.data.remote.WeatherApi


class WeatherRepository(
    private val cityApi: CityApi,
    private val weatherApi: WeatherApi,
    private val apiKey: String
) {

    suspend fun getCityByName(name: String): City? {
        return try {
            cityApi.getCity(name = name, apiKey = apiKey.trim()).firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getWeatherForCity(city: City): CityWeather? {
        return try {
            val weather = weatherApi.getForecast(
                latitude = city.latitude,
                longitude = city.longitude
            )
            CityWeather(city = city, weather = weather)
        } catch (e: Exception) {
            null
        }
    }
}
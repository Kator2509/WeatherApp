package com.weatherapp.util

import androidx.annotation.DrawableRes
import com.weatherapp.R

object WeatherCodeMapper {

    fun getDescription(context: android.content.Context, code: Int?): String = when (code) {
        0 -> context.getString(R.string.weather_clear)
        1, 2, 3 -> context.getString(R.string.weather_cloudy)
        45, 48 -> context.getString(R.string.weather_fog)
        51, 53, 55, 56, 57 -> context.getString(R.string.weather_drizzle)
        61, 63, 65, 66, 67 -> context.getString(R.string.weather_rain)
        71, 73, 75, 77 -> context.getString(R.string.weather_snow)
        80, 81, 82 -> context.getString(R.string.weather_showers)
        85, 86 -> context.getString(R.string.weather_snow_showers)
        95, 96, 97, 99 -> context.getString(R.string.weather_thunderstorm)
        else -> context.getString(R.string.weather_unknown)
    }

    @DrawableRes
    fun getIcon(code: Int?): Int = when (code) {
        0 -> R.drawable.ic_sun
        1, 2, 3 -> R.drawable.ic_cloud
        45, 48 -> R.drawable.ic_fog
        51, 53, 55, 56, 57 -> R.drawable.ic_drizzle
        61, 63, 65, 66, 67 -> R.drawable.ic_rain
        71, 73, 75, 77 -> R.drawable.ic_snow
        80, 81, 82 -> R.drawable.ic_showers
        85, 86 -> R.drawable.ic_snow_showers
        95, 96, 97, 99 -> R.drawable.ic_thunderstorm
        else -> R.drawable.ic_unknown
    }
}
package com.weatherapp

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.weatherapp.data.WeatherRepository
import com.weatherapp.data.remote.RetrofitClient
import com.weatherapp.util.WeatherCodeMapper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

class WeatherDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_weather_detail)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: return
        val lat = intent.getDoubleExtra(EXTRA_LAT, 0.0)
        val lon = intent.getDoubleExtra(EXTRA_LON, 0.0)

        findViewById<TextView>(R.id.detailCityName).text = cityName
        findViewById<ImageButton>(R.id.backButton).setOnClickListener {
            finish()
        }

        val repository = WeatherRepository(
            RetrofitClient.cityApi,
            RetrofitClient.weatherApi,
            BuildConfig.API_NINJAS_KEY
        )

        lifecycleScope.launch {
            val city = repository.getCityByName(cityName) ?: return@launch
            val weather = repository.getWeatherForCity(city) ?: return@launch
            val current = weather.weather.current
            val daily = weather.weather.daily

            findViewById<TextView>(R.id.detailTemp).text =
                "${current?.temperature?.roundToInt() ?: "--"}°C"
            findViewById<TextView>(R.id.detailDescription).text =
                WeatherCodeMapper.getDescription(this@WeatherDetailActivity, current?.weatherCode)

            findViewById<TextView>(R.id.detailExtra).text = buildString {
                append("Ощущается как: ${current?.apparentTemperature?.roundToInt() ?: "--"}°C\n")
                append("Влажность: ${current?.humidity ?: "--"}%\n")
                append("Ветер: ${current?.windSpeed ?: "--"} км/ч")
            }

            if (daily?.time != null && daily.tempMax != null && daily.tempMin != null) {
                val sb = StringBuilder("Прогноз на 7 дней:\n")
                val fmt = SimpleDateFormat("dd.MM", Locale.getDefault())
                daily.time.forEachIndexed { i, date ->
                    val day = try { fmt.format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(date)!!) } catch (e: Exception) { date }
                    val max = daily.tempMax.getOrNull(i)?.roundToInt() ?: 0
                    val min = daily.tempMin.getOrNull(i)?.roundToInt() ?: 0
                    sb.append("$day: от $min° до $max°\n")
                }
                findViewById<TextView>(R.id.detailForecast).text = sb.toString()
            }
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    companion object {
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_LAT = "extra_lat"
        const val EXTRA_LON = "extra_lon"
    }
}
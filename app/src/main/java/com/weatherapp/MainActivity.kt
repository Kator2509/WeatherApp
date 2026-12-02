package com.weatherapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.textfield.TextInputEditText
import com.weatherapp.data.WeatherRepository
import com.weatherapp.data.remote.RetrofitClient
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private val viewModel: WeatherViewModel by viewModels {
        WeatherViewModel.Factory(
            WeatherRepository(
                RetrofitClient.cityApi,
                RetrofitClient.weatherApi,
                BuildConfig.API_NINJAS_KEY
            )
        )
    }

    private lateinit var cityAdapter: CityAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val recycler = findViewById<RecyclerView>(R.id.citiesRecycler)
        val input = findViewById<TextInputEditText>(R.id.cityInput)
        val addButton = findViewById<View>(R.id.addButton)
        val statusText = findViewById<android.widget.TextView>(R.id.statusText)
        val progress = findViewById<View>(R.id.progressBar)

        cityAdapter = CityAdapter(emptyList()) { cityWeather ->
            val intent = Intent(this, WeatherDetailActivity::class.java).apply {
                putExtra(WeatherDetailActivity.EXTRA_CITY_NAME, cityWeather.city.name)
                putExtra(WeatherDetailActivity.EXTRA_LAT, cityWeather.city.latitude)
                putExtra(WeatherDetailActivity.EXTRA_LON, cityWeather.city.longitude)
            }
            startActivity(intent)
        }
        recycler.adapter = cityAdapter

        addButton.setOnClickListener {
            val name = input.text?.toString()?.trim() ?: ""
            if (name.isBlank()) {
                Toast.makeText(this, R.string.enter_city, Toast.LENGTH_SHORT).show()
            } else {
                viewModel.addCity(name)
                input.setText("")
            }
        }

        lifecycleScope.launch {
            viewModel.uiState.collectLatest { state ->
                when (state) {
                    is WeatherUiState.Idle -> {
                        progress.visibility = View.GONE
                        statusText.text = getString(R.string.no_cities)
                        statusText.visibility = View.VISIBLE
                        recycler.visibility = View.GONE
                    }
                    is WeatherUiState.Loading -> {
                        progress.visibility = View.VISIBLE
                        statusText.visibility = View.GONE
                        recycler.visibility = View.GONE
                    }
                    is WeatherUiState.Success -> {
                        progress.visibility = View.GONE
                        statusText.visibility = View.GONE
                        recycler.visibility = View.VISIBLE
                        recycler.adapter = CityAdapter(state.data) { cityWeather ->
                            val intent = Intent(this@MainActivity, WeatherDetailActivity::class.java).apply {
                                putExtra(WeatherDetailActivity.EXTRA_CITY_NAME, cityWeather.city.name)
                                putExtra(WeatherDetailActivity.EXTRA_LAT, cityWeather.city.latitude)
                                putExtra(WeatherDetailActivity.EXTRA_LON, cityWeather.city.longitude)
                            }
                            startActivity(intent)
                        }
                    }
                    is WeatherUiState.Error -> {
                        progress.visibility = View.GONE
                        statusText.visibility = View.VISIBLE
                        statusText.text = state.message
                        recycler.visibility = View.GONE
                    }
                }
            }
        }
    }
}
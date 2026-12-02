package com.weatherapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.weatherapp.data.WeatherRepository
import com.weatherapp.data.model.CityWeather
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Idle : WeatherUiState
    data object Loading : WeatherUiState
    data class Success(val data: List<CityWeather>) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

class WeatherViewModel(private val repository: WeatherRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _cities = mutableListOf<String>() // список названий городов
    val cities: List<String> get() = _cities

    fun addCity(cityName: String) {
        if (cityName.isBlank()) return
        if (!_cities.contains(cityName)) _cities.add(cityName)
        loadAll()
    }

    fun removeCity(cityName: String) {
        _cities.remove(cityName)
        loadAll()
    }

    fun loadAll() {
        if (_cities.isEmpty()) {
            _uiState.value = WeatherUiState.Idle
            return
        }
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            val results = mutableListOf<CityWeather>()
            for (name in _cities) {
                val city = repository.getCityByName(name) ?: continue
                val weather = repository.getWeatherForCity(city) ?: continue
                results.add(weather)
            }
            if (results.isEmpty()) {
                _uiState.value = WeatherUiState.Error("Не удалось загрузить данные")
            } else {
                _uiState.value = WeatherUiState.Success(results)
            }
        }
    }

    class Factory(private val repository: WeatherRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WeatherViewModel(repository) as T
        }
    }
}
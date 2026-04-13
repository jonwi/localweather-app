package team.wiener.localweather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import team.wiener.localweather.LocalWeatherApplication
import team.wiener.localweather.R
import team.wiener.localweather.domain.model.EnvironmentalData
import team.wiener.localweather.domain.repository.EnvironmentalDataRepository

sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val data: EnvironmentalData) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

class WeatherDashboardViewModel(
    private val repository: EnvironmentalDataRepository,
    private val application: LocalWeatherApplication
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    init {
        loadData()
    }

    fun refresh() {
        _isRefreshing.value = true
        repository.getEnvironmentalData()
            .onEach { data ->
                _uiState.value = WeatherUiState.Success(data)
                _isRefreshing.value = false
            }
            .catch { e ->
                _uiState.value = WeatherUiState.Error(e.message ?: application.getString(R.string.unknown_error))
                _isRefreshing.value = false
            }
            .launchIn(viewModelScope)
    }

    private fun loadData() {
        _uiState.value = WeatherUiState.Loading
        repository.getEnvironmentalData()
            .onEach { data ->
                _uiState.value = WeatherUiState.Success(data)
            }
            .catch { e ->
                _uiState.value = WeatherUiState.Error(e.message ?: application.getString(R.string.unknown_error))
            }
            .launchIn(viewModelScope)
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as LocalWeatherApplication)
                WeatherDashboardViewModel(application.weatherRepository, application)
            }
        }
    }
}

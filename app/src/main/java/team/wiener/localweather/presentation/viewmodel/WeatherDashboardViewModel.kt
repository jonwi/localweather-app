package team.wiener.localweather.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import team.wiener.localweather.domain.model.EnvironmentalData
import team.wiener.localweather.domain.repository.EnvironmentalDataRepository
import team.wiener.localweather.data.repository.StubEnvironmentalDataRepository

sealed class WeatherUiState {
    object Loading : WeatherUiState()
    data class Success(val data: EnvironmentalData) : WeatherUiState()
    data class Error(val message: String) : WeatherUiState()
}

class WeatherDashboardViewModel(
    private val repository: EnvironmentalDataRepository = StubEnvironmentalDataRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        repository.getEnvironmentalData()
            .onEach { data ->
                _uiState.value = WeatherUiState.Success(data)
            }
            .catch { e ->
                _uiState.value = WeatherUiState.Error(e.message ?: "Unknown error occurred")
            }
            .launchIn(viewModelScope)
    }
}

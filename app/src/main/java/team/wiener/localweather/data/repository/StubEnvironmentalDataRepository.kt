package team.wiener.localweather.data.repository

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import team.wiener.localweather.domain.model.EnvironmentalData
import team.wiener.localweather.domain.model.WeatherCondition
import team.wiener.localweather.domain.repository.EnvironmentalDataRepository
import kotlin.random.Random

class StubEnvironmentalDataRepository : EnvironmentalDataRepository {
    override fun getEnvironmentalData(): Flow<EnvironmentalData> = flow {
        // Initial mock data
        var data = EnvironmentalData(
            indoorTemperature = 22.5,
            outdoorTemperature = 15.0,
            humidity = 45.0,
            dailyRainfall = 1.2,
            weeklyRainfall = 15.5,
            weatherCondition = WeatherCondition.CLOUDY,
            pressure = 1013.25,
            solarRadiation = 150.0,
            uvIndex = 3.5,
            windSpeed = 12.0,
            windGust = 18.5,
            maxDailyGust = 25.0,
            windDirection = "NW",
            monthlyRainfall = 45.0,
            yearlyRainfall = 350.0
        )
        emit(data)
        
        // Update data periodically to simulate live backend
        while (true) {
            delay(5000) // Update every 5 seconds
            
            // Occasionally change the weather condition for testing UI updates
            val newWeatherCondition = if (Random.nextFloat() > 0.8f) {
                WeatherCondition.entries.random()
            } else {
                data.weatherCondition
            }

            data = data.copy(
                indoorTemperature = data.indoorTemperature + Random.nextDouble(-0.5, 0.5),
                outdoorTemperature = data.outdoorTemperature + Random.nextDouble(-1.0, 1.0),
                humidity = (data.humidity + Random.nextDouble(-2.0, 2.0)).coerceIn(0.0, 100.0),
                weatherCondition = newWeatherCondition,
                pressure = data.pressure + Random.nextDouble(-1.0, 1.0),
                solarRadiation = (data.solarRadiation + Random.nextDouble(-5.0, 5.0)).coerceAtLeast(0.0),
                uvIndex = (data.uvIndex + Random.nextDouble(-0.5, 0.5)).coerceAtLeast(0.0),
                windSpeed = (data.windSpeed + Random.nextDouble(-1.0, 1.0)).coerceAtLeast(0.0),
                windGust = (data.windSpeed + Random.nextDouble(2.0, 8.0)).coerceAtLeast(0.0)
            )
            emit(data)
        }
    }
}

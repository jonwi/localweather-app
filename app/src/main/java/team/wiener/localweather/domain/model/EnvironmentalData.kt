package team.wiener.localweather.domain.model

enum class WeatherCondition {
    SUNNY,
    CLOUDY,
    PARTLY_CLOUDY,
    RAINY,
    SUN_SHOWERS,
    SNOWY,
    NIGHT
}

data class EnvironmentalData(
    val indoorTemperature: Double,
    val outdoorTemperature: Double,
    val humidity: Double,
    val dailyRainfall: Double,
    val weeklyRainfall: Double,
    val weatherCondition: WeatherCondition,
    val pressure: Double = 0.0,
    val solarRadiation: Double = 0.0,
    val uvIndex: Double = 0.0,
    val windSpeed: Double = 0.0,
    val windGust: Double = 0.0,
    val maxDailyGust: Double = 0.0,
    val windDirection: String = "N",
    val monthlyRainfall: Double = 0.0,
    val yearlyRainfall: Double = 0.0
)

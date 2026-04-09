package team.wiener.localweather.data.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import team.wiener.localweather.domain.model.EnvironmentalData
import team.wiener.localweather.domain.model.WeatherCondition
import team.wiener.localweather.domain.repository.EnvironmentalDataRepository
import weatherapi.v1.Empty
import weatherapi.v1.LocalweatherServiceClient
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.cos

class StubEnvironmentalDataRepository(val localWeatherService: LocalweatherServiceClient) : EnvironmentalDataRepository {
  override fun getEnvironmentalData(): Flow<EnvironmentalData> = flow {
    val currentWeather = localWeatherService.CurrentWeather().execute(Empty())

    fun fToC(fahrenheit: Double): Double {
      return (fahrenheit - 32) * 5 / 9
    }

    fun mphToKmh(milesPerHour: Double): Double {
      return milesPerHour * 1.60934
    }

    fun inToMm(inches: Double): Double {
      return inches * 25.4
    }

    fun getSunTimes(date: LocalDate = LocalDate.now(ZoneId.of("Europe/Berlin"))): Pair<LocalTime, LocalTime> {
      val dayOfYear = date.dayOfYear

      // Sunrise peaks (is latest) around the Winter Solstice (Day 355)
      val sunriseUtcDecimal = 5.33 + 2.03 * cos(2 * PI / 365.0 * (dayOfYear - 355))

      // Sunset peaks (is latest) around the Summer Solstice (Day 172)
      val sunsetUtcDecimal = 17.52 + 2.06 * cos(2 * PI / 365.0 * (dayOfYear - 172))

      // 2. Helper to convert decimal hours (e.g., 5.5) to LocalTime (05:30)
      fun decimalToTime(decimalHours: Double): LocalTime {
        val hours = decimalHours.toInt()
        val minutes = ((decimalHours - hours) * 60).toInt()
        return LocalTime.of(hours.coerceIn(0, 23), minutes.coerceIn(0, 59))
      }

      val sunriseUtcTime = decimalToTime(sunriseUtcDecimal)
      val sunsetUtcTime = decimalToTime(sunsetUtcDecimal)

      val flonheimZone = ZoneId.of("Europe/Berlin")

      val sunriseLocal = ZonedDateTime.of(date, sunriseUtcTime, ZoneId.of("UTC"))
        .withZoneSameInstant(flonheimZone).toLocalTime()

      val sunsetLocal = ZonedDateTime.of(date, sunsetUtcTime, ZoneId.of("UTC"))
        .withZoneSameInstant(flonheimZone).toLocalTime()

      return Pair(sunriseLocal, sunsetLocal)
    }

    fun isNight(): Boolean {
      val zone = ZoneId.of("Europe/Berlin")
      val now = ZonedDateTime.now(zone)

      val currentTime = now.toLocalTime()
      val currentDate = now.toLocalDate()

      val (sunrise, sunset) = getSunTimes(currentDate)
      return currentTime.isBefore(sunrise) || currentTime.isAfter(sunset)
    }

    fun degreeToDirection(degree: Double): String {
      val directions = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
      return directions[(degree / 45).toInt() % 8]
    }

    val currentWeatherCondition = when {
      isNight() -> WeatherCondition.NIGHT
      fToC(currentWeather.tempf) < 0 && currentWeather.eventrainin > 0 -> WeatherCondition.SNOWY
      fToC(currentWeather.tempf) >= 0 && currentWeather.eventrainin > 0.0 && currentWeather.solarradiation <= 0.0001 -> WeatherCondition.RAINY
      currentWeather.uv > 5 && currentWeather.eventrainin > 0 -> WeatherCondition.SUN_SHOWERS
      currentWeather.uv > 5 -> WeatherCondition.SUNNY
      currentWeather.uv < 3.0 -> WeatherCondition.CLOUDY

      else -> {
        WeatherCondition.PARTLY_CLOUDY
      }
    }


    val data = EnvironmentalData(
      indoorTemperature = fToC(currentWeather.tempinf),
      outdoorTemperature = fToC(currentWeather.tempf),
      humidity = currentWeather.humidity,
      dailyRainfall = inToMm(currentWeather.dailyrainin),
      weeklyRainfall = inToMm(currentWeather.weeklyrainin),
      weatherCondition = currentWeatherCondition,
      pressure = currentWeather.baromabsin + 1000,
      solarRadiation = currentWeather.solarradiation,
      uvIndex = currentWeather.uv,
      windSpeed = mphToKmh(currentWeather.windspeedmph),
      windGust = mphToKmh(currentWeather.windgustmph),
      maxDailyGust = mphToKmh(currentWeather.maxdailygust),
      windDirection = degreeToDirection(currentWeather.winddir),
      monthlyRainfall = inToMm(currentWeather.monthlyrainin),
      yearlyRainfall = inToMm(currentWeather.yearlyrainin)
    )
    emit(data)
  }
}

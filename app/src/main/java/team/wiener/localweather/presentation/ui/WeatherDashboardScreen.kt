package team.wiener.localweather.presentation.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import team.wiener.localweather.R
import team.wiener.localweather.domain.model.EnvironmentalData
import team.wiener.localweather.domain.model.WeatherCondition
import team.wiener.localweather.presentation.viewmodel.WeatherDashboardViewModel
import team.wiener.localweather.presentation.viewmodel.WeatherUiState
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDashboardScreen(
  viewModel: WeatherDashboardViewModel = viewModel(factory = WeatherDashboardViewModel.Factory)
) {
  val uiState by viewModel.uiState.collectAsState()
  val isRefreshing by viewModel.isRefreshing.collectAsState()

  Scaffold(
    modifier = Modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = { BottomNavigationBar() }
  ) { paddingValues ->
    PullToRefreshBox(
      isRefreshing = isRefreshing,
      onRefresh = { viewModel.refresh() },
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      Column(
        modifier = Modifier.fillMaxSize()
      ) {
        when (val state = uiState) {
          is WeatherUiState.Loading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
          }

          is WeatherUiState.Success -> {
            DashboardContent(data = state.data)
          }

          is WeatherUiState.Error -> {
            Box(
              modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = stringResource(id = R.string.error_message, state.message),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(24.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun DashboardContent(data: EnvironmentalData) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(horizontal = 24.dp)
      .verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {

    Spacer(modifier = Modifier.height(32.dp))

    // Central Dynamic Illustration
    WeatherIllustration(condition = data.weatherCondition, temperature = data.outdoorTemperature)

    Spacer(modifier = Modifier.height(48.dp))

    // Data Cards Grid
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Max),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Large UV Index Card (Replaced Indoor Temp)
      Card(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center
        ) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(CircleShape)
              .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
          ) {
            Icon(
              imageVector = Icons.Rounded.WbSunny,
              contentDescription = stringResource(id = R.string.uv_index),
              tint = MaterialTheme.colorScheme.onSecondaryContainer
            )
          }
          Spacer(modifier = Modifier.height(12.dp))
          Text(
            text = stringResource(id = R.string.uv_index),
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
          )
          Text(
            text = String.format(Locale.getDefault(), "%.1f", data.uvIndex),
            fontSize = 32.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
          )

          val uvRisk = when {
            data.uvIndex < 3 -> stringResource(id = R.string.uv_low)
            data.uvIndex < 6 -> stringResource(id = R.string.uv_moderate)
            data.uvIndex < 8 -> stringResource(id = R.string.uv_high)
            data.uvIndex < 11 -> stringResource(id = R.string.uv_very_high)
            else -> stringResource(id = R.string.uv_extreme)
          }
          Text(
            text = uvRisk,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
          )
        }
      }

      // Right side stacked cards
      Column(
        modifier = Modifier
          .weight(1.3f)
          .aspectRatio(0.85f),
        verticalArrangement = Arrangement.spacedBy(16.dp)
      ) {
        // Humidity Card
        Card(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.WaterDrop,
                contentDescription = stringResource(id = R.string.humidity),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = stringResource(id = R.string.humidity),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
              )
              Text("${data.humidity.roundToInt()}%", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            }
          }
        }

        // Daily Rainfall Card
        Card(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
          Row(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Box(
              modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.Umbrella,
                contentDescription = stringResource(id = R.string.daily_rainfall),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
              )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
              Text(
                text = stringResource(id = R.string.daily_rainfall),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
              )
              Text("${"%.1f".format(data.dailyRainfall)}mm", fontSize = 20.sp, fontWeight = FontWeight.Medium)
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Consolidated Wind Conditions
    ConsolidatedWindCard(data = data)

    Spacer(modifier = Modifier.height(16.dp))

    // Vertical Rainfall and 3 Small Cards
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(IntrinsicSize.Min),
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      // Left Column
      Column(
        modifier = Modifier
          .weight(1.3f)
          .fillMaxHeight(),
        verticalArrangement = Arrangement.SpaceBetween
      ) {
        SmallDataCard(
          title = stringResource(id = R.string.pressure),
          value = "${data.pressure.roundToInt()} hPa",
          icon = Icons.Rounded.Speed,
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        SmallDataCard(
          title = stringResource(id = R.string.indoor_temp),
          value = "${"%.1f".format(data.indoorTemperature)}°C",
          icon = Icons.Rounded.Home,
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        SmallDataCard(
          title = stringResource(id = R.string.solar_rad),
          value = "${data.solarRadiation.roundToInt()} W/m²",
          icon = Icons.Rounded.WbSunny,
          modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
        )
      }

      // Right Card (Vertical Rainfall)
      Card(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
      ) {
        Column(
          modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 16.dp, horizontal = 16.dp),
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.SpaceBetween
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
              modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Rounded.WaterDrop,
                contentDescription = stringResource(id = R.string.rainfall_history),
                tint = MaterialTheme.colorScheme.onSecondaryContainer
              )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
              text = stringResource(id = R.string.rainfall),
              fontSize = 14.sp,
              fontWeight = FontWeight.Medium,
              color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
          }

          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
          ) {
            ConsolidatedDataItem(stringResource(id = R.string.weekly), "${"%.1f".format(data.weeklyRainfall)} mm")
            ConsolidatedDataItem(stringResource(id = R.string.monthly), "${"%.1f".format(data.monthlyRainfall)} mm")
            ConsolidatedDataItem(stringResource(id = R.string.yearly), "${"%.1f".format(data.yearlyRainfall)} mm")
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(32.dp))
  }
}

@Composable
fun ConsolidatedWindCard(data: EnvironmentalData) {
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(20.dp)
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Rounded.Air,
            contentDescription = stringResource(id = R.string.wind_conditions),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(20.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
          text = stringResource(id = R.string.wind_conditions),
          fontSize = 16.sp,
          fontWeight = FontWeight.Medium,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
          text = getWindDirectionString(data.windDirection),
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.primary
        )
      }
      Spacer(modifier = Modifier.height(16.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        ConsolidatedDataItem(stringResource(id = R.string.speed), "${data.windSpeed.roundToInt()} km/h")
        ConsolidatedDataItem(stringResource(id = R.string.gust), "${data.windGust.roundToInt()} km/h")
        ConsolidatedDataItem(stringResource(id = R.string.max_gust), "${data.maxDailyGust.roundToInt()} km/h")
      }
    }
  }
}

@Composable
fun getWindDirectionString(direction: String): String {
  return when (direction) {
    "N" -> stringResource(id = R.string.wind_n)
    "NE" -> stringResource(id = R.string.wind_ne)
    "E" -> stringResource(id = R.string.wind_e)
    "SE" -> stringResource(id = R.string.wind_se)
    "S" -> stringResource(id = R.string.wind_s)
    "SW" -> stringResource(id = R.string.wind_sw)
    "W" -> stringResource(id = R.string.wind_w)
    "NW" -> stringResource(id = R.string.wind_nw)
    else -> direction
  }
}

@Composable
fun ConsolidatedDataItem(title: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
    Spacer(modifier = Modifier.height(4.dp))
    Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
  }
}

@Composable
fun SmallDataCard(
  title: String,
  value: String,
  icon: ImageVector,
  modifier: Modifier = Modifier
) {
  Card(
    modifier = modifier.defaultMinSize(minHeight = 80.dp),
    shape = RoundedCornerShape(24.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
  ) {
    Row(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 16.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          imageVector = icon,
          contentDescription = title,
          tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
      }
      Spacer(modifier = Modifier.width(12.dp))
      Column {
        Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), style = TextStyle(hyphens = Hyphens.Auto))
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.Medium)
      }
    }
  }
}

@Composable
fun WeatherIllustration(condition: WeatherCondition, temperature: Double) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    modifier = Modifier.fillMaxWidth()
  ) {
    // A simplified visual indicator based on the condition
    Box(
      modifier = Modifier.size(200.dp),
      contentAlignment = Alignment.Center
    ) {
      when (condition) {
        WeatherCondition.SUNNY -> {
          Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = stringResource(id = R.string.sunny),
            modifier = Modifier.size(160.dp),
            tint = MaterialTheme.colorScheme.secondary
          )
        }

        WeatherCondition.CLOUDY -> {
          Icon(
            imageVector = Icons.Rounded.Cloud,
            contentDescription = stringResource(id = R.string.cloudy),
            modifier = Modifier.size(160.dp),
            tint = MaterialTheme.colorScheme.primary
          )
        }

        WeatherCondition.PARTLY_CLOUDY -> {
          Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = null,
            modifier = Modifier
              .size(120.dp)
              .offset(x = (-30).dp, y = (-30).dp),
            tint = MaterialTheme.colorScheme.secondary
          )
          Icon(
            imageVector = Icons.Rounded.Cloud,
            contentDescription = stringResource(id = R.string.partly_cloudy),
            modifier = Modifier
              .size(160.dp)
              .offset(y = 10.dp),
            tint = MaterialTheme.colorScheme.primary
          )
        }

        WeatherCondition.RAINY -> {
          Icon(
            imageVector = Icons.Rounded.Cloud,
            contentDescription = stringResource(id = R.string.rainy),
            modifier = Modifier
              .size(160.dp)
              .offset(y = (-20).dp),
            tint = MaterialTheme.colorScheme.primary
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.offset(x = (-4).dp, y = 50.dp)
          ) {
            repeat(3) {
              Box(
                modifier = Modifier
                  .width(6.dp)
                  .height(24.dp)
                  .rotate(20f)
                  .clip(RoundedCornerShape(3.dp))
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
              )
            }
          }
        }

        WeatherCondition.SUN_SHOWERS -> {
          Icon(
            imageVector = Icons.Rounded.WbSunny,
            contentDescription = null,
            modifier = Modifier
              .size(120.dp)
              .offset(x = (-30).dp, y = (-40).dp),
            tint = MaterialTheme.colorScheme.secondary
          )
          Icon(
            imageVector = Icons.Rounded.Cloud,
            contentDescription = stringResource(id = R.string.sun_showers),
            modifier = Modifier
              .size(160.dp)
              .offset(y = (-20).dp),
            tint = MaterialTheme.colorScheme.primary
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.offset(x = (-4).dp, y = 50.dp)
          ) {
            repeat(3) {
              Box(
                modifier = Modifier
                  .width(6.dp)
                  .height(24.dp)
                  .rotate(20f)
                  .clip(RoundedCornerShape(3.dp))
                  .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
              )
            }
          }
        }

        WeatherCondition.SNOWY -> {
          Icon(
            imageVector = Icons.Rounded.AcUnit,
            contentDescription = stringResource(id = R.string.snowy),
            modifier = Modifier.size(140.dp),
            tint = MaterialTheme.colorScheme.primaryContainer
          )
        }

        WeatherCondition.NIGHT -> {
          Icon(
            imageVector = Icons.Rounded.ModeNight,
            contentDescription = stringResource(id = R.string.night),
            modifier = Modifier.size(140.dp),
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
      text = "${"%.1f".format(temperature)}°C",
      fontSize = 48.sp,
      fontWeight = FontWeight.SemiBold,
      color = MaterialTheme.colorScheme.onBackground
    )
  }
}

@Composable
fun BottomNavigationBar() {
  Surface(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 16.dp),
    shape = RoundedCornerShape(32.dp),
    color = MaterialTheme.colorScheme.surface,
    shadowElevation = 0.dp
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp, horizontal = 24.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(16.dp))
          .background(MaterialTheme.colorScheme.primaryContainer)
          .padding(horizontal = 20.dp, vertical = 8.dp)
      ) {
        Icon(
          imageVector = Icons.Rounded.Home,
          contentDescription = stringResource(id = R.string.home),
          tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
      }

      Icon(
        imageVector = Icons.Rounded.BarChart,
        contentDescription = stringResource(id = R.string.stats),
        tint = MaterialTheme.colorScheme.onSurfaceVariant
      )

      Icon(
        imageVector = Icons.Rounded.Settings,
        contentDescription = stringResource(id = R.string.settings),
        tint = MaterialTheme.colorScheme.onSurfaceVariant
      )
    }
  }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, heightDp = 1200, locale = "de")
@Composable
fun WeatherDashboardFlatPreview() {
  val mockData = EnvironmentalData(
    indoorTemperature = 22.0,
    outdoorTemperature = 15.0,
    humidity = 45.0,
    dailyRainfall = 1.2,
    weeklyRainfall = 15.5,
    weatherCondition = WeatherCondition.RAINY,
    pressure = 1013.0,
    solarRadiation = 150.0,
    uvIndex = 3.5,
    windSpeed = 12.0,
    windGust = 18.5,
    maxDailyGust = 25.0,
    windDirection = "NW",
    monthlyRainfall = 45.0,
    yearlyRainfall = 350.0
  )
  team.wiener.localweather.ui.theme.LocalweatherTheme {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
      Box(Modifier.padding(padding)) {
        DashboardContent(data = mockData)
      }
    }
  }
}

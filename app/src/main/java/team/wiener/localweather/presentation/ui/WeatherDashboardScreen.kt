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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import team.wiener.localweather.domain.model.EnvironmentalData
import team.wiener.localweather.domain.model.WeatherCondition
import team.wiener.localweather.presentation.viewmodel.WeatherDashboardViewModel
import team.wiener.localweather.presentation.viewmodel.WeatherUiState
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun WeatherDashboardScreen(
    viewModel: WeatherDashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = { BottomNavigationBar() }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Simple Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "10:30", // Static for mockup
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Rounded.Wifi, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onBackground)
                    Icon(imageVector = Icons.Rounded.SignalCellularAlt, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onBackground)
                    Icon(imageVector = Icons.Rounded.BatteryFull, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onBackground)
                }
            }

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
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Error: ${state.message}", color = MaterialTheme.colorScheme.error)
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
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Large UV Index Card (Replaced Indoor Temp)
            Card(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(0.85f),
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
                            contentDescription = "UV Index",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "UV Index",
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
                        data.uvIndex < 3 -> "Low"
                        data.uvIndex < 6 -> "Moderate"
                        data.uvIndex < 8 -> "High"
                        data.uvIndex < 11 -> "Very High"
                        else -> "Extreme"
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
                    .weight(1f)
                    .aspectRatio(0.85f),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Humidity Card
                Card(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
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
                                contentDescription = "Humidity",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Humidity", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text("${data.humidity.roundToInt()}%", fontSize = 20.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // Daily Rainfall Card
                Card(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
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
                                contentDescription = "Daily Rainfall",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Daily Rainfall", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                            Text("${data.dailyRainfall.roundToInt()}mm", fontSize = 20.sp, fontWeight = FontWeight.Medium)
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
            modifier = Modifier.fillMaxWidth().height(272.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Left Column
            Column(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                SmallDataCard(
                    title = "Pressure",
                    value = "${data.pressure.roundToInt()} hPa",
                    icon = Icons.Rounded.Speed,
                    modifier = Modifier.fillMaxWidth()
                )
                SmallDataCard(
                    title = "Indoor Temp",
                    value = "${data.indoorTemperature.roundToInt()}°C",
                    icon = Icons.Rounded.Home,
                    modifier = Modifier.fillMaxWidth()
                )
                SmallDataCard(
                    title = "Solar Rad",
                    value = "${data.solarRadiation.roundToInt()} W/m²",
                    icon = Icons.Rounded.WbSunny,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Right Card (Vertical Rainfall)
            Card(
                modifier = Modifier.weight(1f).fillMaxHeight(),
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
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = "Rainfall History",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Rainfall",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    ConsolidatedDataItem("Weekly", "${data.weeklyRainfall.roundToInt()} mm")
                    Spacer(modifier = Modifier.height(16.dp))
                    ConsolidatedDataItem("Monthly", "${data.monthlyRainfall.roundToInt()} mm")
                    Spacer(modifier = Modifier.height(16.dp))
                    ConsolidatedDataItem("Yearly", "${data.yearlyRainfall.roundToInt()} mm")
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
                        contentDescription = "Wind Conditions",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Wind Conditions",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = data.windDirection,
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
                ConsolidatedDataItem("Speed", "${data.windSpeed.roundToInt()} km/h")
                ConsolidatedDataItem("Gust", "${data.windGust.roundToInt()} km/h")
                ConsolidatedDataItem("Max Gust", "${data.maxDailyGust.roundToInt()} km/h")
            }
        }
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
        modifier = modifier.height(80.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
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
                Text(title, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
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
                        contentDescription = "Sunny",
                        modifier = Modifier.size(160.dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                WeatherCondition.CLOUDY -> {
                    Icon(
                        imageVector = Icons.Rounded.Cloud,
                        contentDescription = "Cloudy",
                        modifier = Modifier.size(160.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                WeatherCondition.PARTLY_CLOUDY -> {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        modifier = Modifier.size(120.dp).offset(x = (-30).dp, y = (-30).dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Icon(
                        imageVector = Icons.Rounded.Cloud,
                        contentDescription = "Partly Cloudy",
                        modifier = Modifier.size(160.dp).offset(y = 10.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                WeatherCondition.RAINY -> {
                    Icon(
                        imageVector = Icons.Rounded.Cloud,
                        contentDescription = "Rainy",
                        modifier = Modifier.size(160.dp).offset(y = (-20).dp),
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
                        modifier = Modifier.size(120.dp).offset(x = (-30).dp, y = (-40).dp),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                    Icon(
                        imageVector = Icons.Rounded.Cloud,
                        contentDescription = "Sun Showers",
                        modifier = Modifier.size(160.dp).offset(y = (-20).dp),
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
                        contentDescription = "Snowy",
                        modifier = Modifier.size(140.dp),
                        tint = MaterialTheme.colorScheme.primaryContainer
                    )
                }
                WeatherCondition.NIGHT -> {
                    Icon(
                        imageVector = Icons.Rounded.ModeNight,
                        contentDescription = "Night",
                        modifier = Modifier.size(140.dp),
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = "${temperature.roundToInt()}°C",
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
                    contentDescription = "Home",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = "Stats",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Icon(
                imageVector = Icons.Rounded.Settings,
                contentDescription = "Settings",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true, device = "id:pixel_7_pro")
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
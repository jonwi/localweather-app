package team.wiener.localweather

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import team.wiener.localweather.presentation.ui.WeatherDashboardScreen
import team.wiener.localweather.ui.theme.LocalweatherTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LocalweatherTheme {
                WeatherDashboardScreen()
            }
        }
    }
}

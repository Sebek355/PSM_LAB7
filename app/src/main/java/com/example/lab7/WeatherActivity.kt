package com.example.lab7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale
import kotlin.math.roundToInt

class WeatherActivity : ComponentActivity() {

    companion object {
        const val EXTRA_CITY = "extra_city"
        const val EXTRA_ERROR = "extra_error"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val city = intent.getStringExtra(EXTRA_CITY)?.trim().orEmpty()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val dummyWeather = WeatherData(
                        cityName = city.ifEmpty { "Tarnów" },
                        description = "Zachmurzenie małe",
                        temp = 17.0,
                        feelsLike = 17.0,
                        humidity = 62,
                        pressure = 1013,
                        windSpeed = 3.6
                    )
                    WeatherContent(weather = dummyWeather)
                }
            }
        }
    }
}

@Composable
fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator()
            Text(
                text = "Pobieranie danych pogodowych...",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun WeatherContent(weather: WeatherData) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = weather.cityName,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = weather.description.replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Text(
            text = "${weather.temp.roundToInt()}°C",
            fontSize = 64.sp,
            fontWeight = FontWeight.Light,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        WeatherDetailRow("Odczuwalna", "${weather.feelsLike.roundToInt()}°C")
        WeatherDetailRow("Wilgotność", "${weather.humidity}%")
        WeatherDetailRow("Ciśnienie", "${weather.pressure} hPa")
        WeatherDetailRow("Wiatr", String.format(Locale("pl"), "%.1f m/s", weather.windSpeed))
    }
}

@Composable
fun WeatherDetailRow(label: String, value: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
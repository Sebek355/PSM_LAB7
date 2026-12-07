package com.example.lab7 // <--- UPEWNIJ SIĘ, ŻE PAKIET SIĘ ZGADZA

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URL
import java.net.URLEncoder
import java.net.UnknownHostException
import java.util.Locale
import kotlin.math.roundToInt

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(val data: WeatherData) : WeatherUiState
}

class WeatherActivity : ComponentActivity() {

    companion object {
        const val EXTRA_CITY = "extra_city"
        const val EXTRA_ERROR = "extra_error"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val city = intent.getStringExtra(EXTRA_CITY)?.trim().orEmpty()
        if (city.isEmpty()) {
            returnWithError("Nie podano nazwy miasta.")
            return
        }

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var uiState by remember { mutableStateOf<WeatherUiState>(WeatherUiState.Loading) }

                    // LaunchedEffect(city) odpala się raz dla tego miasta (nie duplikuje zapytania przy obrocie ekranu)
                    LaunchedEffect(city) {
                        when (val result = fetchWeather(city)) {
                            is FetchResult.Ok -> {
                                uiState = WeatherUiState.Success(result.weather)
                            }
                            is FetchResult.Fail -> {
                                returnWithError(result.errorMessage)
                            }
                        }
                    }

                    when (val state = uiState) {
                        is WeatherUiState.Loading -> LoadingScreen()
                        is WeatherUiState.Success -> WeatherContent(weather = state.data)
                    }
                }
            }
        }
    }

    private fun returnWithError(message: String) {
        val resultIntent = Intent().putExtra(EXTRA_ERROR, message)
        setResult(Activity.RESULT_CANCELED, resultIntent)
        finish()
    }

    private sealed interface FetchResult {
        data class Ok(val weather: WeatherData) : FetchResult
        data class Fail(val errorMessage: String) : FetchResult
    }

    private suspend fun fetchWeather(city: String): FetchResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val encodedCity = URLEncoder.encode(city, "UTF-8")
            val lang = Locale.getDefault().language.ifBlank { "pl" }
            val urlString = "https://api.openweathermap.org/data/2.5/weather" +
                    "?q=$encodedCity&appid=${BuildConfig.OPENWEATHER_API_KEY}&units=metric&lang=$lang"

            connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
            }

            val responseCode = connection.responseCode
            Log.d("WeatherActivity", "HTTP response code: $responseCode")

            when (responseCode) {
                HttpURLConnection.HTTP_OK -> {
                    val body = connection.inputStream.bufferedReader().use { it.readText() }
                    val weather = parseWeatherJson(body)

                    getSharedPreferences("weather_prefs", MODE_PRIVATE)
                        .edit()
                        .putString("last_city", city)
                        .apply()

                    FetchResult.Ok(weather)
                }
                HttpURLConnection.HTTP_NOT_FOUND -> {
                    FetchResult.Fail("Nie znaleziono takiego miasta.\nProszę sprawdzić pisownię.")
                }
                HttpURLConnection.HTTP_UNAUTHORIZED -> {
                    FetchResult.Fail("Błąd autoryzacji (nieprawidłowy lub nieaktywny klucz API).")
                }
                else -> {
                    FetchResult.Fail("Błąd serwera pogodowego (kod HTTP: $responseCode).")
                }
            }
        } catch (e: SocketTimeoutException) {
            FetchResult.Fail("Przekroczono czas oczekiwania na odpowiedź serwera.")
        } catch (e: UnknownHostException) {
            FetchResult.Fail("Brak połączenia z internetem.")
        } catch (e: IOException) {
            FetchResult.Fail("Błąd połączenia sieciowego: ${e.localizedMessage ?: "brak sieci"}.")
        } catch (e: JSONException) {
            FetchResult.Fail("Otrzymano odpowiedź w nieoczekiwanym formacie.")
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseWeatherJson(jsonString: String): WeatherData {
        val root = JSONObject(jsonString)

        val weatherArray = root.getJSONArray("weather")
        val description = if (weatherArray.length() > 0) {
            weatherArray.getJSONObject(0).getString("description")
        } else {
            ""
        }

        val main = root.getJSONObject("main")
        val temp = main.getDouble("temp")
        val feelsLike = main.getDouble("feels_like")
        val pressure = main.getInt("pressure")
        val humidity = main.getInt("humidity")

        val wind = root.getJSONObject("wind")
        val windSpeed = wind.getDouble("speed")

        val cityName = root.getString("name")

        return WeatherData(
            cityName = cityName,
            description = description,
            temp = temp,
            feelsLike = feelsLike,
            humidity = humidity,
            pressure = pressure,
            windSpeed = windSpeed
        )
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
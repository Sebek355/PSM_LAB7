package com.example.lab7

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val savedCity = getSharedPreferences("weather_prefs", MODE_PRIVATE)
            .getString("last_city", "")
            .orEmpty()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var errorFromWeather by rememberSaveable { mutableStateOf<String?>(null) }
                    var isLaunching by remember { mutableStateOf(false) }

                    val weatherLauncher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.StartActivityForResult()
                    ) { result ->
                        isLaunching = false
                        if (result.resultCode == Activity.RESULT_CANCELED) {
                            errorFromWeather = result.data?.getStringExtra(WeatherActivity.EXTRA_ERROR)
                        }
                    }

                    MainScreen(
                        initialCity = savedCity,
                        externalError = errorFromWeather,
                        onErrorConsumed = { errorFromWeather = null },
                        onCheckWeather = { city ->
                            if (!isLaunching) {
                                isLaunching = true
                                val intent = Intent(this, WeatherActivity::class.java).apply {
                                    putExtra(WeatherActivity.EXTRA_CITY, city)
                                }
                                weatherLauncher.launch(intent)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    initialCity: String = "",
    externalError: String? = null,
    onErrorConsumed: () -> Unit = {},
    onCheckWeather: (String) -> Unit
) {
    var city by rememberSaveable { mutableStateOf(initialCity) }
    var errorMessage by rememberSaveable(externalError) { mutableStateOf(externalError) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Aktualna pogoda",
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = city,
            onValueChange = {
                city = it
                if (errorMessage != null) {
                    errorMessage = null
                    onErrorConsumed()
                }
            },
            label = { Text("Miasto") },
            singleLine = true,
            isError = errorMessage != null,
            supportingText = {
                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Button(
            onClick = {
                val trimmed = city.trim()
                if (trimmed.isNotEmpty()) {
                    onCheckWeather(trimmed)
                }
            },
            enabled = city.trim().isNotEmpty(),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Sprawdź pogodę")
        }
    }
}
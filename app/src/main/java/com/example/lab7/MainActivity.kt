package com.example.lab7

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        onCheckWeather = { city ->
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
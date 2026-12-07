package com.example.lab7

data class WeatherData(
    val cityName: String,
    val description: String,
    val temp: Double,
    val feelsLike: Double,
    val humidity: Int,
    val pressure: Int,
    val windSpeed: Double
)
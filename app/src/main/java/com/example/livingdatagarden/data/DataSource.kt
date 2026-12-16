package com.example.livingdatagarden.data

// Any source of data (real or simulated) returns a number
interface DataSource {
    suspend fun getValue(): Double
}

// An air source also returns the full reading (AQI, PM2.5, ozone, NO2)
interface AirSource : DataSource {
    suspend fun fetch(): AirCurrent
}
package com.example.livingdatagarden.data.simulators

import com.example.livingdatagarden.data.DataSource

// Simulates energy use (kWh) following a time-of-day pattern
class SimulatedEnergySource(private val usage: () -> Double) : DataSource {
    override suspend fun getValue(): Double {
        val base = when (hourOfDay()) {
            in 6..9 -> 8.0     // morning
            in 10..16 -> 5.0   // day
            in 17..21 -> 7.0   // afternoon
            else -> 1.5        // night
        }
        return withNoise(base) * usage()  // usage: 0.5 low, 1.0 normal, 1.5 high
    }
}
package com.example.livingdatagarden.data.simulators

import com.example.livingdatagarden.data.DataSource

// Simulates water use (liters per hour) following a time-of-day pattern
class SimulatedWaterSource(private val usage: () -> Double) : DataSource {
    override suspend fun getValue(): Double {
        val base = when (hourOfDay()) {
            in 6..9 -> 120.0    // morning
            in 10..16 -> 60.0   // day
            in 17..21 -> 100.0  // afternoon
            else -> 10.0        // night
        }
        return withNoise(base) * usage()  // usage: 0.5 low, 1.0 normal, 1.5 high
    }
}
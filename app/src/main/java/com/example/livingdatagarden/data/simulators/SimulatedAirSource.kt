package com.example.livingdatagarden.data.simulators

import com.example.livingdatagarden.data.AirCurrent
import com.example.livingdatagarden.data.AirSource

//this simulates air quality values
// uses the same format as Open-Meteo (AirCurrent), so the rest of the app doesn't have to distinguish between real and simulated data.
//-----------------------------------------------------
///  the pattern: AQI rises during morning and evening traffic, then drops at night.
// * Ozone peaks at midday, while NO2 increases with traffic.
// * "level" adjusts air quality for demos (2.0 = worse, 0.5 = better)
//-----------------------------------------------------

class SimulatedAirSource(
    private val level: () -> Double = { 1.0 }
) : AirSource {

    override suspend fun fetch(): AirCurrent {
        val hour = hourOfDay()

        val baseAqi = when (hour) {
            in 7..9 -> 65.0     // tráfico de la mañana
            in 10..16 -> 40.0   // día
            in 17..19 -> 70.0   // tráfico de la tarde
            else -> 25.0        // noche
        }
        val aqi = withNoise(baseAqi) * level()

        val baseOzone = when (hour) {
            in 11..17 -> 90.0   // el ozono sube con el sol
            else -> 40.0
        }
        val baseNo2 = when (hour) {
            in 7..9, in 17..19 -> 30.0
            else -> 10.0
        }

        return AirCurrent(
            usAqi = aqi,
            pm25 = withNoise(aqi * 0.4),   // aproximación: PM2.5 proporcional al AQI
            ozone = withNoise(baseOzone),
            no2 = withNoise(baseNo2)
        )
    }

    // Solo el AQI, para cumplir con DataSource
    override suspend fun getValue(): Double = fetch().usAqi ?: 0.0
}
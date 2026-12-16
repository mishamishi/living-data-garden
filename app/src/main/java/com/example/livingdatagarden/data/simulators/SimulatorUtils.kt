package com.example.livingdatagarden.data.simulators

import java.util.Calendar
import kotlin.random.Random

//shared by all 3 simulators

//returns the current hour (0 to 23), the simulators use this to pick the morning, day, afternoon or night pattern
internal fun hourOfDay(): Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

// random numbers from results
//base number shifts it up or down by up to 10%
internal fun withNoise(base: Double, amount: Double = 0.1): Double =
    base + base * Random.nextDouble(-amount, amount)
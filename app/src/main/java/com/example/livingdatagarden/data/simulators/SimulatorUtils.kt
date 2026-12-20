package com.example.livingdatagarden.data.simulators

import java.util.Calendar
import kotlin.random.Random

//shared by all 3 simulators

// Simulated time of day. null = use the real clock (set by the Home time-travel slider)
internal var simulatedHour: Int? = null

internal fun hourOfDay(): Int =
    simulatedHour ?: Calendar.getInstance().get(Calendar.HOUR_OF_DAY)

// random numbers from results
//base number shifts it up or down by up to 10%
internal fun withNoise(base: Double, amount: Double = 0.1): Double =
    base + base * Random.nextDouble(-amount, amount)
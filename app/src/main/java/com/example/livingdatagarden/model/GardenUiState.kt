package com.example.livingdatagarden.model

import com.example.livingdatagarden.data.AirCurrent

// simulated use levels  (multiplies water and energy values)
enum class UsageLevel(val factor: Double) { LOW(0.5), NORMAL(1.0), HIGH(1.5) }

// manual vs live data mode toggle
enum class DataMode { LIVE, MANUAL }

// data needed to show the garden stages
data class GardenUiState(
    val mode: DataMode = DataMode.LIVE,
    val air: AirCurrent? = null,      // full air data (AQI, PM2.5, ozone, NO2)
    val water: Double? = null,        // l per h
    val energy: Double? = null,       // kWh
    val usage: UsageLevel = UsageLevel.NORMAL,
    val hour: Int? = null,            // time travel: simulated hour, null = real time
    val airError: Boolean = false     // air error (no connection)
) {
    // flower stage
    val airStage: FlowerStage? get() = air?.usAqi?.let { airStageOf(it) }
    val waterStage: FlowerStage? get() = water?.let { waterStageOf(it) }
    val energyStage: FlowerStage? get() = energy?.let { energyStageOf(it) }
}

// event notification: a flower changed stage (will be used for the notification)
data class StageChange(val flower: String, val from: FlowerStage, val to: FlowerStage) {
    val worsened: Boolean get() = to.ordinal > from.ordinal
}

package com.example.livingdatagarden.model

// 3 floer stages (from best to worse)
enum class FlowerStage { BLOOM, STRESSED, WILTED }

// rules: turn a value into a flower stage.

// air: AQI (air quality index from de EE.UU.)
fun airStageOf(aqi: Double) = when {
    aqi <= 50 -> FlowerStage.BLOOM
    aqi <= 100 -> FlowerStage.STRESSED
    else -> FlowerStage.WILTED
}

// water: L per H
fun waterStageOf(litersPerHour: Double) = when {
    litersPerHour <= 80 -> FlowerStage.BLOOM
    litersPerHour <= 140 -> FlowerStage.STRESSED
    else -> FlowerStage.WILTED
}

// energy: kWh
fun energyStageOf(kwh: Double) = when {
    kwh <= 6 -> FlowerStage.BLOOM
    kwh <= 10 -> FlowerStage.STRESSED
    else -> FlowerStage.WILTED
}

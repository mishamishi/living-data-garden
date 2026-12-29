package com.example.livingdatagarden.ui

import com.example.livingdatagarden.model.FlowerStage
import com.example.livingdatagarden.model.GardenUiState

// Text for the Home speech bubble. It describes each flower on its own,
// so every combination (bloom + wilted, stressed + bloom, ...) reads differently.

private data class Entry(val name: String, val stage: FlowerStage)

// What is happening to one flower (lowercase, no final period, so it can be joined)
private fun clause(e: Entry): String = when (e.name) {
    "air" -> when (e.stage) {
        FlowerStage.BLOOM -> "clean air has the air flower in bloom"
        FlowerStage.STRESSED -> "so-so air is stressing the air flower"
        FlowerStage.WILTED -> "polluted air has wilted the air flower"
    }
    "water" -> when (e.stage) {
        FlowerStage.BLOOM -> "low water use keeps the water flower thriving"
        FlowerStage.STRESSED -> "rising water use is stressing the water flower"
        FlowerStage.WILTED -> "heavy water use has wilted the water flower"
    }
    else -> when (e.stage) {
        FlowerStage.BLOOM -> "low energy use keeps the energy flower glowing"
        FlowerStage.STRESSED -> "rising energy use is stressing the energy flower"
        FlowerStage.WILTED -> "heavy energy use has wilted the energy flower"
    }
}

fun gardenMessage(state: GardenUiState): String {
    val air = state.airStage
    val water = state.waterStage
    val energy = state.energyStage
    if (air == null || water == null || energy == null) return "Checking on the garden…"

    val entries = listOf(Entry("air", air), Entry("water", water), Entry("energy", energy))

    // All three flowers are in the same stage
    if (entries.all { it.stage == air }) {
        return when (air) {
            FlowerStage.BLOOM ->
                "Everything is in balance: clean air and low water and energy use. The whole garden is blooming."
            FlowerStage.STRESSED ->
                "The whole garden is a little stressed. Air, water and energy are all slipping."
            FlowerStage.WILTED ->
                "The garden is wilting. Air quality, water use and energy use are all at critical levels."
        }
    }

    // Mixed garden: the healthiest flower, the sickest one, and the one in between
    val best = entries.minByOrNull { it.stage.ordinal }!!
    val worst = entries.maxByOrNull { it.stage.ordinal }!!
    val middle = entries.first { it != best && it != worst }

    val connector = if (best.stage == FlowerStage.BLOOM) "but" else "and"
    val first = "${clause(best).replaceFirstChar { it.uppercase() }}, $connector ${clause(worst)}."

    val second = when (middle.stage) {
        FlowerStage.BLOOM -> "The ${middle.name} flower is doing great."
        FlowerStage.STRESSED -> "The ${middle.name} flower is holding on."
        FlowerStage.WILTED -> "The ${middle.name} flower is wilting too."
    }
    return "$first $second"
}
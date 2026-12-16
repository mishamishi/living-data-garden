package com.example.livingdatagarden.ui // debe coincidir con la carpeta donde está el archivo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livingdatagarden.data.AirQualitySource
import com.example.livingdatagarden.data.simulators.SimulatedEnergySource
import com.example.livingdatagarden.data.simulators.SimulatedWaterSource
import com.example.livingdatagarden.model.FlowerStage
import com.example.livingdatagarden.model.GardenUiState
import com.example.livingdatagarden.model.StageChange
import com.example.livingdatagarden.model.UsageLevel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// fixed location - for now its Merida
private const val LATITUDE = 20.97
private const val LONGITUDE = -89.62

class GardenViewModel : ViewModel() {

    // Lo que las pantallas observan
    private val _state = MutableStateFlow(GardenUiState())
    val state: StateFlow<GardenUiState> = _state.asStateFlow()

    // Avisa cuando una flor cambia de etapa (para las notificaciones)
    private val _stageChanges = MutableSharedFlow<StageChange>(extraBufferCapacity = 8)
    val stageChanges: SharedFlow<StageChange> = _stageChanges.asSharedFlow()

    // Fuentes de datos
    private val airSource = AirQualitySource(LATITUDE, LONGITUDE)
    private val waterSource = SimulatedWaterSource { _state.value.usage.factor }
    private val energySource = SimulatedEnergySource { _state.value.usage.factor }

    init {
        refreshAir()
        // Agua y energía simuladas: se actualizan cada 5 segundos
        viewModelScope.launch {
            while (true) {
                val water = waterSource.getValue()
                val energy = energySource.getValue()
                publish(_state.value.copy(water = water, energy = energy))
                delay(5_000)
            }
        }
    }

    // Dashboard calls it when it opens
    // when it refreshes "Updated" de Home
    fun refreshAir() {
        viewModelScope.launch {
            try {
                val reading = airSource.fetch()
                publish(_state.value.copy(air = reading, airError = false))
            } catch (e: Exception) {
                publish(_state.value.copy(airError = true))
            }
        }
    }

    // User control (for demos)
    fun setUsage(level: UsageLevel) {
        publish(_state.value.copy(usage = level))
    }

    // Saves the new stage
    //update notification when a flower changes its stage
    private fun publish(newState: GardenUiState) {
        android.util.Log.d("Garden", "water=${newState.water} energy=${newState.energy} aqi=${newState.air?.usAqi} airError=${newState.airError}")
        val old = _state.value
        _state.value = newState
        emitIfChanged("air", old.airStage, newState.airStage)
        emitIfChanged("water", old.waterStage, newState.waterStage)
        emitIfChanged("energy", old.energyStage, newState.energyStage)
    }

    private fun emitIfChanged(name: String, from: FlowerStage?, to: FlowerStage?) {
        if (from != null && to != null && from != to) {
            _stageChanges.tryEmit(StageChange(name, from, to))
        }
    }
}
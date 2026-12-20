package com.example.livingdatagarden.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.livingdatagarden.data.AirQualitySource
import com.example.livingdatagarden.data.AirSource
import com.example.livingdatagarden.data.DataSource
import com.example.livingdatagarden.data.simulators.SimulatedAirSource
import com.example.livingdatagarden.data.simulators.SimulatedEnergySource
import com.example.livingdatagarden.data.simulators.SimulatedWaterSource
import com.example.livingdatagarden.model.DataMode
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
import com.example.livingdatagarden.data.simulators.simulatedHour

// fixed location (rw is Mérida)
private const val LATITUDE = 20.97
private const val LONGITUDE = -89.62

class GardenViewModel : ViewModel() {

    // what the screen sees
    private val _state = MutableStateFlow(GardenUiState())
    val state: StateFlow<GardenUiState> = _state.asStateFlow()

    // lets you know when a flower changes stages (for notifications)
    private val _stageChanges = MutableSharedFlow<StageChange>(extraBufferCapacity = 8)
    val stageChanges: SharedFlow<StageChange> = _stageChanges.asSharedFlow()

    private val usageFactor = { _state.value.usage.factor }

    // ----  LIVE (toggle Live) ----
    private val liveAir: AirSource = AirQualitySource(LATITUDE, LONGITUDE)
    // water and energy will still use simulators until i figure out my electronics
    private val liveWater: DataSource = SimulatedWaterSource { 1.0 }
    private val liveEnergy: DataSource = SimulatedEnergySource { 1.0 }

    // ----  MANUAL (toggle Manual): simulators
    private val manualAir: AirSource = SimulatedAirSource(usageFactor)
    private val manualWater: DataSource = SimulatedWaterSource(usageFactor)
    private val manualEnergy: DataSource = SimulatedEnergySource(usageFactor)

    // depends on the current mode
    private val isLive: Boolean get() = _state.value.mode == DataMode.LIVE
    private val airSource: AirSource get() = if (isLive) liveAir else manualAir
    private val waterSource: DataSource get() = if (isLive) liveWater else manualWater
    private val energySource: DataSource get() = if (isLive) liveEnergy else manualEnergy

    init {
        refreshAir()
        // water and energy will update every 5 secs
        viewModelScope.launch {
            while (true) {
                refreshWaterAndEnergy()
                delay(5_000)
            }
        }
    }

    // Dashboard calls it whenever it opens
    // "Updated" at Home
    fun refreshAir() {
        viewModelScope.launch {
            val mode = _state.value.mode
            try {
                val reading = airSource.fetch()
                // Si el usuario cambió de modo mientras esperábamos, se descarta esta lectura
                if (_state.value.mode != mode) return@launch
                publish(_state.value.copy(air = reading, airError = false))
            } catch (e: Exception) {
                // Sin conexión: se conserva el último dato y se marca el error
                publish(_state.value.copy(airError = true))
            }
        }
    }

    private suspend fun refreshWaterAndEnergy() {
        val water = waterSource.getValue()
        val energy = energySource.getValue()
        publish(_state.value.copy(water = water, energy = energy))
    }

    // Toggle Live / Manual
    fun setMode(mode: DataMode) {
        if (mode == _state.value.mode) return
        simulatedHour = null   // back to the real clock when switching modes
        // gets rid of old data so there are no fake alerts
        publish(_state.value.copy(mode = mode, hour = null, air = null, water = null, energy = null, airError = false))
        refreshAir()
        viewModelScope.launch { refreshWaterAndEnergy() }
    }

    // use level/normal/alto: only affects manual mode
    fun setUsage(level: UsageLevel) {
        publish(_state.value.copy(usage = level))
        if (!isLive) {
            refreshAir()
            viewModelScope.launch { refreshWaterAndEnergy() }
        }
    }

    // saves new state and notifies a flower changed stages (for notifications)
    private fun publish(newState: GardenUiState) {
        // Log de prueba: bórralo cuando termines de probar
        android.util.Log.d("Garden", "mode=${newState.mode} water=${newState.water} energy=${newState.energy} aqi=${newState.air?.usAqi} airError=${newState.airError}")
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
    // time travel
    fun setHour(hour: Int?) {
        simulatedHour = hour
        publish(_state.value.copy(hour = hour))
        if (!isLive) {
            refreshAir()
            viewModelScope.launch { refreshWaterAndEnergy() }
        }
    }
}


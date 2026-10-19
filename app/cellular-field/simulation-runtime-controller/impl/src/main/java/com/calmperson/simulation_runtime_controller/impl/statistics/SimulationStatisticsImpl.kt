package com.calmperson.simulation_runtime_controller.impl.statistics

import com.calmperson.simulation_runtime_controller.api.statistics.SimulationStatistics
import com.calmperson.simulation_runtime_controller.api.statistics.SimulationStatisticsData
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow


internal class SimulationStatisticsImpl(
    private var _genNumber: Int = 0,
    private var _averageGenDuration: Float = 0f,
    private var _lastGenDuration: Int = 0
) : SimulationStatistics {

    private val _flow: MutableSharedFlow<SimulationStatisticsData> = MutableSharedFlow(replay = 1)

    init {
        reset()
    }

    override val genNumber: Int
        get() = _genNumber
    override val averageGenDuration: Float
        get() = _averageGenDuration
    override val lastGenDuration: Int
        get() = _lastGenDuration
    override val generationsPerSecond: Int
        get() = if (_averageGenDuration <= 0f) 0 else (1000f / _averageGenDuration).toInt()

    override val flow: SharedFlow<SimulationStatisticsData>
        get() = _flow

    fun update(genDuration: Int) {
        if (genDuration > 0) {
            this._genNumber++
        }

        _averageGenDuration = ((_averageGenDuration * (_genNumber - 1)) + genDuration) / _genNumber
        _lastGenDuration = genDuration

        _flow.tryEmit(
            SimulationStatisticsDataImpl(
                genNumber = genNumber,
                lastGenDuration = lastGenDuration,
                averageGenDuration = averageGenDuration,
                generationsPerSecond = generationsPerSecond
            )
        )
    }

    fun set(genNumber: Int, averageGenDuration: Float, lastGenDuration: Int) {
        this._genNumber = genNumber
        this._averageGenDuration = averageGenDuration
        this._lastGenDuration = lastGenDuration

        _flow.tryEmit(
            SimulationStatisticsDataImpl(
                genNumber = genNumber,
                lastGenDuration = lastGenDuration,
                averageGenDuration = averageGenDuration,
                generationsPerSecond = generationsPerSecond
            )
        )
    }

    fun reset() {
        set(0, 0f, 0)
    }

}
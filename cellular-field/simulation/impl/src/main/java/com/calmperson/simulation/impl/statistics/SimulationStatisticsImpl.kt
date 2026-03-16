package com.calmperson.simulation.impl.statistics


internal class SimulationStatisticsImpl : SimulationStatistics {

    private var _genNumber: Int = 0
    private var _averageGenDuration: Float = 0f
    private var _lastGenDuration: Int = 0

    override val genNumber: Int
        get() = _genNumber
    override val averageGenDuration: Float
        get() = _averageGenDuration
    override val lastGenDuration: Int
        get() = _lastGenDuration
    override val generationsPerSecond: Int
        get() = (1000f / _averageGenDuration).toInt()

    override fun update(genDuration: Int, spatialGridBuffer: ByteArray?) {
        if (genDuration > 0) {
            this._genNumber++
        }

        this._averageGenDuration = ((_averageGenDuration * (_genNumber - 1)) + genDuration) / _genNumber
        _lastGenDuration = genDuration
    }

}
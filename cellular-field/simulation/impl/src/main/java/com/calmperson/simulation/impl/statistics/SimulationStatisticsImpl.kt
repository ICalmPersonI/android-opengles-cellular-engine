package com.calmperson.simulation.impl.statistics


internal class SimulationStatisticsImpl : SimulationStatistics {

    override val genNumber: Int
        get() = _genNumber
    override val averageGenDuration: Float
        get() = _averageGenDuration
    override val lastGenDuration: Int
        get() = _lastGenDuration

    private var _genNumber: Int = 0
    private var _averageGenDuration: Float = 0f
    private var _lastGenDuration: Int = 0

    override fun update(genDuration: Int, spatialGridBuffer: ByteArray?) {
        if (genDuration > 0) {
            this._genNumber++
        }

        this._averageGenDuration = ((_averageGenDuration * (_genNumber - 1)) + genDuration) / _genNumber
        _lastGenDuration = genDuration
    }

}
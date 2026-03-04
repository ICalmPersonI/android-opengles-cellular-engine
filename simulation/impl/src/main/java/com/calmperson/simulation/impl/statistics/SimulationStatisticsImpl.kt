package com.calmperson.simulation.impl.statistics

import java.nio.ByteBuffer

internal class SimulationStatisticsImpl(
    override val broadcast: SimulationStatisticBroadcastImpl,
) : SimulationStatistics {

    private var _genNumber: Int = 0
    private var _averageGenDuration: Float = 0f

    private val cellStateCountArray = IntArray(UByte.MAX_VALUE.toInt() + 1)

    override fun update(genDuration: Int) {
        if (genDuration > 0) {
            this._genNumber++
        }

        this._averageGenDuration = ((_averageGenDuration * (_genNumber - 1)) + genDuration) / _genNumber

        broadcast.update(
            genNumber = _genNumber,
            lastGenDuration = genDuration,
            averageGenDuration = _averageGenDuration,
            stateCount = cellStateCountArray.toList()
        )
    }

    override fun serialize(): ByteArray {
        val byteBuffer = ByteBuffer.allocate(4)
        byteBuffer.putInt(_genNumber)
        return byteBuffer.array()
    }

    override fun deserialize(bytes: ByteArray) {
        val intBuffer = ByteBuffer.wrap(bytes)
        _genNumber = intBuffer.int
    }
}
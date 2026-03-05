package com.calmperson.simulation.impl.statistics

interface SimulationStatistics {
    val genNumber: Int
    val averageGenDuration: Float
    val lastGenDuration: Int
    fun update(genDuration: Int, spatialGridBuffer: ByteArray?)
}
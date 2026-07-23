package com.calmperson.simulation.api.statistics

data class CellStateStats(
    val state: UByte,
    val count: Int,
    val percentage: Float
)
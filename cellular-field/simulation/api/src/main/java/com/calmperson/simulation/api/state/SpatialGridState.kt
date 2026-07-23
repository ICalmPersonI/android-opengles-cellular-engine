package com.calmperson.simulation.api.state

interface SpatialGridState {
    val id: Long
    val field: ByteArray
    val cellStateColorTable: IntArray
}
package com.calmperson.simulation.api.state


interface SpatialGridBoundsState {
    val id: Long
    val minX: Int
    val minY: Int
    val maxX: Int
    val maxY: Int
}
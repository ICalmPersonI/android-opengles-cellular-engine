package com.calmperson.layout.api

interface SimulationBoundsProvider {
    suspend fun get(id: Long): SimulationBounds?
    suspend fun get(x: Int, y: Int): SimulationBounds?
    suspend fun get(minX: Int, minY: Int, maxX: Int, maxY: Int): List<SimulationBounds>
    suspend fun get(bounds: IntArray): List<SimulationBounds>
}
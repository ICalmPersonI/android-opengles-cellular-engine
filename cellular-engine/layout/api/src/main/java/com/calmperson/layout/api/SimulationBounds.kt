package com.calmperson.layout.api

interface SimulationBounds {
    val id: Long
    val centerX: Int; val centerY: Int
    val minX: Int; val minY: Int; val maxX: Int; val maxY: Int
    val height: Int; val width: Int
}
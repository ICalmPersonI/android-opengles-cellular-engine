package com.calmperson.cellularfield.rule

import com.calmperson.cellularfield.spatialgrid.SpatialGrid
import com.calmperson.cellularfield.spatialgrid.SpatialGrid.Companion.packCoordinates
import com.calmperson.cellularfield.spatialgrid.SpatialGrid.Companion.unpackCoordinates
import com.calmperson.cellularfield.spatialgrid.SpatialGridController

class GameOfLife(
    private val spatialGridController: SpatialGridController
) : Rule() {

    override fun step() {
        val cells = spatialGridController.buffer.grid.getCells().keys

        val m = cells.size
        val n = m * 9

        val candidates = LongArray(n)
        var index = 0
        for (hash in cells) {
            val (x, y) = unpackCoordinates(hash)
            for (i in -1..1) {
                for (j in -1..1) {
                    candidates[index++] = packCoordinates(x + i, y + j)
                }
            }
        }

        val result = LongArray(n)
        for (i in 0 until n) {
            val (x, y) = unpackCoordinates(candidates[i])
            val neighbors = countNeighbors(spatialGridController.buffer.grid, x, y)
            val isAlive = spatialGridController.buffer.grid.get(x, y)
            result[i] = if ((isAlive && (neighbors == 2 || neighbors == 3)) || (!isAlive && neighbors == 3)) packCoordinates(x, y) else Long.MAX_VALUE

        }

        spatialGridController.update(result)
    }

    private fun countNeighbors(spatialGrid: SpatialGrid, x: Int, y: Int): Int {
        var count = 0
        for (i in -1..1) {
            for (j in -1..1) {
                if (i == 0 && j == 0) continue
                if (spatialGrid.get(x + i, y + j)) {
                    count++
                }
            }
        }
        return count
    }

}
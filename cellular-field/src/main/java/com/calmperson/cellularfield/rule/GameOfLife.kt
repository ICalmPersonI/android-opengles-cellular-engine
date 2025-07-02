package com.calmperson.cellularfield.rule

import com.calmperson.cellularfield.doublebuffer.DoubleBufferUpdateController
import com.calmperson.cellularfield.spatialgrid.SpatialGrid
import com.calmperson.cellularfield.spatialgrid.SpatialHash.packCoordinates
import com.calmperson.cellularfield.spatialgrid.SpatialHash.unpackX
import com.calmperson.cellularfield.spatialgrid.SpatialHash.unpackY
import kotlinx.coroutines.CoroutineScope

class GameOfLife(
    updateController: DoubleBufferUpdateController,
    coroutineScope: CoroutineScope,
) : Rule(updateController, coroutineScope) {

    override fun step(grid: SpatialGrid) {
        val cells = grid.getCells().keys

        val m = cells.size
        val n = m * 9

        val candidates = LongArray(n)
        var index = 0
        for (hash in cells) {
            val x = unpackX(hash)
            val y = unpackY(hash)
            for (i in -1..1) {
                for (j in -1..1) {
                    candidates[index++] = packCoordinates(x + i, y + j)
                }
            }
        }

        val result = LongArray(n)
        for (i in 0 until n) {
            val hash = candidates[i]
            val x = unpackX(hash)
            val y = unpackY(hash)
            val neighbors = countNeighbors(grid, x, y)
            val isAlive = grid.get(x, y)
            result[i] = if ((isAlive && (neighbors == 2 || neighbors == 3)) || (!isAlive && neighbors == 3)) packCoordinates(x, y) else Long.MAX_VALUE
        }

        update(result)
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
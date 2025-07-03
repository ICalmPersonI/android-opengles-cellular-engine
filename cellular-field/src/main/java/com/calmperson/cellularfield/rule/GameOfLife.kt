package com.calmperson.cellularfield.rule

import com.calmperson.cellularfield.doublebuffer.DoubleBufferUpdateController
import com.calmperson.cellularfield.field.CellDataHolderDoubleBuffer
import com.calmperson.cellularfield.spatialgrid.SpatialGrid
import com.calmperson.cellularfield.spatialgrid.SpatialHash.packCoordinates
import com.calmperson.cellularfield.spatialgrid.SpatialHash.unpackX
import com.calmperson.cellularfield.spatialgrid.SpatialHash.unpackY
import it.unimi.dsi.fastutil.longs.LongArrayList
import kotlinx.coroutines.CoroutineScope

class GameOfLife(
    updateController: DoubleBufferUpdateController,
    coroutineScope: CoroutineScope,
    private val cellDataHolder: CellDataHolderDoubleBuffer,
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
        val alive = LongArrayList()
        for (i in 0 until n) {
            val hash = candidates[i]
            val x = unpackX(hash)
            val y = unpackY(hash)
            val neighbors = countNeighbors(grid, x, y)
            val isAlive = grid.get(x, y)
            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                result[i] = hash
                alive.add(hash)
            } else if (!isAlive && neighbors == 3) {
                val h = packCoordinates(x, y)
                result[i] = h
                alive.add(h)
            } else {
                result[i] = Long.MAX_VALUE
            }
        }

        update(result)
        cellDataHolder.update(alive)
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
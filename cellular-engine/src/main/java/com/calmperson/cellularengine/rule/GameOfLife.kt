package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.contoller.UpdateController
import com.calmperson.cellularengine.spatialgrid.SpatialHash.packCoordinates
import com.calmperson.cellularengine.spatialgrid.SpatialHash.unpackX
import com.calmperson.cellularengine.spatialgrid.SpatialHash.unpackY
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap
import kotlinx.coroutines.CoroutineScope

class GameOfLife(
    updateController: UpdateController,
    coroutineScope: CoroutineScope,
) : Rule(updateController, coroutineScope) {

    override fun step(cells: Long2BooleanOpenHashMap) {
        val m = cells.size
        val n = m * 9

        val candidates = LongArray(n)
        var index = 0
        val iterator = cells.keys.iterator()
        while (iterator.hasNext()) {
            val hash = iterator.nextLong()
            val x = unpackX(hash)
            val y = unpackY(hash)
            for (i in -1..1) {
                for (j in -1..1) {
                    candidates[index++] = packCoordinates(x + i, y + j)
                }
            }
        }

        val nextGeneration = LongArray(n)
        for (i in 0 until n) {
            val hash = candidates[i]
            val x = unpackX(hash)
            val y = unpackY(hash)
            val neighbors = cells.countNeighbors(hash)
            val isAlive = cells.get(hash)
            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                nextGeneration[i] = hash
            } else if (!isAlive && neighbors == 3) {
                val h = packCoordinates(x, y)
                nextGeneration[i] = h
            } else {
                nextGeneration[i] = DEAD_CELL_VALUE
            }
        }

        update(nextGeneration)
    }

    private fun Long2BooleanOpenHashMap.countNeighbors(hash: Long): Int {
        var count = 0
        val x = unpackX(hash)
        val y = unpackY(hash)
        for (i in -1..1) {
            for (j in -1..1) {
                if (i == 0 && j == 0) continue
                if (get(packCoordinates(x + i, y + j))) {
                    count++
                }
            }
        }
        return count
    }

}
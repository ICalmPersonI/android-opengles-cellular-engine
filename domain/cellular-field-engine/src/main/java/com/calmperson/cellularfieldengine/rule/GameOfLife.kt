package com.calmperson.cellularfieldengine.rule

import com.calmperson.cellularfieldengine.spatialgrid.Cell
import com.calmperson.cellularfieldengine.spatialgrid.SpatialGrid

class GameOfLife(
    private val buffer: SpatialGrid.DoubleBuffer
) : Rule() {

    override fun step() {
        val candidates = mutableListOf<Pair<Int, Int>>()
        buffer.grid.forEach { x, y, _ ->
            for (i in -1..1) {
                for (j in -1..1) {
                    candidates.add(Pair(x + i, y + j))
                }
            }
        }

        buffer.update { nextGen ->
            for ((x, y) in candidates) {
                val neighbors = countNeighbors(x, y)
                val cell = buffer.grid.get(x, y)
                val isAlive = cell != null

                if (isAlive && (neighbors == 2 || neighbors == 3)) {
                    nextGen.put(x, y, cell)
                } else if (!isAlive && neighbors == 3) {
                    nextGen.put(x, y, cell ?: Cell(x, y))
                }
            }
        }
    }

    private fun countNeighbors(x: Int, y: Int): Int {
        var count = 0
        for (i in -1..1) {
            for (j in -1..1) {
                if (i == 0 && j == 0) continue
                if (buffer.grid.contains(x + i, y + j)) {
                    count++
                }
            }
        }
        return count
    }

}
package com.calmperson.cellularfieldengine.rule

import com.calmperson.cellularfieldengine.grid.SpatialGrid
import com.calmperson.cellularfieldengine.grid.Cell

class GameOfLife(
    private val grid: SpatialGrid
) : Rule() {

    override fun step() {
        val candidates = mutableListOf<Pair<Int, Int>>()
        grid.forEach { x, y, _ ->
            for (i in -1..1) {
                for (j in -1..1) {
                    candidates.add(Pair(x + i, y + j))
                }
            }
        }

        val newGeneration = SpatialGrid(grid.chunkSize)
        candidates.forEach { (x, y) ->
            val neighbors = countNeighbors(x, y)
            val cell = grid.get(x, y)
            val isAlive = cell != null

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                newGeneration.put(x, y, cell)
            } else if (!isAlive && neighbors == 3) {
                newGeneration.put(x, y, cell ?: Cell(x, y))
            }
        }

        grid.clear()
        newGeneration.forEach { x, y, cell ->
            grid.put(x, y, cell)
        }
    }

    private fun countNeighbors(x: Int, y: Int): Int {
        var count = 0
        for (i in -1..1) {
            for (j in -1..1) {
                if (i == 0 && j == 0) continue
                if (grid.contains(x + i, y + j)) {
                    count++
                }
            }
        }
        return count
    }

}
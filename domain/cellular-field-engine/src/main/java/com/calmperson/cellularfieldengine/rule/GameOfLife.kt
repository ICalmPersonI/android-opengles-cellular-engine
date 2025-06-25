package com.calmperson.cellularfieldengine.rule

import com.calmperson.cellularfieldengine.grid.SpatialGridBuffer
import com.calmperson.cellularfieldengine.grid.Cell

class GameOfLife(
    private val buffer: SpatialGridBuffer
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

        buffer.nextGrid.clear()
        candidates.forEach { (x, y) ->
            val neighbors = countNeighbors(x, y)
            val cell = buffer.grid.get(x, y)
            val isAlive = cell != null

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                buffer.nextGrid.put(x, y, cell)
            } else if (!isAlive && neighbors == 3) {
                buffer.nextGrid.put(x, y, cell ?: Cell(x, y))
            }
        }

        buffer.update()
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
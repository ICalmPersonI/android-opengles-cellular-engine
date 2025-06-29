package com.calmperson.cellularfield.rule

import com.calmperson.cellularfield.spatialgrid.Cell
import com.calmperson.cellularfield.spatialgrid.SpatialGridController

class GameOfLife(
    private val spatialGridController: SpatialGridController
) : Rule() {

    override fun step() {
        val candidates = mutableListOf<Pair<Int, Int>>()
        var size = 0
        spatialGridController.buffer.grid.forEach { x, y, _ ->
            for (i in -1..1) {
                for (j in -1..1) {
                    candidates.add(Pair(x + i, y + j))
                    size++
                }
            }
        }

        Array<Cell?>(size) { i ->
            val (x, y) = candidates[i]
            val neighbors = countNeighbors(x, y)
            val cell = spatialGridController.buffer.grid.get(x, y)
            val isAlive = cell != null

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                cell
            } else if (!isAlive && neighbors == 3) {
                cell ?: Cell(x, y)
            } else {
                null
            }
        }.also { spatialGridController.update(it) }
    }

    private fun countNeighbors(x: Int, y: Int): Int {
        var count = 0
        for (i in -1..1) {
            for (j in -1..1) {
                if (i == 0 && j == 0) continue
                if (spatialGridController.buffer.grid.contains(x + i, y + j)) {
                    count++
                }
            }
        }
        return count
    }

}
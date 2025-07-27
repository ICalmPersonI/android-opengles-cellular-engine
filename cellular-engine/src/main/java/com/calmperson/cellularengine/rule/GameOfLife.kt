package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import it.unimi.dsi.fastutil.longs.LongIterator

public class GameOfLife(
    private val buffer: RuleBuffer
) : Rule {

    private val helper = RuleHelper()

    override fun step(
        keys: LongArray,
        start: Int,
        end: Int,
        currentGen: SpatialGrid,
        candidatesBufferIndex: Int
    ) {
        val candidatesBuffer = buffer.getCandidatesBuffer(candidatesBufferIndex)
        helper.collectCandidates(candidatesBuffer, currentGen, keys, start, end)

        val candidatesIterator: LongIterator = candidatesBuffer.longIterator()
        while (candidatesIterator.hasNext()) {
            val key = candidatesIterator.nextLong()
            val x = helper.coordinateAdapter.getX(key)
            val y = helper.coordinateAdapter.getY(key)
            val neighbors = helper.countNeighbors(currentGen, x, y)
            val isAlive = currentGen.getValueOrDefault(x, y, Constants.DEAD_CELL) != Constants.DEAD_CELL

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                buffer.put(x, y, currentGen.getValue(x, y))
            } else if (!isAlive && neighbors == 3) {
                buffer.put(x, y, Constants.DEFAULT_CELL_STATE)
            }
        }
    }

}
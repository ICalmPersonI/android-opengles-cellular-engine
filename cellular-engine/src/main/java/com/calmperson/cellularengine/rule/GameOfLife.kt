package com.calmperson.cellularengine.rule

import com.calmperson.cellularengine.Constants
import com.calmperson.cellularengine.contoller.UpdateController
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid
import it.unimi.dsi.fastutil.longs.LongIterator
import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet

public class GameOfLife(
    private val updateController: UpdateController,
) : Rule {

    private val helper = RuleHelper()

    override fun step(
        currentGen: SpatialGrid,
        candidates: LongOpenHashBigSet
    ) {
        val candidatesIterator: LongIterator = candidates.longIterator()
        while (candidatesIterator.hasNext()) {
            val key = candidatesIterator.nextLong()
            val x = helper.adapter.getX(key)
            val y = helper.adapter.getY(key)
            val neighbors = helper.countNeighbors(currentGen, x, y)
            val isAlive = currentGen.getValueOrDefault(x, y, Constants.DEAD_CELL) != Constants.DEAD_CELL

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                updateController.put(x, y, currentGen.getValue(x, y))
            } else if (!isAlive && neighbors == 3) {
                updateController.put(x, y, Constants.DEFAULT_CELL_STATE)
            }
        }
    }

}
package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.calmperson.cellularengine.contoller.UpdateController;
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;


import java.util.PrimitiveIterator;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet;
import kotlinx.coroutines.CoroutineScope;

public class GameOfLife extends Rule {

    public GameOfLife(
            UpdateController updateController,
            CoroutineScope coroutineScope,
            int bufferChunkSize
    ) {
        super(updateController, coroutineScope, bufferChunkSize);
    }

    @Override
    protected void step(SpatialGrid currentGen) {
        getNextGenBuffer().clear();
        getCandidatesBuffer().clear();

        LongOpenHashBigSet candidates = getCandidatesBuffer();
        PrimitiveIterator.OfLong iterator = currentGen.getCells().iterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            int x = getX(key);
            int y = getY(key);
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    candidates.add(pack(x + i, y + j));
                }
            }
        }

        MutableSpatialGrid nextGenBuffer = getNextGenBuffer();
        LongIterator candidatesIterator = candidates.longIterator();
        while (candidatesIterator.hasNext()) {
            long key = candidatesIterator.nextLong();
            int x = getX(key);
            int y = getY(key);
            int neighbors = countNeighbors(currentGen, x, y);
            boolean isAlive = currentGen.getValueOrDefault(x, y, DEAD_CELL) != DEAD_CELL;

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                nextGenBuffer.put(x, y, currentGen.getValue(x, y));
            } else if (!isAlive && neighbors == 3) {
                nextGenBuffer.put(x, y, DEFAULT_CELL_STATE);
            }

        }
        update();
    }

    private int countNeighbors(SpatialGrid grid, int x, int y) {
        int count = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                if (grid.getValueOrDefault(x + i, y + j, DEAD_CELL) != DEAD_CELL) count++;
            }
        }
        return count;
    }

}

package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public class GameOfLife implements Rule {

    private final CoordinateAdapter adapter = new CoordinateAdapter();
    private final RuleBuffer buffer;

    public GameOfLife(RuleBuffer buffer) {
        this.buffer = buffer;
    }

    @Override
    public void step(SpatialGrid currentGen, LongOpenHashSet candidates) {

        for (long key : candidates) {
            int x = adapter.getX(key);
            int y = adapter.getY(key);
            int neighbors = countNeighbors(currentGen, x, y);
            boolean isAlive = currentGen.getValueOrDefault(x, y, DEAD_CELL) != DEAD_CELL;
            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                buffer.put(x, y, currentGen.getValue(x, y));
            } else if (!isAlive && neighbors == 3) {
                buffer.put(x, y, DEFAULT_CELL_STATE);
            }
        }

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

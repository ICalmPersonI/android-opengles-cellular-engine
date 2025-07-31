package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.calmperson.cellularengine.adapter.RuleCellStateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public class GameOfLife implements Rule {

    private final RuleCellStateAdapter adapter = new RuleCellStateAdapter();
    private final RuleBuffer buffer;

    public GameOfLife(RuleBuffer buffer) {
        this.buffer = buffer;
    }

    @Override
    public void step(SpatialGrid currentGen, LongOpenHashSet candidates) {
        LongIterator iterator = candidates.longIterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();

            int x = adapter.getX(key);
            int y = adapter.getY(key);
            short state = adapter.getState(key);

            int neighbors = currentGen.countNeighbors(x, y);
            boolean isAlive = state != DEAD_CELL;

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                buffer.put(x, y, state);
            } else if (!isAlive && neighbors == 3) {
                buffer.put(x, y, DEFAULT_CELL_STATE);
            }
        }
    }

}

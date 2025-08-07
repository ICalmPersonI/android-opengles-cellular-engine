package com.calmperson.cellularengine.engine.grid.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.engine.grid.GridUpdateBuffer;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;


public class GameOfLife implements GridRule {

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();
    private final GridUpdateBuffer buffer;

    public GameOfLife(GridUpdateBuffer buffer) {
        this.buffer = buffer;
    }

    @Override
    public final void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize) {
        for (int i = 0; i < candidatesBufferSize; i++) {
            long key = candidates[i];

            int x = coordinateAdapter.getX(key);
            int y = coordinateAdapter.getY(key);

            long packed = currentGen.getCellState(x, y);
            int neighbors = (int) (packed >>> 16);
            byte state = (byte) (packed & 0xFF);

            boolean  isAlive = state != DEAD_CELL;

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                buffer.put(x, y, state);
            } else if (!isAlive && neighbors == 3) {
                buffer.put(x, y, DEFAULT_CELL_STATE);
            }

        }
    }

}

package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.contoller.UpdateBuffer;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public class Rule30 implements Rule {

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();
    private final UpdateBuffer buffer;

    public Rule30(UpdateBuffer buffer) {
        this.buffer = buffer;
    }

    @Override
    public void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize) {
        for (int i = 0; i < candidatesBufferSize; i++) {
            long key = candidates[i];

            int x = coordinateAdapter.getX(key);
            int y = coordinateAdapter.getY(key);

            short left = currentGen.getValueOrDefault(x - 1, y - 1, DEAD_CELL);
            short center = currentGen.getValueOrDefault(x, y - 1, DEAD_CELL);
            short right = currentGen.getValueOrDefault(x + 1, y - 1, DEAD_CELL);

            int pattern = (left << 2) | (center << 1) | right;
            short result = ((30 >> pattern) & 1) == 1 ? DEFAULT_CELL_STATE : DEAD_CELL;
            buffer.put(x, y + 1, result);
            buffer.put(x, y, result);
        }
    }

}

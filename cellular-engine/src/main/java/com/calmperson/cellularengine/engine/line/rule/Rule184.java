package com.calmperson.cellularengine.engine.line.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.engine.line.LineUpdateBuffer;

public class Rule184 implements LineRule {

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();
    private final LineUpdateBuffer buffer;
    private final byte[][][] condition;

    public Rule184(LineUpdateBuffer buffer) {
        this.buffer = buffer;
        this.condition = new byte[8][8][8];
        condition[1][1][1] = DEFAULT_CELL_STATE;
        condition[1][0][1] = DEFAULT_CELL_STATE;
        condition[1][0][0] = DEFAULT_CELL_STATE;
        condition[0][1][1] = DEFAULT_CELL_STATE;
    }

    @Override
    public final void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize) {
        for (int i = 0; i < candidatesBufferSize; i++) {
            long key = candidates[i];

            int x = coordinateAdapter.getX(key);
            int y = coordinateAdapter.getY(key);

            byte left = currentGen.getValueOrDefault(x - 1, y, DEAD_CELL);
            byte center = currentGen.getValueOrDefault(x, y, DEAD_CELL);
            byte right = currentGen.getValueOrDefault(x + 1, y, DEAD_CELL);

            buffer.put(x, y + 1, condition[left][center][right]);
        }
    }
}

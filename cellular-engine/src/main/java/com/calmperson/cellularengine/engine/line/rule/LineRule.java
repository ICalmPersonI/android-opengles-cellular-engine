package com.calmperson.cellularengine.engine.line.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.engine.core.UpdateBuffer;
import com.calmperson.cellularengine.engine.line.Direction;

public abstract class LineRule  {

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();
    protected final byte[][][] condition = new byte[8][8][8];
    private final UpdateBuffer buffer;

    public LineRule(UpdateBuffer buffer) {
        this.buffer = buffer;
    }

    public final void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize, Direction direction) {
        for (int i = 0; i < candidatesBufferSize; i++) {
            long key = candidates[i];
            int x = coordinateAdapter.getX(key);
            int y = coordinateAdapter.getY(key);
            byte left, center, right;
            if (direction == Direction.LEFT || direction == Direction.RIGHT) {
                left = currentGen.getValueOrDefault(x, y - 1, DEAD_CELL);
                center = currentGen.getValueOrDefault(x, y, DEAD_CELL);
                right = currentGen.getValueOrDefault(x, y + 1, DEAD_CELL);
            } else {
                left = currentGen.getValueOrDefault(x - 1, y, DEAD_CELL);
                center = currentGen.getValueOrDefault(x, y, DEAD_CELL);
                right = currentGen.getValueOrDefault(x + 1, y, DEAD_CELL);
            }
            buffer.put(x + direction.getX(), y + direction.getY(), condition[left][center][right]);
        }
    }
}

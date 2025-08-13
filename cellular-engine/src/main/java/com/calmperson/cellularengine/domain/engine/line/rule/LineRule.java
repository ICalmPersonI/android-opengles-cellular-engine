package com.calmperson.cellularengine.domain.engine.line.rule;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;

import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.engine.core.UpdateBuffer;
import com.calmperson.cellularengine.domain.engine.line.Direction;

public abstract class LineRule  {

    protected final byte[][][] condition = new byte[8][8][8];
    private final UpdateBuffer buffer;

    public LineRule(UpdateBuffer buffer) {
        this.buffer = buffer;
    }

    public final void step(SpatialGrid currentGen, long[] candidates, int candidatesBufferSize, Direction direction) {
        for (int i = 0; i < candidatesBufferSize; i++) {
            long key = candidates[i];
            int x = getX(key);
            int y = getY(key);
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

package com.calmperson.cellularengine.domain.engine.core;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.domain.simulation.PendingCell;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer;


import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class UpdateBufferController {

    private final DoubleBuffer<MutableSpatialGrid> doubleBuffer;
    private final UpdateBuffer updateBuffer;

    public UpdateBufferController(
            DoubleBuffer<MutableSpatialGrid> doubleBuffer,
            UpdateBuffer updateBuffer
    ) {
        this.doubleBuffer = doubleBuffer;
        this.updateBuffer = updateBuffer;
    }

    public void update() {
        doubleBuffer.getPendingBuffer().copy(updateBuffer);
        doubleBuffer.swap();
    }

    public final SpatialGrid getCurrentGen() {
        return doubleBuffer.getActive();
    }

    public final void addCells(ObjectArrayList<PendingCell> cells) {
        updateBuffer.copyFrom(doubleBuffer.getActive());
        for (int i = 0; i < cells.size(); i++) {
            PendingCell cell = cells.get(i);
            if (cell.getState() == null) {
                //Remove cell
                updateBuffer.put(cell.getX(), cell.getY(), DEAD_CELL);
                continue;
            }
            updateBuffer.put(cell.getX(), cell.getY(), cell.getState());
        }
        doubleBuffer.getPendingBuffer().replace(updateBuffer);
        doubleBuffer.swap();
    }

}

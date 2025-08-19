package com.calmperson.cellularengine.domain.spatialgrid

import com.calmperson.cellularengine.domain.doublebuffer.ThreadSafeDoubleBuffer

public class SpatialGridDoubleBuffer(
    gridWidth: Int, gridHeight: Int, chunkSize: Int,
) : ThreadSafeDoubleBuffer<SpatialGrid, MutableSpatialGrid>() {

    override var active: MutableSpatialGrid = MutableSpatialGrid(gridWidth, gridHeight, chunkSize)
    override var pending: MutableSpatialGrid = MutableSpatialGrid(gridWidth, gridHeight, chunkSize)

    override fun swap() {
        if (!hasChanged.get()) return

        active.replace(pending)
        hasRead.set(true)
        hasChanged.set(false)
    }

    override fun update() {
        hasRead.set(false)
        hasChanged.set(true)
    }

    /*
    public final void addCells(ObjectArrayList<PendingCell> cells) {
        mutableSpatialGrid.copyFrom(doubleBuffer.getActive());
        for (int i = 0; i < cells.size(); i++) {
            PendingCell cell = cells.get(i);
            if (cell.getState() == null) {
                //Remove cell
                mutableSpatialGrid.put(cell.getX(), cell.getY(), DEAD_CELL);
                continue;
            }
            mutableSpatialGrid.put(cell.getX(), cell.getY(), cell.getState());
        }
        doubleBuffer.getPendingBuffer().replace(mutableSpatialGrid);
        doubleBuffer.swap();
    }
     */
}
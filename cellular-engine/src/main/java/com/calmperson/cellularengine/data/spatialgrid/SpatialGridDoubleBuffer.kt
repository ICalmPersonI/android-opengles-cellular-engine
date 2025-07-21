package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL_VALUE;

import com.calmperson.cellularengine.contoller.PendingCell;
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer;

import java.util.concurrent.atomic.AtomicReference;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class SpatialGridDoubleBuffer extends DoubleBuffer<MutableSpatialGrid> {

    private static final long DEFAULT_CELL_DATA_VALUE = 72057591890411279L;

    private final AtomicReference<MutableSpatialGrid> current = new AtomicReference<>(new MutableSpatialGrid(CHUNK_SIZE));
    private MutableSpatialGrid next = new MutableSpatialGrid(CHUNK_SIZE);

    @Override
    public void update(long[] coordinates) {
        next.clear();
        for (int i = 0; i < coordinates.length; i++) {
            long key = coordinates[i];
            if (key == DEAD_CELL_VALUE) continue;
            long value = DEFAULT_CELL_DATA_VALUE;

            next.put(key, value);
        }
        swap();
    }

    @Override
    public void update(long[] coordinates, ObjectArrayList<PendingCell> additional) {
        next.clear();
        for (int i = 0; i < coordinates.length; i++) {
            long key = coordinates[i];
            if (key == DEAD_CELL_VALUE) continue;
            long value = DEFAULT_CELL_DATA_VALUE;
            next.put(key, value);
        }

        for (PendingCell cell : additional) {
            if (cell.getData() == null) {
                next.remove(cell.getX(), cell.getY());
                continue;
            }
            next.put(cell.getX(), cell.getY(), cell.getData());
        }
        swap();
    }

    @Override
    public MutableSpatialGrid get() {
        return current.get();
    }

    @Override
    protected void setCurrent(MutableSpatialGrid spatialGrid) {
        current.set(spatialGrid);
    }

    @Override
    protected MutableSpatialGrid getNext() {
        return next;
    }

    @Override
    protected void setNext(MutableSpatialGrid spatialGrid) {
        next = spatialGrid;
    }
}

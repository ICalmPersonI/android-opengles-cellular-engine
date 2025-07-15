package com.calmperson.cellularengine.data.celldataholder;

import static com.calmperson.cellularengine.rule.Rule.DEAD_CELL_VALUE;

import com.calmperson.cellularengine.contoller.PendingCell;
import com.calmperson.cellularengine.doublebuffer.DoubleBuffer;

import java.util.concurrent.atomic.AtomicReference;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;

public class CellDataHolderDoubleBuffer extends DoubleBuffer<MutableCellDataHolder> {

    private static final long DEFAULT_CELL_DATA_VALUE = 72057591890411279L;

    private final AtomicReference<MutableCellDataHolder> current = new AtomicReference<>(new MutableCellDataHolder());
    private MutableCellDataHolder next = new MutableCellDataHolder();

    @Override
    public void update(long[] coordinates) {
        next.clear();
        for (int i = 0; i < coordinates.length; i++) {
            long key = coordinates[i];
            if (key == DEAD_CELL_VALUE) continue;
            long value = current.get().contains(key) ? DEFAULT_CELL_DATA_VALUE : current.get().get(key);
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
            long value = current.get().contains(key) ? DEFAULT_CELL_DATA_VALUE : current.get().get(key);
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
    public MutableCellDataHolder getCurrent() {
        return current.get();
    }

    @Override
    protected void setCurrent(MutableCellDataHolder mutableCellDataHolder) {
        current.set(mutableCellDataHolder);
    }

    @Override
    protected MutableCellDataHolder getNext() {
        return next;
    }

    @Override
    protected void setNext(MutableCellDataHolder mutableCellDataHolder) {
        next = mutableCellDataHolder;
    }
}

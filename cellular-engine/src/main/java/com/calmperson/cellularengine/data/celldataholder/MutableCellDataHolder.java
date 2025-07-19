package com.calmperson.cellularengine.data.celldataholder;


import com.calmperson.cellularengine.adapter.CellDataLongAdapter;
import com.calmperson.cellularengine.adapter.CoordinateLongAdapter;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;

/**
 * This class is not thread-safe.
 */
public class MutableCellDataHolder  implements CellDataHolder {

    private final Long2LongMap data = new Long2LongOpenHashMap();
    private final CellDataLongAdapter cellDataLongAdapter = new CellDataLongAdapter();
    private final CoordinateLongAdapter coordinateLongAdapter = new CoordinateLongAdapter();

    @Override
    public long get(long key) {
        return data.get(key);
    }

    @Override
    public long get(int x, int y) {
        long key = coordinateLongAdapter.pack(x, y);
        return data.get(key);
    }

    @Override
    public boolean contains(long key) {
        return data.containsKey(key);
    }

    @Override
    public boolean contains(int x, int y) {
        long key = coordinateLongAdapter.pack(x, y);
        return data.containsKey(key);
    }

    public void put(int x, int y, long value) {
        long key = coordinateLongAdapter.pack(x, y);
        data.put(key, value);
    }

    public void put(long key, long value) {
        data.put(key, value);
    }

    public void put(int x, int y, CellData value) {
        long key = coordinateLongAdapter.pack(x, y);
        data.put(key, cellDataLongAdapter.pack(value));
    }

    public void put(long key, CellData value) {
        data.put(key, cellDataLongAdapter.pack(value));
    }

    public void remove(long key) {
        data.remove(key);
    }

    public void remove(int x, int y) {
        long key = coordinateLongAdapter.pack(x, y);
        data.remove(key);
    }

    public void clear() {
        data.clear();
    }

}

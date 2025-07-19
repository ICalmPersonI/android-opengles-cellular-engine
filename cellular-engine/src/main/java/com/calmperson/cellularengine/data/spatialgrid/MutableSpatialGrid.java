package com.calmperson.cellularengine.data.spatialgrid;

import com.calmperson.cellularengine.adapter.CoordinateLongAdapter;

import java.util.Arrays;

import it.unimi.dsi.fastutil.longs.Long2BooleanMap;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {

    private final int chunkSize;

    public MutableSpatialGrid(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    private final Long2ObjectMap<boolean[]> chunks = new Long2ObjectOpenHashMap<>();
    private final Long2BooleanMap cells = new Long2BooleanOpenHashMap(); // Only for read

    private final CoordinateLongAdapter longAdapter = new CoordinateLongAdapter();


    @Override
    public boolean get(int globalX, int globalY) {
        long key = longAdapter.pack(globalX, globalY);
        return cells.get(key);
    }

    @Override
    public boolean[] getChunk(int globalX, int globalY) {
        long key = longAdapter.pack(globalX, globalY);
        return chunks.get(key);
    }

    @Override
    public boolean[] getChunk(long key) {
        return chunks.get(key);
    }

    @Override
    public boolean containsChunk(int globalX, int globalY) {
        long key = longAdapter.pack(globalX, globalY);
        return chunks.containsKey(key);
    }

    @Override
    public boolean containsChunk(long key) {
        return chunks.containsKey(key);
    }

    @Override
    public Long2BooleanMap getAll() {
        return cells;
    }

    public void put(int globalX, int globalY) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) {
            chunks.put(chunkKey, createChunk());
        }
        boolean[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, longAdapter.getX(chunkKey), longAdapter.getY(chunkKey));
        chunk[index] = true;

        long cellKey = longAdapter.pack(globalX, globalY);
        cells.put(cellKey, true);
    }

    public void put(long coordinates) {
        int globalX = longAdapter.getX(coordinates);
        int globalY = longAdapter.getY(coordinates);
        put(globalX, globalY);
    }

    public void remove(int globalX, int globalY) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) return;

        boolean[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, longAdapter.getX(chunkKey), longAdapter.getY(chunkKey));
        chunk[index] = false;

        long cellKey = longAdapter.pack(globalX, globalY);
        cells.remove(cellKey);
    }

    public void remove(long coordinates) {
        int globalX = longAdapter.getX(coordinates);
        int globalY = longAdapter.getY(coordinates);
        remove(globalX, globalY);
    }

    public void clear() {
        for (boolean[] chunk : chunks.values()) {
            Arrays.fill(chunk, false);
        }
        cells.clear();
    }

    private boolean[] createChunk() {
        return new boolean[chunkSize * chunkSize];
    }

    private long getChunkKey(int globalX, int globalY) {
        return longAdapter.pack(Math.floorDiv(globalX, chunkSize), Math.floorDiv(globalY, chunkSize));
    }

    private int localIndex(int globalX, int globalY, int chunkX, int chunkY) {
        int localX = globalX - chunkX * chunkSize;
        int localY = globalY - chunkY * chunkSize;
        return localX + localY * chunkSize;
    }
}

package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL_VALUE;

import com.calmperson.cellularengine.adapter.CellDataLongAdapter;
import com.calmperson.cellularengine.adapter.CoordinateLongAdapter;
import com.calmperson.cellularengine.data.celldataholder.CellData;

import java.util.Arrays;

import it.unimi.dsi.fastutil.longs.Long2LongMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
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

    private final Long2ObjectMap<long[]> chunks = new Long2ObjectOpenHashMap<>();
    private final Long2LongMap cells = new Long2LongOpenHashMap(); // Only for read

    private final CoordinateLongAdapter coordinateAdapter = new CoordinateLongAdapter();
    private final CellDataLongAdapter cellDataAdapter = new CellDataLongAdapter();


    @Override
    public long get(int globalX, int globalY) {
        long key = coordinateAdapter.pack(globalX, globalY);
        return cells.get(key);
    }

    @Override
    public long get(long key) {
        return get(coordinateAdapter.getX(key), coordinateAdapter.getY(key));
    }

    @Override
    public long[] getChunk(int globalX, int globalY) {
        long key = coordinateAdapter.pack(globalX, globalY);
        return chunks.get(key);
    }

    @Override
    public long[] getChunk(long key) {
        return chunks.get(key);
    }

    @Override
    public boolean containsChunk(int x, int y) {
        long key = coordinateAdapter.pack(x, y);
        return chunks.containsKey(key);
    }

    @Override
    public boolean containsChunk(long key) {
        return chunks.containsKey(key);
    }

    @Override
    public boolean containsValue(int globalX, int globalY) {
        long key = coordinateAdapter.pack(globalX, globalY);
        return cells.containsKey(key);
    }

    @Override
    public boolean containsValue(long key) {
        return cells.containsKey(key);
    }

    @Override
    public Long2LongMap getAll() {
        return cells;
    }

    public void put(int globalX, int globalY, CellData value) {
        put(globalX, globalY, cellDataAdapter.pack(value));
    }

    public void put(int globalX, int globalY, long value) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) {
            chunks.put(chunkKey, createChunk());
        }
        long[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, coordinateAdapter.getX(chunkKey), coordinateAdapter.getY(chunkKey));
        chunk[index] = value;

        long cellKey = coordinateAdapter.pack(globalX, globalY);
        cells.put(cellKey, value);
    }

    public void put(long coordinates, long value) {
        int globalX = coordinateAdapter.getX(coordinates);
        int globalY = coordinateAdapter.getY(coordinates);
        put(globalX, globalY, value);
    }

    public void remove(int globalX, int globalY) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) return;

        long[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, coordinateAdapter.getX(chunkKey), coordinateAdapter.getY(chunkKey));
        chunk[index] = DEAD_CELL_VALUE;

        long cellKey = coordinateAdapter.pack(globalX, globalY);
        cells.remove(cellKey);
    }

    public void remove(long coordinates) {
        int globalX = coordinateAdapter.getX(coordinates);
        int globalY = coordinateAdapter.getY(coordinates);
        remove(globalX, globalY);
    }

    public void clear() {
        for (long[] chunk : chunks.values()) {
            Arrays.fill(chunk, DEAD_CELL_VALUE);
        }
        cells.clear();
    }

    private long[] createChunk() {
        long[] chunk = new long[chunkSize * chunkSize];
        Arrays.fill(chunk, DEAD_CELL_VALUE);
        return chunk;
    }

    private long getChunkKey(int globalX, int globalY) {
        return coordinateAdapter.pack(Math.floorDiv(globalX, chunkSize), Math.floorDiv(globalY, chunkSize));
    }

    private int localIndex(int globalX, int globalY, int chunkX, int chunkY) {
        int localX = globalX - chunkX * chunkSize;
        int localY = globalY - chunkY * chunkSize;
        return localX + localY * chunkSize;
    }
}

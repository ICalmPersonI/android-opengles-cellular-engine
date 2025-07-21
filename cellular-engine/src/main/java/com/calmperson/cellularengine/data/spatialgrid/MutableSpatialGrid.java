package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CellDataLongAdapter;
import com.calmperson.cellularengine.adapter.CoordinateLongAdapter;
import com.calmperson.cellularengine.data.celldataholder.CellData;

import java.util.Arrays;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet;
import it.unimi.dsi.fastutil.longs.LongSet;

/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {

    private final int chunkSize;

    public MutableSpatialGrid(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    private final Long2ObjectMap<long[]> chunks = new Long2ObjectOpenHashMap<>();
    private final LongOpenHashBigSet cells = new LongOpenHashBigSet();

    private final CoordinateLongAdapter coordinateAdapter = new CoordinateLongAdapter();
    private final CellDataLongAdapter cellDataAdapter = new CellDataLongAdapter();


    @Override
    public long getValue(int globalX, int globalY) {
        long chunkKey = getChunkKey(globalX, globalY);
        long[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, chunkKey);
        return chunk[index];
    }

    @Override
    public long getValueOrDefault(int globalX, int globalY, long d) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) return d;
        long[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, chunkKey);
        return chunk[index];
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

    public long[] getOrCreateChunk(long key) {
        if (!chunks.containsKey(key)) {
            long[] chunk = createChunk();
            chunks.put(key, chunk);
            return chunk;
        } else {
            return chunks.get(key);
        }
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
    public LongSet getCells() {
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
        int index = localIndex(globalX, globalY, chunkKey);
        chunk[index] = value;

        cells.add(coordinateAdapter.pack(globalX, globalY));
    }

    public void remove(int globalX, int globalY) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) return;

        long[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, chunkKey);
        chunk[index] = DEAD_CELL;

        cells.remove(coordinateAdapter.pack(globalX, globalY));
    }

    public void fillSet(LongSet set) {
        cells.clear();
        cells.addAll(set);
    }

    public void copyTo(MutableSpatialGrid to) {
        LongIterator iterator = chunks.keySet().longIterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            System.arraycopy(chunks.get(key), 0, to.getOrCreateChunk(key), 0, chunkSize * chunkSize);
            to.fillSet(cells);

        }
    }

    public void clear() {
        for (long[] chunk : chunks.values()) {
            Arrays.fill(chunk, DEAD_CELL);
        }
        cells.clear();
    }

    private long[] createChunk() {
        long[] chunk = new long[chunkSize * chunkSize];
        Arrays.fill(chunk, DEAD_CELL);
        return chunk;
    }

    private long getChunkKey(int globalX, int globalY) {
        return coordinateAdapter.pack(Math.floorDiv(globalX, chunkSize), Math.floorDiv(globalY, chunkSize));
    }

    private int localIndex(int globalX, int globalY, long chunkKey) {
        int localX = globalX - coordinateAdapter.getX(chunkKey) * chunkSize;
        int localY = globalY - coordinateAdapter.getY(chunkKey) * chunkSize;
        return localX + localY * chunkSize;
    }
}

package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;


/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {

    private final int chunkSize;

    public MutableSpatialGrid(int chunkSize) {
        this.chunkSize = chunkSize;
    }

    private final Long2ObjectOpenHashMap<SpatialGridChunk> chunks = new Long2ObjectOpenHashMap<>();
    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();


    @Override
    public short getValue(int globalX, int globalY) {
        long chunkKey = getChunkKey(globalX, globalY);
        SpatialGridChunk chunk = chunks.get(chunkKey);
        return chunk.get(localX(globalX, chunkKey), localY(globalY, chunkKey));
    }

    @Override
    public short getValueOrDefault(int globalX, int globalY, short def) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) return def;
        SpatialGridChunk chunk = chunks.get(chunkKey);
        return chunk.get(localX(globalX, chunkKey), localY(globalY, chunkKey));
    }

    @Override
    public SpatialGridChunk getChunk(int globalX, int globalY) {
        long key = coordinateAdapter.pack(globalX, globalY);
        return chunks.get(key);
    }

    @Override
    public SpatialGridChunk getChunk(long key) {
        return chunks.get(key);
    }

    public SpatialGridChunk getOrCreateChunk(long key) {
        if (chunks.containsKey(key)) return chunks.get(key);
        SpatialGridChunk chunk = new SpatialGridChunk(chunkSize);
        chunks.put(key, chunk);
        return chunk;
    }

    @Override
    public boolean containsChunk(int chunkX, int chunkY) {
        long key = coordinateAdapter.pack(chunkX, chunkY);
        return chunks.containsKey(key);
    }

    @Override
    public boolean containsChunk(long key) {
        return chunks.containsKey(key);
    }


    @Override
    public long[] getChunkKeys() {
        return chunks.keySet().toLongArray();
    }

    public void put(int globalX, int globalY, short value) {
        long chunkKey = getChunkKey(globalX, globalY);
        SpatialGridChunk chunk = getOrCreateChunk(chunkKey);
        int x = localX(globalX, chunkKey);
        int y = localY(globalY, chunkKey);
        chunk.put(x, y, value);
    }

    public void remove(int globalX, int globalY) {
        put(globalX, globalY, DEAD_CELL);
    }

    public void copyTo(MutableSpatialGrid to) {
        LongIterator iterator = chunks.keySet().longIterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            to.getOrCreateChunk(key).repaceWith(chunks.get(key));
        }
    }

    public void clear() {
        for (SpatialGridChunk chunk : chunks.values()) {
            chunk.clear();
        }
    }

    private long getChunkKey(int globalX, int globalY) {
        return coordinateAdapter.pack(Math.floorDiv(globalX, chunkSize), Math.floorDiv(globalY, chunkSize));
    }

    private int localX(int globalX, long chunkKey) {
        return globalX - coordinateAdapter.getX(chunkKey) * chunkSize;
    }

    private int localY(int globalY, long chunkKey) {
        return globalY - coordinateAdapter.getY(chunkKey) * chunkSize;
    }

}

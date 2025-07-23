package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.tilearray.TileArray;

import java.util.Arrays;

import it.unimi.dsi.fastutil.longs.Long2BooleanMap;
import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;

/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {

    private final int chunkSize;
    //private final TileArray cells;

    public MutableSpatialGrid(int chunkSize) {
        this.chunkSize = chunkSize;
        //this.cells = new TileArray(chunkSize);
    }

    private final Long2ObjectMap<short[]> chunks = new Long2ObjectOpenHashMap<>();
    private final Long2BooleanMap isDirty = new Long2BooleanOpenHashMap();
    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();


    @Override
    public short getValue(int globalX, int globalY) {
        long chunkKey = getChunkKey(globalX, globalY);
        short[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, chunkKey);
        return chunk[index];
    }

    @Override
    public short getValueOrDefault(int globalX, int globalY, short def) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) return def;
        short[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, chunkKey);
        return chunk[index];
    }

    @Override
    public short[] getChunk(int globalX, int globalY) {
        long key = coordinateAdapter.pack(globalX, globalY);
        return chunks.get(key);
    }

    @Override
    public short[] getChunk(long key) {
        return chunks.get(key);
    }

    public short[] getOrCreateChunk(long key) {
        short[] chunk;
        if (!chunks.containsKey(key)) {
            chunk = createChunk();
            chunks.put(key, chunk);
            isDirty.put(key, true);
        } else {
            chunk = chunks.get(key);
        }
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
    public boolean isChunkDirty(int chunkX, int chunkY) {
        long key = coordinateAdapter.pack(chunkX, chunkY);
        return isDirty.getOrDefault(key, false);
    }

    @Override
    public void markChunkClean(int chunkX, int chunkY) {
        long key = coordinateAdapter.pack(chunkX, chunkY);
        isDirty.put(key, false);
    }

    @Override
    public TileArray getCells() {
        //return cells;
        return null;
    }

    public void put(int globalX, int globalY, short cellSate) {
        long chunkKey = getChunkKey(globalX, globalY);
        short[] chunk = getOrCreateChunk(chunkKey);
        int index = localIndex(globalX, globalY, chunkKey);
        chunk[index] = cellSate;

        isDirty.put(chunkKey, true);
        //cells.add(coordinateAdapter.pack(globalX, globalY));
    }

    public void remove(int globalX, int globalY) {
        long chunkKey = getChunkKey(globalX, globalY);
        if (!chunks.containsKey(chunkKey)) return;

        short[] chunk = chunks.get(chunkKey);
        int index = localIndex(globalX, globalY, chunkKey);
        chunk[index] = DEAD_CELL;

        //cells.remove(coordinateAdapter.pack(globalX, globalY));
    }

    public void fillSet(TileArray array) {
        //cells.clear();
        //cells.addAll(array);
    }

    public void copyTo(MutableSpatialGrid to) {
        LongIterator iterator = chunks.keySet().longIterator();
        while (iterator.hasNext()) {
            long key = iterator.nextLong();
            System.arraycopy(chunks.get(key), 0, to.getOrCreateChunk(key), 0, chunkSize * chunkSize);
            //to.fillSet(cells);

        }
    }

    public void clear() {
        for (short[] chunk : chunks.values()) {
            Arrays.fill(chunk, DEAD_CELL);
        }
        isDirty.clear();
        //cells.clear();
    }

    private short[] createChunk() {
        short[] chunk = new short[chunkSize * chunkSize];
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

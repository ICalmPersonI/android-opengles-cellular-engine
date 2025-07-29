package com.calmperson.cellularengine.data.spatialgrid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;


/**
 * This class is not thread-safe.
 */
public class MutableSpatialGrid implements SpatialGrid {

    private final int chunkSize;
    private final SpatialGridChunk[][] chunks;

    public MutableSpatialGrid(int chunkSize) {
        this.chunkSize = chunkSize;
        this.chunks = new SpatialGridChunk[61][61];
        for (int x = 0; x < chunks.length; x++) {
            for (int y = 0; y < chunks.length; y++) {
                chunks[x][y] = new SpatialGridChunk(chunkSize);
            }
        }
    }

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();


    @Override
    public short getValue(int globalX, int globalY) {
        int chunkX = chunkX(globalX);
        int chunkY = chunkY(globalY);
        SpatialGridChunk chunk = chunks[chunkX + 30][chunkY + 30];
        return chunk.get(localX(globalX, chunkX), localY(globalY, chunkY));
    }

    @Override
    public short getValueOrDefault(int globalX, int globalY, short def) {
        short value = getValue(globalX, globalY);
        return value == DEAD_CELL ? def : value;
    }

    @Override
    public SpatialGridChunk getChunk(int chunkX, int chunkY) {
        return chunks[chunkX + 30][chunkY + 30];
    }

    @Override
    public SpatialGridChunk getChunk(long key) {
        return getChunk(coordinateAdapter.getX(key), coordinateAdapter.getY(key));
    }

    /*
    public SpatialGridChunk getOrCreateChunk(long key) {
        if (chunks.containsKey(key)) return chunks.get(key);
        SpatialGridChunk chunk = new SpatialGridChunk(chunkSize);
        chunks.put(key, chunk);
        return chunk;
    }

     */

    @Override
    public boolean containsChunk(int chunkX, int chunkY) {
        return chunkX >= -30 && chunkX <= 30 && chunkY >= -30 && chunkY <= 30;
    }

    @Override
    public boolean containsChunk(long key) {
        return containsChunk(coordinateAdapter.getX(key), coordinateAdapter.getY(key));
    }

    public void put(int globalX, int globalY, short value) {
        int chunkX = chunkX(globalX);
        int chunkY = chunkY(globalY);
        SpatialGridChunk chunk = chunks[chunkX + 30][chunkY + 30];
        chunk.put(localX(globalX, chunkX), localY(globalY, chunkY), value);
    }

    public void remove(int globalX, int globalY) {
        put(globalX, globalY, DEAD_CELL);
    }

    public void copyTo(MutableSpatialGrid to) {
        for (int x = 0; x < chunks.length; x++) {
            for (int y = 0; y < chunks.length; y++) {
                to.getChunk(x - 30, y - 30).repaceWith(chunks[x][y]);
            }
        }
    }

    public void clear() {
        for (int x = 0; x < chunks.length; x++) {
            for (int y = 0; y < chunks.length; y++) {
                chunks[x][y].clear();
            }
        }
    }

    private int chunkX(int globalX) {
        return Math.floorDiv(globalX, chunkSize);
    }

    private int chunkY(int globalY) {
        return Math.floorDiv(globalY, chunkSize);
    }

    private int localX(int globalX, int chunkX) {
        return globalX - chunkX * chunkSize;
    }

    private int localY(int globalY, int chunkY) {
        return globalY - chunkY * chunkSize;
    }

}

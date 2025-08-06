package com.calmperson.cellularengine.rule.gameoflife;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.rule.Collector;

public class ChunkCollector implements Collector {

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();

    private final boolean[] EMPTY_WAS_ADDED_ARRAY;

    private final long[] buffer;
    private final boolean[] wasAdded;
    private int bIndex;

    public ChunkCollector() {
        this.buffer = new long[CHUNK_SIZE * CHUNK_SIZE * 9];
        this.wasAdded = new boolean[CHUNK_SIZE * CHUNK_SIZE];
        this.EMPTY_WAS_ADDED_ARRAY = new boolean[CHUNK_SIZE * CHUNK_SIZE];
        this.bIndex = 0;
    }

    @Override
    public void collect(SpatialGrid grid, int chunkX, int chunkY) {
        byte[] chunk = grid.getChunk(chunkX, chunkY);
        if (grid.isChunkStable(chunkX, chunkY)) return;

        for (int x = 2; x < CHUNK_SIZE - 2; x++) {
            for (int y = 2; y < CHUNK_SIZE - 2; y++) {
                if (chunk[y * CHUNK_SIZE + x] == DEAD_CELL) continue;
                addCandidatesToBuffer(chunkX, chunkY, x, y);
            }
        }
    }

    @Override
    public long[] getBuffer() {
        return buffer;
    }

    @Override
    public int getBufferSize() {
        return bIndex;
    }

    @Override
    public void clear() {
        System.arraycopy(EMPTY_WAS_ADDED_ARRAY, 0, wasAdded, 0, CHUNK_SIZE * CHUNK_SIZE);
        bIndex = 0;
    }

    private void addCandidatesToBuffer(int chunkX, int chunkY, int x, int y) {
        int topLeftIndex     = (y - 1) * CHUNK_SIZE + (x - 1);
        int topIndex         = (y - 1) * CHUNK_SIZE + x;
        int topRightIndex    = (y - 1) * CHUNK_SIZE + (x + 1);

        int leftIndex        = y * CHUNK_SIZE + (x - 1);
        int centerIndex      = y * CHUNK_SIZE + x;
        int rightIndex       = y * CHUNK_SIZE + (x + 1);

        int bottomLeftIndex  = (y + 1) * CHUNK_SIZE + (x - 1);
        int bottomIndex      = (y + 1) * CHUNK_SIZE + x;
        int bottomRightIndex = (y + 1) * CHUNK_SIZE + (x + 1);

        int worldX = chunkX * CHUNK_SIZE + x;
        int worldY = chunkY * CHUNK_SIZE + y;

        if (!wasAdded[topLeftIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY - 1);
            wasAdded[topLeftIndex] = true;
        }
        if (!wasAdded[topIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY - 1);
            wasAdded[topIndex] = true;
        }
        if (!wasAdded[topRightIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY - 1);
            wasAdded[topRightIndex] = true;
        }

        if (!wasAdded[leftIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY);
            wasAdded[leftIndex] = true;
        }
        if (!wasAdded[centerIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY);
            wasAdded[centerIndex] = true;
        }
        if (!wasAdded[rightIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY);
            wasAdded[rightIndex] = true;
        }

        if (!wasAdded[bottomLeftIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY + 1);
            wasAdded[bottomLeftIndex] = true;
        }
        if (!wasAdded[bottomIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY + 1);
            wasAdded[bottomIndex] = true;
        }
        if (!wasAdded[bottomRightIndex]) {
            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY + 1);
            wasAdded[bottomRightIndex] = true;
        }
    }
}

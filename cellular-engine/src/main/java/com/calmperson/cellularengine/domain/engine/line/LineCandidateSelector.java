package com.calmperson.cellularengine.domain.engine.line;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.engine.CandidateSelector;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;

public class LineCandidateSelector implements CandidateSelector {
    @Override
    public long[] getBuffer() {
        return new long[0];
    }

    @Override
    public int getBufferSize() {
        return 0;
    }

    @Override
    public void clear() {

    }
    /*
    private final boolean[] EMPTY_WAS_ADDED_ARRAY;


    private final int gridSize;
    private final int chunkSize;

    private final int offset;

    private final boolean[] wasAdded;
    private final long[] buffer;
    private int bIndex = 0;

    public LineCandidateSelector(int gridSize, int chunkSize) {
        this.gridSize = gridSize;
        this.chunkSize = chunkSize;

        this.offset = (gridSize * chunkSize) / 2;
        this.wasAdded = new boolean[gridSize * chunkSize];
        this.buffer = new long[gridSize * chunkSize];

        this.EMPTY_WAS_ADDED_ARRAY = new boolean[gridSize * chunkSize];
    }

    public final void selectHorizontally(SpatialGrid grid, int chunkX, int chunkY, int worldY) {
        if (grid.isChunkStable(chunkX, chunkY)) return;
        for (int x = 0; x <= CHUNK_SIZE; x++) {
            addCandidatesToBufferHorizontally(chunkX, x, worldY);
        }
    }

    public final void selectVertically(SpatialGrid grid, int chunkX, int chunkY, int worldX) {
        if (grid.isChunkStable(chunkX, chunkY)) return;
        for (int y = 0; y <= CHUNK_SIZE; y++) {
            addCandidatesToBufferVertically(chunkY, worldX, y);
        }
    }

    @Override
    public final long[] getBuffer() {
        return buffer;
    }

    @Override
    public final int getBufferSize() {
        return bIndex;
    }

    @Override
    public final void clear() {
        System.arraycopy(EMPTY_WAS_ADDED_ARRAY, 0, wasAdded, 0, EMPTY_WAS_ADDED_ARRAY.length);
        bIndex = 0;
    }

    private void addCandidatesToBufferVertically(int chunkY, int worldX, int y) {
        int worldY = chunkY * CHUNK_SIZE + y;

        int bottom = worldY - 1 + offset;
        int center = worldY + offset;
        int top = worldY + 1 + offset;

        long bottomKey      = pack(worldX, worldY - 1);
        long centerKey      = pack(worldX,        worldY);
        long topKey         = pack(worldX, worldY + 1);

        if (bottom >= 0 && bottom < gridSize * chunkSize && !wasAdded[bottom]) {
            buffer[bIndex++] = bottomKey;
            wasAdded[bottom] = true;
        }
        if (center >= 0 && center < gridSize * chunkSize && !wasAdded[center]) {
            buffer[bIndex++] = centerKey;
            wasAdded[center] = true;
        }
        if (top >= 0 && top < gridSize * chunkSize && !wasAdded[top]) {
            buffer[bIndex++] = topKey;
            wasAdded[top] = true;
        }

    }

    private void addCandidatesToBufferHorizontally(int chunkX, int x, int worldY) {
        int worldX = chunkX * CHUNK_SIZE + x;

        int left = worldX - 1 + offset;
        int center = worldX + offset;
        int right = worldX - 1 + offset;

        long leftKey         = pack(worldX - 1, worldY);
        long centerKey       = pack(worldX,        worldY);
        long rightKey        = pack(worldX + 1, worldY);

        if (left >= 0 && left < gridSize * chunkSize && !wasAdded[left]) {
            buffer[bIndex++] = leftKey;
            wasAdded[left] = true;
        }
        if (center >= 0 && center < gridSize * chunkSize && !wasAdded[center]) {
            buffer[bIndex++] = centerKey;
            wasAdded[center] = true;
        }
        if (right >= 0 && right < gridSize * chunkSize && !wasAdded[right]) {
            buffer[bIndex++] = rightKey;
            wasAdded[right] = true;
        }


    }

     */

}

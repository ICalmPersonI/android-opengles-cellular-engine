package com.calmperson.cellularengine.engine.line;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.GRID_HEIGHT;
import static com.calmperson.cellularengine.Constants.GRID_WIDTH;
import static com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.engine.core.CandidateSelector;

public class LineCandidateSelector implements CandidateSelector {

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();

    private final int offset = (SPATIAL_GRID_SIZE * CHUNK_SIZE) / 2;
    private final boolean[] EMPTY_WAS_ADDED_ARRAY = new boolean[SPATIAL_GRID_SIZE * CHUNK_SIZE];

    private final boolean[] wasAdded = new boolean[SPATIAL_GRID_SIZE * CHUNK_SIZE];
    private final long[] buffer = new long[SPATIAL_GRID_SIZE * CHUNK_SIZE];
    private int bIndex = 0;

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
        System.arraycopy(EMPTY_WAS_ADDED_ARRAY, 0, wasAdded, 0, SPATIAL_GRID_SIZE * CHUNK_SIZE);
        bIndex = 0;
    }

    private void addCandidatesToBufferVertically(int chunkY, int worldX, int y) {
        int worldY = chunkY * CHUNK_SIZE + y;

        int bottom = worldY - 1 + offset;
        int center = worldY + offset;
        int top = worldY + 1 + offset;

        long bottomKey      = coordinateAdapter.pack(worldX, worldY - 1);
        long centerKey      = coordinateAdapter.pack(worldX,        worldY);
        long topKey         = coordinateAdapter.pack(worldX, worldY + 1);

        if (bottom >= 0 && bottom < GRID_HEIGHT && !wasAdded[bottom]) {
            buffer[bIndex++] = bottomKey;
            wasAdded[bottom] = true;
        }
        if (center >= 0 && center < GRID_HEIGHT && !wasAdded[center]) {
            buffer[bIndex++] = centerKey;
            wasAdded[center] = true;
        }
        if (top >= 0 && top < GRID_HEIGHT && !wasAdded[top]) {
            buffer[bIndex++] = topKey;
            wasAdded[top] = true;
        }

    }

    private void addCandidatesToBufferHorizontally(int chunkX, int x, int worldY) {
        int worldX = chunkX * CHUNK_SIZE + x;

        int left = worldX - 1 + offset;
        int center = worldX + offset;
        int right = worldX - 1 + offset;

        long leftKey         = coordinateAdapter.pack(worldX - 1, worldY);
        long centerKey       = coordinateAdapter.pack(worldX,        worldY);
        long rightKey        = coordinateAdapter.pack(worldX + 1, worldY);

        if (left >= 0 && left < GRID_WIDTH && !wasAdded[left]) {

            buffer[bIndex++] = leftKey;
            wasAdded[left] = true;
        }
        if (center >= 0 && center < GRID_WIDTH && !wasAdded[center]) {
            buffer[bIndex++] = centerKey;
            wasAdded[center] = true;
        }
        if (right >= 0 && right < GRID_WIDTH && !wasAdded[right]) {
            buffer[bIndex++] = rightKey;
            wasAdded[right] = true;
        }


    }

}

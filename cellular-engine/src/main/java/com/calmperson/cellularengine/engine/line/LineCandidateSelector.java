package com.calmperson.cellularengine.engine.line;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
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

    public final void select(SpatialGrid grid, int chunkX, int chunkY, int worldY) {
        if (grid.isChunkStable(chunkX, chunkY)) return;
        for (int x = 0; x <= CHUNK_SIZE; x++) {
            addCandidatesToBuffer(chunkX, x, worldY);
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

    private void addCandidatesToBuffer(int chunkX, int x, int worldY) {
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

package com.calmperson.cellularengine.domain.engine.grid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.engine.grid.neighborhood.Neighborhood;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;

public class GridIntraChunkSelector implements GridCandidateSelector {

    private final boolean[] EMPTY_WAS_ADDED_ARRAY;

    private final int chunkSize;

    private final long[] buffer;
    private final boolean[] wasAdded;
    private int bIndex = 0;

    private final int neighborhoodRadius;
    private final boolean[][] neighborhoodPattern;

    public GridIntraChunkSelector(Neighborhood neighborhood, int chunkSize) {
        this.chunkSize = chunkSize;
        this.buffer = new long[chunkSize * chunkSize * 9];
        this.wasAdded = new boolean[chunkSize * chunkSize];
        this.EMPTY_WAS_ADDED_ARRAY = new boolean[chunkSize * chunkSize];

        this.neighborhoodRadius = neighborhood.getRadius();
        this.neighborhoodPattern = neighborhood.getNeighborhoodPattern();
    }

    @Override
    public final void select(SpatialGrid grid, int chunkX, int chunkY) {
        byte[] chunk = grid.getChunk(chunkX, chunkY);
        if (grid.isChunkStable(chunkX, chunkY)) return;

        for (int x = 2; x < chunkSize - 2; x++) {
            for (int y = 2; y < chunkSize - 2; y++) {
                if (chunk[y * chunkSize + x] == DEAD_CELL) continue;
                addCandidatesToBuffer(chunkX, chunkY, x, y);
            }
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
        System.arraycopy(EMPTY_WAS_ADDED_ARRAY, 0, wasAdded, 0, chunkSize * chunkSize);
        bIndex = 0;
    }

    private void addCandidatesToBuffer(int chunkX, int chunkY, int x, int y) {
        int worldX = chunkX * chunkSize + x;
        int worldY = chunkY * chunkSize + y;

        for (int dx = -neighborhoodRadius; dx <= neighborhoodRadius; dx++) {
            for (int dy = -neighborhoodRadius; dy <= neighborhoodRadius; dy++) {
                if (!neighborhoodPattern[dx + neighborhoodRadius][dy + neighborhoodRadius]) continue;
                int i = (y + dy) * chunkSize + (x + dx);
                if (wasAdded[i]) continue;
                buffer[bIndex++] = pack(worldX + dx, worldY + dy);
                wasAdded[i] = true;
            }
        }
    }

}

package com.calmperson.cellularengine.domain.engine.grid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.engine.CandidateSelector;
import com.calmperson.cellularengine.domain.engine.grid.neighborhood.Neighborhood;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;

public class GridCandidateSelector implements CandidateSelector {

    private final boolean[] EMPTY_WAS_ADDED_ARRAY;

    private final int chunkSize;

    private final long[] buffer;
    private final boolean[][] wasAdded;
    private int bIndex = 0;

    private final int neighborhoodRadius;
    private final boolean[][] neighborhoodPattern;

    public GridCandidateSelector(Neighborhood neighborhood, int chunkSize, int totalWidth, int totalHeight) {
        this.chunkSize = chunkSize;
        this.wasAdded = new boolean[totalWidth][totalHeight];
        this.buffer = new long[chunkSize * chunkSize * neighborhood.getRadius() * chunkSize];
        this.EMPTY_WAS_ADDED_ARRAY = new boolean[totalHeight];

        this.neighborhoodRadius = neighborhood.getRadius();
        this.neighborhoodPattern = neighborhood.getNeighborhoodPattern();
    }

    public final void select(SpatialGrid grid, int chunkX, int chunkY) {
        byte[] chunk = grid.getChunk(chunkX, chunkY);
        if (grid.isChunkStable(chunkX, chunkY)) return;

        for (int x = 0; x < chunkSize; x++) {
            for (int y = 0; y < chunkSize; y++) {
                if (chunk[y * chunkSize + x] == DEAD_CELL) continue;
                addCandidatesToBuffer(grid, chunkX, chunkY, x, y);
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
        for (int i = 0; i < wasAdded.length; i++) {
            System.arraycopy(EMPTY_WAS_ADDED_ARRAY, 0, wasAdded[i], 0, EMPTY_WAS_ADDED_ARRAY.length);
        }
        bIndex = 0;
    }

    private void addCandidatesToBuffer(SpatialGrid grid, int chunkX, int chunkY, int localX, int localY) {
        int x = chunkX * chunkSize + localX;
        int y = chunkY * chunkSize + localY;

        for (int dx = -neighborhoodRadius; dx <= neighborhoodRadius; dx++) {
            for (int dy = -neighborhoodRadius; dy <= neighborhoodRadius; dy++) {
                if (!neighborhoodPattern[dx + neighborhoodRadius][dy + neighborhoodRadius]) continue;
                int ddx = x + dx;
                int ddy = y + dy;
                if (ddx < 0 || ddx >= grid.getTotalWidth()) continue;
                if (ddy < 0 || ddy >= grid.getTotalHeight()) continue;
                if (wasAdded[ddx][ddy]) continue;
                buffer[bIndex++] = pack(x + dx, y + dy);
                wasAdded[ddx][ddy] = true;
            }
        }

    }

}

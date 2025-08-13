package com.calmperson.cellularengine.domain.engine.grid;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.engine.grid.neighborhood.Neighborhood;

public class GridChunkBoundarySelector implements GridCandidateSelector {
    private final boolean[] EMPTY_WAS_ADDED;

    private final int gridWidth;
    private final int gridHeight;
    private final int totalWidth;
    private final int totalHeight;
    private final int gridWidthOffset;
    private final int gridHeightOffset;
    private final int chunkSize;

    private final boolean[][] wasAdded;
    private final long[] buffer;

    private int bIndex = 0;

    private final int neighborhoodRadius;
    private final boolean[][] neighborhoodPattern;

    public GridChunkBoundarySelector(Neighborhood neighborhood, int gridWidth, int gridHeight, int chunkSize) {
        this.gridWidth = gridWidth + 1;
        this.gridHeight = gridHeight + 1;
        this.totalWidth = gridWidth * chunkSize;
        this.totalHeight = gridHeight * chunkSize;
        this.gridWidthOffset = gridWidth / 2;
        this.gridHeightOffset = gridHeight / 2;
        this.chunkSize = chunkSize;

        this.wasAdded = new boolean[this.totalWidth][this.totalHeight];
        this.buffer = new long[chunkSize * 8 * this.gridWidth * this.gridHeight];

        this.neighborhoodRadius = neighborhood.getRadius();
        this.neighborhoodPattern = neighborhood.getNeighborhoodPattern();

        this.EMPTY_WAS_ADDED = new boolean[this.totalHeight];
    }

    @Override
    public final void select(SpatialGrid grid, int chunkX, int chunkY) {
        byte[] chunk = grid.getChunk(chunkX, chunkY);
        if (grid.isChunkStable(chunkX, chunkY)) return;

        // Horizontal edges
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < chunkSize; x++) {
                if (chunk[y * chunkSize + x] != DEAD_CELL) {
                    addCandidatesToBuffer(chunkX, chunkY, x, y);
                }
                if (chunk[(chunkSize - 1 - y) * chunkSize + x] != DEAD_CELL) {
                    addCandidatesToBuffer(chunkX, chunkY, x, chunkSize - 1 - y);
                }
            }
        }

        // Vertical edges
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < chunkSize; y++) {
                if (chunk[y * chunkSize + x] != DEAD_CELL) {
                    addCandidatesToBuffer(chunkX, chunkY, x, y);
                }
                if (chunk[y * chunkSize + (chunkSize - 1 - x)] != DEAD_CELL) {
                    addCandidatesToBuffer(chunkX, chunkY, chunkSize - 1 - x, y);
                }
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
            System.arraycopy(EMPTY_WAS_ADDED, 0, wasAdded[i], 0, EMPTY_WAS_ADDED.length);
        }
        bIndex = 0;
    }

    private void addCandidatesToBuffer(int chunkX, int chunkY, int x, int y) {
        int worldX = chunkX * chunkSize + x;
        int worldY = chunkY * chunkSize + y;

        for (int dx = -neighborhoodRadius; dx <= neighborhoodRadius; dx++) {
            for (int dy = -neighborhoodRadius; dy <= neighborhoodRadius; dy++) {
                if (!neighborhoodPattern[dx + neighborhoodRadius][dy + neighborhoodRadius]) continue;
                int ddx = worldX + dx + gridWidthOffset;
                int ddy = worldY + dy + gridHeightOffset;
                if (ddx < 0 || ddx >= totalWidth) continue;
                if (ddy < 0 || ddy >= totalHeight) continue;
                if (wasAdded[ddx][ddy]) continue;
                buffer[bIndex++] = pack(worldX + dx, worldY + dy);
                wasAdded[ddx][ddy] = true;
            }
        }

    }

}

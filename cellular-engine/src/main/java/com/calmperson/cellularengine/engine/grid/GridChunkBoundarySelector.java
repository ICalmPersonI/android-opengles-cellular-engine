package com.calmperson.cellularengine.engine.grid;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.GRID_CELL_SIZE;
import static com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.engine.grid.neighborhood.Neighborhood;

public class GridChunkBoundarySelector implements GridCandidateSelector {


    private final int offset = (SPATIAL_GRID_SIZE * CHUNK_SIZE) / 2;
    private final boolean[] EMPTY_WAS_ADDED = new boolean[SPATIAL_GRID_SIZE * CHUNK_SIZE];

    private final boolean[][] wasAdded = new boolean[SPATIAL_GRID_SIZE * CHUNK_SIZE][SPATIAL_GRID_SIZE * CHUNK_SIZE];
    private final long[] buffer = new long[CHUNK_SIZE * 8 * SPATIAL_GRID_SIZE * SPATIAL_GRID_SIZE];

    private int bIndex = 0;

    private final int neighborhoodRadius;
    private final boolean[][] neighborhoodPattern;

    public GridChunkBoundarySelector(Neighborhood neighborhood) {
        this.neighborhoodRadius = neighborhood.getRadius();
        this.neighborhoodPattern = neighborhood.getNeighborhoodPattern();
    }

    @Override
    public final void select(SpatialGrid grid, int chunkX, int chunkY) {
        byte[] chunk = grid.getChunk(chunkX, chunkY);
        if (grid.isChunkStable(chunkX, chunkY)) return;

        // Horizontal edges
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < CHUNK_SIZE; x++) {
                if (chunk[y * CHUNK_SIZE + x] != DEAD_CELL) {
                    addCandidatesToBuffer(chunkX, chunkY, x, y);
                }
                if (chunk[(CHUNK_SIZE - 1 - y) * CHUNK_SIZE + x] != DEAD_CELL) {
                    addCandidatesToBuffer(chunkX, chunkY, x, CHUNK_SIZE - 1 - y);
                }
            }
        }

        // Vertical edges
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < CHUNK_SIZE; y++) {
                if (chunk[y * CHUNK_SIZE + x] != DEAD_CELL) {
                    addCandidatesToBuffer(chunkX, chunkY, x, y);
                }
                if (chunk[y * CHUNK_SIZE + (CHUNK_SIZE - 1 - x)] != DEAD_CELL) {
                    addCandidatesToBuffer(chunkX, chunkY, CHUNK_SIZE - 1 - x, y);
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
        for (int i = 0; i < SPATIAL_GRID_SIZE * CHUNK_SIZE; i++) {
            System.arraycopy(EMPTY_WAS_ADDED, 0, wasAdded[i], 0, SPATIAL_GRID_SIZE * CHUNK_SIZE);
        }
        bIndex = 0;
    }

    private void addCandidatesToBuffer(int chunkX, int chunkY, int x, int y) {
        int worldX = chunkX * CHUNK_SIZE + x;
        int worldY = chunkY * CHUNK_SIZE + y;

        for (int dx = -neighborhoodRadius; dx <= neighborhoodRadius; dx++) {
            for (int dy = -neighborhoodRadius; dy <= neighborhoodRadius; dy++) {
                if (!neighborhoodPattern[dx + neighborhoodRadius][dy + neighborhoodRadius]) continue;
                int ddx = worldX + dx + offset;
                int ddy = worldY + dy + offset;
                if (ddx < 0 || ddx >= GRID_CELL_SIZE) continue;
                if (ddy < 0 || ddy >= GRID_CELL_SIZE) continue;
                if (wasAdded[ddx][ddy]) continue;
                buffer[bIndex++] = pack(worldX + dx, worldY + dy);
                wasAdded[ddx][ddy] = true;
            }
        }

    }

}

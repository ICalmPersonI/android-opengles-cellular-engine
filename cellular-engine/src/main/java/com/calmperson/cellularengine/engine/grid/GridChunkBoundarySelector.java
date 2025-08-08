package com.calmperson.cellularengine.engine.grid;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public class GridChunkBoundarySelector implements GridCandidateSelector {
    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();

    private final int offset = (SPATIAL_GRID_SIZE * CHUNK_SIZE) / 2;
    private final boolean[] EMPTY_WAS_ADDED = new boolean[SPATIAL_GRID_SIZE * CHUNK_SIZE];

    private final boolean[][] wasAdded = new boolean[SPATIAL_GRID_SIZE * CHUNK_SIZE][SPATIAL_GRID_SIZE * CHUNK_SIZE];
    private final long[] buffer = new long[CHUNK_SIZE * 8 * SPATIAL_GRID_SIZE * SPATIAL_GRID_SIZE];

    private int bIndex = 0;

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



        int topLeftX = worldX - 1 + offset;
        int topLeftY = worldY - 1 + offset;

        int topX = worldX + offset;
        int topY = worldY - 1 + offset;

        int topRightX = worldX + 1 + offset;
        int topRightY = worldY - 1 + offset;


        int leftX = worldX - 1 + offset;
        int leftY = worldY + offset;

        int centerX = worldX + offset;
        int centerY = worldY + offset;

        int rightX = worldX - 1 + offset;
        int rightY = worldY + offset;


        int bottomLeftX = worldX - 1 + offset;
        int bottomLeftY = worldY + 1 + offset;

        int bottomX = worldX + offset;
        int bottomY = worldY + 1 + offset;

        int bottomRightX = worldX + 1 + offset;
        int bottomRightY = worldY + 1 + offset;



        long topLeftKey      = coordinateAdapter.pack(worldX - 1, worldY - 1);
        long topKey          = coordinateAdapter.pack(worldX,        worldY - 1);
        long topRightKey     = coordinateAdapter.pack(worldX + 1, worldY - 1);

        long leftKey         = coordinateAdapter.pack(worldX - 1, worldY);
        long centerKey       = coordinateAdapter.pack(worldX,        worldY);
        long rightKey        = coordinateAdapter.pack(worldX + 1, worldY);

        long bottomLeftKey   = coordinateAdapter.pack(worldX - 1, worldY + 1);
        long bottomKey       = coordinateAdapter.pack(worldX,        worldY + 1);
        long bottomRightKey  = coordinateAdapter.pack(worldX + 1, worldY + 1);



        if (!wasAdded[topLeftX][topLeftY]) {
            buffer[bIndex++] = topLeftKey;
            wasAdded[topLeftX][topLeftY] = true;
        }
        if (!wasAdded[topX][topY]) {
            buffer[bIndex++] = topKey;
            wasAdded[topX][topY] = true;
        }
        if (!wasAdded[topRightX][topRightY]) {
            buffer[bIndex++] = topRightKey;
            wasAdded[topRightX][topRightY] = true;
        }

        if (!wasAdded[leftX][leftY]) {
            buffer[bIndex++] = leftKey;
            wasAdded[leftX][leftY] = true;
        }
        if (!wasAdded[centerX][centerY]) {
            buffer[bIndex++] = centerKey;
            wasAdded[centerX][centerY] = true;
        }
        if (!wasAdded[rightX][rightY]) {
            buffer[bIndex++] = rightKey;
            wasAdded[rightX][rightY] = true;
        }

        if (!wasAdded[bottomLeftX][bottomLeftY]) {
            buffer[bIndex++] = bottomLeftKey;
            wasAdded[bottomLeftX][bottomLeftY] = true;
        }
        if (!wasAdded[bottomX][bottomY]) {
            buffer[bIndex++] = bottomKey;
            wasAdded[bottomX][bottomY] = true;
        }
        if (!wasAdded[bottomRightX][bottomRightY]) {
            buffer[bIndex++] = bottomRightKey;
            wasAdded[bottomRightX][bottomRightY] = true;
        }
    }

}

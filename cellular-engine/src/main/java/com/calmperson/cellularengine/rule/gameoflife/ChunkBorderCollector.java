package com.calmperson.cellularengine.rule.gameoflife;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.SPATIAL_GRID_SIZE;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.rule.Collector;

public class ChunkBorderCollector implements Collector {

    private final int offset = (SPATIAL_GRID_SIZE * CHUNK_SIZE) / 2;
    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();
    private final boolean[] EMPTY_VISITED = new boolean[SPATIAL_GRID_SIZE * CHUNK_SIZE];

    private final boolean[][] visited = new boolean[SPATIAL_GRID_SIZE * CHUNK_SIZE][SPATIAL_GRID_SIZE * CHUNK_SIZE];
    private final long[] buffer = new long[CHUNK_SIZE * 8 * SPATIAL_GRID_SIZE * SPATIAL_GRID_SIZE];

    private int bIndex = 0;

    @Override
    public void collect(SpatialGrid grid, int chunkX, int chunkY) {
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
    public long[] getBuffer() {
        return new long[0];
    }

    @Override
    public int getBufferSize() {
        return 0;
    }

    @Override
    public void clear() {
        for (int i = 0; i < SPATIAL_GRID_SIZE * CHUNK_SIZE; i++) {
            System.arraycopy(EMPTY_VISITED, 0, visited[i], 0, SPATIAL_GRID_SIZE * CHUNK_SIZE);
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



        if (!visited[topLeftX][topLeftY]) {
            buffer[bIndex++] = topLeftKey;
            visited[topLeftX][topLeftY] = true;
        }
        if (!visited[topX][topY]) {
            buffer[bIndex++] = topKey;
            visited[topX][topY] = true;
        }
        if (!visited[topRightX][topRightY]) {
            buffer[bIndex++] = topRightKey;
            visited[topRightX][topRightY] = true;
        }

        if (!visited[leftX][leftY]) {
            buffer[bIndex++] = leftKey;
            visited[leftX][leftY] = true;
        }
        if (!visited[centerX][centerY]) {
            buffer[bIndex++] = centerKey;
            visited[centerX][centerY] = true;
        }
        if (!visited[rightX][rightY]) {
            buffer[bIndex++] = rightKey;
            visited[rightX][rightY] = true;
        }

        if (!visited[bottomLeftX][bottomLeftY]) {
            buffer[bIndex++] = bottomLeftKey;
            visited[bottomLeftX][bottomLeftY] = true;
        }
        if (!visited[bottomX][bottomY]) {
            buffer[bIndex++] = bottomKey;
            visited[bottomX][bottomY] = true;
        }
        if (!visited[bottomRightX][bottomRightY]) {
            buffer[bIndex++] = bottomRightKey;
            visited[bottomRightX][bottomRightY] = true;
        }
    }
}

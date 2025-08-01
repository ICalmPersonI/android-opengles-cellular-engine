package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

public class RuleExecutor {

    private final Rule rule;

    RuleExecutor(Rule rule) {
        this.rule = rule;
    }

    private final long[] buffer = new long[CHUNK_SIZE * CHUNK_SIZE * 9];
    private int bIndex = 0;

    public void executeChunkBorders(SpatialGrid source, int start, int end) {
        for (int chunkX = start; chunkX <= end; chunkX++) {
            for (int chunkY = start; chunkY <= end; chunkY++) {

                short[] chunk = source.getChunk(chunkX, chunkY);
                if (source.isChunkDead(chunkX, chunkY) || source.isChunkStable(chunkX, chunkY)) continue;

                for (int x = 0; x < CHUNK_SIZE; x++) {
                    int i = x;
                    if (chunk[i] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE + x;
                        int worldY = chunkY * CHUNK_SIZE;
                        addCandidatesToBuffer(worldX, worldY);
                        addCandidatesToBuffer(worldX, worldY + 1);
                    }

                    int j = (CHUNK_SIZE - 1) * CHUNK_SIZE + x;
                    if (chunk[j] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE + x;
                        int worldY = chunkY * CHUNK_SIZE + CHUNK_SIZE - 1;
                        addCandidatesToBuffer(worldX, worldY);
                        addCandidatesToBuffer(worldX, worldY - 1);
                    }
                }

                for (int y = 0; y < CHUNK_SIZE; y++) {

                    int i = y * CHUNK_SIZE;
                    if (chunk[i] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE;
                        int worldY = chunkY * CHUNK_SIZE + y;
                        addCandidatesToBuffer(worldX, worldY);
                        addCandidatesToBuffer(worldX + 1, worldY);
                    }

                    int j = y * CHUNK_SIZE + (CHUNK_SIZE - 1);
                    if (chunk[j] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE + CHUNK_SIZE - 1;
                        int worldY = chunkY * CHUNK_SIZE + y;
                        addCandidatesToBuffer(worldX, worldY);
                        addCandidatesToBuffer(worldX - 1, worldY);
                    }
                }

                rule.step(source, buffer, bIndex);
                bIndex = 0;
            }
        }
    }

    public void executeInnerChunkArea(
            SpatialGrid source,
            int start, int end, int step
    ) {

        for (int chunkX = start; chunkX <= end; chunkX += step) {
            for (int chunkY = start; chunkY <= end; chunkY++) {

                short[] chunk = source.getChunk(chunkX, chunkY);
                if (source.isChunkDead(chunkX, chunkY) || source.isChunkStable(chunkX, chunkY)) continue;

                for (int x = 2; x < CHUNK_SIZE - 2; x++) {
                    for (int y = 2; y < CHUNK_SIZE / 2 - 2; y++) {
                        if (chunk[y * CHUNK_SIZE + x] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + y;
                            addCandidatesToBuffer(worldX, worldY);
                        }

                        if (chunk[(CHUNK_SIZE - 2 - y) * CHUNK_SIZE + x] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + CHUNK_SIZE - 2 - y;
                            addCandidatesToBuffer(worldX, worldY);
                        }
                    }
                }

                rule.step(source, buffer, bIndex);
                bIndex = 0;

            }
        }
    }

    private final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();

    public void addCandidatesToBuffer(int worldX, int worldY) {
        buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY - 1);
        buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY);
        buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY + 1);
        buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY);
        buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY - 1);
        buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY);
        buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY + 1);
    }

}

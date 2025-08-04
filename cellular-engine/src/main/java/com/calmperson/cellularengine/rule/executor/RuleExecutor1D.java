package com.calmperson.cellularengine.rule.executor;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.rule.Rule;

public class RuleExecutor1D extends RuleExecutor {

    public RuleExecutor1D(Rule rule) {
        super(rule, CHUNK_SIZE * CHUNK_SIZE * 3);
    }

    @Override
    public final void executeChunkBorders(SpatialGrid source, int start, int end) {
        for (int chunkX = start; chunkX <= end; chunkX++) {
            for (int chunkY = start; chunkY <= end; chunkY++) {

                short[] chunk = source.getChunk(chunkX, chunkY);
                if (source.isChunkStable(chunkX, chunkY)) continue;

                for (int x = 0; x < CHUNK_SIZE; x++) {
                    for (int y = 0; y < 2; y++) {
                        if (chunk[y * CHUNK_SIZE + x] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + y;
                            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY);
                        }

                        if (chunk[(CHUNK_SIZE - y - 1) * CHUNK_SIZE + x] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + CHUNK_SIZE - y - 1;
                            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY);
                        }
                    }
                }

                for (int x = 0; x < 2; x++) {
                    for (int y = 2; y < CHUNK_SIZE - 2; y++) {
                        if (chunk[y * CHUNK_SIZE + x] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + y;
                            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY);
                        }

                        if (chunk[y * CHUNK_SIZE + CHUNK_SIZE - x - 1] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + CHUNK_SIZE - x - 1;
                            int worldY = chunkY * CHUNK_SIZE + y;
                            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY);
                        }
                    }
                }

                rule.step(source, buffer, bIndex);
                bIndex = 0;

            }
        }
    }

    @Override
    public final void executeInnerChunkArea(
            SpatialGrid source,
            int start, int end, int step
    ) {

        for (int chunkX = start; chunkX <= end; chunkX += step) {
            for (int chunkY = start; chunkY <= end; chunkY++) {

                short[] chunk = source.getChunk(chunkX, chunkY);
                if (source.isChunkStable(chunkX, chunkY)) continue;

                for (int y = 2; y < CHUNK_SIZE - 2; y++) {
                    for (int x = 2; x < CHUNK_SIZE - 2; x++) {
                        if (chunk[y * CHUNK_SIZE + x] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + y;
                            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY);
                            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY);
                        }
                    }
                }
                rule.step(source, buffer, bIndex);
                bIndex = 0;

            }
        }
    }

}

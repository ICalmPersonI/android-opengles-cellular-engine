package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public class RuleExecutor {

    private final Rule rule;

    RuleExecutor(Rule rule) {
        this.rule = rule;
    }

    private final CoordinateAdapter adapter = new CoordinateAdapter();
    private final LongOpenHashSet buffer = new LongOpenHashSet();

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
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                buffer.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }

                    int j = (CHUNK_SIZE - 1) * CHUNK_SIZE + x;
                    if (chunk[j] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE + x;
                        int worldY = chunkY * CHUNK_SIZE + CHUNK_SIZE - 1;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                buffer.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }
                }

                for (int y = 1; y < CHUNK_SIZE - 1; y++) {
                    int i = y * CHUNK_SIZE;
                    if (chunk[i] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE;
                        int worldY = chunkY * CHUNK_SIZE + y;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                buffer.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }

                    int j = y * CHUNK_SIZE + (CHUNK_SIZE - 1);
                    if (chunk[j] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE + CHUNK_SIZE - 1;
                        int worldY = chunkY * CHUNK_SIZE + y;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                buffer.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }
                }

                rule.step(source, buffer);
                buffer.clear();

            }
        }
    }

    public void executeInnerChunkArea(
            SpatialGrid source,
            int start, int end, int step
    ) {
        LongOpenHashSet buffer = new LongOpenHashSet();

        for (int chunkX = start; chunkX <= end; chunkX += step) {
            for (int chunkY = start; chunkY <= end; chunkY++) {

                short[] chunk = source.getChunk(chunkX, chunkY);
                if (source.isChunkDead(chunkX, chunkY) || source.isChunkStable(chunkX, chunkY)) continue;

                for (int x = 1; x < CHUNK_SIZE - 1; x++) {
                    for (int y = 1; y < CHUNK_SIZE - 1; y++) {
                        if (chunk[y * CHUNK_SIZE + x] == DEAD_CELL) continue;

                        int worldX = chunkX * CHUNK_SIZE + x;
                        int worldY = chunkY * CHUNK_SIZE + y;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                buffer.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }
                }

                rule.step(source, buffer);
                buffer.clear();

            }
        }
    }

}

package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet;

public class RuleHelper {

    public final CoordinateAdapter adapter = new CoordinateAdapter();

    public void collectCandidatesInBorders(
            LongOpenHashBigSet container,
            SpatialGrid source
    ) {
        for (int chunkX = -30; chunkX <= 30; chunkX++) {
            for (int chunkY = -30; chunkY <= 30; chunkY++) {
                if (source.getChunk(chunkX, chunkY).isDead()) continue;

                short[] chunk = source.getChunk(chunkX, chunkY).getState();

                for (int x = 0; x < CHUNK_SIZE; x++) {
                    int index = x;
                    if (chunk[index] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE + x;
                        int worldY = chunkY * CHUNK_SIZE;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                container.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }
                }

                for (int x = 0; x < CHUNK_SIZE; x++) {
                    int index = (CHUNK_SIZE - 1) * CHUNK_SIZE + x;
                    if (chunk[index] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE + x;
                        int worldY = chunkY * CHUNK_SIZE + CHUNK_SIZE - 1;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                container.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }
                }

                for (int y = 1; y < CHUNK_SIZE - 1; y++) {
                    int index = y * CHUNK_SIZE;
                    if (chunk[index] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE;
                        int worldY = chunkY * CHUNK_SIZE + y;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                container.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }
                }

                for (int y = 1; y < CHUNK_SIZE - 1; y++) {
                    int index = y * CHUNK_SIZE + (CHUNK_SIZE - 1);
                    if (chunk[index] != DEAD_CELL) {
                        int worldX = chunkX * CHUNK_SIZE + CHUNK_SIZE - 1;
                        int worldY = chunkY * CHUNK_SIZE + y;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                container.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }
                }
            }
        }
    }

    public void collectCandidatesInsideChunk(
            LongOpenHashBigSet container,
            SpatialGrid source,
            int start, int end, int step
    ) {
        for (int chunkX = start; chunkX <= end; chunkX += step) {
            for (int chunkY = start; chunkY <= end; chunkY++) {
                if (source.getChunk(chunkX, chunkY).isDead()) continue;

                short[] chunk = source.getChunk(chunkX, chunkY).getState();
                for (int x = 1; x < CHUNK_SIZE - 1; x++) {
                    for (int y = 1; y < CHUNK_SIZE - 1; y++) {
                        if (chunk[y * CHUNK_SIZE + x] == DEAD_CELL) continue;

                        int worldX = chunkX * CHUNK_SIZE + x;
                        int worldY = chunkY * CHUNK_SIZE + y;
                        for (int dx = -1; dx <= 1; dx++) {
                            for (int dy = -1; dy <= 1; dy++) {
                                container.add(adapter.pack(worldX + dx, worldY + dy));
                            }
                        }
                    }
                }

            }
        }
    }

    public int countNeighbors(SpatialGrid grid, int x, int y) {
        int count = 0;
        for (int i = -1; i <= 1; i++) {
            for (int j = -1; j <= 1; j++) {
                if (i == 0 && j == 0) continue;
                if (grid.getValueOrDefault(x + i, y + j, DEAD_CELL) != DEAD_CELL) count++;
            }
        }
        return count;
    }
}

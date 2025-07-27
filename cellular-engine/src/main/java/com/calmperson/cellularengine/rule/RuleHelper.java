package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet;

public class RuleHelper {

    public final CoordinateAdapter coordinateAdapter = new CoordinateAdapter();

    public void collectCandidates(
            LongOpenHashBigSet container,
            SpatialGrid source,
            long[] keys, int start, int end
    ) {
        try {
            for (int index = start; index < end; index++) {
                long key = keys[index];
                short[] chunk = source.getChunk(key);
                int chunkX = coordinateAdapter.getX(key);
                int chunkY = coordinateAdapter.getY(key);

                for (int x = 0; x < CHUNK_SIZE; x++) {
                    int globalX = x + (chunkX * CHUNK_SIZE);
                    for (int y = 0; y < CHUNK_SIZE; y++) {
                        int globalY = y + (chunkY * CHUNK_SIZE);

                        if (chunk[localIndex(globalX, globalY, chunkX, chunkY)] == DEAD_CELL) continue;

                        for (int i = -1; i <= 1; i++) {
                            for (int j = -1; j <= 1; j++) {
                                container.add(coordinateAdapter.pack(globalX + i, globalY + j));
                            }
                        }

                    }
                }

            }
        } catch (Exception e) {
            System.err.println("start =" + start + " end=" + end);
            e.printStackTrace();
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

    private int localIndex(int globalX, int globalY, int chunkX, int chunkY) {
        int localX = globalX - chunkX * CHUNK_SIZE;
        int localY = globalY - chunkY * CHUNK_SIZE;
        return localX + localY * CHUNK_SIZE;
    }
}

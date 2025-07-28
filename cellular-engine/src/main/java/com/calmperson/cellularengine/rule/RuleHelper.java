package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;

import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet;

public class RuleHelper {

    public final CoordinateAdapter adapter = new CoordinateAdapter();

    public void collectCandidates(
            LongOpenHashBigSet container,
            SpatialGrid source,
            long[] keys, int start, int end
    ) {
        try {
            for (int chunkIndex = start; chunkIndex < end; chunkIndex++) {
                long chunkKey = keys[chunkIndex];
                if (source.getChunk(chunkKey).isDead()) continue;
                short[] chunk = source.getChunk(chunkKey).getState();
                for (int i = 0; i < CHUNK_SIZE * CHUNK_SIZE; i++) {
                    if (chunk[i] == DEAD_CELL) continue;
                    int x = adapter.getX(chunkKey) * CHUNK_SIZE + (i % CHUNK_SIZE);
                    int y = adapter.getY(chunkKey) * CHUNK_SIZE + (i / CHUNK_SIZE);
                    for (int dx = -1; dx <= 1; dx++) {
                        for (int dy = -1; dy <= 1; dy++) {
                            container.add(adapter.pack(x + dx, y + dy));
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
}

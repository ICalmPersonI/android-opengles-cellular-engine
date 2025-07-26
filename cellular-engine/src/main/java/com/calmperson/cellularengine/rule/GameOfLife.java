package com.calmperson.cellularengine.rule;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;
import static com.calmperson.cellularengine.Constants.DEFAULT_CELL_STATE;

import com.calmperson.cellularengine.contoller.UpdateController;
import com.calmperson.cellularengine.data.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;


import org.jetbrains.annotations.NotNull;


import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashBigSet;
import kotlinx.coroutines.CoroutineScope;

public class GameOfLife extends Rule {

    public GameOfLife(
            UpdateController updateController,
            CoroutineScope coroutineScope,
            int bufferChunkSize
    ) {
        super(updateController, coroutineScope, bufferChunkSize);
    }

    @Override
    protected void step(@NotNull SpatialGrid currentGen, long @NotNull [] keys, int start, int end) {
        LongOpenHashBigSet candidates = getCandidatesBuffer();
        for (int index = start; index < end; index++) {
            long key = keys[index];
            short[] chunk = currentGen.getChunk(key);
            int chunkX = getX(key);
            int chunkY = getY(key);

            for (int x = 0; x < CHUNK_SIZE; x++) {
                int globalX = x + (chunkX * CHUNK_SIZE);
                for (int y = 0; y < CHUNK_SIZE; y++) {
                    int globalY = y + (chunkY * CHUNK_SIZE);

                    if (chunk[localIndex(globalX, globalY, chunkX, chunkY)] == DEAD_CELL) continue;

                    for (int i = -1; i <= 1; i++) {
                        for (int j = -1; j <= 1; j++) {
                            candidates.add(pack(globalX + i, globalY + j));
                        }
                    }

                }
            }

        }

        MutableSpatialGrid nextGenBuffer = getNextGenBuffer();
        LongIterator candidatesIterator = candidates.longIterator();
        while (candidatesIterator.hasNext()) {
            long key = candidatesIterator.nextLong();
            int x = getX(key);
            int y = getY(key);
            int neighbors = countNeighbors(currentGen, x, y);
            boolean isAlive = currentGen.getValueOrDefault(x, y, DEAD_CELL) != DEAD_CELL;

            if (isAlive && (neighbors == 2 || neighbors == 3)) {
                nextGenBuffer.put(x, y, currentGen.getValue(x, y));
            } else if (!isAlive && neighbors == 3) {
                nextGenBuffer.put(x, y, DEFAULT_CELL_STATE);
            }

        }
    }

    private int localIndex(int globalX, int globalY, int chunkX, int chunkY) {
        int localX = globalX - chunkX * CHUNK_SIZE;
        int localY = globalY - chunkY * CHUNK_SIZE;
        return localX + localY * CHUNK_SIZE;
    }

    private int countNeighbors(SpatialGrid grid, int x, int y) {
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

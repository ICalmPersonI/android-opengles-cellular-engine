package com.calmperson.cellularengine.rule.executor;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.rule.Rule;


public class RuleExecutor2D extends RuleExecutor {

    public RuleExecutor2D(Rule rule) {
        super(rule, CHUNK_SIZE * CHUNK_SIZE * 9);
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
                            addCandidatesToBuffer(worldX, worldY);
                        }

                        if (chunk[(CHUNK_SIZE - y - 1) * CHUNK_SIZE + x] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + CHUNK_SIZE - y - 1;
                            addCandidatesToBuffer(worldX, worldY);
                        }
                    }
                }

                for (int x = 0; x < 2; x++) {
                    for (int y = 2; y < CHUNK_SIZE - 2; y++) {
                        if (chunk[y * CHUNK_SIZE + x] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + y;
                            addCandidatesToBuffer(worldX, worldY);
                        }

                        if (chunk[y * CHUNK_SIZE + CHUNK_SIZE - x - 1] != DEAD_CELL) {
                            int worldX = chunkX * CHUNK_SIZE + CHUNK_SIZE - x - 1;
                            int worldY = chunkY * CHUNK_SIZE + y;
                            addCandidatesToBuffer(worldX, worldY);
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

                for (int x = 2; x < CHUNK_SIZE - 2; x++) {
                    for (int y = 2; y < CHUNK_SIZE - 2; y++) {

                        int centerIndex = y * CHUNK_SIZE + x;
                        if (chunk[centerIndex] == DEAD_CELL) continue;

                        int topLeftIndex     = (y - 1) * CHUNK_SIZE + (x - 1);
                        int topIndex         = (y - 1) * CHUNK_SIZE + x;
                        int topRightIndex    = (y - 1) * CHUNK_SIZE + (x + 1);

                        int leftIndex        = y * CHUNK_SIZE + (x - 1);
                        int rightIndex       = y * CHUNK_SIZE + (x + 1);

                        int bottomLeftIndex  = (y + 1) * CHUNK_SIZE + (x - 1);
                        int bottomIndex      = (y + 1) * CHUNK_SIZE + x;
                        int bottomRightIndex = (y + 1) * CHUNK_SIZE + (x + 1);

                        int worldX = chunkX * CHUNK_SIZE + x;
                        int worldY = chunkY * CHUNK_SIZE + y;

                        if (!wasAdded[topLeftIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY - 1);
                            wasAdded[topLeftIndex] = true;
                        }
                        if (!wasAdded[topIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY - 1);
                            wasAdded[topIndex] = true;
                        }
                        if (!wasAdded[topRightIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY - 1);
                            wasAdded[topRightIndex] = true;
                        }

                        if (!wasAdded[leftIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY);
                            wasAdded[leftIndex] = true;
                        }
                        if (!wasAdded[centerIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY);
                            wasAdded[centerIndex] = true;
                        }
                        if (!wasAdded[rightIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY);
                            wasAdded[rightIndex] = true;
                        }

                        if (!wasAdded[bottomLeftIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX - 1, worldY + 1);
                            wasAdded[bottomLeftIndex] = true;
                        }
                        if (!wasAdded[bottomIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX, worldY + 1);
                            wasAdded[bottomIndex] = true;
                        }
                        if (!wasAdded[bottomRightIndex]) {
                            buffer[bIndex++] = coordinateAdapter.pack(worldX + 1, worldY + 1);
                            wasAdded[bottomRightIndex] = true;
                        }

                        /*
                        if (
                                chunk[(y - 1) * CHUNK_SIZE + (x - 1)] != DEAD_CELL ||
                                chunk[(y - 1) * CHUNK_SIZE + x] != DEAD_CELL ||
                                chunk[(y - 1) * CHUNK_SIZE + (x + 1)] != DEAD_CELL ||

                                chunk[y * CHUNK_SIZE + (x - 1)] != DEAD_CELL ||
                                chunk[y * CHUNK_SIZE + x] != DEAD_CELL ||
                                chunk[y * CHUNK_SIZE + (x + 1)] != DEAD_CELL ||

                                chunk[(y + 1) * CHUNK_SIZE + (x - 1)] != DEAD_CELL ||
                                chunk[(y + 1) * CHUNK_SIZE + x] != DEAD_CELL ||
                                chunk[(y + 1) * CHUNK_SIZE + (x + 1)] != DEAD_CELL
                        ) {
                            int worldX = chunkX * CHUNK_SIZE + x;
                            int worldY = chunkY * CHUNK_SIZE + y;
                            addCandidatesToBuffer(worldX, worldY);
                            count += 8;
                        }


                         */


                    }
                }

                clearWasAddedArray();
                rule.step(source, buffer, bIndex);
                bIndex = 0;

            }
        }
    }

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

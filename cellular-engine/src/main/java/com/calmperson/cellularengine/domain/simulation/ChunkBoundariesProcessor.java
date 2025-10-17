package com.calmperson.cellularengine.domain.simulation;

import com.calmperson.cellularengine.domain.rule.RuleFunction;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;

public class ChunkBoundariesProcessor {
    private final SpatialGridTripleBuffer tripleBuffer;
    private final RuleFunction rule;
    private final byte deadCellState;

    public ChunkBoundariesProcessor(
            SpatialGridTripleBuffer tripleBuffer,
            RuleFunction rule
    ) {
        this.tripleBuffer = tripleBuffer;
        this.rule = rule;
        this.deadCellState = tripleBuffer.getBack().getDeadCellState();
    }


    public void process() {
        SpatialGrid read = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid back = tripleBuffer.getBack();
        int width = read.getWidth();
        int height = read.getHeight();
        for (int chunkX = 0; chunkX < width; chunkX++) {
            for (int chunkY = 0; chunkY < height; chunkY++) {
                if (!read.isChunkDirty(chunkX, chunkY)) continue;
            }
        }
    }

    /*
        private void processChunkBoundaries(byte[] chunk) {
        // Horizontal edges
        for (int y = 0; y < 2; y++) {
            for (int x = 0; x < CHUNK_SIZE; x++) {
                if (chunk[y * CHUNK_SIZE + x] != deadCellState) {
                    addCandidatesToBuffer(chunkX, chunkY, x, y);
                }
                if (chunk[(CHUNK_SIZE - 1 - y) * CHUNK_SIZE + x] != deadCellState) {
                    addCandidatesToBuffer(chunkX, chunkY, x, CHUNK_SIZE - 1 - y);
                }
            }
        }

        // Vertical edges
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < CHUNK_SIZE; y++) {
                if (chunk[y * CHUNK_SIZE + x] != deadCellState) {
                    addCandidatesToBuffer(chunkX, chunkY, x, y);
                }
                if (chunk[y * CHUNK_SIZE + (CHUNK_SIZE - 1 - x)] != deadCellState) {
                    addCandidatesToBuffer(chunkX, chunkY, CHUNK_SIZE - 1 - x, y);
                }
            }
        }
    }

    private void addCandidatesToBuffer(int chunkX, int chunkY, int x, int y) {
        int worldX = chunkX * chunkSize + x;
        int worldY = chunkY * chunkSize + y;

        for (int dx = -neighborhoodRadius; dx <= neighborhoodRadius; dx++) {
            for (int dy = -neighborhoodRadius; dy <= neighborhoodRadius; dy++) {
                if (!neighborhoodPattern[dx + neighborhoodRadius][dy + neighborhoodRadius]) continue;
                int ddx = worldX + dx + gridWidthOffset;
                int ddy = worldY + dy + gridHeightOffset;
                if (ddx < 0 || ddx >= totalWidth) continue;
                if (ddy < 0 || ddy >= totalHeight) continue;
                if (wasAdded[ddx][ddy]) continue;
                buffer[bIndex++] = pack(worldX + dx, worldY + dy);
                wasAdded[ddx][ddy] = true;
            }
        }

    }
         */
}

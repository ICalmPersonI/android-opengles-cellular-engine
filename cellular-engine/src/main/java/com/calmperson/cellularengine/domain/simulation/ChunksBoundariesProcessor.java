package com.calmperson.cellularengine.domain.simulation;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.rule.RuleFunction;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;

/*
 In the ChunkBoundariesProcessor, the boundaries of each chunk are processed separately.
 Although this introduces some overhead, the number of boundary checks is small compared to the total number of cells in the field, so the performance impact is negligible.
 The main performance gain from chunk-based processing, driven by cache locality, remains dominant.
 */
public class ChunksBoundariesProcessor {

    private final SpatialGridTripleBuffer tripleBuffer;
    private final RuleFunction rule;
    private final byte deadCellState;
    private final int gridTotalWidth;
    private final int gridTotalHeight;
    private final long[] candidatesBuffer;

    public ChunksBoundariesProcessor(
            SpatialGridTripleBuffer tripleBuffer,
            RuleFunction rule
    ) {
        this.tripleBuffer = tripleBuffer;
        this.rule = rule;
        this.deadCellState = tripleBuffer.getBack().getDeadCellState();
        this.gridTotalWidth = tripleBuffer.getBack().getTotalWidth();
        this.gridTotalHeight = tripleBuffer.getBack().getTotalHeight();
        this.candidatesBuffer = new long[tripleBuffer.getBack().getFlatSize() * CHUNK_SIZE * 4];
    }

    private static final int[][] NEIGHBOR_OFFSETS = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0},  {0, 0},  {1, 0},
            {-1, 1},  {0, 1},  {1, 1},
    };
    private static final byte PROCESSED_CELL = Byte.MAX_VALUE;
    private static final byte[] neighbors = new byte[9];

    private int candidatesBufferIndex = 0;

    public void process() {
        SpatialGrid read = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid back = tripleBuffer.getBack();
        int width = read.getWidth();
        int height = read.getHeight();
        candidatesBufferIndex = 0;
        for (int chunkY = 0; chunkY < height; chunkY++) {
            int row = chunkY * width;
            for (int chunkX = 0; chunkX < width; chunkX++) {
                int chunkIndex = row + chunkX;
                if (read.isChunkStable(chunkIndex)) continue;
                collectCandidates(back, read.getChunk(chunkIndex), chunkX, chunkY);
            }
        }
        processCandidates(read, back);
    }

    private void collectCandidates(MutableSpatialGrid back, byte[] chunk, int chunkX, int chunkY) {
        // Horizontal edges
        for (int x = 0; x < CHUNK_SIZE; x++) {
            if (chunk[x] != deadCellState) {
                addCandidatesToBuffer(back, chunkX, chunkY, x, 0);
            }
            if (chunk[(CHUNK_SIZE - 1) * CHUNK_SIZE + x] != deadCellState) {
                addCandidatesToBuffer(back, chunkX, chunkY, x, CHUNK_SIZE - 1);
            }
            if (chunk[CHUNK_SIZE + x] != deadCellState) {
                addCandidatesToBuffer(back, chunkX, chunkY, x, 1);
            }
            if (chunk[(CHUNK_SIZE - 2) * CHUNK_SIZE + x] != deadCellState) {
                addCandidatesToBuffer(back, chunkX, chunkY, x, CHUNK_SIZE - 2);
            }
        }

        // Vertical edges
        for (int y = 0; y < CHUNK_SIZE; y++) {
            if (chunk[y * CHUNK_SIZE] != deadCellState) {
                addCandidatesToBuffer(back, chunkX, chunkY, 0, y);
            }
            if (chunk[y * CHUNK_SIZE + (CHUNK_SIZE - 1)] != deadCellState) {
                addCandidatesToBuffer(back, chunkX, chunkY, CHUNK_SIZE - 1, y);
            }
            if (chunk[y * CHUNK_SIZE + 1] != deadCellState) {
                addCandidatesToBuffer(back, chunkX, chunkY, 1, y);
            }
            if (chunk[y * CHUNK_SIZE + (CHUNK_SIZE - 2)] != deadCellState) {
                addCandidatesToBuffer(back, chunkX, chunkY, CHUNK_SIZE - 2, y);
            }
        }
    }

    private void addCandidatesToBuffer(MutableSpatialGrid back, int chunkX, int chunkY, int x, int y) {
        int worldX = chunkX * CHUNK_SIZE + x;
        int worldY = chunkY * CHUNK_SIZE + y;

        for (int[] offset : NEIGHBOR_OFFSETS) {
            int dx = worldX + offset[0];
            int dy = worldY + offset[1];
            if (dx < 0 || dx >= gridTotalWidth || dy < 0 || dy >= gridTotalHeight) continue;
            if (back.getValueOrDefault(dx, dy) == PROCESSED_CELL) continue;
            candidatesBuffer[candidatesBufferIndex++] = pack(dx, dy);
            back.put(dx, dy, PROCESSED_CELL);
        }

    }

    private void processCandidates(SpatialGrid read, MutableSpatialGrid back) {
        int bufferSize = candidatesBufferIndex;
        for (int i = 0; i < bufferSize; i++) {
            long packed = candidatesBuffer[i];
            int x = getX(packed);
            int y = getY(packed);
            read.loadNeighbors(neighbors, x, y);

            byte nextState = rule.apply(neighbors);
            back.put(x, y, nextState);

        }

    }

}

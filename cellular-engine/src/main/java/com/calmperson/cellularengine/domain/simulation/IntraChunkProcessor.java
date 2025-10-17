package com.calmperson.cellularengine.domain.simulation;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.calmperson.cellularengine.domain.rule.RuleFunction;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;

public class IntraChunkProcessor {

    private final SpatialGridTripleBuffer tripleBuffer;
    private final RuleFunction rule;
    private final byte deadCellState;

    public IntraChunkProcessor(
            SpatialGridTripleBuffer tripleBuffer,
            RuleFunction rule
    ) {
        this.tripleBuffer = tripleBuffer;
        this.rule = rule;
        this.deadCellState = tripleBuffer.getBack().getDeadCellState();
    }

    private final static int CANDIDATES_BUFFER_SIZE = CHUNK_SIZE * CHUNK_SIZE;

    private final int[] candidatesBuffer = new int[CANDIDATES_BUFFER_SIZE];
    private final boolean[] processed = new boolean[CANDIDATES_BUFFER_SIZE];
    private final byte[] neighbors = new byte[9];

    private int bufferIndex = 0;

    public final void process() {
        SpatialGrid read = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid back = tripleBuffer.getBack();
        int width = read.getWidth();
        int height = read.getHeight();
        for (int chunkX = 0; chunkX < width; chunkX++) {
            for (int chunkY = 0; chunkY < height; chunkY++) {
                if (!read.isChunkDirty(chunkX, chunkY)) continue;
                bufferIndex = 0;
                processIntraChunk(read.getChunk(chunkX, chunkY));
                processCandidates(read, back, bufferIndex, chunkX, chunkY);
            }
        }
    }


    private void processIntraChunk(byte[] chunk) {
        for (int x = 2; x < CHUNK_SIZE - 2; x++) {
            for (int y = 2; y < CHUNK_SIZE - 2; y++) {
                int i = y * CHUNK_SIZE + x;
                if (chunk[i] == deadCellState) continue;

                for (int dx = -1; dx <= 1; dx++) {
                    for (int dy = -1; dy <= 1; dy++) {
                        int di = (y + dy) * CHUNK_SIZE + (x + dx);
                        if (processed[di]) continue;
                        candidatesBuffer[bufferIndex++] = di;
                        processed[di] = true;
                    }
                }

            }
        }
    }

    private void processCandidates(SpatialGrid read, MutableSpatialGrid back, int bufferSize, int chunkX, int chunkY) {
        for (int i = 0; i < bufferSize; i++) {
            int j = candidatesBuffer[i];
            read.getNeighborsIntraChunk(neighbors, chunkX, chunkY, j);
            back.put(chunkX, chunkY, j, rule.apply(neighbors));
            processed[j] = false;
        }

    }
}

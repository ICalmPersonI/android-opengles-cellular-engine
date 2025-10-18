package com.calmperson.cellularengine.domain.simulation;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.calmperson.cellularengine.domain.rule.RuleFunction;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;


/*
 Cells should be processed locally in chunks, and the transition rules should then be applied to the selected cells.
 This approach leverages cache locality — by working with small, contiguous blocks of memory, data stays in the CPU cache longer, reducing memory access time.
 As a result, it provides a significant performance boost compared to a simple sequential pass through all cells.
 */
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

    private static final int NW = -CHUNK_SIZE - 1;
    private static final int N  = -CHUNK_SIZE;
    private static final int NE = -CHUNK_SIZE + 1;
    private static final int W  = -1;
    private static final int C  = 0;
    private static final int E  = 1;
    private static final int SW = CHUNK_SIZE - 1;
    private static final int S  = CHUNK_SIZE;
    private static final int SE = CHUNK_SIZE + 1;

    private static final int CANDIDATES_BUFFER_SIZE = CHUNK_SIZE * CHUNK_SIZE;

    private static final int[] candidatesBuffer = new int[CANDIDATES_BUFFER_SIZE];
    private static final boolean[] processed = new boolean[CANDIDATES_BUFFER_SIZE];
    private static final byte[] neighbors = new byte[9];

    private int candidatesBufferIndex = 0;

    public final void process() {
        SpatialGrid read = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid back = tripleBuffer.getBack();
        int width = read.getWidth();
        int height = read.getHeight();
        for (int chunkY = 0; chunkY < height; chunkY++) {
            int row = chunkY * width;
            for (int chunkX = 0; chunkX < width; chunkX++) {
                int chunkIndex = row + chunkX;
                if (read.isChunkStable(chunkIndex)) continue;
                candidatesBufferIndex = 0;
                collectCandidates(read.getChunk(chunkIndex));
                processCandidates(read, back, chunkIndex);
            }
        }
    }


    private void collectCandidates(byte[] chunk) {
        for (int y = 2; y < CHUNK_SIZE - 2; y++) {
            int start = y * CHUNK_SIZE + 2;
            int end   = y * CHUNK_SIZE + (CHUNK_SIZE - 2);
            for (int i = start; i < end; i++) {
                if (chunk[i] == deadCellState) continue;
                addCandidatesToBuffer(i);
            }
        }
    }

    private void addCandidatesToBuffer(int i) {
        if (!processed[i + NW]) { processed[i + NW] = true; candidatesBuffer[candidatesBufferIndex++] = i + NW; }
        if (!processed[i + N ]) { processed[i + N ] = true; candidatesBuffer[candidatesBufferIndex++] = i + N ; }
        if (!processed[i + NE]) { processed[i + NE] = true; candidatesBuffer[candidatesBufferIndex++] = i + NE; }
        if (!processed[i + W ]) { processed[i + W ] = true; candidatesBuffer[candidatesBufferIndex++] = i + W ; }
        if (!processed[i + C ]) { processed[i + C ] = true; candidatesBuffer[candidatesBufferIndex++] = i + C ; }
        if (!processed[i + E ]) { processed[i + E ] = true; candidatesBuffer[candidatesBufferIndex++] = i + E ; }
        if (!processed[i + SW]) { processed[i + SW] = true; candidatesBuffer[candidatesBufferIndex++] = i + SW; }
        if (!processed[i + S ]) { processed[i + S ] = true; candidatesBuffer[candidatesBufferIndex++] = i + S ; }
        if (!processed[i + SE]) { processed[i + SE] = true; candidatesBuffer[candidatesBufferIndex++] = i + SE; }
    }

    private void processCandidates(SpatialGrid read, MutableSpatialGrid back, int chunkIndex) {
        int bufferSize = candidatesBufferIndex;
        for (int i = 0; i < bufferSize; i++) {
            int cellIndex = candidatesBuffer[i];
            read.loadIntraChunkNeighborsForIndex(neighbors, chunkIndex, cellIndex);

            byte nextState = rule.apply(neighbors);
            back.putInChunk(chunkIndex, cellIndex, nextState);

            processed[cellIndex] = false;
        }

    }
}

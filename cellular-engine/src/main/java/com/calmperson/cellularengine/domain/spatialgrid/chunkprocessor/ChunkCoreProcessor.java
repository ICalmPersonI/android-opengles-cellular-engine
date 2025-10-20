package com.calmperson.cellularengine.domain.spatialgrid.chunkprocessor;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.calmperson.cellularengine.domain.rule.RuleFunction;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;


public class ChunkCoreProcessor {

    private final SpatialGridTripleBuffer tripleBuffer;
    private final RuleFunction rule;

    public ChunkCoreProcessor(
            SpatialGridTripleBuffer tripleBuffer,
            RuleFunction rule
    ) {
        this.tripleBuffer = tripleBuffer;
        this.rule = rule;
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
        SpatialGrid readBuffer = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid backBuffer = tripleBuffer.getBack();

        byte deadCellState = tripleBuffer.getBack().getDeadCellState();

        int width = readBuffer.getWidthInChunks();
        int height = readBuffer.getHeightInChunks();

        for (int chunkY = 0; chunkY < height; chunkY++) {
            int row = chunkY * width;
            for (int chunkX = 0; chunkX < width; chunkX++) {
                int chunkIndex = row + chunkX;
                if (readBuffer.isChunkStable(chunkIndex)) continue;

                candidatesBufferIndex = 0;
                byte[] readChunk = readBuffer.getChunk(chunkIndex);
                collectCandidates(readChunk, deadCellState);
                processCandidates(readChunk, backBuffer, chunkIndex);
            }
        }
    }

    private static final int START_Y = 2; private static final int END_Y = CHUNK_SIZE - 2;
    private static final int START_X = 2; private static final int END_X = CHUNK_SIZE - 2;

    private void collectCandidates(byte[] chunk, byte deadCellState) {
        for (int y = START_Y; y < END_Y; y++) {
            int row = y * CHUNK_SIZE;
            for (int x = START_X; x < END_X; x++) {
                int i = row + x;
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


    private void processCandidates(byte[] chunk, MutableSpatialGrid backBuffer, int chunkIndex) {
        int bufferSize = candidatesBufferIndex;
        for (int i = 0; i < bufferSize; i++) {
            int cellIndex = candidatesBuffer[i];
            loadIntraChunkNeighborsForIndex(chunk, cellIndex);

            byte nextState = rule.apply(neighbors);
            backBuffer.putInChunk(chunkIndex, cellIndex, nextState);

            processed[cellIndex] = false;
        }

    }

    private void loadIntraChunkNeighborsForIndex(byte[] chunk, int cellIndex) {
        neighbors[0] = chunk[cellIndex + NW];
        neighbors[1] = chunk[cellIndex + N];
        neighbors[2] = chunk[cellIndex + NE];
        neighbors[3] = chunk[cellIndex + W];
        neighbors[4] = chunk[cellIndex + C];
        neighbors[5] = chunk[cellIndex + E];
        neighbors[6] = chunk[cellIndex + SW];
        neighbors[7] = chunk[cellIndex + S];
        neighbors[8] = chunk[cellIndex + SE];
    }

}

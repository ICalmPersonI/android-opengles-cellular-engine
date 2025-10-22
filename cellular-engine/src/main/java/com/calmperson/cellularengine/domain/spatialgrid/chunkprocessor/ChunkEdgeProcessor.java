package com.calmperson.cellularengine.domain.spatialgrid.chunkprocessor;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.utils.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.utils.CoordinateAdapter.getY;
import static com.calmperson.cellularengine.utils.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;

public class ChunkEdgeProcessor {

    private final CellStateTransitionTable transitionTable;

    public ChunkEdgeProcessor(CellStateTransitionTable transitionTable) {
        this.transitionTable = transitionTable;
    }

    private static final int[][] NEIGHBOR_OFFSETS = {
            {-1, -1}, {0, -1}, {1, -1},
            {-1, 0},  {0, 0},  {1, 0},
            {-1, 1},  {0, 1},  {1, 1},
    };
    private static final byte PROCESSED_CELL = Byte.MAX_VALUE;
    private static final int CANDIDATES_BUFFER_SIZE = CHUNK_SIZE * 20;

    private final long[] candidatesBuffer = new long[CANDIDATES_BUFFER_SIZE];

    private int candidatesBufferIndex = 0;

    public final void process(SpatialGridTripleBuffer tripleBuffer) {
        SpatialGrid readBuffer = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid backBuffer = tripleBuffer.getBack();

        byte deadCellState = readBuffer.getDeadCellState();
        int widthInChunks = readBuffer.getWidthInChunks();

        int width = readBuffer.getWidthInChunks();
        int height = readBuffer.getHeightInChunks();

        for (int chunkY = 0; chunkY < height; chunkY++) {
            int row = chunkY * width;
            for (int chunkX = 0; chunkX < width; chunkX++) {
                int chunkIndex = row + chunkX;
                if (readBuffer.isChunkStable(chunkIndex)) continue;

                candidatesBufferIndex = 0;
                collectCandidates(
                        backBuffer, deadCellState,
                        readBuffer.getChunk(chunkIndex), chunkX, chunkY
                );
                processCandidates(readBuffer, backBuffer, widthInChunks);
            }
        }
    }

    private void collectCandidates(
            MutableSpatialGrid backBuffer, int deadCellState,
            byte[] chunk, int chunkX, int chunkY
    ) {
        int last = CHUNK_SIZE - 1;
        int penultimate = CHUNK_SIZE - 2;

        // Horizontal edges
        int topRow = 0;
        int secondRow = 1;
        int bottomRow = last;
        int penultimateRow = penultimate;

        for (int x = 0; x < CHUNK_SIZE; x++) {
            // Top row
            int idxTop = x;
            if (chunk[idxTop] != deadCellState) addCandidatesToBuffer(backBuffer, chunkX, chunkY, x, topRow);

            int idxSecond = secondRow * CHUNK_SIZE + x;
            if (chunk[idxSecond] != deadCellState) addCandidatesToBuffer(backBuffer, chunkX, chunkY, x, secondRow);

            // Bottom row
            int idxBottom = bottomRow * CHUNK_SIZE + x;
            if (chunk[idxBottom] != deadCellState) addCandidatesToBuffer(backBuffer, chunkX, chunkY, x, bottomRow);

            int idxPenultimate = penultimateRow * CHUNK_SIZE + x;
            if (chunk[idxPenultimate] != deadCellState) addCandidatesToBuffer(backBuffer, chunkX, chunkY, x, penultimateRow);
        }

        // Vertical edges
        for (int y = 0; y < CHUNK_SIZE; y++) {
            int rowStart = y * CHUNK_SIZE;

            int idxLeft = rowStart;           // x = 0
            if (chunk[idxLeft] != deadCellState) addCandidatesToBuffer(backBuffer, chunkX, chunkY, 0, y);

            int idxSecond = rowStart + 1;     // x = 1
            if (chunk[idxSecond] != deadCellState) addCandidatesToBuffer(backBuffer, chunkX, chunkY, 1, y);

            int idxRight = rowStart + last;   // x = CHUNK_SIZE - 1
            if (chunk[idxRight] != deadCellState) addCandidatesToBuffer(backBuffer, chunkX, chunkY, last, y);

            int idxPenultimate = rowStart + penultimate; // x = CHUNK_SIZE - 2
            if (chunk[idxPenultimate] != deadCellState) addCandidatesToBuffer(backBuffer, chunkX, chunkY, penultimate, y);
        }
    }

    private void addCandidatesToBuffer(
            MutableSpatialGrid backBuffer, int chunkX, int chunkY, int x, int y
    ) {
        int worldX = chunkX * CHUNK_SIZE + x;
        int worldY = chunkY * CHUNK_SIZE + y;

        for (int[] offset : NEIGHBOR_OFFSETS) {
            int dx = worldX + offset[0];
            int dy = worldY + offset[1];
            if (backBuffer.getValueOrDefault(dx, dy, PROCESSED_CELL) == PROCESSED_CELL) continue;
            candidatesBuffer[candidatesBufferIndex++] = pack(dx, dy);
            backBuffer.put(dx, dy, PROCESSED_CELL);
        }

    }

    private void processCandidates(
            SpatialGrid readBuffer, MutableSpatialGrid backBuffer, int widthInChunks
    ) {
        int bufferSize = candidatesBufferIndex;
        for (int i = 0; i < bufferSize; i++) {
            long packed = candidatesBuffer[i];
            int x = getX(packed);
            int y = getY(packed);
            byte nextState = nextState(readBuffer, widthInChunks, x, y);
            backBuffer.put(x, y, nextState);
        }


    }

    private static final int MASK = CHUNK_SIZE - 1;

    private byte nextState(
            SpatialGrid readBuffer, int widthInChunks,
            int x, int y
    ) {
        int xm1 = x - 1, xp1 = x + 1;
        int ym1 = y - 1, yp1 = y + 1;

        int xM1Mask = xm1 & MASK, xMask = x & MASK, xP1Mask = xp1 & MASK;
        int yM1Mask = ym1 & MASK, yMask = y & MASK, yP1Mask = yp1 & MASK;

        int topRow    = ym1 >> CHUNK_SIZE_LOG_2;
        int midRow    = y   >> CHUNK_SIZE_LOG_2;
        int bottomRow = yp1 >> CHUNK_SIZE_LOG_2;

        int leftCol   = xm1 >> CHUNK_SIZE_LOG_2;
        int midCol    = x   >> CHUNK_SIZE_LOG_2;
        int rightCol  = xp1 >> CHUNK_SIZE_LOG_2;

        int tlChunk = topRow * widthInChunks + leftCol;
        int tChunk  = topRow * widthInChunks + midCol;
        int trChunk = topRow * widthInChunks + rightCol;

        int lChunk  = midRow * widthInChunks + leftCol;
        int cChunk  = midRow * widthInChunks + midCol;
        int rChunk  = midRow * widthInChunks + rightCol;

        int blChunk = bottomRow * widthInChunks + leftCol;
        int bChunk  = bottomRow * widthInChunks + midCol;
        int brChunk = bottomRow * widthInChunks + rightCol;

        byte nw = readBuffer.getValue(tlChunk, yM1Mask, xM1Mask), n    = readBuffer.getValue(tChunk,  yM1Mask, xMask), ne = readBuffer.getValue(trChunk, yM1Mask, xP1Mask);
        byte w  = readBuffer.getValue(lChunk,  yMask, xM1Mask),   self = readBuffer.getValue(cChunk,  yMask, xMask),   e  = readBuffer.getValue(rChunk,  yMask, xP1Mask);
        byte sw = readBuffer.getValue(blChunk, yP1Mask, xM1Mask), s    = readBuffer.getValue(bChunk,  yP1Mask, xMask), se = readBuffer.getValue(brChunk, yP1Mask, xP1Mask);

        return transitionTable.nextState(
                nw, n, ne,
                w, self, e,
                sw, s, se
        );
    }

}

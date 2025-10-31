package com.calmperson.cellularengine.domain.spatialgrid.processor;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.E;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.FLAT_EXTENDED_CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.N;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.NE;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.NW;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.S;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.SE;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.SW;
import static com.calmperson.cellularengine.domain.spatialgrid.processor.ExtendedChunk.W;

import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;


public class SpatialGridProcessor {

    private final CellStateTransitionTable transitionTable;

    public SpatialGridProcessor(CellStateTransitionTable transitionTable) {
        this.transitionTable = transitionTable;
    }

    private final ExtendedChunk extendedChunk = new ExtendedChunk();

    private int topLeftChunkOffset = 0;
    private int topChunkOffset = 0;
    private int topRightChunkOffset = 0;

    private int leftChunkOffset = 0;
    private int centerChunkOffset = 0;
    private int rightChunkOffset = 0;

    private int bottomLeftChunkOffset = 0;
    private int bottomChunkOffset = 0;
    private int bottomRightChunkOffset = 0;

    public final void process(SpatialGridTripleBuffer tripleBuffer) {
        SpatialGrid readBuffer = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid backBuffer = tripleBuffer.getBack();

        int widthInChunks = readBuffer.getWidthInChunks();
        int heightInChunks = readBuffer.getHeightInChunks();

        byte[] read = readBuffer.getChunks();
        byte[] back = backBuffer.getChunks();
        boolean[] isDirty = backBuffer.getIsDirty();

        byte[] table = transitionTable.getTable();

        for (int chunkY = 0; chunkY < heightInChunks; chunkY++) {
            int row = chunkY * widthInChunks;
            for (int chunkX = 0; chunkX < widthInChunks; chunkX++) {
                int chunkIndex = row + chunkX;
                if (readBuffer.isChunkStable(chunkIndex)) continue;

                determineOffsets(chunkIndex, chunkX, chunkY, widthInChunks, heightInChunks);
                fillExtendedChunk(read);

                processExtendedChunk(read, back, isDirty, table);
            }
        }

    }

    private void fillExtendedChunk(byte[] read) {
        extendedChunk.fillTopLeftRegion(read, topLeftChunkOffset);
        extendedChunk.fillTopRegion(read, topChunkOffset);
        extendedChunk.fillTopRightRegion(read, topRightChunkOffset);

        extendedChunk.fillLeftRegion(read, leftChunkOffset);
        extendedChunk.fillCenterRegion(read, centerChunkOffset);
        extendedChunk.fillRightRegion(read, rightChunkOffset);

        extendedChunk.fillBottomLeftRegion(read, bottomLeftChunkOffset);
        extendedChunk.fillBottomRegion(read, bottomChunkOffset);
        extendedChunk.fillBottomRightRegion(read, bottomRightChunkOffset);
    }

    private void determineOffsets(int centerChunkIndex, int chunkX, int chunkY, int widthInChunks, int heightInChunks) {
        int lx = (chunkX - 1 + widthInChunks) % widthInChunks, x = chunkX, rx = (chunkX + 1 + widthInChunks) % widthInChunks;
        int ty = (chunkY - 1 + heightInChunks) % heightInChunks, y = chunkY, by = (chunkY + 1 + heightInChunks) % heightInChunks;

        topLeftChunkOffset     = (ty * widthInChunks + lx) << FLAT_CHUNK_SIZE_LOG_2;
        topChunkOffset         = (ty * widthInChunks + x) << FLAT_CHUNK_SIZE_LOG_2;
        topRightChunkOffset    = (ty * widthInChunks + rx) << FLAT_CHUNK_SIZE_LOG_2;

        leftChunkOffset        = (y * widthInChunks + lx) << FLAT_CHUNK_SIZE_LOG_2;
        centerChunkOffset      = centerChunkIndex << FLAT_CHUNK_SIZE_LOG_2;
        rightChunkOffset       = (y * widthInChunks + rx) << FLAT_CHUNK_SIZE_LOG_2;

        bottomLeftChunkOffset  = (by * widthInChunks + lx) << FLAT_CHUNK_SIZE_LOG_2;
        bottomChunkOffset      = (by * widthInChunks + x) << FLAT_CHUNK_SIZE_LOG_2;
        bottomRightChunkOffset = (by * widthInChunks + rx) << FLAT_CHUNK_SIZE_LOG_2;
    }

    private void processExtendedChunk(byte[] read, byte[] back, boolean[] isDirty, byte[] table) {
        byte[] lsbs = extendedChunk.lsbs;
        int[] indices = extendedChunk.indices;
        boolean[] candidates = extendedChunk.candidates;

        for (int i = 0; i < FLAT_EXTENDED_CHUNK_SIZE; i++) {
            if (candidates[i]) {
                int cellIndex = indices[i];

                byte nw = lsbs[i + NW], n = lsbs[i + N    ], ne = lsbs[i + NE];
                byte w =  lsbs[i + W ], c = read[cellIndex], e =  lsbs[i + E ];
                byte sw = lsbs[i + SW], s = lsbs[i + S    ], se = lsbs[i + SE];

                int index = ((c & 0xFF) << 8) | ((nw << 7) | (n << 6) | (ne << 5) | (w << 4) | (e << 3) | (sw << 2) | (s << 1) | se);
                byte nextState = table[index];

                int chunkIndex = cellIndex >> FLAT_CHUNK_SIZE_LOG_2;
                isDirty[chunkIndex] = true;

                back[cellIndex] = nextState;

                candidates[i] = false;
            }
        }

    }

}

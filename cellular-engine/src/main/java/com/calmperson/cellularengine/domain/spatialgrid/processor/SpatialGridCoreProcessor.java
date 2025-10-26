package com.calmperson.cellularengine.domain.spatialgrid.processor;



import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;

public class SpatialGridCoreProcessor extends SpatialGridProcessor {

    public SpatialGridCoreProcessor(CellStateTransitionTable transitionTable) {
        super(transitionTable);
    }

    public final void process(SpatialGridTripleBuffer tripleBuffer) {
        SpatialGrid readBuffer = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid backBuffer = tripleBuffer.getBack();

        int width = readBuffer.getWidthInChunks();
        int height = readBuffer.getHeightInChunks();

        byte[] read = readBuffer.getChunks();
        byte[] back = backBuffer.getChunks();
        boolean[] isDirty = backBuffer.getIsDirty();

        byte[] table = transitionTable.getTable();

        for (int chunkY = 1; chunkY < height - 1; chunkY++) {
            int row = chunkY * width;
            for (int chunkX = 1; chunkX < width - 1; chunkX++) {
                int chunkIndex = row + chunkX;
                if (readBuffer.isChunkStable(chunkIndex)) continue;

                fillOffsets(chunkIndex, chunkX, chunkY, width);
                fillExtendedChunk(read);

                candidatesBufferIndex = 0;
                collectCandidates();
                processCandidates(read, back, isDirty, table);
            }
        }

    }

    private void fillExtendedChunk(byte[] read) {
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_LEFT_REGION, neighborOffsets[0][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_REGION, neighborOffsets[0][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_RIGHT_REGION, neighborOffsets[0][2]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_LEFT_REGION, neighborOffsets[1][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_RIGHT_REGION, neighborOffsets[1][2]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_LEFT_REGION, neighborOffsets[2][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_REGION, neighborOffsets[2][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_RIGHT_REGION, neighborOffsets[2][2]);
    }

}

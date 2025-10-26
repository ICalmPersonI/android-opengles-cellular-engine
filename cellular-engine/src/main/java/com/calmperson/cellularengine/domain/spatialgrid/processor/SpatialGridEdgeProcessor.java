package com.calmperson.cellularengine.domain.spatialgrid.processor;


import com.calmperson.cellularengine.domain.cellstate.CellStateTransitionTable;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;

public class SpatialGridEdgeProcessor extends SpatialGridProcessor {

    public SpatialGridEdgeProcessor(CellStateTransitionTable transitionTable) {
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

        processLeftEdge(readBuffer, read, back, isDirty, table, width, height);
        processTopEdge(readBuffer, read, back, isDirty, table, width, height);
        processRightEdge(readBuffer, read, back, isDirty, table, width, height);
        processBottomEdge(readBuffer, read, back, isDirty, table, width, height);
        processTopLeftEdge(readBuffer, read, back, isDirty, table, width, height);
        processTopRightEdge(readBuffer, read, back, isDirty, table, width, height);
        processBottomLeftEdge(readBuffer, read, back, isDirty, table, width, height);
        processBottomRightEdge(readBuffer, read, back, isDirty, table, width, height);
    }

    private void processLeftEdge(SpatialGrid readBuffer, byte[] read, byte[] back, boolean[] isDirty, byte[] table, int width, int height) {
        for (int chunkY = 1; chunkY < height - 1; chunkY++) {
            int chunkX = 0;
            int chunkIndex = chunkY * width + chunkX;
            if (readBuffer.isChunkStable(chunkIndex)) continue;

            fillOffsets(chunkIndex, chunkX, chunkY, width);
            fillExtendedChunkForLeftEdge(read);

            candidatesBufferIndex = 0;
            collectCandidates();
            processCandidates(read, back, isDirty, table);
        }
    }

    private void processTopEdge(SpatialGrid readBuffer, byte[] read, byte[] back, boolean[] isDirty, byte[] table, int width, int height) {
        for (int chunkX = 1; chunkX < width - 1; chunkX++) {
            int chunkY = 0;
            int chunkIndex = chunkX;
            if (readBuffer.isChunkStable(chunkIndex)) continue;

            fillOffsets(chunkIndex, chunkX, chunkY, width);
            fillExtendedChunkForTopEdge(read);

            candidatesBufferIndex = 0;
            collectCandidates();
            processCandidates(read, back, isDirty, table);
        }
    }

    private void processRightEdge(SpatialGrid readBuffer, byte[] read, byte[] back, boolean[] isDirty, byte[] table, int width, int height) {
        for (int chunkY = 1; chunkY < height - 1; chunkY++) {
            int chunkX = width - 1;
            int chunkIndex = chunkY * width + chunkX;
            if (readBuffer.isChunkStable(chunkIndex)) continue;

            fillOffsets(chunkIndex, chunkX, chunkY, width);
            fillExtendedChunkForRightEdge(read);

            candidatesBufferIndex = 0;
            collectCandidates();
            processCandidates(read, back, isDirty, table);
        }
    }

    private void processBottomEdge(SpatialGrid readBuffer, byte[] read, byte[] back, boolean[] isDirty, byte[] table, int width, int height) {
        for (int chunkX = 1; chunkX < width - 1; chunkX++) {
            int chunkY = height - 1;
            int chunkIndex = chunkY * width + chunkX;
            if (readBuffer.isChunkStable(chunkIndex)) continue;

            fillOffsets(chunkIndex, chunkX, chunkY, width);
            fillExtendedChunkForBottomEdge(read);

            candidatesBufferIndex = 0;
            collectCandidates();
            processCandidates(read, back, isDirty, table);
        }
    }

    private void processTopLeftEdge(SpatialGrid readBuffer, byte[] read, byte[] back, boolean[] isDirty, byte[] table, int width, int height) {
        int chunkY = 0;
        int chunkX = 0;
        int chunkIndex = chunkY * width + chunkX;
        if (readBuffer.isChunkStable(chunkIndex)) return;

        fillOffsets(chunkIndex, chunkX, chunkY, width);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_RIGHT_REGION, neighborOffsets[1][2]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_REGION, neighborOffsets[2][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_RIGHT_REGION, neighborOffsets[2][2]);

        candidatesBufferIndex = 0;
        collectCandidates();
        processCandidates(read, back, isDirty, table);
    }

    private void processTopRightEdge(SpatialGrid readBuffer, byte[] read, byte[] back, boolean[] isDirty, byte[] table, int width, int height) {
        int chunkY = 0;
        int chunkX = width - 1;
        int chunkIndex = chunkY * width + chunkX;
        if (readBuffer.isChunkStable(chunkIndex)) return;

        fillOffsets(chunkIndex, chunkX, chunkY, width);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_LEFT_REGION, neighborOffsets[1][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_LEFT_REGION, neighborOffsets[2][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_REGION, neighborOffsets[2][1]);

        candidatesBufferIndex = 0;
        collectCandidates();
        processCandidates(read, back, isDirty, table);
    }

    private void processBottomLeftEdge(SpatialGrid readBuffer, byte[] read, byte[] back, boolean[] isDirty, byte[] table, int width, int height) {
        int chunkY = height - 1;
        int chunkX = 0;
        int chunkIndex = chunkY * width + chunkX;
        if (readBuffer.isChunkStable(chunkIndex)) return;

        fillOffsets(chunkIndex, chunkX, chunkY, width);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_REGION, neighborOffsets[0][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_RIGHT_REGION, neighborOffsets[0][2]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_LEFT_REGION, neighborOffsets[1][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);

        candidatesBufferIndex = 0;
        collectCandidates();
        processCandidates(read, back, isDirty, table);
    }

    private void processBottomRightEdge(SpatialGrid readBuffer, byte[] read, byte[] back, boolean[] isDirty, byte[] table, int width, int height) {
        int chunkY = height - 1;
        int chunkX = width - 1;
        int chunkIndex = chunkY * width + chunkX;
        if (readBuffer.isChunkStable(chunkIndex)) return;

        fillOffsets(chunkIndex, chunkX, chunkY, width);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_LEFT_REGION, neighborOffsets[0][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_REGION, neighborOffsets[0][1]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_LEFT_REGION, neighborOffsets[1][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);

        candidatesBufferIndex = 0;
        collectCandidates();
        processCandidates(read, back, isDirty, table);
    }

    private void fillExtendedChunkForLeftEdge(byte[] read) {
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_REGION, neighborOffsets[0][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_RIGHT_REGION, neighborOffsets[0][2]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_RIGHT_REGION, neighborOffsets[1][2]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_REGION, neighborOffsets[2][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_RIGHT_REGION, neighborOffsets[2][2]);
    }

    private void fillExtendedChunkForTopEdge(byte[] read) {
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_LEFT_REGION, neighborOffsets[1][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_RIGHT_REGION, neighborOffsets[1][2]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_LEFT_REGION, neighborOffsets[2][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_REGION, neighborOffsets[2][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_RIGHT_REGION, neighborOffsets[2][2]);
    }

    private void fillExtendedChunkForRightEdge(byte[] read) {
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_LEFT_REGION, neighborOffsets[0][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_REGION, neighborOffsets[0][1]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_LEFT_REGION, neighborOffsets[1][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_LEFT_REGION, neighborOffsets[2][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_BOTTOM_REGION, neighborOffsets[2][1]);
    }

    private void fillExtendedChunkForBottomEdge(byte[] read) {
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_LEFT_REGION, neighborOffsets[0][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_REGION, neighborOffsets[0][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_TOP_RIGHT_REGION, neighborOffsets[0][2]);

        fillExtendedChunkRegion(read, EXTENDED_CHUNK_LEFT_REGION, neighborOffsets[1][0]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_CENTER_REGION, neighborOffsets[1][1]);
        fillExtendedChunkRegion(read, EXTENDED_CHUNK_RIGHT_REGION, neighborOffsets[1][2]);
    }



}

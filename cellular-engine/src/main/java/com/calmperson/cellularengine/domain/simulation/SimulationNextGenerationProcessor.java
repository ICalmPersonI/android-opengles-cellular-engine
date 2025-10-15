package com.calmperson.cellularengine.domain.simulation;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.domain.cellstate.CellStateManager;
import com.calmperson.cellularengine.domain.spatialgrid.MutableSpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;

import java.util.BitSet;

public class SimulationNextGenerationProcessor {
    private final static int CANDIDATES_BUFFER_SIZE = (CHUNK_SIZE + 4) * (CHUNK_SIZE + 4) * 6;

    private final long[] candidatesBuffer = new long[CANDIDATES_BUFFER_SIZE];
    private final byte[][] neighborsBuffer = new byte[3][3];

    private int candidatesBufferIndex = 0;

    private final ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid> tripleBuffer;
    private final byte deadCellState;
    private final BitSet[] processed;

    public SimulationNextGenerationProcessor(ThreadSafeTripleBuffer<SpatialGrid, MutableSpatialGrid> tripleBuffer) {
        this.tripleBuffer = tripleBuffer;
        this.deadCellState = tripleBuffer.getBack().getDeadCellState();
        this.processed = new BitSet[tripleBuffer.getBack().getTotalWidth()];
        for (int i = 0; i < processed.length; i++) {
            processed[i] = new BitSet();
        }
    }

    public final void processNextGeneration() {
        clearProcessedBitSet();

        SpatialGrid curr = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid next = tripleBuffer.getBack();
        int width = curr.getWidth();
        int height = curr.getHeight();
        for (int chunkX = 0; chunkX < width; chunkX++) {
            for (int chunkY = 0; chunkY < height; chunkY++) {
                if (next.isChunkStable(chunkX, chunkY)) continue;
                processChunk(chunkX, chunkY);
                processCandidates(candidatesBufferIndex);
            }
        }
    }

    private void processChunk(int chunkX, int chunkY) {
        SpatialGrid curr = tripleBuffer.getCurrentReadBuffer();
        int gridWidth = curr.getTotalWidth();
        int gridHeigh = curr.getTotalHeight();
        byte[] chunk = curr.getChunk(chunkX, chunkY);

        candidatesBufferIndex = 0;
        for (int localX = 0; localX < CHUNK_SIZE; localX++) {
            for (int localY = 0; localY < CHUNK_SIZE; localY++) {
                int index = localY * CHUNK_SIZE + localX;
                byte currState = chunk[index];

                if (currState == deadCellState) continue;

                int x = chunkX * CHUNK_SIZE + localX;
                int y = chunkY * CHUNK_SIZE + localY;

                if (x - 1 >= 0 && y - 1 >= 0 && !processed[x - 1].get(y - 1)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x - 1, y - 1);
                    processed[x - 1].set(y - 1);
                }
                if ( y - 1 >= 0 && !processed[x].get(y - 1)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x, y - 1);
                    processed[x].set(y - 1);
                }
                if (x + 1 < gridWidth && y - 1 >= 0 && !processed[x + 1].get(y - 1)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x + 1, y - 1);
                    processed[x + 1].set(y - 1);
                }

                if (x - 1 >= 0 && !processed[x - 1].get(y)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x - 1, y);
                    processed[x - 1].set(y);
                }
                if (!processed[x].get(y)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x, y);
                    processed[x].set(y);
                }
                if (x + 1 < gridWidth && !processed[x + 1].get(y)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x + 1, y);
                    processed[x + 1].set(y);
                }

                if (x - 1 >= 0 && y + 1 < gridHeigh && !processed[x - 1].get(y + 1)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x - 1, y + 1);
                    processed[x - 1].set(y + 1);
                }
                if (y + 1 < gridHeigh && !processed[x].get(y + 1)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x, y + 1);
                    processed[x].set(y + 1);
                }
                if (x + 1 < gridWidth && y + 1 < gridHeigh && !processed[x + 1].get(y + 1)) {
                    candidatesBuffer[candidatesBufferIndex++] = pack(x + 1, y + 1);
                    processed[x + 1].set(y + 1);
                }

            }
        }

    }

    private void processCandidates(int bufferSize) {
        SpatialGrid curr = tripleBuffer.getCurrentReadBuffer();
        MutableSpatialGrid next = tripleBuffer.getBack();

        for (int i = 0; i < bufferSize; i++) {
            int x = getX(candidatesBuffer[i]);
            int y = getY(candidatesBuffer[i]);
            curr.getNeighbors(neighborsBuffer, x, y);
            byte nextState = CellStateManager.nextState(neighborsBuffer);
            next.put(x, y, nextState);
        }
    }

    private void clearProcessedBitSet() {
        int m = processed.length;
        for (int i = 0; i < m; i++) {
            processed[i].clear();
        }
    }

}

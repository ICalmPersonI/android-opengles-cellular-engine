package com.calmperson.core.simulation.inputbuffer;

import static com.calmperson.core.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.core.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG2;
import static com.calmperson.core.utils.CoordinatePacker.pack;



import java.nio.ByteBuffer;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;

public class MutableSimulationInputBuffer extends SimulationInputBuffer {

    public MutableSimulationInputBuffer(int widthInChunks, int heightInChunks) {
        super(widthInChunks, heightInChunks);
    }

    public void merge(MutableSimulationInputBuffer src) {
        this.isNotEmpty.clear();

        for (Long2ObjectMap.Entry<ByteBuffer> entry : src.chunks.long2ObjectEntrySet()) {
            long key = entry.getLongKey();
            ByteBuffer value = entry.getValue();

            ByteBuffer dst = this.chunks.computeIfAbsent(key, (k) -> createChunks());

            dst.rewind();
            value.rewind();
            dst.put(value);

            this.isNotEmpty.put(key, src.isNotEmpty.get(key));
        }

        this.isEmpty = src.isEmpty;
    }

    public void put(int x, int y, byte value) {
        int chunkX = x >> CHUNK_SIZE_LOG2;
        int chunkY = y >> CHUNK_SIZE_LOG2;
        if (chunkX < 0 || chunkX >= widthInChunks || chunkY < 0 || chunkY >= heightInChunks) return;

        long key = pack(chunkX, chunkY);
        ByteBuffer chunk = chunks.computeIfAbsent(key, (k) -> createChunks());

        int cellX = (x & (CHUNK_SIZE - 1));
        int cellY = (y & (CHUNK_SIZE - 1));

        int cellIndex = (cellY << CHUNK_SIZE_LOG2) + cellX;

        chunk.put(cellIndex, value);

        isNotEmpty.put(key, true);
        isEmpty = false;
    }

    public void clear() {
        isEmpty = true;
        isNotEmpty.clear();
        for (ByteBuffer chunk : chunks.values()) {
            chunk.clear();
            chunk.put(EMPTY_CHUNK);
            chunk.rewind();
        }
    }
}

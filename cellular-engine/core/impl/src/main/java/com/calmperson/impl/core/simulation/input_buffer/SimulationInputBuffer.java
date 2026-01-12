package com.calmperson.impl.core.simulation.input_buffer;


import static com.calmperson.api.core.Constants.FLAT_CHUNK_SIZE;
import static com.calmperson.impl.core.cell_state.CellStateRegistryImpl.EMPTY_CELL_STATE;
import static com.calmperson.impl.core.utils.CoordinatePacker.getX;
import static com.calmperson.impl.core.utils.CoordinatePacker.getY;
import static com.calmperson.impl.core.utils.CoordinatePacker.pack;

import com.calmperson.api.core.simulation.SimulationInputBufferChunksProvider;
import com.calmperson.impl.core.spatial_grid.MutableSpatialGrid;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Arrays;

import it.unimi.dsi.fastutil.longs.Long2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;

public abstract class SimulationInputBuffer implements SimulationInputBufferChunksProvider {

    protected static final byte[] EMPTY_CHUNK = new byte[FLAT_CHUNK_SIZE];

    static {
        Arrays.fill(EMPTY_CHUNK, EMPTY_CELL_STATE);
    }

    protected final int widthInChunks;
    protected final int heightInChunks;

    protected final Long2BooleanOpenHashMap isNotEmpty = new Long2BooleanOpenHashMap();
    protected final Long2ObjectOpenHashMap<ByteBuffer> chunks = new Long2ObjectOpenHashMap<>();

    protected boolean isEmpty = true;

    public SimulationInputBuffer(int widthInChunks, int heightInChunks) {
        this.widthInChunks = widthInChunks;
        this.heightInChunks = heightInChunks;
    }

    public ByteBuffer getChunk(int chunkX, int chunkY) {
        long key = pack(chunkX, chunkY);
        ByteBuffer chunk = chunks.get(key);
        return chunk != null && isNotEmpty.get(key) ? chunk : null;
    }

    public void release(MutableSpatialGrid grid) {
        for (Long2ObjectMap.Entry<ByteBuffer> entry : chunks.long2ObjectEntrySet()) {
            long key = entry.getLongKey();
            ByteBuffer buffer = entry.getValue();

            int chunkX = getX(key);
            int chunkY = getY(key);
            //grid.put(chunkX, chunkY, buffer);
        }
    }

    protected ByteBuffer createChunks() {
        ByteBuffer chunk = ByteBuffer.allocateDirect(FLAT_CHUNK_SIZE).order(ByteOrder.nativeOrder());
        chunk.put(EMPTY_CHUNK);
        chunk.rewind();
        return chunk;
    }

    public boolean isEmpty() {
        return isEmpty;
    }

    public void dispose() {
        chunks.clear();
    }
}

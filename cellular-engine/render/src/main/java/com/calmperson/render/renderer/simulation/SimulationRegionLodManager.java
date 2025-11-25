package com.calmperson.render.renderer.simulation;

import static com.badlogic.gdx.math.MathUtils.log2;
import static com.calmperson.core.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.core.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.core.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE;
import static com.calmperson.core.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE_LOG_2;

import com.badlogic.gdx.graphics.GL30;
import com.calmperson.render.graphics.Texture;
import com.calmperson.render.graphics.TexturePool;

import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public class SimulationRegionLodManager {

    public final static float LOD_THRESHOLD_MIN_VALUE = 0f;
    public final static float LOD_THRESHOLD_MAX_VALUE = 1f;

    public final static int MAX_REGION_SIZE = 4096;
    private static final int MAX_REGION_SIZE_LOG_2 = (int) log2(MAX_REGION_SIZE);

    private final Int2ObjectOpenHashMap<Int2IntOpenHashMap> lods = new Int2ObjectOpenHashMap<>();

    private int chunkSize = CHUNK_SIZE;
    private int chunkSizeLog2 = CHUNK_SIZE_LOG_2;
    private int flatChunkSize = FLAT_CHUNK_SIZE;
    private int flatChunkSizeLog2 = FLAT_CHUNK_SIZE_LOG_2;
    private int stride = 1;

    public SimulationRegionLodManager(TexturePool texturePool) {
        int[] textureHandles = new int[MAX_REGION_SIZE_LOG_2 + 1];
        for (int chunkLog = 1; chunkLog <= MAX_REGION_SIZE_LOG_2; chunkLog++) {
            int chunkSize = 1 << chunkLog;
            textureHandles[chunkLog] = texturePool.createTexture(() -> new Texture(chunkSize, chunkSize, GL30.GL_R8, GL30.GL_RED));
        }

        for (int lod = 1; lod <= CHUNK_SIZE_LOG_2; lod++) {
            int chunkLog = CHUNK_SIZE_LOG_2 - lod + 1;
            int key = 1 << CHUNK_SIZE_LOG_2 - chunkLog;


            Int2IntOpenHashMap handles = new Int2IntOpenHashMap();
            for (int i = chunkLog, j = CHUNK_SIZE_LOG_2; i <= MAX_REGION_SIZE_LOG_2 - lod + 1; i++, j++) {
                int chunkSize = 1 << j;
                handles.put(chunkSize, textureHandles[i]);
            }

            this.lods.put(key, handles);
        }
    }

    public void determineLod(float zoom, float threshold) {
        this.chunkSize = CHUNK_SIZE;
        this.chunkSizeLog2 = CHUNK_SIZE_LOG_2;
        this.flatChunkSize = FLAT_CHUNK_SIZE;
        this.flatChunkSizeLog2 = FLAT_CHUNK_SIZE_LOG_2;
        this.stride = 1;

        if (zoom >= 2) {
            int step = round(log2(zoom), threshold);

            this.chunkSizeLog2 = Math.max(2, CHUNK_SIZE_LOG_2 - step);
            this.chunkSize = 1 << chunkSizeLog2;

            this.flatChunkSize = chunkSize * chunkSize;
            this.flatChunkSizeLog2 = (int) log2(flatChunkSize);

            this.stride = 1 << (CHUNK_SIZE_LOG_2 - chunkSizeLog2);
        }

    }

    private int round(float x, float threshold) {
        if (threshold < LOD_THRESHOLD_MIN_VALUE || threshold > LOD_THRESHOLD_MAX_VALUE) {
            throw new IllegalArgumentException("The threshold is out of bounds (" + LOD_THRESHOLD_MIN_VALUE + ".." + LOD_THRESHOLD_MAX_VALUE + ").");
        }
        float frac = x - (float) Math.floor(x);
        return (int) (frac >= threshold ? Math.ceil(x) : Math.floor(x));
    }

    public int getIndicesTextureHandle(int textureSize) {
        return lods.get(stride).get(textureSize);
    }

    public int getChunkSize() {
        return chunkSize;
    }

    public int getChunkSizeLog2() {
        return chunkSizeLog2;
    }


    public int getStride() {
        return stride;
    }

    public int getFlatChunkSize() {
        return flatChunkSize;
    }

    public int getFlatChunkSizeLog2() {
        return flatChunkSizeLog2;
    }
}

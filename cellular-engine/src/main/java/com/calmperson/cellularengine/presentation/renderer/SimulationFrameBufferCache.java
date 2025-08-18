package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;

import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class SimulationFrameBufferCache {

    private final Short2ObjectOpenHashMap<FrameBuffer[][]> cache = new Short2ObjectOpenHashMap<>();

    public FrameBuffer getOrCreateFrameBuffer(short id, int globalChunkX, int globalChunkY, int width, int height) {
        int localChunkX = globalChunkX + width / 2;
        int localChunkY = globalChunkY + height / 2;
        if (cache.containsKey(id)) return cache.get(id)[localChunkX][localChunkY];

        FrameBuffer[][] buffers = new FrameBuffer[width + 1][height + 1];
        for (int i = 0; i <= width; i++) {
            for (int j = 0; j <= height; j++) {
                FrameBuffer fb = new FrameBuffer(Pixmap.Format.RGBA8888, CHUNK_SIZE, CHUNK_SIZE, false);
                fb.getColorBufferTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                buffers[i][j] = fb;
            }
        }

        cache.put(id, buffers);
        return buffers[localChunkX][localChunkY];
    }

    public FrameBuffer getFrameBufferOrNull(short id, int globalChunkX, int globalChunkY, int width, int height) {
        int localChunkX = globalChunkX + width / 2;
        int localChunkY = globalChunkY + height / 2;
        if (cache.containsKey(id)) return cache.get(id)[localChunkX][localChunkY];
        return null;
    }

    public void dispose() {
        for (FrameBuffer[][] value : cache.values()) {
            for (int i = 0; i < value.length; i++) {
                for (int j = 0; j < value[j].length; j++) {
                    value[i][j].dispose();
                }
            }
        }
    }

}

package com.calmperson.cellularengine.field.renderer.staticc;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.field.LRUCache;
import com.calmperson.cellularengine.field.chunk.staticc.StaticChunk;
import com.calmperson.cellularengine.field.renderer.ChunkRenderer;

public abstract class StaticChunkRenderer<T extends StaticChunk> extends ChunkRenderer<T> {

    public StaticChunkRenderer(LRUCache<T> cache) {
        super(cache);
    }

    public abstract void render(
            float cameraX, float cameraY, float zoom,
            int chunkSize, float cellSize, int maxVerticesPerMesh,
            ShaderProgram shader, Matrix4 combined
    );

    protected abstract T getOrCreateChunk(
            long key, LRUCache<T> chunkLRUCache,
            int chunkSize, float cellSize, int maxVerticesPerMesh
    );

}

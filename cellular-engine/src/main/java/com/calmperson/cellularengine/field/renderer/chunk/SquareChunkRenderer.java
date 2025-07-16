package com.calmperson.cellularengine.field.renderer.chunk;

import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.field.LRUCache;

public class SquareChunkRenderer extends ChunkRender<SquareChunk> {

    private final LRUCache<SquareChunk> chunks;
    private final ShaderProgram shader;

    public SquareChunkRenderer(Context context, LRUCache<SquareChunk> chunks, ShaderProgram shader) {
        super(context);
        this.chunks = chunks;
        this.shader = shader;
    }

    @Override
    public void render() {
        setUniformMatrix(shader);
        for (int x = start(); x <= end(); x++) {
            for (int y = bottom(); y <= top(); y++) {
                long chunkKey = pack(x, y);
                if (!context.spatialGrid.get().containsChunk(chunkKey)) continue;
                boolean[] chunkData = context.spatialGrid.get().getChunk(chunkKey);

                if (!chunks.containsKey(chunkKey)) {
                    chunks.put(chunkKey, createChunk(x, y));
                }

                Chunk chunk = chunks.get(chunkKey);
                chunk.update(chunkData, context.cellDataHolder.get(), context.cellSize);
                chunk.render(shader);
            }
        }
    }

    private SquareChunk createChunk(int x, int y) {
        Mesh mesh = new Mesh(
                false,
                context.maxVerticesPerMesh, context.maxIndicesPerMesh,
                new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
                new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
        );
        return new SquareChunk(
                mesh, x, y,
                context.maxVerticesPerMesh, context.maxIndicesPerMesh,
                context.chunkSize
        );
    }

}

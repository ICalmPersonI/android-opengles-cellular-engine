package com.calmperson.cellularengine.field.renderer.staticc;


import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.field.LRUCache;
import com.calmperson.cellularengine.field.chunk.staticc.ChunkGrid;

public class ChunkGridRenderer extends StaticChunkRenderer<ChunkGrid> {

    private final Color gridColor;
    private final Color borderColor;
    private final float gridLineWidth;
    private final float borderLineWidth;

    public ChunkGridRenderer(
            Color gridColor, Color borderColor,
            float gridLineWidth, float borderLineWidth,
            LRUCache<ChunkGrid> cache
    ) {
        super(cache);
        this.gridColor = gridColor;
        this.borderColor = borderColor;
        this.gridLineWidth = gridLineWidth;
        this.borderLineWidth = borderLineWidth;
    }

    @Override
    public void render(
            float cameraX, float cameraY, float zoom,
            int chunkSize, float cellSize, int maxVerticesPerMesh,
            ShaderProgram shader, Matrix4 combined
    ) {
        setUniformMatrix(shader, combined);
        int minChunkX = minChunkX(cameraX, zoom, cellSize, chunkSize);
        int maxChunkX = maxChunkX(cameraX, zoom, cellSize, chunkSize);
        int minChunkY = minChunkY(cameraY, zoom, cellSize, chunkSize);
        int maxChunkY = maxChunkY(cameraY, zoom, cellSize, chunkSize);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                long chunkKey = longAdapter.pack(x, y);
                ChunkGrid chunk = getOrCreateChunk(chunkKey, cache, chunkSize, cellSize, maxVerticesPerMesh);
                chunk.render(shader);
            }
        }
    }

    public void renderBorder(
            float cameraX, float cameraY, float zoom,
            int chunkSize, float cellSize, int maxVerticesPerMesh,
            ShaderProgram shader, Matrix4 combined
    ) {
        setUniformMatrix(shader, combined);
        int minChunkX = minChunkX(cameraX, zoom, cellSize, chunkSize);
        int maxChunkX = maxChunkX(cameraX, zoom, cellSize, chunkSize);
        int minChunkY = minChunkY(cameraY, zoom, cellSize, chunkSize);
        int maxChunkY = maxChunkY(cameraY, zoom, cellSize, chunkSize);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                long chunkKey = longAdapter.pack(x, y);
                ChunkGrid chunk = getOrCreateChunk(chunkKey, cache, chunkSize, cellSize, maxVerticesPerMesh);
                chunk.renderBorder(shader);
            }
        }
    }

    @Override
    protected ChunkGrid getOrCreateChunk(
            long key, LRUCache<ChunkGrid> chunkLRUCache,
            int chunkSize, float cellSize, int maxVerticesPerMesh
    ) {
        if (!chunkLRUCache.containsKey(key)) {
            int x = longAdapter.getX(key);
            int y = longAdapter.getY(key);
            ChunkGrid chunk = new ChunkGrid(
                    x, y, chunkSize, cellSize, maxVerticesPerMesh,
                    gridColor, borderColor, gridLineWidth, borderLineWidth
            );
            chunkLRUCache.put(key, chunk);
        }
        return chunkLRUCache.get(key);
    }


}

package com.calmperson.cellularengine.field.renderer.dynamic;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;
import com.calmperson.cellularengine.field.LRUCache;
import com.calmperson.cellularengine.field.chunk.dynamic.SquareChunk;

public class SquareChunkRenderer extends DynamicChunkRenderer<SquareChunk> {

    public SquareChunkRenderer(
            DoubleBufferValueProvider<SpatialGrid> spatialGrid,
            DoubleBufferValueProvider<CellDataHolder> cellDataHolder,
            LRUCache<SquareChunk> cache
    ) {
        super(spatialGrid, cellDataHolder, cache);
    }

    @Override
    public void render(
            float cameraX, float cameraY, float zoom,
            int chunkSize, float cellSize,
            int maxVerticesPerMesh, int maxIndicesPerMesh,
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
                if (!spatialGrid.get().containsChunk(chunkKey)) continue;
                boolean[] state = spatialGrid.get().getChunk(chunkKey);

                SquareChunk chunk = getOrCreateChunk(
                        chunkKey, cache,
                        chunkSize, maxVerticesPerMesh, maxIndicesPerMesh
                );

                chunk.update(state, cellDataHolder.get(), cellSize);
                chunk.render(shader);
            }
        }
    }

    @Override
    protected SquareChunk getOrCreateChunk(
            long key, LRUCache<SquareChunk> chunkLRUCache,
            int chunkSize, int maxVerticesPerMesh, int maxIndicesPerMesh
    ) {
        if (!chunkLRUCache.containsKey(key)) {
            int x = longAdapter.getX(key);
            int y = longAdapter.getY(key);
            SquareChunk chunk = new SquareChunk(x, y, chunkSize, maxVerticesPerMesh, maxIndicesPerMesh);
            chunkLRUCache.put(key, chunk);
        }
        return chunkLRUCache.get(key);
    }
}

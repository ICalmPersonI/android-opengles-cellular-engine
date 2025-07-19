package com.calmperson.cellularengine.field.renderer.dynamic;

import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;
import com.calmperson.cellularengine.field.LRUCache;
import com.calmperson.cellularengine.field.chunk.dynamic.DynamicChunk;
import com.calmperson.cellularengine.field.renderer.ChunkRenderer;

public abstract class DynamicChunkRenderer<T extends DynamicChunk> extends ChunkRenderer<T> {

    protected final DoubleBufferValueProvider<SpatialGrid> spatialGrid;
    protected final DoubleBufferValueProvider<CellDataHolder> cellDataHolder;

    public DynamicChunkRenderer(
            DoubleBufferValueProvider<SpatialGrid> spatialGrid,
            DoubleBufferValueProvider<CellDataHolder> cellDataHolder,
            LRUCache<T> cache
    ) {
        super(cache);
        this.spatialGrid = spatialGrid;
        this.cellDataHolder = cellDataHolder;
    }

    public abstract void render(
            float cameraX, float cameraY, float zoom,
            int chunkSize, float cellSize,
            int maxVerticesPerMesh, int maxIndicesPerMesh,
            ShaderProgram shader, Matrix4 combined
    );

    protected abstract T getOrCreateChunk(
            long key, LRUCache<T> chunkLRUCache,
            int chunkSize, int maxVerticesPerMesh, int maxIndicesPerMesh
    );
}

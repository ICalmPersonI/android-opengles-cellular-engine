package com.calmperson.cellularengine.field.renderer.chunk;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.adapter.CoordinateAdapter;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;
import com.calmperson.cellularengine.field.renderer.CameraBounds;

public abstract class ChunkRender<T extends Chunk> extends CoordinateAdapter implements ChunkRenderer {

    protected final Context context;

    public static class Context {
        final OrthographicCamera camera;
        final DoubleBufferValueProvider<SpatialGrid> spatialGrid;
        final DoubleBufferValueProvider<CellDataHolder> cellDataHolder;
        final int maxVerticesPerMesh;
        final int maxIndicesPerMesh;
        final int chunkSize;
        final int cellSize;

        public Context(
                OrthographicCamera camera,
                DoubleBufferValueProvider<SpatialGrid> spatialGrid,
                DoubleBufferValueProvider<CellDataHolder> cellDataHolder,
                int maxVerticesPerMesh,
                int maxIndicesPerMesh,
                int chunkSize,
                int cellSize
        ) {
            this.camera = camera;
            this.spatialGrid = spatialGrid;
            this.cellDataHolder = cellDataHolder;
            this.maxVerticesPerMesh = maxVerticesPerMesh;
            this.maxIndicesPerMesh = maxIndicesPerMesh;
            this.chunkSize = chunkSize;
            this.cellSize = cellSize;
        }
    }

    public ChunkRender(Context context) {
        this.context = context;
    }

    protected void setUniformMatrix(ShaderProgram shader) {
        shader.bind();
        shader.setUniformMatrix("u_projTrans", context.camera.combined);
    }

    protected int start() {
        return CameraBounds.start(context.camera, context.cellSize, context.chunkSize);
    }

    protected int top() {
        return CameraBounds.top(context.camera, context.cellSize, context.chunkSize);
    }

    protected int end() {
        return CameraBounds.end(context.camera, context.cellSize, context.chunkSize);
    }

    protected int bottom() {
        return CameraBounds.bottom(context.camera, context.cellSize, context.chunkSize);
    }

}

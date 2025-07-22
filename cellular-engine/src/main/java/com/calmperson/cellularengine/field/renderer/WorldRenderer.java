package com.calmperson.cellularengine.field.renderer;


import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;
import com.calmperson.cellularengine.field.chunk.SquareChunk;

public class WorldRenderer extends Renderer {
    private final SquareChunk squareChunk = new SquareChunk();
    //private final ChunkGrid chunkGrid = new ChunkGrid();

    public WorldRenderer(DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider) {
        super(spatialGridValueProvider);
    }

    public void render(
            float cameraX, float cameraY, float zoom,
            int chunkSize, float cellSize,
            ShaderProgram shader, Matrix4 combined
    ) {
        setUniformMatrix(shader, combined);
        int minChunkX = minChunkX(cameraX, zoom, cellSize, chunkSize);
        int maxChunkX = maxChunkX(cameraX, zoom, cellSize, chunkSize);
        int minChunkY = minChunkY(cameraY, zoom, cellSize, chunkSize);
        int maxChunkY = maxChunkY(cameraY, zoom, cellSize, chunkSize);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                if (!getSpatialGrid().containsChunk(x ,y)) continue;
                short[] state = getSpatialGrid().getChunk(x, y);

                squareChunk.update(x, y, chunkSize, state, cellSize);
                squareChunk.render(shader);
            }
        }
    }


    public void dispose() {
        squareChunk.dispose();
    }
}



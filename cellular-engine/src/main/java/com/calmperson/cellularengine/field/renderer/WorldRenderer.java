package com.calmperson.cellularengine.field.renderer;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.field.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;

/*
    square
 zoom = 25 fps=28
 zoom = 30 fps=18
 zoom = 60 fps=6

    point
 zoom = 25 fps=46
 zoom = 30 fps=30
 zoom = 60 fps=10
 */
public class WorldRenderer extends Renderer {

    private final static String U_PROJ_TRANS = "u_projTrans";

    public WorldRenderer(
            DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider
    ) {
        super(spatialGridValueProvider);
    }

    public void straightRender(
            float cameraX, float cameraY, float zoom,
            ShaderProgram shaderProgram, Matrix4 combined
    ) {
        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, combined);

        int minChunkX = minChunkX(cameraX, zoom, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, zoom, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, zoom, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, zoom, CELL_SIZE, CHUNK_SIZE);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                SpatialGrid grid = getSpatialGrid();
                if (!grid.containsChunk(x ,y)) continue;
                short[] state = grid.getChunk(x, y);
                squareChunk.update(x, y, CELL_SIZE, state);
                squareChunk.render(shaderProgram);
            }
        }
    }


    public void optimizedRender(
            float cameraX, float cameraY, float zoom, Color backgroundColor,
            ShaderProgram shaderProgram, Matrix4 combined
    ) {
        int minChunkX = minChunkX(cameraX, zoom, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, zoom, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, zoom, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, zoom, CELL_SIZE, CHUNK_SIZE);

        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, fbProjection);

        SpatialGrid grid = getSpatialGrid();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                if (!grid.containsChunk(x ,y)) continue;

                FrameBuffer fb = getOrCreateFrameBuffer(x, y);

                short[] state = grid.getChunk(x, y);
                if (grid.isChunkDirty(x, y)) {
                    grid.markChunkClean(x, y);

                    fb.begin();
                    Gdx.gl.glClearColor(backgroundColor.r, backgroundColor.r, backgroundColor.b, 1f);
                    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
                    pointChunk.update(state);
                    pointChunk.render(shaderProgram);
                    fb.end();

                }
            }
        }

        spriteBatch.begin();
        spriteBatch.setProjectionMatrix(combined);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                if (!grid.containsChunk(x ,y)) continue;

                FrameBuffer fb = getOrCreateFrameBuffer(x, y);
                spriteBatch.draw(
                        fb.getColorBufferTexture(),
                        x * CHUNK_SIZE * CELL_SIZE,
                        y * CHUNK_SIZE * CELL_SIZE,
                        CHUNK_SIZE * CELL_SIZE, CHUNK_SIZE * CELL_SIZE,
                        0, 0, 1, 1
                );
            }
        }
        spriteBatch.end();
    }

    public void dispose() {
        squareChunk.dispose();
        pointChunk.dispose();
        super.dispose();
    }

}



package com.calmperson.cellularengine.field.renderer;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.field.CellularField.CELL_SIZE;
import static com.calmperson.cellularengine.field.chunk.MetaChunk.HEIGHT;
import static com.calmperson.cellularengine.field.chunk.MetaChunk.WIDTH;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGridChunk;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;


public class WorldRenderer extends Renderer {

    public WorldRenderer(DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider) {
        super(spatialGridValueProvider);
    }

    public void straightRender(
            float cameraX, float cameraY, float zoom,
            ShaderProgram shaderProgram, Matrix4 cameraProjection
    ) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        SpatialGrid grid = getSpatialGrid();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                if (!grid.containsChunk(x ,y)) continue;
                short[] state = grid.getChunk(x, y).getState();
                squareChunk.update(x, y, CELL_SIZE, state);
                squareChunk.render(shaderProgram);
            }
        }
    }

    public void updateCache(
            float cameraX, float cameraY, float zoom, Color backgroundColor,
            ShaderProgram shaderProgram
    ) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFbProjection);
        SpatialGrid grid = getSpatialGrid();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                if (!grid.containsChunk(x, y)) continue;

                FrameBuffer fb = getOrCreateFrameBuffer(x, y);

                SpatialGridChunk chunk = grid.getChunk(x, y);
                if (chunk.isDirty()) {
                    chunk.markClean();

                    fb.begin();
                    Gdx.gl.glClearColor(backgroundColor.r, backgroundColor.g, backgroundColor.b, 1f);
                    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
                    pointChunk.update(chunk.getState());
                    pointChunk.render(shaderProgram);
                    fb.end();

                }
            }
        }
    }

    public void renderCache(
            float cameraX, float cameraY, float zoom,
            ShaderProgram shaderProgram, Matrix4 cameraProjection
    ) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        SpatialGrid grid = getSpatialGrid();
        for (int blockX = minChunkX; blockX <= maxChunkX; blockX += WIDTH) {
            for (int blockY = minChunkY; blockY <= maxChunkY; blockY += HEIGHT) {

                int index = 0;
                for (int dx = 0; dx < WIDTH; dx++) {
                    for (int dy = 0; dy < HEIGHT; dy++) {
                        int chunkX = blockX + dx;
                        int chunkY = blockY + dy;

                        if (chunkX > maxChunkX || chunkY > maxChunkY) {
                            metaChunk.bindTexture(shaderProgram, blankTexture, index++);
                        } else if (grid.containsChunk(chunkX, chunkY)) {
                            FrameBuffer fb = getOrCreateFrameBuffer(chunkX, chunkY);
                            metaChunk.bindTexture(shaderProgram, fb.getColorBufferTexture(), index++);
                        } else {
                            metaChunk.bindTexture(shaderProgram, blankTexture, index++);
                        }
                    }
                }

                //Fill empty chunks
                for (int i = index; i < HEIGHT * WIDTH; i++) {
                    metaChunk.bindTexture(shaderProgram, blankTexture, i);
                }

                metaChunk.update(blockX, blockY);
                metaChunk.render(shaderProgram);
            }

        }
        metaChunk.clearBinds();
    }


    public void renderGrid(
            float cameraX, float cameraY, float zoom,
            ShaderProgram shaderProgram, Matrix4 cameraProjection
    ) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        shaderProgram.setUniformf("u_offset", CHUNK_SIZE * CELL_SIZE);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                shaderProgram.setUniformf("u_worldPos", x, y);
                chunkGrid.render(shaderProgram);
            }
        }
    }

    public void renderBorder(
            float cameraX, float cameraY, float zoom,
            ShaderProgram shaderProgram, Matrix4 cameraProjection
    ) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        shaderProgram.setUniformf("u_offset", CHUNK_SIZE * CELL_SIZE);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                shaderProgram.setUniformf("u_worldPos", x, y);
                chunkGrid.renderBorder(shaderProgram);
            }
        }
    }

}


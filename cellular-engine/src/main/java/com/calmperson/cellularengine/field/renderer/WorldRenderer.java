package com.calmperson.cellularengine.field.renderer;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;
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
import com.calmperson.cellularengine.data.window.WindowRepository;
import com.calmperson.cellularengine.window.Window;


public class WorldRenderer extends Renderer {

    public WorldRenderer() {
        super();
    }

    public void straightRender(
            float cameraX, float cameraY, float zoom,
            ShaderProgram squareChunkShaderProgram, Matrix4 cameraProjection
    ) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        squareChunkShaderProgram.bind();
        squareChunkShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                long key = pack(x, y);
                Window window = WindowRepository.lup.getOrDefault(key, null);
                if (window == null) continue;
                int dx = x - window.getX() - window.getGridWidth() / 2;
                int dy = y - window.getY() + window.getGridHeight() / 2;
                byte[] state = window.getGrid().getChunk(dx, dy);
                squareChunk.update(x, y, CELL_SIZE, state);
                squareChunk.render(squareChunkShaderProgram);
            }
        }
    }

    public void updateCache(
            float cameraX, float cameraY, float zoom, Color backgroundColor,
            ShaderProgram pointChunkShaderProgram
    ) {

        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        pointChunkShaderProgram.bind();
        pointChunkShaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFbProjection);

        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                long key = pack(x, y);
                Window window = WindowRepository.lup.getOrDefault(key, null);
                if (window == null) continue;
                int dx = x - window.getX() - window.getGridWidth() / 2;
                int dy = y - window.getY() + window.getGridHeight() / 2;

                FrameBuffer fb = getOrCreateFrameBuffer(x, y);
                SpatialGrid grid = window.getGrid();
                byte[] chunk = grid.getChunk(dx, dy);

                if (grid.isChunkDirty(dx, dy)) {
                    grid.markChunkClean(dx, dy);

                    fb.begin();
                    Gdx.gl.glClearColor(backgroundColor.r, backgroundColor.g, backgroundColor.b, 1f);
                    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
                    pointChunk.update(chunk);
                    pointChunk.render(pointChunkShaderProgram);
                    fb.end();

                }

            }
        }


    }

    public void renderCache(
            float cameraX, float cameraY, float zoom,
            ShaderProgram metaChunkShaderProgram, Matrix4 cameraProjection
    ) {

        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        metaChunkShaderProgram.bind();
        metaChunkShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        for (int blockX = minChunkX; blockX <= maxChunkX; blockX += WIDTH) {
            for (int blockY = minChunkY; blockY <= maxChunkY; blockY += HEIGHT) {

                int index = 0;
                for (int dx = 0; dx < WIDTH; dx++) {
                    for (int dy = 0; dy < HEIGHT; dy++) {
                        int chunkX = blockX + dx;
                        int chunkY = blockY + dy;

                        if (chunkX > maxChunkX || chunkY > maxChunkY) {
                            metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                            continue;
                        }

                        FrameBuffer fb = getFrameBufferOrNull(chunkX, chunkY);
                        if (fb != null) {
                            metaChunk.bindTexture(metaChunkShaderProgram, fb.getColorBufferTexture(), index++);
                        } else {
                            metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                        }
                    }
                }

                //Fill empty chunks
                for (int i = index; i < HEIGHT * WIDTH; i++) {
                    metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, i);
                }

                metaChunk.update(blockX, blockY);
                metaChunk.render(metaChunkShaderProgram);
            }

        }
        metaChunk.clearBinds();


    }


    public void renderGrid(
            float cameraX, float cameraY, float zoom,
            ShaderProgram gridShaderProgram, Matrix4 cameraProjection
    ) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        gridShaderProgram.bind();
        gridShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        gridShaderProgram.setUniformf("u_offset", CHUNK_SIZE * CELL_SIZE);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                gridShaderProgram.setUniformf("u_worldPos", x, y);
                chunkGrid.render(gridShaderProgram);
            }
        }
    }

    public void renderBorder(
            float cameraX, float cameraY, float zoom,
            ShaderProgram gridShaderProgram, Matrix4 cameraProjection
    ) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);

        gridShaderProgram.bind();
        gridShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        gridShaderProgram.setUniformf("u_offset", CHUNK_SIZE * CELL_SIZE);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                gridShaderProgram.setUniformf("u_worldPos", x, y);
                chunkGrid.renderBorder(gridShaderProgram);
            }
        }
    }

}


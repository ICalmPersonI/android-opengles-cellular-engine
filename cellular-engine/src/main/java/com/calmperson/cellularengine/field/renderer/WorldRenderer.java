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
    private final RenderCache renderCache = new RenderCache(20);

    public WorldRenderer(
            DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider
    ) {
        super(spatialGridValueProvider);
        //cache.getColorBufferTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
        //cache.getColorBufferTexture().setWrap(Texture.TextureWrap.ClampToEdge, Texture.TextureWrap.ClampToEdge);
    }

    public void straightRender(
            float cameraX, float cameraY, float zoom,
            ShaderProgram shaderProgram, Matrix4 cameraProjection
    ) {
        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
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
        SpatialGrid grid = getSpatialGrid();
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        int minChunkX = minChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int maxChunkX = maxChunkX(cameraX, haftWidth, CELL_SIZE, CHUNK_SIZE);
        int minChunkY = minChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);
        int maxChunkY = maxChunkY(cameraY, halfHeight, CELL_SIZE, CHUNK_SIZE);


        shaderProgram.bind();
        shaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFbProjection);

        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                if (!grid.containsChunk(x, y)) continue;

                FrameBuffer fb = getOrCreateFrameBuffer(x, y);

                short[] state = grid.getChunk(x, y);
                if (grid.isChunkDirty(x, y)) {
                    grid.markChunkClean(x, y);

                    fb.begin();
                    Gdx.gl.glClearColor(backgroundColor.r, backgroundColor.g, backgroundColor.b, 1f);
                    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
                    pointChunk.update(state);
                    pointChunk.render(shaderProgram);
                    fb.end();

                }
            }
        }




        renderSpriteBatch.setProjectionMatrix(combined);

        int blockSize = renderCache.getSize();

        for (int blockX = minChunkX; blockX <= maxChunkX; blockX += blockSize) {
            for (int blockY = minChunkY; blockY <= maxChunkY; blockY += blockSize) {

                renderCache.begin();

                for (int dx = 0; dx < blockSize; dx++) {
                    for (int dy = 0; dy < blockSize; dy++) {
                        int chunkX = blockX + dx;
                        int chunkY = blockY + dy;

                        if (chunkX > maxChunkX || chunkY > maxChunkY) continue;

                        if (grid.containsChunk(chunkX, chunkY)) {
                            FrameBuffer fb = getOrCreateFrameBuffer(chunkX, chunkY);
                            renderCache.add(dx, dy, fb);
                        }
                    }
                }

                renderCache.render(blockX, blockY, renderSpriteBatch);
                renderCache.end();
            }

        }


    }

    public void dispose() {
        squareChunk.dispose();
        pointChunk.dispose();
        renderCache.dispose();
        super.dispose();
    }

}


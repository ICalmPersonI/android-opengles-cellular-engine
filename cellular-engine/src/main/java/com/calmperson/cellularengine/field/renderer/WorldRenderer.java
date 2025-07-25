package com.calmperson.cellularengine.field.renderer;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.field.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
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

    private final int cacheSize = 200;
    private final Matrix4 cacheFbProjection = new Matrix4().setToOrtho2D(
            0, 0, CHUNK_SIZE, cacheSize * CHUNK_SIZE
    );
    private final FrameBuffer cache = new FrameBuffer(
            Pixmap.Format.RGBA8888, CHUNK_SIZE, cacheSize * CHUNK_SIZE, false
    );
    private final SpriteBatch secondSpriteBatch = new SpriteBatch();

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


        secondSpriteBatch.setProjectionMatrix(combined);
        spriteBatch.setProjectionMatrix(cacheFbProjection);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            int startY = minChunkY;
            int dy = 0;

            cache.begin();
            Gdx.gl.glClearColor(0, 0, 0, 1);
            Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

            spriteBatch.begin();
            for (int y = minChunkY; y <= maxChunkY; y++) {

                if (grid.containsChunk(x, y)) {
                    FrameBuffer fb = getOrCreateFrameBuffer(x, y);
                    spriteBatch.draw(
                            fb.getColorBufferTexture(),
                            0, dy * CHUNK_SIZE,
                            CHUNK_SIZE, CHUNK_SIZE,
                            0, 0, 1, 1
                    );
                }
                dy++;

                if (dy >= cacheSize || y == maxChunkY) {
                    spriteBatch.end();
                    cache.end();

                    secondSpriteBatch.begin();
                    secondSpriteBatch.draw(
                            cache.getColorBufferTexture(),
                            x * CHUNK_SIZE * CELL_SIZE,
                            startY * CHUNK_SIZE * CELL_SIZE,
                            CHUNK_SIZE * CELL_SIZE,
                            cacheSize * CHUNK_SIZE * CELL_SIZE,
                            0, 0, 1, 1
                    );
                    secondSpriteBatch.end();

                    startY = y + 1;
                    dy = 0;

                    cache.begin();

                    Color color = Color.GRAY;
                    Gdx.gl.glClearColor(color.r, color.g, color.b, 1);
                    //Gdx.gl.glClearColor(0, 0, 0, 1);
                    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
                    spriteBatch.begin();
                }
            }

            spriteBatch.end();
            cache.end();
        }

    }

    public void dispose() {
        squareChunk.dispose();
        pointChunk.dispose();
        cache.dispose();
        super.dispose();
    }

}


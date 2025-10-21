package com.calmperson.cellularengine.presentation.cache;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.domain.cellstate.CellStateRegistry;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.presentation.renderable.PointChunk;

public class CachedObject {

    private final FrameBuffer[][] chunks;
    private final int width;
    private final int height;

    public CachedObject(int width, int height) {
        this.width = width;
        this.height = height;
        this.chunks = new FrameBuffer[this.width][this.height];
        for (int x = 0; x < this.width; x++) {
            for (int y = 0; y < this.height; y++) {
                FrameBuffer fb = new FrameBuffer(Pixmap.Format.RGBA8888, CHUNK_SIZE, CHUNK_SIZE, true);
                fb.getColorBufferTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);
                chunks[x][y] = fb;
            }
        }
    }

    public FrameBuffer get(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height) return null;
        return chunks[x][y];
    }

    public void update(
            SpatialGrid grid,
            PointChunk pointChunk, ShaderProgram pointShaderProgram,
            CellStateRegistry cellStateRegistry
    ) {
        byte deadCellState = grid.getDeadCellState();
        Color backgroundColor = cellStateRegistry.getColor(deadCellState);
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int index = y * width + x;
                byte[] chunk = grid.getChunk(index);
                if (grid.isChunkDirty(index)) {
                    grid.markChunkClean(index);
                    FrameBuffer fb = chunks[x][y];

                    fb.begin();
                    //Gdx.gl.glClearColor(backgroundColor.r, backgroundColor.g, backgroundColor.b, 1f);
                    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
                    pointChunk.update(chunk, deadCellState, cellStateRegistry);
                    pointChunk.render(pointShaderProgram);
                    fb.end();

                }
            }
        }
    }

    public void dispose() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                chunks[x][y].dispose();
            }
        }
    }

}

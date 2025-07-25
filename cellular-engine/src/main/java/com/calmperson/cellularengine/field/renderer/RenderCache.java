package com.calmperson.cellularengine.field.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.field.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.math.Matrix4;

public class RenderCache {

    private final int size;
    private final FrameBuffer buffer;
    private final SpriteBatch spriteBatch;

    RenderCache(int size) {
        this.size = size;

        Matrix4 projection = new Matrix4().setToOrtho2D(
                0, 0, size * CHUNK_SIZE, size * CHUNK_SIZE
        );
        this.buffer = new FrameBuffer(
                Pixmap.Format.RGBA8888, size * CHUNK_SIZE, size * CHUNK_SIZE, false
        );

        this.spriteBatch = new SpriteBatch();
        spriteBatch.setProjectionMatrix(projection);
    }


    public void add(int x, int y, FrameBuffer fb) {
        if (fb != null) {
            spriteBatch.draw(
                    fb.getColorBufferTexture(),
                    x * CHUNK_SIZE, y * CHUNK_SIZE,
                    CHUNK_SIZE, CHUNK_SIZE,
                    0, 0, 1, 1
            );

        }
    }


    public void render(int worldX, int worldY, SpriteBatch worldSpriteBatch) {
        end();

        worldSpriteBatch.begin();
        worldSpriteBatch.draw(
                buffer.getColorBufferTexture(),
                worldX * CHUNK_SIZE * CELL_SIZE,
                worldY * CHUNK_SIZE * CELL_SIZE,
                size * CHUNK_SIZE * CELL_SIZE,
                size * CHUNK_SIZE * CELL_SIZE,
                0, 0, 1, 1
        );
        worldSpriteBatch.end();

        begin();
    }

    public int getSize() {
        return size;
    }

    public void begin() {
        buffer.begin();
        clear();
        spriteBatch.begin();
    }

    public void end() {
        spriteBatch.end();
        buffer.end();
    }


    private void clear() {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
    }

    public void dispose() {
        buffer.dispose();
        spriteBatch.dispose();
    }

}

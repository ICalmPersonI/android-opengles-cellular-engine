package com.calmperson.cellularengine.presentation.frame;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class LineFrame {

    private final float[] vertices = new float[4 * 4 * 2];
    private final Mesh mesh = new Mesh(
            false,
            4 * 4 * 2, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    public void update(int chunkX, int chunkY, int width, int height, int cellSize, Color frameColor) {
        float color = frameColor.toFloatBits();
        float startX, startY, endX, endY;

        for (int i = 0; i < 4; i++) {
            if (i == 0) {
                startX = (chunkX * CHUNK_SIZE) * cellSize;
                startY = (chunkY * CHUNK_SIZE) * cellSize;
                endX = (chunkX * CHUNK_SIZE + width) * cellSize;
                endY = (chunkY * CHUNK_SIZE) * cellSize;
            } else if (i == 1) {
                startX = (chunkX * CHUNK_SIZE + width) * cellSize;
                startY = (chunkY * CHUNK_SIZE) * cellSize;
                endX = (chunkX * CHUNK_SIZE + width) * cellSize;
                endY = (chunkY * CHUNK_SIZE - height) * cellSize;
            } else if (i == 2) {
                startX = (chunkX * CHUNK_SIZE) * cellSize;
                startY = (chunkY * CHUNK_SIZE) * cellSize;
                endX = (chunkX * CHUNK_SIZE) * cellSize;
                endY = (chunkY * CHUNK_SIZE - height) * cellSize;
            } else {
                startX = (chunkX * CHUNK_SIZE) * cellSize;
                startY = (chunkY * CHUNK_SIZE - height) * cellSize;
                endX = (chunkX * CHUNK_SIZE + width) * cellSize;
                endY = (chunkY * CHUNK_SIZE - height) * cellSize;
            }

            int vOffset = i * 6;
            vertices[vOffset] = startX;
            vertices[vOffset + 1] = startY;
            vertices[vOffset + 2] = color;

            vertices[vOffset + 3] = endX;
            vertices[vOffset + 4] = endY;
            vertices[vOffset + 5] = color;
        }

        mesh.setVertices(vertices, 0, 4 * 6);
    }

    public void render(ShaderProgram sp) {
        Gdx.gl.glLineWidth(1f);
        mesh.render(sp, GL20.GL_LINES);
    }

    public void dispose() {
        mesh.dispose();
    }
}

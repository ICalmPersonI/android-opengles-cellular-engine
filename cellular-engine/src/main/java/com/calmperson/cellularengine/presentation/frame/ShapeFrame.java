package com.calmperson.cellularengine.presentation.frame;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.presentation.Renderable;

public class ShapeFrame implements Renderable {

    private final float[] vertices = new float[4 * 4 * 7];
    private final short[] indices = new short[4 * 6];
    private final Mesh mesh = new Mesh(
            false,
            4 * 4, 4 * 6,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    public void update(int startChunkX, int startChunkY, int width, int height, int cellSize, float thickness, Color frameColor) {
        float color = frameColor.toFloatBits();
        float startX, startY, endX, endY;
        for (int i = 0; i < 4; i++) {
            if (i == 0) { //up
                startX = (startChunkX * CHUNK_SIZE) * cellSize;
                startY = (startChunkY * CHUNK_SIZE) * cellSize;
                endX = (startChunkX * CHUNK_SIZE + thickness) * cellSize;
                endY = (startChunkY * CHUNK_SIZE + height) * cellSize;
            } else if (i == 1) { // right
                startX = (startChunkX * CHUNK_SIZE + thickness) * cellSize;
                startY = (startChunkY * CHUNK_SIZE + height - thickness) * cellSize;
                endX = (startChunkX * CHUNK_SIZE + width) * cellSize;
                endY = (startChunkY * CHUNK_SIZE + height) * cellSize;
            } else if (i == 2) { // bottom
                startX = (startChunkX * CHUNK_SIZE + width) * cellSize;
                startY = (startChunkY * CHUNK_SIZE + height - thickness) * cellSize;
                endX = (startChunkX * CHUNK_SIZE + width - thickness) * cellSize;
                endY = (startChunkY * CHUNK_SIZE) * cellSize;
            } else { // left
                startX = (startChunkX * CHUNK_SIZE + width - thickness) * cellSize;
                startY = (startChunkY * CHUNK_SIZE) * cellSize;
                endX = (startChunkX * CHUNK_SIZE + thickness) * cellSize;
                endY = (startChunkY * CHUNK_SIZE + thickness) * cellSize;
            }

            int vOffset = i * 16;
            vertices[vOffset]     = startX; vertices[vOffset + 1]  = startY; vertices[vOffset + 2]  = 0f; vertices[vOffset + 3]  = color;
            vertices[vOffset + 4] = endX;   vertices[vOffset + 5]  = startY; vertices[vOffset + 6]  = 0f; vertices[vOffset + 7]  = color;
            vertices[vOffset + 8] = endX;   vertices[vOffset + 9]  = endY;   vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = color;
            vertices[vOffset + 12]= startX; vertices[vOffset + 13] = endY;   vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = color;


            short base = (short) (i * 4);
            int iOffset = i * 6;
            indices[iOffset] = base; indices[iOffset + 1] = (short) (base + 1); indices[iOffset + 2] = (short) (base + 2);
            indices[iOffset + 3] = base; indices[iOffset + 4] = (short) (base + 2); indices[iOffset + 5] = (short) (base + 3);
        }

        mesh.setVertices(vertices, 0, 4 * 16);
        mesh.setIndices(indices, 0, 4 * 6);
    }

    @Override
    public void render(ShaderProgram sp) {
        mesh.render(sp, GL20.GL_TRIANGLES);
    }

    @Override
    public void dispose() {
        mesh.dispose();
    }
}

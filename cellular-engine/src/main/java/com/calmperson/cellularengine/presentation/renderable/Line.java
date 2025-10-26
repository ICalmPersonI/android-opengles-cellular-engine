package com.calmperson.cellularengine.presentation.renderable;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;

import static java.lang.Math.max;
import static java.lang.Math.min;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class Line implements Renderable {

    private static final int MAX_VERTICES = 4;
    private static final int FLOATS_PER_VERTEX = 4;
    private static final int MAX_INDICES = 6;

    private final float[] vertices = new float[MAX_VERTICES * FLOATS_PER_VERTEX];
    private final short[] indices = new short[MAX_INDICES];
    private final Mesh mesh = new Mesh(
            Mesh.VertexDataType.VertexBufferObjectSubData,
            false,
            MAX_VERTICES, MAX_INDICES,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    public void update(
            int startChunkX, int startChunkY, int endChunkX, int endChunkY, int cellSize,
            boolean horizontal, float thickness, Color lineColor
    ) {
        float color = lineColor.toFloatBits();
        float t = (thickness * cellSize) / 2;

        int startX = min(startChunkX, endChunkX);
        int startY = min(startChunkY, endChunkY);
        int endX = max(startChunkX, endChunkX);
        int endY = max(startChunkY, endChunkY);

        float left, top, right, bottom;
        if (horizontal) {
            left =   (startX * CHUNK_SIZE) * cellSize;
            top =    (startY * CHUNK_SIZE + (float) CHUNK_SIZE / 2) * cellSize + t;
            right =  (endX * CHUNK_SIZE + CHUNK_SIZE) * cellSize;
            bottom = (endY * CHUNK_SIZE + (float) CHUNK_SIZE / 2) * cellSize - t;
        } else {
            left =   (startX * CHUNK_SIZE + (float) CHUNK_SIZE / 2) * cellSize - t;
            top =    (startY * CHUNK_SIZE) * cellSize;
            right =  (endX * CHUNK_SIZE + (float) CHUNK_SIZE / 2) * cellSize + t;
            bottom = (endY * CHUNK_SIZE + CHUNK_SIZE) * cellSize;
        }

        vertices[0]  = left;  vertices[1]  = top;    vertices[2]  = 0f; vertices[3]  = color; //top left
        vertices[4]  = right; vertices[5]  = top;    vertices[6]  = 0f; vertices[7]  = color; //top right
        vertices[8]  = right; vertices[9]  = bottom; vertices[10] = 0f; vertices[11] = color; //bottom right
        vertices[12] = left;  vertices[13] = bottom; vertices[14] = 0f; vertices[15] = color; //bottom left

        indices[0] = 0; indices[1] = 1; indices[2] = 2;
        indices[3] = 0; indices[4] = 2; indices[5] = 3;

        mesh.setVertices(vertices, 0, MAX_VERTICES * FLOATS_PER_VERTEX);
        mesh.setIndices(indices, 0, MAX_INDICES);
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

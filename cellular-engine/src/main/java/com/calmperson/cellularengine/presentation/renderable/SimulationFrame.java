package com.calmperson.cellularengine.presentation.renderable;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class SimulationFrame implements Renderable {


    private static final int VERTICES_PER_TILE = 4;
    private static final int FLOATS_PER_VERTEX = 4;
    private static final int INDICES_PER_TILE = 6;

    private static final int FLOATS_PER_TILE = VERTICES_PER_TILE * FLOATS_PER_VERTEX;

    private static final int MAX_VERTICES = 4 * VERTICES_PER_TILE;
    private static final int MAX_INDICES = 4 * INDICES_PER_TILE;

    private final float[] vertices = new float[MAX_VERTICES * FLOATS_PER_VERTEX];
    private final short[] indices = new short[MAX_INDICES];

    private final Mesh mesh = new Mesh(
            false,
            MAX_VERTICES, MAX_INDICES,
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

            int vOffset = i * FLOATS_PER_TILE;
            vertices[vOffset]      = startX; vertices[vOffset + 1]  = startY; vertices[vOffset + 2]  = 0f; vertices[vOffset + 3]  = color;
            vertices[vOffset + 4]  = endX;   vertices[vOffset + 5]  = startY; vertices[vOffset + 6]  = 0f; vertices[vOffset + 7]  = color;
            vertices[vOffset + 8]  = endX;   vertices[vOffset + 9]  = endY;   vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = color;
            vertices[vOffset + 12] = startX; vertices[vOffset + 13] = endY;   vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = color;


            short base = (short) (i * VERTICES_PER_TILE);
            int iOffset = i * INDICES_PER_TILE;
            indices[iOffset] = base;     indices[iOffset + 1] = (short) (base + 1); indices[iOffset + 2] = (short) (base + 2);
            indices[iOffset + 3] = base; indices[iOffset + 4] = (short) (base + 2); indices[iOffset + 5] = (short) (base + 3);
        }

        mesh.setVertices(vertices, 0, 4 * FLOATS_PER_TILE);
        mesh.setIndices(indices, 0, 4 * INDICES_PER_TILE);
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

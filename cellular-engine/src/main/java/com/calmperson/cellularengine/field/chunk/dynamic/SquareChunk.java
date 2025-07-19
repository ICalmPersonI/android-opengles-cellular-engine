package com.calmperson.cellularengine.field.chunk.dynamic;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.adapter.CellDataLongAdapter;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;


public class SquareChunk implements DynamicChunk {

    private final CellDataLongAdapter longAdapter = new CellDataLongAdapter();

    private final int x;
    private final int y;
    private final int size;

    private final Mesh mesh;
    private final float[] vertices; // x, y, z, color (4 + 3 = 7)
    private final short[] indices;

    public SquareChunk(int x, int y, int size, int maxContentVertices, int maxContentIndices) {
        this.x = x;
        this.y = y;
        this.size = size;

        this.mesh = new Mesh(
                false,
                maxContentVertices, maxContentIndices,
                new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
                new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
        );
        this.vertices = new float[maxContentVertices * 7];
        this.indices = new short[maxContentIndices];
    }

    @Override
    public void update(boolean[] state, CellDataHolder cellDataHolder, float cellSize) {
        int index = 0;
        for (int i = 0; i < size * size; i++) {
            if (!state[i]) continue;

            int localX = i % size;
            int localY = i / size;

            //cell
            int cellX = x * size + localX;
            int cellY = y * size + localY;

            long data = cellDataHolder.get(cellX, cellY);
            float color = longAdapter.getColorFloatBits(data);

            float worldX = cellX * cellSize;
            float worldY = cellY * cellSize;

            int vOffset = index * 16;
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = 0f; vertices[vOffset + 3] = color;
            vertices[vOffset + 4] = worldX + cellSize; vertices[vOffset + 5] = worldY; vertices[vOffset + 6] = 0f; vertices[vOffset + 7] = color;
            vertices[vOffset + 8] = worldX + cellSize; vertices[vOffset + 9] = worldY + cellSize; vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = color;
            vertices[vOffset + 12] = worldX; vertices[vOffset + 13] = worldY + cellSize; vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = color;

            short base = (short) (index * 4);
            int iOffset = index * 6;
            indices[iOffset] = base; indices[iOffset + 1] = (short) (base + 1); indices[iOffset + 2] = (short) (base + 2);
            indices[iOffset + 3] = base; indices[iOffset + 4] = (short) (base + 2); indices[iOffset + 5] = (short) (base + 3);

            index++;
        }

        mesh.setVertices(vertices, 0, index * 16);
        mesh.setIndices(indices, 0, index * 6);
    }

    @Override
    public void render(ShaderProgram shader) {
        mesh.render(shader, GL20.GL_TRIANGLES);
    }

    @Override
    public void dispose() {
        mesh.dispose();
    }

}

package com.calmperson.cellularengine.field.renderer.chunk;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.adapter.CellDataAdapter;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;

import java.util.Arrays;

public class SquareChunk extends CellDataAdapter implements Chunk {

    private final Mesh mesh;
    private final float[] vertices; // x, y, z, color (4 + 3 = 7)
    private final short[] indices;
    private final int x;
    private final int y;
    private final int chunkSize;

    public SquareChunk(Mesh mesh, int x, int y, int maxVerticesPerMesh, int maxIndicesPerMesh, int chunkSize) {
        this.mesh = mesh;
        this.vertices = new float[maxVerticesPerMesh * 7];
        this.indices = new short[maxIndicesPerMesh];
        this.x = x;
        this.y = y;
        this.chunkSize = chunkSize;
    }

    @Override
    public void update(boolean[] cells, CellDataHolder cellDataHolder, float cellSize) {
        Arrays.fill(vertices, 0f);
        Arrays.fill(indices, (short) 0);

        for (int i = 0; i < chunkSize * chunkSize; i++) {
            if (!cells[i]) continue;

            int localX = i % chunkSize;
            int localY = i / chunkSize;

            //cell
            int cellX = x * chunkSize + localX;
            int cellY = y * chunkSize + localY;

            long data = cellDataHolder.get(cellX, cellY);
            float color = getColorFloatBits(data);

            float worldX = cellX * cellSize;
            float worldY = cellY * cellSize;

            int vOffset = i * 16;
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = 0f; vertices[vOffset + 3] = color;
            vertices[vOffset + 4] = worldX + cellSize; vertices[vOffset + 5] = worldY; vertices[vOffset + 6] = 0f; vertices[vOffset + 7] = color;
            vertices[vOffset + 8] = worldX + cellSize; vertices[vOffset + 9] = worldY + cellSize; vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = color;
            vertices[vOffset + 12] = worldX; vertices[vOffset + 13] = worldY + cellSize; vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = color;

            short base = (short) (i * 4);
            int iOffset = i * 6;
            indices[iOffset] = base; indices[iOffset + 1] = (short) (base + 1); indices[iOffset + 2] = (short) (base + 2);
            indices[iOffset + 3] = base; indices[iOffset + 4] = (short) (base + 2); indices[iOffset + 5] = (short) (base + 3);
        }

        mesh.setVertices(vertices, 0, chunkSize * chunkSize * 16);
        mesh.setIndices(indices, 0, chunkSize * chunkSize * 6);
    }

    @Override
    public void render(ShaderProgram shader) {
        mesh.render(shader, GL20.GL_TRIANGLES);
    }

    @Override
    public void clear() {
        mesh.dispose();
    }
}

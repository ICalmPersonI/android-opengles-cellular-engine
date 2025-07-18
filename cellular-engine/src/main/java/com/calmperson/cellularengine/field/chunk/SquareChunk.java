package com.calmperson.cellularengine.field.chunk;

import com.badlogic.gdx.graphics.Mesh;
import com.calmperson.cellularengine.adapter.CellDataAdapter;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;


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
    public void updateMesh(boolean[] state, CellDataHolder cellDataHolder, float cellSize) {
        int index = 0;
        for (int i = 0; i < chunkSize * chunkSize; i++) {
            if (!state[i]) continue;

            int localX = i % chunkSize;
            int localY = i / chunkSize;

            //cell
            int cellX = x * chunkSize + localX;
            int cellY = y * chunkSize + localY;

            long data = cellDataHolder.get(cellX, cellY);
            float color = getColorFloatBits(data);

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
    public Mesh getMesh() {
        return this.mesh;
    }

}

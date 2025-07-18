package com.calmperson.cellularengine.field.chunk;

import com.badlogic.gdx.graphics.Mesh;
import com.calmperson.cellularengine.adapter.CellDataAdapter;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;

public class PointChunk extends CellDataAdapter implements Chunk {

    private final Mesh mesh;
    private final float[] vertices; // 2 pos + 1 color
    private final int x;
    private final int y;
    private final int chunkSize;

    public PointChunk(Mesh mesh, int x, int y, int maxVerticesPerMesh, int chunkSize) {
        this.mesh = mesh;
        this.vertices = new float[maxVerticesPerMesh * 3];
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

            int vOffset = index * 3;
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = color;
            index++;
        }

        mesh.setVertices(vertices, 0, index * 3);
    }

    @Override
    public Mesh getMesh() {
        return this.mesh;
    }
}

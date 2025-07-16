package com.calmperson.cellularengine.field.renderer.chunk;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.adapter.CellDataAdapter;
import com.calmperson.cellularengine.data.celldataholder.CellDataHolder;

import java.util.Arrays;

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
    public void update(boolean[] cells, CellDataHolder cellDataHolder, float cellSize) {
        Arrays.fill(vertices, 0f);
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

            int vOffset = i * 3;
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = color;
        }

        mesh.setVertices(vertices);
    }

    @Override
    public void render(ShaderProgram shader) {
        mesh.render(shader, GL20.GL_POINTS);
    }

    @Override
    public void clear() {
        mesh.dispose();
    }
}

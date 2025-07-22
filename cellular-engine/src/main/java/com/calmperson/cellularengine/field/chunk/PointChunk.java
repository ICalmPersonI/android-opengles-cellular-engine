package com.calmperson.cellularengine.field.chunk;

import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.data.cellsstate.CellStateRepository;

public class PointChunk implements Chunk {

    private final int x;
    private final int y;
    private final int size;

    private final Mesh mesh;
    private final float[] vertices; // 2 pos + 1 color

    public PointChunk(int x, int y, int size, int maxVertices) {
        this.x = x;
        this.y = y;
        this.size = size;

        this.mesh = new Mesh(
                false, maxVertices, 0,
                new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"),
                new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
        );
        this.vertices = new float[maxVertices * 2];
    }

    public void update(short[] state, float cellSize) {
        int index = 0;
        for (int i = 0; i < size * size; i++) {
            if (state[i] == DEAD_CELL) continue;

            int localX = i % size;
            int localY = i / size;

            //cell
            int cellX = x * size + localX;
            int cellY = y * size + localY;

            int temp = localY * size + localY;
            int data = state[temp];
            float color = CellStateRepository.STATES[state[i]].getColor().toFloatBits();

            float worldX = cellX * cellSize;
            float worldY = cellY * cellSize;

            int vOffset = index * 3;
            vertices[vOffset] = worldX; vertices[vOffset + 1] = worldY; vertices[vOffset + 2] = color;
            index++;
        }

        mesh.setVertices(vertices, 0, index * 3);
    }

    @Override
    public void render(ShaderProgram shader) {
        mesh.render(shader, GL20.GL_POINTS);
    }

    @Override
    public void dispose() {
        mesh.dispose();
    }
}

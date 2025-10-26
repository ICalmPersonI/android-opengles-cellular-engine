package com.calmperson.cellularengine.presentation.renderable;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;


public class Arc implements Renderable {

    public enum Center {
        TOP_LEFT(270, 360), TOP_RIGHT(180, 270),
        BOTTOM_LEFT(0, 90), BOTTOM_RIGHT(90, 180);
        final int startAngle, endAngle;

        Center(int startAngle, int endAngle) {
            this.startAngle = startAngle;
            this.endAngle = endAngle;
        }
    }

    private static final int N = 50;

    private static final int VERTICES_PER_N = 4;
    private static final int FLOATS_PER_VERTEX = 4;
    private static final int INDICES_PER_N = 6;

    private static final int FLOATS_PER_N = VERTICES_PER_N * FLOATS_PER_VERTEX;

    private static final int MAX_VERTICES = (N - 1) * VERTICES_PER_N;
    private static final int MAX_INDICES = (N - 1) * INDICES_PER_N;

    private final float[] vertices = new float[MAX_VERTICES * FLOATS_PER_VERTEX];
    private final short[] indices = new short[MAX_INDICES];
    private final Mesh mesh = new Mesh(
            Mesh.VertexDataType.VertexBufferObjectSubData,
            false,
            MAX_VERTICES, MAX_INDICES,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    private final float[] innerX = new float[N];
    private final float[] innerY = new float[N];
    private final float[] outerX = new float[N];
    private final float[] outerY = new float[N];

    public void update(
            int chunkX, int chunkY, int cellSize,
            Center center, float thickness, Color arcColor
    ) {
        float color = arcColor.toFloatBits();
        float t = (thickness * cellSize) / 2;
        int cx, cy;

        switch (center) {
            case TOP_LEFT:    cx = (chunkX * CHUNK_SIZE) * cellSize;              cy = (chunkY * CHUNK_SIZE + CHUNK_SIZE) * cellSize; break;
            case TOP_RIGHT:   cx = (chunkX * CHUNK_SIZE + CHUNK_SIZE) * cellSize; cy = (chunkY * CHUNK_SIZE + CHUNK_SIZE) * cellSize; break;
            case BOTTOM_LEFT: cx = (chunkX * CHUNK_SIZE) * cellSize;              cy = (chunkY * CHUNK_SIZE) * cellSize; break;
            default:          cx = (chunkX * CHUNK_SIZE + CHUNK_SIZE) * cellSize; cy = (chunkY * CHUNK_SIZE) * cellSize; break;
        }

        int r = (CHUNK_SIZE * cellSize) / 2;
        int startAngle = center.startAngle;
        int endAngle = center.endAngle;

        int index = 0;
        while (index < N) {
            innerX[index] = cx + cos(startAngle, endAngle, r - t, index);
            innerY[index] = cy + sin(startAngle, endAngle, r - t, index);
            outerX[index] = cx + cos(startAngle, endAngle, r + t, index);
            outerY[index] = cy + sin(startAngle, endAngle, r + t, index);

            index++;
        }

        index = 0;
        while (index < N - 1) {

            int vOffset = index * FLOATS_PER_N;
            vertices[vOffset]      = innerX[index];     vertices[vOffset + 1]  = innerY[index];     vertices[vOffset + 2]  = 0f; vertices[vOffset + 3]  = color; //top left
            vertices[vOffset + 4]  = innerX[index + 1]; vertices[vOffset + 5]  = innerY[index + 1]; vertices[vOffset + 6]  = 0f; vertices[vOffset + 7]  = color; //top right
            vertices[vOffset + 8]  = outerX[index + 1]; vertices[vOffset + 9]  = outerY[index + 1]; vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = color; //bottom right
            vertices[vOffset + 12] = outerX[index];     vertices[vOffset + 13] = outerY[index];     vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = color; //bottom left

            short base = (short) (index * VERTICES_PER_N);
            int iOffset = index * INDICES_PER_N;
            indices[iOffset] = base;     indices[iOffset + 1] = (short) (base + 1); indices[iOffset + 2] = (short) (base + 2);
            indices[iOffset + 3] = base; indices[iOffset + 4] = (short) (base + 2); indices[iOffset + 5] = (short) (base + 3);

            index++;
        }

        mesh.setVertices(vertices, 0, index * FLOATS_PER_N);
        mesh.setIndices(indices, 0, index * INDICES_PER_N);
    }

    private float cos(int startAngle, int endAngle, float r, int index) {
        double theta = Math.toRadians(startAngle + index * (double)(endAngle - startAngle) / (N - 1));
        return (float) (r * Math.cos(theta));
    }

    private float sin(int startAngle, int endAngle, float r, int index) {
        double theta = Math.toRadians(startAngle + index * (double)(endAngle - startAngle) / (N - 1));
        return (float) (r * Math.sin(theta));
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

package com.calmperson.cellularengine.presentation.renderable;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.DEFAULT_DEAD_CELL_STATE;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.domain.cellstate.CellStateRegistry;

public class PointChunk implements Renderable {

    private static final int FLOATS_PER_POINT = 3;

    private static final int MAX_VERTICES = CHUNK_SIZE * CHUNK_SIZE;

    private final float[] vertices = new float[MAX_VERTICES * FLOATS_PER_POINT];
    private final Mesh mesh = new Mesh(
            Mesh.VertexDataType.VertexBufferObjectSubData,
            false,
            MAX_VERTICES, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    public void update(byte[] state, CellStateRegistry cellStateRegistry) {
        int index = 0;
        for (int y = 0; y < CHUNK_SIZE; y++) {
            for (int x = 0; x < CHUNK_SIZE; x++) {
                int i = y << CHUNK_SIZE_LOG_2 + x;
                if (state[i] == DEFAULT_DEAD_CELL_STATE) continue;

                float color = cellStateRegistry.getColor(state[i]).toFloatBits();

                int vOffset = index * FLOATS_PER_POINT;
                vertices[vOffset] = x; vertices[vOffset + 1] = y; vertices[vOffset + 2] = color;
                index++;
            }
        }
        mesh.setVertices(vertices, 0, index * FLOATS_PER_POINT);
    }

    @Override
    public void render(ShaderProgram sp) {
        mesh.render(sp, GL20.GL_POINTS);
    }

    @Override
    public void dispose() {
        mesh.dispose();
    }
}

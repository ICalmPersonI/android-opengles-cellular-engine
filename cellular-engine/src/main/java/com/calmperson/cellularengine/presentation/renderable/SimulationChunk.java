package com.calmperson.cellularengine.presentation.renderable;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.utils.BufferUtils;
import com.calmperson.cellularengine.domain.cellstate.CellStateRegistry;

import java.nio.FloatBuffer;


public class SimulationChunk implements Renderable {

    private static final float[] VERTICES = new float[] {
            0, 0,
            CELL_SIZE, 0,
            CELL_SIZE, CELL_SIZE,

            0, 0,
            CELL_SIZE, CELL_SIZE,
            0, CELL_SIZE
    };

    public final static int INSTANCE_COUNT = CHUNK_SIZE * CHUNK_SIZE;
    private final FloatBuffer offsets = BufferUtils.newFloatBuffer(INSTANCE_COUNT * 6);

    private final Mesh mesh = new Mesh(
            Mesh.VertexDataType.VertexBufferObjectSubData,
            false,
            6, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position")
    );


    public SimulationChunk() {
        mesh.enableInstancedRendering(
                true, INSTANCE_COUNT,
                new VertexAttribute(VertexAttributes.Usage.Position, 2, "i_offset"),
                new VertexAttribute(VertexAttributes.Usage.ColorUnpacked, 4, "i_color")
        );
        mesh.setVertices(VERTICES);
    }

    public void update(int startChunkX, int startChunkY, byte[] cells, CellStateRegistry cellStateRegistry) {
        offsets.clear();

        for (int x = 0; x < CHUNK_SIZE; x++) {
            for (int y = 0; y < CHUNK_SIZE; y++)  {
                int i = (y << CHUNK_SIZE_LOG_2) + x;

                Color color = cellStateRegistry.getColor(cells[i]);
                float offsetX = ((startChunkX << CHUNK_SIZE_LOG_2) + x) * CELL_SIZE;
                float offsetY = ((startChunkY << CHUNK_SIZE_LOG_2) + y) * CELL_SIZE;

                offsets.put(offsetX);
                offsets.put(offsetY);

                offsets.put(color.r);
                offsets.put(color.g);
                offsets.put(color.b);
                offsets.put(color.a);
            }
        }

        offsets.flip();
        mesh.setInstanceData(offsets);
    }

    @Override
    public void render(ShaderProgram sp) {
        mesh.render(sp, GL30.GL_TRIANGLES);
    }

    @Override
    public void dispose() {
        offsets.clear();
        mesh.dispose();
    }

}

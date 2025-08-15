package com.calmperson.cellularengine.presentation.chunk;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.Constants.DEAD_CELL;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.data.repository.CellStateRepository;
import com.calmperson.cellularengine.presentation.Renderable;

public class PointChunk implements Renderable {

    private final float[] vertices = new float[CHUNK_SIZE * CHUNK_SIZE * 4 * 2];
    private final Mesh mesh = new Mesh(
            Mesh.VertexDataType.VertexBufferObjectSubData,
            false,
            CHUNK_SIZE * CHUNK_SIZE * 4, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    public void update(byte[] state) {
        int index = 0;
        for (int y = 0; y < CHUNK_SIZE; y++) {
            for (int x = 0; x < CHUNK_SIZE; x++) {
                int i = y * CHUNK_SIZE + x;
                if (state[i] == DEAD_CELL) continue;

                float color = CellStateRepository.STATES[state[i]].getColor().toFloatBits();

                int vOffset = index * 3;
                /*
                    Offset vertex position by 0.5 to align drawing with pixel centers.
                    This avoids artifacts like seams or blurry edges when rendering per-pixel meshes into a FrameBuffer.
                    Without this, rasterization may sample between pixels due to float precision or interpolation.
                 */
                vertices[vOffset] = x + 0.5f;
                vertices[vOffset + 1] = y + 0.5f;
                vertices[vOffset + 2] = color;
                index++;
            }
        }
        mesh.setVertices(vertices, 0, index * 3);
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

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


public class SquareChunk implements Renderable {
    private final boolean[] EMPTY_VISITED_ARRAY = new boolean[CHUNK_SIZE * CHUNK_SIZE];

    private final float[] vertices = new float[CHUNK_SIZE * CHUNK_SIZE * 4 * 7];
    private final short[] indices = new short[CHUNK_SIZE * CHUNK_SIZE * 6];
    private final Mesh mesh = new Mesh(
            Mesh.VertexDataType.VertexBufferObjectSubData,
            false,
            CHUNK_SIZE * CHUNK_SIZE * 4, CHUNK_SIZE * CHUNK_SIZE * 6,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    private final boolean[] visited = new boolean[CHUNK_SIZE * CHUNK_SIZE];

    public void update(int chunkX, int chunkY, float cellSize, byte[] state) {
        int index = 0;
        for (int y = 0; y < CHUNK_SIZE; y++) {
            for (int x = 0; x < CHUNK_SIZE; x++) {
                int i = y * CHUNK_SIZE + x;
                if (state[i] == DEAD_CELL || visited[i]) continue;

                int cellState = state[i];
                int width = 1, height = 1;


                while (x + width < CHUNK_SIZE &&
                        state[y * CHUNK_SIZE + x + width] != DEAD_CELL &&
                        cellState == state[y * CHUNK_SIZE + x + width] &&
                        !visited[y * CHUNK_SIZE + x + width]) {
                    width++;
                }


                boolean canExpand = true;
                while (y + height < CHUNK_SIZE && canExpand) {
                    for (int dx = 0; dx < width; dx++) {
                        int idx = (y + height) * CHUNK_SIZE + x + dx;
                        if (state[idx] == DEAD_CELL || visited[idx] || state[idx] != cellState) {
                            canExpand = false;
                            break;
                        }
                    }
                    if (canExpand) height++;
                }


                for (int dy = 0; dy < height; dy++) {
                    for (int dx = 0; dx < width; dx++) {
                        visited[(y + dy) * CHUNK_SIZE + x + dx] = true;
                    }
                }

                float startX = (chunkX * CHUNK_SIZE + x) * cellSize;
                float startY = (chunkY * CHUNK_SIZE + y) * cellSize;
                float endX = (chunkX * CHUNK_SIZE + x + width) * cellSize;
                float endY = (chunkY * CHUNK_SIZE + y + height) * cellSize;
                float color = CellStateRepository.STATES[cellState].getColor().toFloatBits();


                int vOffset = index * 16;
                vertices[vOffset]     = startX; vertices[vOffset + 1]  = startY; vertices[vOffset + 2]  = 0f; vertices[vOffset + 3]  = color;
                vertices[vOffset + 4] = endX;   vertices[vOffset + 5]  = startY; vertices[vOffset + 6]  = 0f; vertices[vOffset + 7]  = color;
                vertices[vOffset + 8] = endX;   vertices[vOffset + 9]  = endY;   vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = color;
                vertices[vOffset + 12]= startX; vertices[vOffset + 13] = endY;   vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = color;


                short base = (short) (index * 4);
                int iOffset = index * 6;
                indices[iOffset] = base; indices[iOffset + 1] = (short) (base + 1); indices[iOffset + 2] = (short) (base + 2);
                indices[iOffset + 3] = base; indices[iOffset + 4] = (short) (base + 2); indices[iOffset + 5] = (short) (base + 3);

                index++;
            }
        }

        System.arraycopy(EMPTY_VISITED_ARRAY, 0, visited, 0, CHUNK_SIZE * CHUNK_SIZE);

        mesh.setVertices(vertices, 0, index * 16);
        mesh.setIndices(indices, 0, index * 6);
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

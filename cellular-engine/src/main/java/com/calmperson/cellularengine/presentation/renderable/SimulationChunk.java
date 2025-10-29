package com.calmperson.cellularengine.presentation.renderable;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.DEFAULT_DEAD_CELL_STATE;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.domain.cellstate.CellStateRegistry;


public class SimulationChunk implements Renderable {

    private static final int VERTICES_PER_CELL = 4;
    private static final int FLOATS_PER_VERTEX = 4;
    private static final int INDICES_PER_CELL = 6;

    private static final int FLOATS_PER_CELL = VERTICES_PER_CELL * FLOATS_PER_VERTEX;

    private static final int MAX_VERTICES = CHUNK_SIZE * CHUNK_SIZE * VERTICES_PER_CELL;
    private static final int MAX_INDICES = CHUNK_SIZE * CHUNK_SIZE * INDICES_PER_CELL;

    private final float[] vertices = new float[MAX_VERTICES * FLOATS_PER_VERTEX];
    private final short[] indices = new short[MAX_INDICES];

    private final Mesh mesh = new Mesh(
            Mesh.VertexDataType.VertexBufferObjectSubData,
            false,
            MAX_VERTICES, MAX_INDICES,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    private static final int VISITED_ARRAY_SIZE = CHUNK_SIZE * CHUNK_SIZE;
    private static final boolean[] EMPTY_VISITED_ARRAY = new boolean[VISITED_ARRAY_SIZE];
    private final boolean[] visited = new boolean[VISITED_ARRAY_SIZE];

    public void update(int chunkX, int chunkY, float cellSize, byte[] state, CellStateRegistry cellStateRegistry) {
        int index = 0;
        for (int y = 0; y < CHUNK_SIZE; y++) {
            for (int x = 0; x < CHUNK_SIZE; x++) {
                int i = y * CHUNK_SIZE + x;
                byte currState = state[i];
                if (state[i] == DEFAULT_DEAD_CELL_STATE || visited[i]) continue;

                int width = 1, height = 1;


                while (x + width < CHUNK_SIZE &&
                        state[y * CHUNK_SIZE + x + width] != DEFAULT_DEAD_CELL_STATE &&
                        currState == state[y * CHUNK_SIZE + x + width] &&
                        !visited[y * CHUNK_SIZE + x + width]) {
                    width++;
                }


                boolean canExpand = true;
                while (y + height < CHUNK_SIZE && canExpand) {
                    for (int dx = 0; dx < width; dx++) {
                        int idx = (y + height) * CHUNK_SIZE + x + dx;
                        if (state[idx] == DEFAULT_DEAD_CELL_STATE || visited[idx] || state[idx] != currState) {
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
                float color = cellStateRegistry.getColor(currState).toFloatBits();


                int vOffset = index * FLOATS_PER_CELL;
                vertices[vOffset]      = startX; vertices[vOffset + 1]  = startY; vertices[vOffset + 2]  = 0f; vertices[vOffset + 3]  = color;
                vertices[vOffset + 4]  = endX;   vertices[vOffset + 5]  = startY; vertices[vOffset + 6]  = 0f; vertices[vOffset + 7]  = color;
                vertices[vOffset + 8]  = endX;   vertices[vOffset + 9]  = endY;   vertices[vOffset + 10] = 0f; vertices[vOffset + 11] = color;
                vertices[vOffset + 12] = startX; vertices[vOffset + 13] = endY;   vertices[vOffset + 14] = 0f; vertices[vOffset + 15] = color;


                int base = index * VERTICES_PER_CELL;
                if ((base + 4) > Short.MAX_VALUE) throw new IllegalStateException();
                int iOffset = index * INDICES_PER_CELL;
                indices[iOffset] = (short) base;     indices[iOffset + 1] = (short) (base + 1); indices[iOffset + 2] = (short) (base + 2);
                indices[iOffset + 3] = (short) base; indices[iOffset + 4] = (short) (base + 2); indices[iOffset + 5] = (short) (base + 3);

                index++;
            }
        }

        System.arraycopy(EMPTY_VISITED_ARRAY, 0, visited, 0, VISITED_ARRAY_SIZE);

        mesh.setVertices(vertices, 0, index * FLOATS_PER_CELL);
        mesh.setIndices(indices, 0, index * INDICES_PER_CELL);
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

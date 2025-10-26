package com.calmperson.cellularengine.presentation.renderable;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.getMaxTextureImageUnits;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class MetaChunk implements Renderable {

    private static final int VERTICES_PER_TILE = 4;
    private static final int FLOATS_PER_VERTEX = 5;
    private static final int INDICES_PER_TILE = 6;

    private static final int FLOATS_PER_TILE = VERTICES_PER_TILE * FLOATS_PER_VERTEX;

    public static final int HEIGHT;
    public static final int WIDTH;
    private static final int MAX_VERTICES;
    private static final int MAX_INDICES;

    static {
        int units = getMaxTextureImageUnits();
        if (units == 8) {
            HEIGHT = 2;
            WIDTH = 2;
        } else if (units == 16) {
            HEIGHT = 4;
            WIDTH = 4;
        } else if (units == 32) {
            HEIGHT = 8;
            WIDTH = 4;
        } else if (units == 64) {
            HEIGHT = 8;
            WIDTH = 8;
        } else if (units == 128) {
            HEIGHT = 16;
            WIDTH = 8;
        } else {
            throw new IllegalArgumentException("Unsupported number of texture image units: " + units);
        }

        MAX_VERTICES = HEIGHT * WIDTH * VERTICES_PER_TILE;
        MAX_INDICES = HEIGHT * WIDTH * INDICES_PER_TILE;
    }

    private final float[] vertices = new float[MAX_VERTICES * FLOATS_PER_VERTEX];
    private final short[] indices = new short[MAX_INDICES];
    private final Mesh mesh = new Mesh(
            false, MAX_VERTICES, MAX_INDICES,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.TextureCoordinates, 2, "a_texCoord0"),
            new VertexAttribute(VertexAttributes.Usage.Generic, 1, "a_texIndex")
    );

    public void update(int dx, int dy) {
        int index = 0;
        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                float startX = (dx + x) * CHUNK_SIZE * CELL_SIZE;
                float startY = (dy + y) * CHUNK_SIZE * CELL_SIZE;
                float endX = startX + CHUNK_SIZE * CELL_SIZE;
                float endY = startY + CHUNK_SIZE * CELL_SIZE;
                float texIndex = index;

                int vOffset = index * FLOATS_PER_TILE;
                vertices[vOffset]      = startX; vertices[vOffset + 1]  = startY; vertices[vOffset + 2]  = 0f; vertices[vOffset + 3]  = 0f; vertices[vOffset + 4]  = texIndex;
                vertices[vOffset + 5]  = endX;   vertices[vOffset + 6]  = startY; vertices[vOffset + 7]  = 1f; vertices[vOffset + 8]  = 0f; vertices[vOffset + 9]  = texIndex;
                vertices[vOffset + 10] = endX;   vertices[vOffset + 11] = endY;   vertices[vOffset + 12] = 1f; vertices[vOffset + 13] = 1f; vertices[vOffset + 14] = texIndex;
                vertices[vOffset + 15] = startX; vertices[vOffset + 16] = endY;   vertices[vOffset + 17] = 0f; vertices[vOffset + 18] = 1f; vertices[vOffset + 19] = texIndex;

                short base = (short) (index * VERTICES_PER_TILE);
                int iOffset = index * INDICES_PER_TILE;
                indices[iOffset] = base;     indices[iOffset + 1] = (short) (base + 1); indices[iOffset + 2] = (short) (base + 2);
                indices[iOffset + 3] = base; indices[iOffset + 4] = (short) (base + 2); indices[iOffset + 5] = (short) (base + 3);

                index++;
            }
        }

        mesh.setVertices(vertices, 0, index * FLOATS_PER_TILE);
        mesh.setIndices(indices, 0, index * INDICES_PER_TILE);
    }

    public void bindTexture(
            ShaderProgram shader,
            Texture texture, int i
    ) {
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0 + i);
        texture.bind(i);
        shader.setUniformi("u_textures[" + i + "]", i);
    }

    public void clearBinds() {
        for (int i = 0; i < HEIGHT * WIDTH; i++) {
            Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0 + i);
            Gdx.gl.glBindTexture(GL20.GL_TEXTURE_2D, 0);
        }
        Gdx.gl.glActiveTexture(GL20.GL_TEXTURE0);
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

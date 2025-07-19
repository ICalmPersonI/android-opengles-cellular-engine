package com.calmperson.cellularengine.field.chunk.staticc;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;

public class ChunkGrid implements StaticChunk {

    private final int x;
    private final int y;
    private final int size;
    private final float cellSize;

    private final Mesh gridMesh;
    private final float[] gridVertices;

    private final Mesh borderMesh;
    private final float[] borderVertices;

    private final Color gridColor;
    private final Color borderColor;

    private final float gridLineWidth;
    private final float borderLineWidth;

    public ChunkGrid(
            int x, int y, int size, float cellSize, int maxVertices,
            Color gridColor, Color borderColor,
            float gridLineWidth, float borderLineWidth
    ) {
        this.x = x;
        this.y = y;
        this.size = size;
        this.cellSize = cellSize;

        this.gridMesh = new Mesh(true, maxVertices, 0, VertexAttribute.Position());
        this.gridVertices = new float[maxVertices * 3];

        this.borderMesh = new Mesh(true, 4 * 2 * 3, 0, VertexAttribute.Position());
        this.borderVertices = new float[4 * 2 * 3];

        this.gridColor = gridColor;
        this.borderColor = borderColor;

        this.gridLineWidth = gridLineWidth;
        this.borderLineWidth = borderLineWidth;

        initGrid();
        initBorder();
    }


    private void initGrid() {
        int vIndex = 0;

        float offsetX = x * cellSize * size;
        float offsetY = y * cellSize * size;

        for (int row = 0; row <= size; row++) {
            float worldY = row * cellSize + offsetY;
            gridVertices[vIndex++] = offsetX;
            gridVertices[vIndex++] = worldY;
            gridVertices[vIndex++] = 0f;

            gridVertices[vIndex++] = offsetX + size * cellSize;
            gridVertices[vIndex++] = worldY;
            gridVertices[vIndex++] = 0f;
        }

        for (int col = 0; col <= size; col++) {
            float worldX = col * cellSize + offsetX;
            gridVertices[vIndex++] = worldX;
            gridVertices[vIndex++] = offsetY;
            gridVertices[vIndex++] = 0f;

            gridVertices[vIndex++] = worldX;
            gridVertices[vIndex++] = offsetY + size * cellSize;
            gridVertices[vIndex++] = 0f;
        }

        gridMesh.setVertices(gridVertices);
    }

    private void initBorder() {
        float offsetX = x * cellSize * size;
        float offsetY = y * cellSize * size;

        //Vertical
        borderVertices[0] = offsetX;
        borderVertices[1] = 0f;
        borderVertices[2] = 0f;

        borderVertices[3] = offsetX + size * cellSize;
        borderVertices[4] = 0f;
        borderVertices[5] = 0f;

        borderVertices[6] = offsetX;
        borderVertices[7] = size * cellSize + offsetY;
        borderVertices[8] = 0f;

        borderVertices[9] = offsetX + size * cellSize;
        borderVertices[10] = size * cellSize + offsetY;
        borderVertices[11] = 0f;

        //Horizontal
        borderVertices[12] = 0f;
        borderVertices[13] = offsetY;
        borderVertices[14] = 0f;

        borderVertices[15] = 0f;
        borderVertices[16] = offsetY + size * cellSize;
        borderVertices[17] = 0f;

        borderVertices[18] = size * cellSize + offsetX;
        borderVertices[19] = offsetY;
        borderVertices[20] = 0f;

        borderVertices[21] = size * cellSize + offsetX;
        borderVertices[22] = offsetY + size * cellSize;
        borderVertices[23] = 0f;

        borderMesh.setVertices(borderVertices);
    }


    @Override
    public void render(ShaderProgram shader) {
        shader.setUniformf("u_color", gridColor);
        Gdx.gl.glLineWidth(gridLineWidth);
        gridMesh.render(shader, GL20.GL_LINES);
    }

    public void renderBorder(ShaderProgram shader) {
        shader.setUniformf("u_color", borderColor);
        Gdx.gl.glLineWidth(borderLineWidth);
        borderMesh.render(shader, GL20.GL_LINES);
    }

    @Override
    public void dispose() {
        gridMesh.dispose();
        borderMesh.dispose();
    }
}

package com.calmperson.cellularengine.presentation.chunk;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.presentation.CellularField;
import com.calmperson.cellularengine.presentation.Renderable;

public class ChunkGrid implements Renderable {

    public final static float DEFAULT_GRID_LINE_WIDTH = 0.5f;
    public final static float DEFAULT_CHUNK_BORDER_LINE_WIDTH = 1f;
    
    private final Mesh gridMesh = new Mesh(
            false, CHUNK_SIZE * CHUNK_SIZE * 3, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );
    private final float[] gridVertices = new float[CHUNK_SIZE * CHUNK_SIZE * 3];

    private final Mesh borderMesh = new Mesh(
            false, 32, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );
    private final float[] borderVertices = new float[32];

    private float gridColor = CellularField.Companion.getDEFAULT_GRID_COLOR().toFloatBits();
    private float borderColor = CellularField.Companion.getDEFAULT_CHUNK_BORDER_COLOR().toFloatBits();

    private float gridLineWidth = DEFAULT_GRID_LINE_WIDTH;
    private float borderLineWidth = DEFAULT_CHUNK_BORDER_LINE_WIDTH;


    public ChunkGrid() {
        prepareBorder();
        prepareGrid();
    }


    public void prepareGrid() {
        int vIndex = 0;

        float x1 = CHUNK_SIZE * CELL_SIZE;
        float y1 = CHUNK_SIZE * CELL_SIZE;
        for (int row = 0; row <= CHUNK_SIZE; row++) {
            float y = row * CELL_SIZE;
            float x0 = 1f;

            gridVertices[vIndex++] = x0;
            gridVertices[vIndex++] = y;
            gridVertices[vIndex++] = 0f;
            gridVertices[vIndex++] = gridColor;

            gridVertices[vIndex++] = x1;
            gridVertices[vIndex++] = y;
            gridVertices[vIndex++] = 0f;
            gridVertices[vIndex++] = gridColor;
        }

        for (int col = 0; col <= CHUNK_SIZE; col++) {
            float x = col * CELL_SIZE;
            float y0 = 1f;

            gridVertices[vIndex++] = x;
            gridVertices[vIndex++] = y1;
            gridVertices[vIndex++] = 0f;
            gridVertices[vIndex++] = gridColor;

            gridVertices[vIndex++] = x;
            gridVertices[vIndex++] = y0;
            gridVertices[vIndex++] = 0f;
            gridVertices[vIndex++] = gridColor;
        }

        gridMesh.setVertices(gridVertices);
    }

    public void prepareBorder() {
        float x0 = 0f;
        float y0 = 0f;
        float x1 = CHUNK_SIZE * CELL_SIZE;
        float y1 = CHUNK_SIZE * CELL_SIZE;

        // Line from bottom-left to bottom-right
        borderVertices[0] = x0;
        borderVertices[1] = y0;
        borderVertices[2] = 0f;
        borderVertices[3] = borderColor;

        borderVertices[4] = x1;
        borderVertices[5] = y0;
        borderVertices[6] = 0f;
        borderVertices[7] = borderColor;

        // Line from bottom-right to top-right
        borderVertices[8] = x1;
        borderVertices[9] = y0;
        borderVertices[10] = 0f;
        borderVertices[11] = borderColor;

        borderVertices[12] = x1;
        borderVertices[13] = y1;
        borderVertices[14] = 0f;
        borderVertices[15] = borderColor;

        // Line from top-right to top-left
        borderVertices[16] = x1;
        borderVertices[17] = y1;
        borderVertices[18] = 0f;
        borderVertices[19] = borderColor;

        borderVertices[20] = x0;
        borderVertices[21] = y1;
        borderVertices[22] = 0f;
        borderVertices[23] = borderColor;

        // Line from top-left to bottom-left
        borderVertices[24] = x0;
        borderVertices[25] = y1;
        borderVertices[26] = 0f;
        borderVertices[27] = borderColor;

        borderVertices[28] = x0;
        borderVertices[29] = y0;
        borderVertices[30] = 0f;
        borderVertices[31] = borderColor;

        borderMesh.setVertices(borderVertices);
    }


    @Override
    public void render(ShaderProgram sp) {
        Gdx.gl.glLineWidth(gridLineWidth);
        gridMesh.render(sp, GL20.GL_LINES);
    }

    public void renderBorder(ShaderProgram sp) {
        Gdx.gl.glLineWidth(borderLineWidth);
        borderMesh.render(sp, GL20.GL_LINES);
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor.toFloatBits();
        prepareBorder();
    }

    public void setBorderLineWidth(float borderLineWidth) {
        this.borderLineWidth = borderLineWidth;
    }

    public void setGridColor(Color gridColor) {
        this.gridColor = gridColor.toFloatBits();
        prepareGrid();
    }

    public void setGridLineWidth(float gridLineWidth) {
        this.gridLineWidth = gridLineWidth;
    }

    @Override
    public void dispose() {
        gridMesh.dispose();
        borderMesh.dispose();
    }
}

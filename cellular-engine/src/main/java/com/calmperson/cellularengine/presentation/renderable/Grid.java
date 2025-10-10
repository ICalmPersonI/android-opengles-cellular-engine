package com.calmperson.cellularengine.presentation.renderable;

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

public class Grid implements Renderable {

    private static final int GRID_MAX_VERTICES = CHUNK_SIZE * CHUNK_SIZE;
    private static final int BORDERS_MAX_VERTICES = 32;

    public final static float DEFAULT_GRID_LINE_WIDTH = 0.5f;
    public final static float DEFAULT_CHUNK_BORDER_LINE_WIDTH = 1f;

    private final float[] gridVertices = new float[GRID_MAX_VERTICES];
    private final float[] bordersVertices = new float[BORDERS_MAX_VERTICES];

    private final Mesh gridMesh = new Mesh(
            true, GRID_MAX_VERTICES, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );
    private final Mesh bordersMesh = new Mesh(
            true, BORDERS_MAX_VERTICES, 0,
            new VertexAttribute(VertexAttributes.Usage.Position, 3, "a_position"),
            new VertexAttribute(VertexAttributes.Usage.ColorPacked, 4, "a_color")
    );

    private float gridColor = CellularField.Companion.getDEFAULT_GRID_COLOR().toFloatBits();
    private float borderColor = CellularField.Companion.getDEFAULT_CHUNK_BORDER_COLOR().toFloatBits();

    private float gridLineWidth = DEFAULT_GRID_LINE_WIDTH;
    private float borderLineWidth = DEFAULT_CHUNK_BORDER_LINE_WIDTH;


    public Grid() {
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
        bordersVertices[0] = x0;
        bordersVertices[1] = y0;
        bordersVertices[2] = 0f;
        bordersVertices[3] = borderColor;

        bordersVertices[4] = x1;
        bordersVertices[5] = y0;
        bordersVertices[6] = 0f;
        bordersVertices[7] = borderColor;

        // Line from bottom-right to top-right
        bordersVertices[8] = x1;
        bordersVertices[9] = y0;
        bordersVertices[10] = 0f;
        bordersVertices[11] = borderColor;

        bordersVertices[12] = x1;
        bordersVertices[13] = y1;
        bordersVertices[14] = 0f;
        bordersVertices[15] = borderColor;

        // Line from top-right to top-left
        bordersVertices[16] = x1;
        bordersVertices[17] = y1;
        bordersVertices[18] = 0f;
        bordersVertices[19] = borderColor;

        bordersVertices[20] = x0;
        bordersVertices[21] = y1;
        bordersVertices[22] = 0f;
        bordersVertices[23] = borderColor;

        // Line from top-left to bottom-left
        bordersVertices[24] = x0;
        bordersVertices[25] = y1;
        bordersVertices[26] = 0f;
        bordersVertices[27] = borderColor;

        bordersVertices[28] = x0;
        bordersVertices[29] = y0;
        bordersVertices[30] = 0f;
        bordersVertices[31] = borderColor;

        bordersMesh.setVertices(bordersVertices);
    }


    @Override
    public void render(ShaderProgram sp) {
        Gdx.gl.glLineWidth(gridLineWidth);
        gridMesh.render(sp, GL20.GL_LINES);
    }

    public void renderBorder(ShaderProgram sp) {
        Gdx.gl.glLineWidth(borderLineWidth);
        bordersMesh.render(sp, GL20.GL_LINES);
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
        bordersMesh.dispose();
    }
}

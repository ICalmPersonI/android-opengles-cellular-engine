package com.calmperson.cellularengine.field.renderer.grid;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.field.renderer.CameraBounds;

public class Grid {

    private final Mesh grid;
    private final Mesh borders;
    private final int chunkGridSize;
    private final int cellSize;

    public Grid(Mesh grid, Mesh borders, int chunkGridSize, int cellSize) {
        this.grid = grid;
        this.borders = borders;
        this.chunkGridSize = chunkGridSize;
        this.cellSize = cellSize;
    }

    void updateGrid(OrthographicCamera camera) {
        /*
        int start = CameraBounds.start(camera, cellSize, chunkGridSize);
        int top = CameraBounds.top(camera, cellSize, chunkGridSize);
        int end = CameraBounds.end(camera, cellSize, chunkGridSize);
        int bottom = CameraBounds.bottom(camera, cellSize, chunkGridSize);

        int verticalLineCount = (end - start) * 2;
        int horizontalLineCount = (bottom - top) * 2;
        int vertexCount = (verticalLineCount + horizontalLineCount) * 2;

        float[] vertices = new float[vertexCount * 3];
        int vIndex = 0;

        for (int y = bottom; y <= top; y++) {
            int worldY = y * cellSize;
            vertices[vIndex++] = start * cellSize;
            vertices[vIndex++] = worldY;
            vertices[vIndex++] = 0f;
            vertices[vIndex++] = end * cellSize;
            vertices[vIndex++] = worldY;
            vertices[vIndex++] = 0f;
        }

        for (int x = start; x <= end; x++) {
            int worldX = x * cellSize;
            vertices[vIndex++] = worldX;
            vertices[vIndex++] = top * cellSize;
            vertices[vIndex++] = 0f;
            vertices[vIndex++] = worldX;
            vertices[vIndex++] = bottom * cellSize;
            vertices[vIndex++] = 0f;
        }

        grid.setVertices(vertices);

         */
    }

    void updateBorders(OrthographicCamera camera) {
        /*
        int start = CameraBounds.start(camera, chunkGridSize, 1);
        int top = CameraBounds.top(camera, chunkGridSize, 1);
        int end = CameraBounds.end(camera, chunkGridSize, 1);
        int bottom = CameraBounds.bottom(camera, chunkGridSize, 1);


        int verticalLineCount = (end - start) / chunkGridSize + 1;
        int horizontalLineCount = (bottom - top) / chunkGridSize + 1;
        int vertexCount = (verticalLineCount + horizontalLineCount) * 2;

        float[] vertices = new float[vertexCount * 3];
        int vIndex = 0;

        for (int y = bottom; y <= top; y++) {
            int worldY = y * cellSize;
            vertices[vIndex++] = start * chunkGridSize;
            vertices[vIndex++] = worldY;
            vertices[vIndex++] = 0f;
            vertices[vIndex++] = end * chunkGridSize;
            vertices[vIndex++] = worldY;
            vertices[vIndex++] = 0f;
        }

        for (int x = start; x <= end; x++) {
            int worldX = x * cellSize;
            vertices[vIndex++] = worldX;
            vertices[vIndex++] = top * cellSize;
            vertices[vIndex++] = 0f;
            vertices[vIndex++] = worldX;
            vertices[vIndex++] = bottom * cellSize;
            vertices[vIndex++] = 0f;
        }

        borders.setVertices(vertices);

         */
    }

    void renderGrid(ShaderProgram shader) {
        //grid.render(shader, GL20.GL_LINES);
    }

    void renderBorders(ShaderProgram shader) {
        //borders.render(shader, GL20.GL_LINES);
    }

    public void clear() {
        grid.dispose();
        borders.dispose();
    }
}

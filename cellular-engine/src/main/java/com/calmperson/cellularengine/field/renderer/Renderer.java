package com.calmperson.cellularengine.field.renderer;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.data.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.doublebuffer.DoubleBufferValueProvider;
import com.calmperson.cellularengine.field.chunk.SquareChunk;

public abstract class Renderer {

    protected final SquareChunk squareChunk = new SquareChunk();
    //protected final ChunkGrid chunkGrid = new ChunkGrid();

    protected final DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider;

    protected Renderer(DoubleBufferValueProvider<SpatialGrid> spatialGridValueProvider) {
        this.spatialGridValueProvider = spatialGridValueProvider;
    }

    private float getHalfWidth(float zoom) {
        float zoomedWidth = Gdx.graphics.getWidth() * zoom;
        return zoomedWidth * 0.5f;
    }

    private float getHalfHeight(float zoom) {
        float zoomedHeight = Gdx.graphics.getHeight() * zoom;
        return zoomedHeight * 0.5f;
    }

    protected int minChunkX(float cameraX, float zoom, float cellSize, int chunkSize) {
        float camLeft = (cameraX - getHalfWidth(zoom)) / cellSize;
        return (int) Math.floor(camLeft / chunkSize);
    }

    protected int maxChunkX(float cameraX, float zoom, float cellSize, int chunkSize) {
        float camRight = (cameraX + getHalfWidth(zoom)) / cellSize;
        return (int) Math.floor(camRight / chunkSize);
    }

    protected  int minChunkY(float cameraY, float zoom, float cellSize, int chunkSize) {
        float camBottom = (cameraY - getHalfHeight(zoom)) / cellSize;
        return (int) Math.floor(camBottom / chunkSize);
    }

    protected  int maxChunkY(float cameraY, float zoom, float cellSize, int chunkSize) {
        float camTop = (cameraY + getHalfHeight(zoom)) / cellSize;
        return (int) Math.floor(camTop / chunkSize);
    }

    protected void setUniformMatrix(ShaderProgram shader, Matrix4 combined) {
        shader.bind();
        shader.setUniformMatrix("u_projTrans", combined);
    }

    protected SpatialGrid getSpatialGrid() {
        return spatialGridValueProvider.get();
    }

}

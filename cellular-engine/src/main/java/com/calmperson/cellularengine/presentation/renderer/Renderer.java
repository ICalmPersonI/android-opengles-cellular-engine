package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree;
import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree;
import com.calmperson.cellularengine.domain.simulation.SimulationDataProvider;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;


public abstract class Renderer {

    public final static String U_PROJ_TRANS = "u_projTrans";
    public final Matrix4 cameraProjection = new Matrix4();

    protected final ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationBoundsAABBTreeTripleBuffer;
    protected final SimulationDataProvider simulationDataProvider;

    protected int minChunkX;
    protected int minChunkY;
    protected int maxChunkY;
    protected int maxChunkX;

    protected Renderer(
            ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationBoundsAABBTreeTripleBuffer,
            SimulationDataProvider simulationDataProvider
    ) {
        this.simulationBoundsAABBTreeTripleBuffer = simulationBoundsAABBTreeTripleBuffer;
        this.simulationDataProvider = simulationDataProvider;
    }

    public void calculateVisibleBounds(float cameraX, float cameraY, float zoom) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        minChunkX = minChunkX(cameraX, haftWidth);
        maxChunkX = maxChunkX(cameraX, haftWidth);
        minChunkY = minChunkY(cameraY, halfHeight);
        maxChunkY = maxChunkY(cameraY, halfHeight);
    }

    public void setCameraProjection(Matrix4 cameraProjection) {
        this.cameraProjection.set(cameraProjection);
    }

    public void bindShader(ShaderProgram shaderProgram, boolean bindProjection) {
        shaderProgram.bind();
        if (bindProjection) {
            shaderProgram.setUniformMatrix(Renderer.U_PROJ_TRANS, cameraProjection);
        }
    }

    private float getHalfWidth(float zoom) {
        float zoomedWidth = Gdx.graphics.getWidth() * zoom;
        return zoomedWidth * 0.5f;
    }

    private float getHalfHeight(float zoom) {
        float zoomedHeight = Gdx.graphics.getHeight() * zoom;
        return zoomedHeight * 0.5f;
    }

    private int minChunkX(float cameraX, float halfWidth) {
        float camLeft = (cameraX - halfWidth) / CELL_SIZE;
        return (int) Math.floor(camLeft / SpatialGrid.CHUNK_SIZE);
    }

    private int maxChunkX(float cameraX, float halfWidth) {
        float camRight = (cameraX + halfWidth) / CELL_SIZE;
        return (int) Math.floor(camRight / SpatialGrid.CHUNK_SIZE);
    }

    private int minChunkY(float cameraY, float halfHeight) {
        float camBottom = (cameraY - halfHeight) / CELL_SIZE;
        return (int) Math.floor(camBottom / SpatialGrid.CHUNK_SIZE);
    }

    private int maxChunkY(float cameraY, float halfHeight) {
        float camTop = (cameraY + halfHeight) / CELL_SIZE;
        return (int) Math.floor(camTop / SpatialGrid.CHUNK_SIZE);
    }

    public abstract void dispose();
}

package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.quadtree.MutableQuadtree;
import com.calmperson.cellularengine.domain.quadtree.Quadtree;
import com.calmperson.cellularengine.domain.simulation.SimulationManager;
import com.calmperson.cellularengine.domain.simulation.bounds.MutableSimulationBounds;
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.renderables.Arc;
import com.calmperson.cellularengine.presentation.renderables.Line;
import com.calmperson.cellularengine.presentation.renderables.SimulationFrame;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;


public abstract class Renderer {

    protected final static String U_PROJ_TRANS = "u_projTrans";
    protected final Matrix4 cameraProjection = new Matrix4();

    protected final SimulationFrame simulationFrame = new SimulationFrame();
    protected final Arc arc = new Arc();
    protected final Line line = new Line();

    protected final SimulationManager simulationManager;
    protected final ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>> simulationBoundsTripleBuffer;
    protected final ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers;

    protected int minChunkX;
    protected int minChunkY;
    protected int maxChunkY;
    protected int maxChunkX;

    protected Renderer(
            SimulationManager simulationManager,
            ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>> simulationBoundsTripleBuffer,
            ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers
    ) {
        this.simulationManager = simulationManager;
        this.simulationBoundsTripleBuffer = simulationBoundsTripleBuffer;
        this.currentSimulationBuffers = currentSimulationBuffers;
    }

    public void calculateVisibleBounds(float cameraX, float cameraY, float zoom) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        minChunkX = minChunkX(cameraX, haftWidth);
        maxChunkX = maxChunkX(cameraX, haftWidth);
        minChunkY = minChunkY(cameraY, halfHeight);
        maxChunkY = maxChunkY(cameraY, halfHeight);
    }

    protected void renderSimulationFrame(SimulationBounds bounds, ShaderProgram shapeShaderProgram, Color color, int thickness) {
        int width = bounds.getWidth() * CHUNK_SIZE;
        int height = bounds.getHeight() * CHUNK_SIZE;
        simulationFrame.update(
                bounds.getLeftChunk(), bounds.getBottomChunk(), width, height,
                CELL_SIZE, thickness, color
        );
        simulationFrame.render(shapeShaderProgram);
    }

    public void renderSimulationConnections(ShaderProgram shapeShaderProgram, Color color, int thickness) {
        arc.update(0, 0, CELL_SIZE, Arc.Center.TOP_RIGHT, thickness, color);
        arc.render(shapeShaderProgram);
        //line.update(0, 0, CELL_SIZE, false, thickness, color);
        //line.render(shapeShaderProgram);
    }

    public void setCameraProjection(Matrix4 cameraProjection) {
        this.cameraProjection.set(cameraProjection);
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
        return (int) Math.floor(camLeft / CHUNK_SIZE);
    }

    private int maxChunkX(float cameraX, float halfWidth) {
        float camRight = (cameraX + halfWidth) / CELL_SIZE;
        return (int) Math.floor(camRight / CHUNK_SIZE);
    }

    private int minChunkY(float cameraY, float halfHeight) {
        float camBottom = (cameraY - halfHeight) / CELL_SIZE;
        return (int) Math.floor(camBottom / CHUNK_SIZE);
    }

    private int maxChunkY(float cameraY, float halfHeight) {
        float camTop = (cameraY + halfHeight) / CELL_SIZE;
        return (int) Math.floor(camTop / CHUNK_SIZE);
    }

    protected void dispose() {
        simulationFrame.dispose();
        arc.dispose();
    }


}

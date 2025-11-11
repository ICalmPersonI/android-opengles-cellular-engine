package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree;
import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree;
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.shape.Rectangle;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.simulation.SimulationDataProvider;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.renderable.Grid;
import com.calmperson.cellularengine.presentation.renderable.SimulationChunk;
import com.calmperson.cellularengine.presentation.renderable.SimulationFrame;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;


public class Renderer {

    private final static String U_PROJ_TRANS = "u_projTrans";
    private final static String U_COLOR_LUT_TEXTURE = "u_colorLutTexture";
    private final static String U_COLOR_INDICES_TEXTURE = "u_colorIndicesTexture";
    private final static String U_X_OFFSET = "u_xOffset";
    private final static String U_Y_OFFSET = "u_yOffset";
    private final static String U_VIEW_PORT = "u_viewport";
    private final static String U_CELL_SIZE = "u_cellSize";
    private final static String U_LINE_THICKNESS = "u_lineThickness";
    private final static String U_CAMERA_ZOOM = "u_cameraZoom";
    private final static String U_CAMERA_OFFSET = "u_cameraOffset";
    private final static String U_LINE_COLOR = "u_lineColor";

    private final Matrix4 cameraProjection = new Matrix4();
    private final SimulationChunk simulationChunk = new SimulationChunk();
    private final SimulationFrame simulationFrame = new SimulationFrame();
    private final Grid grid = new Grid();

    private final ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers;
    private final ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationBoundsAABBTreeTripleBuffer;
    private final SimulationDataProvider simulationDataProvider;

    private int minChunkX;
    private int minChunkY;
    private int maxChunkY;
    private int maxChunkX;

    public Renderer(
            ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers,
            ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationBoundsAABBTreeTripleBuffer,
            SimulationDataProvider simulationDataProvider
    ) {
        this.simulationBoundsAABBTreeTripleBuffer = simulationBoundsAABBTreeTripleBuffer;
        this.simulationDataProvider = simulationDataProvider;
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

    public void setCameraProjection(Matrix4 cameraProjection) {
        this.cameraProjection.set(cameraProjection);
    }

    public void bindShader(ShaderProgram shaderProgram) {
        shaderProgram.bind();
        shaderProgram.setUniformMatrix(Renderer.U_PROJ_TRANS, cameraProjection);
    }

    public void renderSimulationChunks(ShaderProgram shader, float cameraZoom) {
        shader.setUniformi(U_COLOR_LUT_TEXTURE, SimulationChunk.COLOR_LUT_TEXTURE_SLOT);
        shader.setUniformi(U_COLOR_INDICES_TEXTURE, SimulationChunk.COLOR_INDICES_TEXTURE_SLOT);

        AABBTree aabbTree = this.simulationBoundsAABBTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);
            if (rectangle instanceof SimulationBounds) {
                SimulationBounds bounds = (SimulationBounds) rectangle;
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationDataProvider.get(simId);
                if (simulation == null) continue;

                currentSimulationBuffers.add(simulation.getSpatialGridTripleBuffer());
                SpatialGrid activeBuffer = simulation.getSpatialGridTripleBuffer().getActiveBuffer();

                Color[] colors = simulation.getCellStateRegistry().getColors();
                byte[] chunks = activeBuffer.getChunks();

                simulationChunk.updateColors(colors);
                simulationChunk.prepareChunk(shader, cameraZoom);

                int widthInChunks = bounds.getWidth();
                int heightInChunks = bounds.getHeight();
                for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
                    int normY = chunkY - bounds.getBottomChunk();
                    int normRow = normY * widthInChunks;
                    for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                        int normX = chunkX - bounds.getLeftChunk();
                        if (normX < 0 || normY < 0 || normX >= widthInChunks || normY >= heightInChunks) continue;

                        int chunkOffset = normRow + normX << FLAT_CHUNK_SIZE_LOG_2;
                        simulationChunk.update(chunks, chunkOffset);

                        shader.setUniformf(U_X_OFFSET, (float) (chunkX << CHUNK_SIZE_LOG_2));
                        shader.setUniformf(U_Y_OFFSET, (float) (chunkY << CHUNK_SIZE_LOG_2));
                        simulationChunk.render(shader);
                    }
                }

            }

        }
    }

    public void renderSimulationFrames(ShaderProgram shapeShaderProgram, Color color, float thickness) {
        AABBTree aabbTree = this.simulationBoundsAABBTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);
            if (rectangle instanceof SimulationBounds) {
                SimulationBounds bounds = (SimulationBounds) rectangle;
                short simId = bounds.getSimulationId();
                com.calmperson.cellularengine.domain.simulation.Simulation simulation = simulationDataProvider.get(simId);
                if (simulation == null) continue;

                int width = bounds.getWidth() * CHUNK_SIZE;
                int height = bounds.getHeight() * CHUNK_SIZE;
                simulationFrame.update(
                        bounds.getLeftChunk(), bounds.getBottomChunk(), width, height,
                        CELL_SIZE, thickness, color
                );
                simulationFrame.render(shapeShaderProgram);
            }

        }

    }

    public void renderGrid(ShaderProgram shader, int cellSize, float lineThickness, float cameraX, float cameraY, float cameraZoom) {
        shader.setUniformf(U_VIEW_PORT, (float) Gdx.graphics.getWidth(), (float) Gdx.graphics.getHeight());
        shader.setUniformf(U_CELL_SIZE, (float) cellSize);
        shader.setUniformf(U_LINE_THICKNESS, lineThickness);
        shader.setUniformf(U_CAMERA_ZOOM, cameraZoom);
        shader.setUniformf(U_CAMERA_OFFSET, cameraX, cameraY);
        shader.setUniformf(U_LINE_COLOR, Color.WHITE.r, Color.WHITE.g, Color.WHITE.b);
        grid.render(shader);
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

    public void dispose() {
        simulationChunk.dispose();
        simulationFrame.dispose();
        grid.dispose();
    }
}

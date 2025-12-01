package com.calmperson.render.renderer;

import static com.calmperson.core.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG2;
import static com.calmperson.render.CellularField.CELL_SIZE;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.android_native_bridge.ColorIndicesTextureBufferUpdater;
import com.calmperson.core.scene.aabbtree.AABBTree;
import com.calmperson.core.scene.aabbtree.DynamicAABBTree;
import com.calmperson.core.scene.simulation.bounds.SimulationBounds;
import com.calmperson.core.shape.Rectangle;
import com.calmperson.core.simulation.Simulation;
import com.calmperson.core.simulation.SimulationDataProvider;
import com.calmperson.core.simulation.inputbuffer.SimulationInputBuffer;
import com.calmperson.core.spatialgrid.SpatialGrid;
import com.calmperson.core.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.render.graphics.TexturePool;
import com.calmperson.render.renderable.NDCMesh;
import com.calmperson.render.renderable.QuadMesh;
import com.calmperson.render.renderable.SimulationFrame;
import com.calmperson.render.renderer.simulation.SimulationRegionBuffer;
import com.calmperson.render.renderer.simulation.SimulationRegionLodManager;
import com.calmperson.render.renderer.simulation.SimulationRenderer;

import java.nio.ByteBuffer;
import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;


public class RenderManager {

    private final static String U_PROJ_TRANS = "u_projTrans";
    private final static String U_VIEW_PORT = "u_viewport";
    private final static String U_CELL_SIZE = "u_cellSize";
    private final static String U_LINE_THICKNESS = "u_lineThickness";
    private final static String U_CAMERA_ZOOM = "u_cameraZoom";
    private final static String U_CAMERA_OFFSET = "u_cameraOffset";
    private final static String U_LINE_COLOR = "u_lineColor";

    private final Matrix4 cameraProjection = new Matrix4();
    private final QuadMesh quadMesh = new QuadMesh();
    private final NDCMesh ndcMesh = new NDCMesh();
    private final SimulationFrame simulationFrame = new SimulationFrame();

    private final ObjectOpenHashSet<Simulation> renderedSimulations;
    private final ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationBoundsAABBTreeTripleBuffer;
    private final SimulationDataProvider simulationDataProvider;
    private final SimulationRenderer simulationRenderer;

    private int minChunkX;
    private int minChunkY;
    private int maxChunkY;
    private int maxChunkX;

    public RenderManager(
            ObjectOpenHashSet<Simulation> renderedSimulations,
            ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationBoundsAABBTreeTripleBuffer,
            SimulationDataProvider simulationDataProvider,
            ColorIndicesTextureBufferUpdater colorIndicesTextureBufferUpdater
    ) {
        this.simulationBoundsAABBTreeTripleBuffer = simulationBoundsAABBTreeTripleBuffer;
        this.simulationDataProvider = simulationDataProvider;
        this.renderedSimulations = renderedSimulations;

        TexturePool texturePool = new TexturePool();

        SimulationRegionBuffer simulationRegionBuffer = new SimulationRegionBuffer(colorIndicesTextureBufferUpdater);
        SimulationRegionLodManager simulationRegionLodManager = new SimulationRegionLodManager(texturePool);
        this.simulationRenderer = new SimulationRenderer(
                quadMesh, texturePool,
                simulationRegionBuffer,
                simulationRegionLodManager
        );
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
        shaderProgram.setUniformMatrix(RenderManager.U_PROJ_TRANS, cameraProjection);
    }

    public void renderSimulations(ShaderProgram shader, float cameraZoom, float lodStrictness) {
        simulationRenderer.bind(shader);

        AABBTree aabbTree = this.simulationBoundsAABBTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);
            if (rectangle instanceof SimulationBounds) {
                SimulationBounds bounds = (SimulationBounds) rectangle;
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationDataProvider.get(simId);
                if (simulation == null) continue;

                renderedSimulations.add(simulation);
                SpatialGrid activeBuffer = simulation.getSpatialGridTripleBuffer().getActiveBuffer();

                com.calmperson.core.cellstate.Color[] colors = simulation.getCellStateRegistry().getColors();
                ByteBuffer chunks = activeBuffer.getChunksBuffer();

                simulationRenderer.updateColors(colors);
                simulationRenderer.determineLod(cameraZoom, lodStrictness);

                int widthInChunks = bounds.getWidth();
                int heightInChunks = bounds.getHeight();

                int left   = Math.max(minChunkX - bounds.getLeftChunk(), 0);
                int right  = Math.min(maxChunkX - bounds.getLeftChunk(), widthInChunks - 1);
                int bottom = Math.max(minChunkY - bounds.getBottomChunk(), 0);
                int top    = Math.min(maxChunkY - bounds.getBottomChunk(), heightInChunks - 1);
                simulationRenderer.render(
                        shader,
                        bounds.getLeftChunk(), bounds.getBottomChunk(),
                        bottom, top, left, right, widthInChunks,
                        chunks
                );

                if (cameraZoom > 1f) continue;

                SimulationInputBuffer activeInputBuffer = simulation.getInputTripleBuffer().getActiveBuffer();
                simulationRenderer.renderInputBuffer(
                        shader,
                        activeInputBuffer,
                        bounds.getLeftChunk(), bounds.getBottomChunk(),
                        bottom, top, left, right
                );

            }

        }
    }

    public void renderSimulationsFrames(ShaderProgram shader, Color color, float thickness) {
        simulationFrame.bind(shader);
        shader.setUniformf("u_thickness", thickness);
        shader.setUniformf("u_color", color.r, color.g, color.b, color.a);

        AABBTree aabbTree = this.simulationBoundsAABBTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);
            if (rectangle instanceof SimulationBounds) {
                SimulationBounds bounds = (SimulationBounds) rectangle;
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationDataProvider.get(simId);
                if (simulation == null) continue;

                int offsetX = bounds.getLeftChunk() << CHUNK_SIZE_LOG2;
                int offsetY = bounds.getBottomChunk() << CHUNK_SIZE_LOG2;
                int width = bounds.getWidth() << CHUNK_SIZE_LOG2;
                int height = bounds.getHeight() << CHUNK_SIZE_LOG2;
                shader.setUniformf("u_offset", offsetX, offsetY);
                shader.setUniformf("u_size", width, height);
                simulationFrame.render(shader);
            }

        }

    }

    public void renderGrid(ShaderProgram shader, int cellSize, float lineThickness, float cameraX, float cameraY, float cameraZoom) {
        ndcMesh.bind(shader);
        shader.setUniformf(U_VIEW_PORT, (float) Gdx.graphics.getWidth(), (float) Gdx.graphics.getHeight());
        shader.setUniformf(U_CELL_SIZE, (float) cellSize);
        shader.setUniformf(U_LINE_THICKNESS, lineThickness);
        shader.setUniformf(U_CAMERA_ZOOM, cameraZoom);
        shader.setUniformf(U_CAMERA_OFFSET, cameraX, cameraY);
        shader.setUniformf(U_LINE_COLOR, Color.WHITE.r, Color.WHITE.g, Color.WHITE.b);
        ndcMesh.render(shader);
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
        simulationRenderer.dispose();
        simulationFrame.dispose();
        ndcMesh.dispose();
    }
}

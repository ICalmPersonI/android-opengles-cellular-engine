package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.domain.shape.Rectangle;
import com.calmperson.cellularengine.domain.scene.aabbtree.DynamicAABBTree;
import com.calmperson.cellularengine.domain.scene.aabbtree.AABBTree;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.simulation.SimulationDataProvider;
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.renderable.Arc;
import com.calmperson.cellularengine.presentation.renderable.Grid;
import com.calmperson.cellularengine.presentation.renderable.Line;
import com.calmperson.cellularengine.presentation.renderable.Renderable;
import com.calmperson.cellularengine.presentation.renderable.SimulationCache;
import com.calmperson.cellularengine.presentation.renderable.SimulationFrame;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class DirectRenderer extends Renderer {

    private final Short2ObjectOpenHashMap<SimulationCache> cache = new Short2ObjectOpenHashMap<>();

    private final SimulationFrame simulationFrame = new SimulationFrame();

    private final Grid grid = new Grid();
    private final Arc arc = new Arc();
    private final Line line = new Line();

    private final ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers;
    private final ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationConnectionAABBTreeTripleBuffer;

    public DirectRenderer(
            ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers,
            ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationBoundsAABBTreeTripleBuffer,
            ThreadSafeTripleBuffer<AABBTree, DynamicAABBTree> simulationConnectionAABBTreeTripleBuffer,
            SimulationDataProvider simulationDataProvider
    ) {
        super(simulationBoundsAABBTreeTripleBuffer, simulationDataProvider);
        this.currentSimulationBuffers = currentSimulationBuffers;
        this.simulationConnectionAABBTreeTripleBuffer = simulationConnectionAABBTreeTripleBuffer;
    }

    public void renderSimulationChunks(ShaderProgram shader, float cameraZoom) {
        shader.setUniformi("u_texture", 0);

        AABBTree aabbTree = this.simulationBoundsAABBTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);
            if (rectangle instanceof SimulationBounds) {
                SimulationBounds bounds = (SimulationBounds) rectangle;
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationDataProvider.get(simId);
                if (simulation == null) continue;

                int widthInChunks = bounds.getWidth();
                int heightInChunks = bounds.getHeight();

                SimulationCache simCache = cache.computeIfAbsent(simId, (k) -> new SimulationCache());
                simCache.prepareShader(shader, cameraZoom);

                currentSimulationBuffers.add(simulation.getSpatialGridTripleBuffer());
                SpatialGrid activeBuffer = simulation.getSpatialGridTripleBuffer().getActiveBuffer();

                int[] colors = simulation.getCellStateRegistry().getColors();

                byte[] chunks = activeBuffer.getChunks();

                for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
                    int normY = chunkY - bounds.getBottomChunk();
                    int normRow = normY * widthInChunks;
                    for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                        int normX = chunkX - bounds.getLeftChunk();
                        if (normX < 0 || normY < 0 || normX >= widthInChunks || normY >= heightInChunks) continue;
                        //if (!activeBuffer.isChunkDirty(normX, normY)) continue;

                        int chunkOffset = normRow + normX << FLAT_CHUNK_SIZE_LOG_2;
                        simCache.update(chunks, chunkOffset, colors);

                        shader.setUniformf("u_xOffset", (float) (chunkX << CHUNK_SIZE_LOG_2));
                        shader.setUniformf("u_yOffset", (float) (chunkY << CHUNK_SIZE_LOG_2));
                        simCache.render(shader);

                        //activeBuffer.markChunkClean(normX, normY);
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

    public void renderGrid(ShaderProgram gridShaderProgram, float cameraX, float cameraY, float zoom) {
        gridShaderProgram.setUniformf("cameraOffset", cameraX, cameraY);
        gridShaderProgram.setUniformf("cameraScale", zoom);

        gridShaderProgram.setUniformf("gridSizePx", 0.1f);
        gridShaderProgram.setUniformf("lineWidthPx", 0.01f);
        gridShaderProgram.setUniformf("lineColor", Color.WHITE.r, Color.WHITE.g, Color.WHITE.b);
        gridShaderProgram.setUniformf("bgColor", Color.BLUE.r, Color.BLUE.g, Color.BLUE.b);

        grid.render(gridShaderProgram);
    }

    @Override
    public void dispose() {
        cache.values().forEach(Renderable::dispose);
        simulationFrame.dispose();
        grid.dispose();
        arc.dispose();
        line.dispose();
    }

}

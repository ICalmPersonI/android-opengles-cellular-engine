package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.domain.quadtree.MutableQuadtree;
import com.calmperson.cellularengine.domain.quadtree.Quadtree;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.simulation.SimulationManager;
import com.calmperson.cellularengine.domain.simulation.bounds.MutableSimulationBounds;
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.renderables.ChunkGrid;
import com.calmperson.cellularengine.presentation.renderables.ShapeFrame;
import com.calmperson.cellularengine.presentation.renderables.SquareChunk;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public class DirectRenderer extends Renderer {

    private final SquareChunk squareChunk = new SquareChunk();
    private final ChunkGrid chunkGrid = new ChunkGrid();
    private final ShapeFrame shapeFrame = new ShapeFrame();

    public DirectRenderer(
            SimulationManager simulationManager,
            ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>> simulationBoundsTripleBuffer,
            ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers
    ) {
        super(simulationManager, simulationBoundsTripleBuffer, currentSimulationBuffers);
    }

    public void renderChunks(ShaderProgram shapeShaderProgram, Color frameColor, int frameThickness) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        Quadtree<SimulationBounds> quadtree = this.simulationBoundsTripleBuffer.getActiveBuffer();
        ObjectArrayList<ObjectArrayList<SimulationBounds>> layers  = quadtree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);
        for (short layerIndex = 0; layerIndex < layers.size(); layerIndex++) {
            List<SimulationBounds> layer = layers.get(layerIndex);
            if (layer == null || layer.isEmpty()) continue;

            for (int i = 0; i < layer.size(); i++) {
                SimulationBounds bounds = layer.get(i);
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationManager.get(simId);
                if (simulation == null) continue;

                currentSimulationBuffers.add(simulation.getSpatialGridTripleBuffer());

                for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                    for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
                        if (!bounds.contains(chunkX, chunkY)) continue;
                        int normX = chunkX - bounds.getLeftChunk();
                        int normY = chunkY - bounds.getBottomChunk();
                        byte[] chunk = simulation.getSpatialGridTripleBuffer().getActiveBuffer().getChunk(normX, normY);
                        if (chunk == null) continue;
                        squareChunk.update(chunkX, chunkY, CELL_SIZE, chunk);
                        squareChunk.render(shapeShaderProgram);
                    }
                }

                int width = bounds.getWidth() * CHUNK_SIZE;
                int height = bounds.getHeight() * CHUNK_SIZE;
                shapeFrame.update(
                        bounds.getLeftChunk(), bounds.getBottomChunk(), width, height,
                        CELL_SIZE, frameThickness, frameColor
                );
                shapeFrame.render(shapeShaderProgram);
            }
        }

    }


    public void renderGrid(ShaderProgram gridShaderProgram) {
        gridShaderProgram.bind();
        gridShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        gridShaderProgram.setUniformf("u_offset", CHUNK_SIZE * CELL_SIZE);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                gridShaderProgram.setUniformf("u_worldPos", x, y);
                chunkGrid.render(gridShaderProgram);
            }
        }
    }

    public void renderChunkBorders(ShaderProgram gridShaderProgram) {
        gridShaderProgram.bind();
        gridShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        gridShaderProgram.setUniformf("u_offset", CHUNK_SIZE * CELL_SIZE);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                gridShaderProgram.setUniformf("u_worldPos", x, y);
                chunkGrid.renderBorder(gridShaderProgram);
            }
        }
    }

    @Override
    public void dispose() {
        squareChunk.dispose();
        chunkGrid.dispose();
        shapeFrame.dispose();
    }
}

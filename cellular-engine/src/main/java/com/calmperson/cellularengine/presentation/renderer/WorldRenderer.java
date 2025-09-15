package com.calmperson.cellularengine.presentation.renderer;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.quadtree.MutableQuadtree;
import com.calmperson.cellularengine.domain.quadtree.Quadtree;
import com.calmperson.cellularengine.domain.simulation.SimulationManager;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.simulation.bounds.MutableSimulationBounds;
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.cache.ObjectCache;
import com.calmperson.cellularengine.presentation.chunk.MetaChunk;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;


public class WorldRenderer extends Renderer {

    private final SimulationManager simulationManager;
    private final ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers;
    private final Matrix4 cameraProjection;

    public WorldRenderer(
            ObjectOpenHashSet<SpatialGridTripleBuffer>  currentSimulationBuffers,
            ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>> simulationBoundsTripleBuffer,
            SimulationManager simulationManager
    ) {
        super(simulationBoundsTripleBuffer);
        this.currentSimulationBuffers = currentSimulationBuffers;
        this.simulationManager = simulationManager;
        this.cameraProjection = new Matrix4();
    }

    private ObjectArrayList<ObjectArrayList<SimulationBounds>> visibleSimulations;

    public void collectVisibleSimulations() {
        Quadtree<SimulationBounds> quadtree = this.simulationBoundsTripleBuffer.getActiveBuffer();
        visibleSimulations = quadtree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);
    }

    public void renderChunks(ShaderProgram shapeShaderProgram, Color frameColor, int frameThickness) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        for (short layerIndex = 0; layerIndex < visibleSimulations.size(); layerIndex++) {
            List<SimulationBounds> layer = visibleSimulations.get(layerIndex);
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

    public void updateCache(Color backgroundColor, ShaderProgram pointShaderProgram) {
        pointShaderProgram.bind();
        pointShaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFrameBufferProjection);

        for (short layerIndex = 0; layerIndex < visibleSimulations.size(); layerIndex++) {
            List<SimulationBounds> layer = visibleSimulations.get(layerIndex);
            if (layer == null || layer.isEmpty()) continue;

            for (int i = 0; i < layer.size(); i++) {
                SimulationBounds bounds = layer.get(i);
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationManager.get(simId);
                if (simulation == null) continue;

                currentSimulationBuffers.add(simulation.getSpatialGridTripleBuffer());

                int width = bounds.getWidth();
                int height = bounds.getHeight();
                ObjectCache objectCache = cache.getOrCreate(simId, width, height);
                objectCache.update(
                        simulation.getSpatialGridTripleBuffer().getActiveBuffer(),
                        pointChunk, pointShaderProgram,
                        backgroundColor
                );
            }

        }

    }

    public void renderCache(
            ShaderProgram metaChunkShaderProgram,
            ShaderProgram shapeShaderProgram, Color frameColor, int frameThickness
    ) {
        Quadtree<SimulationBounds> quadtree = this.simulationBoundsTripleBuffer.getActiveBuffer();
        for (int blockX = minChunkX; blockX <= maxChunkX; blockX += MetaChunk.WIDTH) {
            for (int blockY = minChunkY; blockY <= maxChunkY; blockY += MetaChunk.HEIGHT) {

                ObjectArrayList<ObjectArrayList<SimulationBounds>> layers = quadtree.get(
                        blockX, blockY,
                        blockX + MetaChunk.WIDTH, blockY + MetaChunk.HEIGHT
                );

                for (short layerIndex = 0; layerIndex < layers.size(); layerIndex++) {
                    metaChunkShaderProgram.bind();
                    metaChunkShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

                    List<SimulationBounds> layer = layers.get(layerIndex);
                    if (layer == null || layer.isEmpty()) continue;

                    for (int i = 0; i < layer.size(); i++) {
                        SimulationBounds bounds = layer.get(i);
                        short simId = bounds.getSimulationId();
                        Simulation simulation = simulationManager.get(simId);
                        if (simulation == null) continue;

                        currentSimulationBuffers.add(simulation.getSpatialGridTripleBuffer());

                        int index = 0;
                        for (int dx = 0; dx < MetaChunk.WIDTH; dx++) {
                            for (int dy = 0; dy < MetaChunk.HEIGHT; dy++) {
                                int chunkX = blockX + dx;
                                int chunkY = blockY + dy;
                                if (chunkX > maxChunkX || chunkY > maxChunkY) {
                                    metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                                    continue;
                                }

                                int normX = chunkX - bounds.getLeftChunk();
                                int normY = chunkY - bounds.getBottomChunk();
                                ObjectCache objectCache = cache.get(simId);
                                if (objectCache == null) {
                                    metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                                } else {
                                    FrameBuffer fb = objectCache.get(normX, normY);
                                    if (fb != null) {
                                        metaChunk.bindTexture(metaChunkShaderProgram, fb.getColorBufferTexture(), index++);
                                    } else {
                                        metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                                    }
                                }
                            }
                        }

                        //Fill empty chunks
                        while (index < MetaChunk.HEIGHT * MetaChunk.WIDTH) {
                            metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                        }

                        metaChunk.update(blockX, blockY);
                        metaChunk.render(metaChunkShaderProgram);


                        shapeShaderProgram.bind();
                        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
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
        }

        metaChunk.clearBinds();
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

    public void setCameraProjection(Matrix4 cameraProjection) {
        this.cameraProjection.set(cameraProjection);
    }

}


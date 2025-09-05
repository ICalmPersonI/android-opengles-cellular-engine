package com.calmperson.cellularengine.presentation.renderer;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.simulation.SimulationManager;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.simulation.bounds.MutableSimulationBoundsLookup;
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBoundsLookup;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.chunk.MetaChunk;

import it.unimi.dsi.fastutil.shorts.ShortOpenHashSet;


public class WorldRenderer extends Renderer {

    private final SimulationManager simulationManager;
    private final Matrix4 cameraProjection;

    public WorldRenderer(
            ThreadSafeTripleBuffer<SimulationBoundsLookup, MutableSimulationBoundsLookup> simulationBoundsTripleBuffer,
            SimulationFrameBufferCache simulationFrameBufferCache,
            SimulationManager simulationManager
    ) {
        super(simulationBoundsTripleBuffer, simulationFrameBufferCache);
        this.simulationManager = simulationManager;
        this.cameraProjection = new Matrix4();
    }

    private final ShortOpenHashSet renderedSimulationFramesIds = new ShortOpenHashSet();
    public void renderSimulationsFrames(ShaderProgram shapeShaderProgram, Color color, int frameThickness) {
        renderedSimulationFramesIds.clear();

        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        SimulationBoundsLookup lookup = this.simulationBoundsTripleBuffer.getActiveBuffer();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                long key = pack(x, y);
                SimulationBounds bounds = lookup.getBounds(key);
                if (bounds == null) continue;
                Simulation simulation = simulationManager.get(bounds.getSimulationId());
                if (simulation == null) continue;

                short simId = simulation.getId();
                if (renderedSimulationFramesIds.contains(simId)) continue;

                int width = simulation.getGridWidth() * CHUNK_SIZE;
                int height = simulation.getGridHeight() * CHUNK_SIZE;
                shapeFrame.update(
                        bounds.getStartChunk(), bounds.getBottomChunk(), width, height,
                        CELL_SIZE, frameThickness, color
                );
                shapeFrame.render(shapeShaderProgram);

                renderedSimulationFramesIds.add(simulation.getId());
            }
        }
    }

    public void renderChunk(ShaderProgram shapeShaderProgram) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        SimulationBoundsLookup lookup = this.simulationBoundsTripleBuffer.getActiveBuffer();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                long key = pack(x, y);
                SimulationBounds bounds = lookup.getBounds(key);
                if (bounds == null) continue;
                Simulation simulation = simulationManager.get(bounds.getSimulationId());
                if (simulation == null) continue;

                short simId = simulation.getId();
                int localX = x - bounds.getCenterChunkX();
                int localY = y - bounds.getCenterChunkY();
                byte[] state = simulation.getSpatialGridDoubleBuffer().getActiveBuffer().getChunk(localX, localY);
                squareChunk.update(x, y, CELL_SIZE, state);
                squareChunk.render(shapeShaderProgram);
            }
        }
    }

    public void updateCache(Color backgroundColor, ShaderProgram pointShaderProgram) {
        pointShaderProgram.bind();
        pointShaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFrameBufferProjection);

        SimulationBoundsLookup lookup = this.simulationBoundsTripleBuffer.getActiveBuffer();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                long key = pack(x, y);
                SimulationBounds bounds = lookup.getBounds(key);
                if (bounds == null) continue;

                short simId = bounds.getSimulationId();
                Simulation simulation = simulationManager.get(simId);
                if (simulation == null) continue;

                int localX = x - bounds.getCenterChunkX();
                int localY = y - bounds.getCenterChunkY();

                FrameBuffer fb = simulationFrameBufferCache.getOrCreateFrameBuffer(simId, localX, localY, bounds);
                SpatialGrid grid = simulation.getSpatialGridDoubleBuffer().getActiveBuffer();
                byte[] chunk = grid.getChunk(localX, localY);
                if (grid.isChunkDirty(localX, localY)) {
                    grid.markChunkClean(localX, localY);

                    fb.begin();
                    Gdx.gl.glClearColor(backgroundColor.r, backgroundColor.g, backgroundColor.b, 1f);
                    Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
                    pointChunk.update(chunk);
                    pointChunk.render(pointShaderProgram);
                    fb.end();

                }


            }
        }


    }

    public void renderCache(ShaderProgram metaChunkShaderProgram) {
        metaChunkShaderProgram.bind();
        metaChunkShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        SimulationBoundsLookup lookup = this.simulationBoundsTripleBuffer.getActiveBuffer();
        for (int blockX = minChunkX; blockX <= maxChunkX; blockX += MetaChunk.WIDTH) {
            for (int blockY = minChunkY; blockY <= maxChunkY; blockY += MetaChunk.HEIGHT) {

                int index = 0;
                for (int dx = 0; dx < MetaChunk.WIDTH; dx++) {
                    for (int dy = 0; dy < MetaChunk.HEIGHT; dy++) {
                        int chunkX = blockX + dx;
                        int chunkY = blockY + dy;

                        long key = pack(chunkX, chunkY);
                        SimulationBounds bounds = lookup.getBounds(key);
                        if (chunkX > maxChunkX || chunkY > maxChunkY || bounds == null) {
                            metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                            continue;
                        }

                        short simId = bounds.getSimulationId();
                        int localX = chunkX - bounds.getCenterChunkX();
                        int localY = chunkY - bounds.getCenterChunkY();

                        FrameBuffer fb = simulationFrameBufferCache.getFrameBufferOrNull(simId, localX, localY, bounds);
                        if (fb != null) {
                            metaChunk.bindTexture(metaChunkShaderProgram, fb.getColorBufferTexture(), index++);
                        } else {
                            metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                        }
                    }
                }

                //Fill empty chunks
                for (int i = index; i < MetaChunk.HEIGHT * MetaChunk.WIDTH; i++) {
                    metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, i);
                }

                metaChunk.update(blockX, blockY);
                metaChunk.render(metaChunkShaderProgram);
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


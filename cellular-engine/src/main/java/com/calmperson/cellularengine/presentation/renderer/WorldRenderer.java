package com.calmperson.cellularengine.presentation.renderer;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.simulation.SimulationRepository;
import com.calmperson.cellularengine.domain.simulation.lookuptable.MutableSimulationLookupTable;
import com.calmperson.cellularengine.domain.simulation.model.SimulationBounds;
import com.calmperson.cellularengine.domain.simulation.lookuptable.SimulationLookupTable;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.chunk.MetaChunk;

import it.unimi.dsi.fastutil.shorts.ShortLinkedOpenHashSet;


public class WorldRenderer extends Renderer {

    private final SimulationRepository simRepository;
    private final Matrix4 cameraProjection;

    public WorldRenderer(
            ThreadSafeTripleBuffer<SimulationLookupTable, MutableSimulationLookupTable> simulationLookupTable,
            SimulationFrameBufferCache simulationFrameBufferCache,
            SimulationRepository simRepository
    ) {
        super(simulationLookupTable, simulationFrameBufferCache);
        this.simRepository = simRepository;
        this.cameraProjection = new Matrix4();
    }

    private final ShortLinkedOpenHashSet renderedSimulationFrames = new ShortLinkedOpenHashSet();

    public void renderShapeFrame(ShaderProgram shapeShaderProgram, Color color, int frameThickness) {
        renderedSimulationFrames.clear();

        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        SimulationLookupTable lookupTable = simulationLookupTable.getActiveBuffer();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                SimulationBounds simulationBounds = lookupTable.getByChunk(x, y);
                if (simulationBounds == null) continue;

                short simId = simulationBounds.getSimulationId();
                Simulation simulation = simRepository.get(simId);
                if (simulation == null) continue;

                if (renderedSimulationFrames.contains(simulation.getId())) continue;

                int width = simulation.getGridWidth() * CHUNK_SIZE;
                int height = simulation.getGridHeight() * CHUNK_SIZE;
                shapeFrame.update(
                        simulationBounds.getStartChunk(),simulationBounds.getTopChunk(), width, height,
                        CELL_SIZE, frameThickness, color
                );
                shapeFrame.render(shapeShaderProgram);

                renderedSimulationFrames.add(simulation.getId());
            }
        }
    }

    public void renderChunk(ShaderProgram shapeShaderProgram) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        SimulationLookupTable lookupTable = simulationLookupTable.getActiveBuffer();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                SimulationBounds simulationBounds = lookupTable.getByChunk(x, y);
                if (simulationBounds == null) continue;

                short simId = simulationBounds.getSimulationId();
                Simulation simulation = simRepository.get(simId);
                if (simulation == null) continue;

                int dx = x - simulationBounds.getStartChunk() - simulation.getGridWidth() / 2;
                int dy = y - simulationBounds.getTopChunk() - simulation.getGridHeight() / 2;
                byte[] state = simulation.getSpatialGridDoubleBuffer().getActiveBuffer().getChunk(dx, dy);
                squareChunk.update(x, y, CELL_SIZE, state);
                squareChunk.render(shapeShaderProgram);
            }
        }
    }

    public void updateCache(Color backgroundColor, ShaderProgram pointShaderProgram) {
        pointShaderProgram.bind();
        pointShaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFrameBufferProjection);

        SimulationLookupTable lookupTable = simulationLookupTable.getActiveBuffer();
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                SimulationBounds simulationBounds = lookupTable.getByChunk(x, y);
                if (simulationBounds == null) continue;

                short simId = simulationBounds.getSimulationId();
                Simulation simulation = simRepository.get(simId);
                if (simulation == null) continue;

                int simWidth = simulation.getGridWidth();
                int simHeight = simulation.getGridHeight();
                int dx = x - simulationBounds.getStartChunk() - simWidth / 2;
                int dy = y - simulationBounds.getTopChunk() - simHeight / 2;

                FrameBuffer fb = simulationFrameBufferCache.getOrCreateFrameBuffer(simId, dx, dy, simWidth, simHeight);
                SpatialGrid grid = simulation.getSpatialGridDoubleBuffer().getActiveBuffer();
                byte[] chunk = grid.getChunk(dx, dy);
                if (grid.isChunkDirty(dx, dy)) {
                    grid.markChunkClean(dx, dy);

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

        SimulationLookupTable lookupTable = simulationLookupTable.getActiveBuffer();
        for (int blockX = minChunkX; blockX <= maxChunkX; blockX += MetaChunk.WIDTH) {
            for (int blockY = minChunkY; blockY <= maxChunkY; blockY += MetaChunk.HEIGHT) {

                int index = 0;
                for (int dx = 0; dx < MetaChunk.WIDTH; dx++) {
                    for (int dy = 0; dy < MetaChunk.HEIGHT; dy++) {
                        int chunkX = blockX + dx;
                        int chunkY = blockY + dy;

                        SimulationBounds simulationBounds = lookupTable.getByChunk(chunkX, chunkY);
                        if (chunkX > maxChunkX || chunkY > maxChunkY || simulationBounds == null) {
                            metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                            continue;
                        }

                        short simId = simulationBounds.getSimulationId();
                        Simulation simulation = simRepository.get(simId);
                        if (simulation == null) continue;

                        int simWidth = simulation.getGridWidth();
                        int simHeight = simulation.getGridHeight();
                        int chunkDX = chunkX - simulationBounds.getStartChunk() - simWidth / 2;
                        int chunkDY = chunkY - simulationBounds.getTopChunk() - simHeight / 2;

                        FrameBuffer fb = simulationFrameBufferCache.getFrameBufferOrNull(simId, chunkDX, chunkDY, simWidth, simHeight);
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


package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.quadtree.MutableQuadtree;
import com.calmperson.cellularengine.domain.quadtree.Quadtree;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.simulation.SimulationManager;
import com.calmperson.cellularengine.domain.simulation.bounds.MutableSimulationBounds;
import com.calmperson.cellularengine.domain.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.cache.ObjectCache;
import com.calmperson.cellularengine.presentation.cache.RenderCache;
import com.calmperson.cellularengine.presentation.renderables.MetaChunk;
import com.calmperson.cellularengine.presentation.renderables.PointChunk;
import com.calmperson.cellularengine.presentation.renderables.SimulationFrame;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public class CachedRenderer extends Renderer {

    protected final Matrix4 chunkFrameBufferProjection = new Matrix4().setToOrtho2D(0, 0, CHUNK_SIZE, CHUNK_SIZE);

    protected final MetaChunk metaChunk = new MetaChunk();
    protected final PointChunk pointChunk = new PointChunk();
    private final SimulationFrame simulationFrame = new SimulationFrame();

    protected final RenderCache cache = new RenderCache();

    protected final Texture blankTexture;

    public CachedRenderer(
            SimulationManager simulationManager,
            ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>> simulationBoundsTripleBuffer,
            ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers
    ) {
        super(simulationManager, simulationBoundsTripleBuffer, currentSimulationBuffers);

        Pixmap blankPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        blankPixmap.setColor(0, 0, 0, 0);
        blankPixmap.fill();
        blankTexture = new Texture(blankPixmap);
    }

    public void updateCache(Color backgroundColor, ShaderProgram pointShaderProgram) {
        pointShaderProgram.bind();
        pointShaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFrameBufferProjection);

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
                        simulationFrame.update(
                                bounds.getLeftChunk(), bounds.getBottomChunk(), width, height,
                                CELL_SIZE, frameThickness, frameColor
                        );
                        simulationFrame.render(shapeShaderProgram);
                    }
                }
            }
        }

        metaChunk.clearBinds();
    }

    @Override
    public void dispose() {
        super.dispose();
        cache.dispose();
        pointChunk.dispose();
        metaChunk.dispose();
        blankTexture.dispose();
        simulationFrame.dispose();
    }

}

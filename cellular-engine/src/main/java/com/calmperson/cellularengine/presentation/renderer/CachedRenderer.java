package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.quadtree.Rectangle;
import com.calmperson.cellularengine.domain.scene.dynamicaabbtree.DynamicAABBTree;
import com.calmperson.cellularengine.domain.scene.dynamicaabbtree.StaticAABBTree;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.simulation.SimulationDataProvider;
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.cache.CachedObject;
import com.calmperson.cellularengine.presentation.cache.ObjectCache;
import com.calmperson.cellularengine.presentation.renderables.MetaChunk;
import com.calmperson.cellularengine.presentation.renderables.PointChunk;
import com.calmperson.cellularengine.presentation.renderables.SimulationFrame;


import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public class CachedRenderer extends Renderer {

    private final Matrix4 chunkFrameBufferProjection = new Matrix4().setToOrtho2D(0, 0, CHUNK_SIZE, CHUNK_SIZE);

    private final MetaChunk metaChunk = new MetaChunk();
    private final PointChunk pointChunk = new PointChunk();
    private final SimulationFrame simulationFrame = new SimulationFrame();

    private final ObjectCache objectCache = new ObjectCache();

    private final Texture blankTexture;
    private final ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers;


    public CachedRenderer(
            ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers,
            ThreadSafeTripleBuffer<StaticAABBTree, DynamicAABBTree> aabbTreeTripleBuffer,
            SimulationDataProvider simulationDataProvider
    ) {
        super(aabbTreeTripleBuffer, simulationDataProvider);

        this.currentSimulationBuffers = currentSimulationBuffers;

        Pixmap blankPixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        blankPixmap.setColor(0, 0, 0, 0);
        blankPixmap.fill();
        blankTexture = new Texture(blankPixmap);
    }

    public void updateCache(ShaderProgram pointShaderProgram, Color backgroundColor) {

        StaticAABBTree aabbTree = this.aabbTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree .get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        pointShaderProgram.bind();
        pointShaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFrameBufferProjection);
        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);

            if (rectangle instanceof SimulationBounds) {

                SimulationBounds bounds = (SimulationBounds) rectangle;
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationDataProvider.get(simId);
                if (simulation == null) continue;

                currentSimulationBuffers.add(simulation.getSpatialGridTripleBuffer());

                int width = bounds.getWidth();
                int height = bounds.getHeight();
                CachedObject cachedObject = objectCache.getOrCreate(simId, width, height);
                cachedObject.update(
                        simulation.getSpatialGridTripleBuffer().getActiveBuffer(),
                        pointChunk, pointShaderProgram,
                        backgroundColor
                );
            }

        }

    }

    public void renderCache(ShaderProgram metaChunkShaderProgram) {
        metaChunkShaderProgram.bind();
        metaChunkShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        StaticAABBTree aabbTree = this.aabbTreeTripleBuffer.getActiveBuffer();

        for (int blockX = minChunkX; blockX <= maxChunkX; blockX += MetaChunk.WIDTH) {
            for (int blockY = minChunkY; blockY <= maxChunkY; blockY += MetaChunk.HEIGHT) {

                List<Rectangle> area = aabbTree.get(
                        blockX, blockY,
                        blockX + MetaChunk.WIDTH, blockY + MetaChunk.HEIGHT
                );

                for (int i = 0; i < area.size(); i++) {
                    Rectangle rectangle = area.get(i);
                    int index = 0;
                    for (int dx = 0; dx < MetaChunk.WIDTH; dx++) {
                        for (int dy = 0; dy < MetaChunk.HEIGHT; dy++) {
                            int chunkX = blockX + dx;
                            int chunkY = blockY + dy;
                            if (chunkX > maxChunkX || chunkY > maxChunkY || rectangle == null) {
                                metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                                continue;
                            }

                            FrameBuffer frameBuffer = null;
                            if (rectangle instanceof SimulationBounds) {
                                SimulationBounds bounds = (SimulationBounds) rectangle;
                                int normX = chunkX - bounds.getLeftChunk();
                                int normY = chunkY - bounds.getBottomChunk();
                                CachedObject cache = objectCache.get(bounds.getSimulationId());
                                if (cache != null) {
                                    frameBuffer = cache.get(normX, normY);
                                }
                            }

                            if (frameBuffer != null) {
                                metaChunk.bindTexture(metaChunkShaderProgram, frameBuffer.getColorBufferTexture(), index++);
                            } else {
                                metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                            }
                        }
                    }

                    //Fill empty chunks
                    while (index < MetaChunk.HEIGHT * MetaChunk.WIDTH) {
                        metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                    }

                    metaChunk.update(blockX, blockY);
                    metaChunk.render(metaChunkShaderProgram);

                    metaChunk.clearBinds();

                }
            }
        }
    }


    @Override
    public void dispose() {
        objectCache.dispose();
        pointChunk.dispose();
        metaChunk.dispose();
        blankTexture.dispose();
        simulationFrame.dispose();
    }

}

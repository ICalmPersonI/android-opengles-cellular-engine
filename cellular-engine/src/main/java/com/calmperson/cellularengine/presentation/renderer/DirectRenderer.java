package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.domain.quadtree.Rectangle;
import com.calmperson.cellularengine.domain.scene.dynamicaabbtree.DynamicAABBTree;
import com.calmperson.cellularengine.domain.scene.dynamicaabbtree.StaticAABBTree;
import com.calmperson.cellularengine.domain.scene.simulation.connection.SimulationConnectionSegment;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.domain.simulation.SimulationDataProvider;
import com.calmperson.cellularengine.domain.scene.simulation.bounds.SimulationBounds;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGridTripleBuffer;
import com.calmperson.cellularengine.domain.triplebuffer.ThreadSafeTripleBuffer;
import com.calmperson.cellularengine.presentation.renderables.Arc;
import com.calmperson.cellularengine.presentation.renderables.Grid;
import com.calmperson.cellularengine.presentation.renderables.Line;
import com.calmperson.cellularengine.presentation.renderables.SimulationChunk;
import com.calmperson.cellularengine.presentation.renderables.SimulationFrame;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public class DirectRenderer extends Renderer {

    private final SimulationChunk simulationChunk = new SimulationChunk();
    private final Grid grid = new Grid();

    protected final SimulationFrame simulationFrame = new SimulationFrame();
    protected final Arc arc = new Arc();
    protected final Line line = new Line();

    private final ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers;

    public DirectRenderer(
            ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers,
            ThreadSafeTripleBuffer<StaticAABBTree, DynamicAABBTree> aabbTreeTripleBuffer,
            SimulationDataProvider simulationDataProvider
    ) {
        super(aabbTreeTripleBuffer, simulationDataProvider);
        this.currentSimulationBuffers = currentSimulationBuffers;
    }

    public void renderSimulations(ShaderProgram shapeShaderProgram, Color frameColor, int frameThickness) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        StaticAABBTree aabbTree = this.aabbTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);
            if (rectangle instanceof SimulationBounds) {
                SimulationBounds bounds = (SimulationBounds) rectangle;
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationDataProvider.get(simId);
                if (simulation == null) continue;

                currentSimulationBuffers.add(simulation.getSpatialGridTripleBuffer());

                for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                    for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
                        if (!bounds.contains(chunkX, chunkY)) continue;
                        int normX = chunkX - bounds.getLeftChunk();
                        int normY = chunkY - bounds.getBottomChunk();
                        byte[] chunk = simulation.getSpatialGridTripleBuffer().getActiveBuffer().getChunk(normX, normY);
                        if (chunk == null) continue;
                        simulationChunk.update(chunkX, chunkY, CELL_SIZE, chunk);
                        simulationChunk.render(shapeShaderProgram);
                    }
                }

            }

        }

    }

    public void renderSimulationFrames(ShaderProgram shapeShaderProgram, Color color, int thickness) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        StaticAABBTree aabbTree = this.aabbTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);
            if (rectangle instanceof SimulationBounds) {
                SimulationBounds bounds = (SimulationBounds) rectangle;
                short simId = bounds.getSimulationId();
                Simulation simulation = simulationDataProvider.get(simId);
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

    public void renderSimulationConnectionSegments(
            ShaderProgram shapeShaderProgram, Color color, int thickness
    ) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        StaticAABBTree aabbTree = this.aabbTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Rectangle rectangle = area.get(i);
            if (rectangle instanceof SimulationConnectionSegment) {
                SimulationConnectionSegment segment = (SimulationConnectionSegment) rectangle;

                SimulationConnectionSegment.SegmentType segmentType = segment.getSegmentType();
                if (segmentType == SimulationConnectionSegment.SegmentType.LINE_HORIZONTAL || segmentType == SimulationConnectionSegment.SegmentType.LINE_VERTICAL) {
                    line.update(
                            segment.getX(), segment.getY(), CELL_SIZE,
                            segmentType == SimulationConnectionSegment.SegmentType.LINE_HORIZONTAL,
                            thickness, color
                    );
                    line.render(shapeShaderProgram);
                } else {
                    Arc.Center center;
                    switch (segmentType) {
                        case ARC_TOP_LEFT:
                            center = Arc.Center.TOP_LEFT;
                            break;
                        case ARC_TOP_RIGHT:
                            center = Arc.Center.TOP_RIGHT;
                            break;
                        case ARC_BOTTOM_LEFT:
                            center = Arc.Center.BOTTOM_LEFT;
                            break;
                        default:
                            center = Arc.Center.BOTTOM_RIGHT;
                            break;
                    }
                    arc.update(segment.getX(), segment.getY(), CELL_SIZE, center, thickness, color);
                    arc.render(shapeShaderProgram);
                }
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
                grid.render(gridShaderProgram);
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
                grid.renderBorder(gridShaderProgram);
            }
        }
    }

    @Override
    public void dispose() {
        simulationFrame.dispose();
        arc.dispose();
        line.dispose();

        simulationChunk.dispose();
        grid.dispose();
        simulationFrame.dispose();
    }

}

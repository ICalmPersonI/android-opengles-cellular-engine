package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.domain.shape.polyline.Polyline;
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
import com.calmperson.cellularengine.presentation.renderable.SimulationChunk;
import com.calmperson.cellularengine.presentation.renderable.SimulationFrame;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;

public class DirectRenderer extends Renderer {

    private final SimulationChunk simulationChunk = new SimulationChunk();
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

    public void renderSimulations(ShaderProgram shapeShaderProgram) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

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

                for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                    for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
                        int normX = chunkX - bounds.getLeftChunk();
                        int normY = chunkY - bounds.getBottomChunk();
                        byte[] chunk = activeBuffer.getChunk(normX, normY);
                        if (chunk == null) continue;
                        simulationChunk.update(chunkX, chunkY, CELL_SIZE, chunk, activeBuffer.getDeadCellState(), simulation.getCellStateRegistry());
                        simulationChunk.render(shapeShaderProgram);
                    }
                }

            }

        }

    }

    public void renderSimulationFrames(ShaderProgram shapeShaderProgram, Color color, int thickness) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        AABBTree aabbTree = this.simulationBoundsAABBTreeTripleBuffer.getActiveBuffer();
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

    public void renderSimulationConnections(
            ShaderProgram shapeShaderProgram, Color color, int thickness
    ) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);

        AABBTree aabbTree = simulationConnectionAABBTreeTripleBuffer.getActiveBuffer();
        List<Rectangle> area = aabbTree.get(minChunkX, minChunkY, maxChunkX, maxChunkY);

        for (int i = 0; i < area.size(); i++) {
            Polyline connection = (Polyline) area.get(i);

            ObjectArrayList<Polyline.Segment> segments = connection.getSegments();
            int size = segments.size();
            for (int j = 0; j < size; j++) {
                Polyline.Segment segment = segments.get(j);
                Polyline.Segment.SegmentType segmentType = segment.getType();
                if (segmentType == Polyline.Segment.SegmentType.LINE_HORIZONTAL || segmentType == Polyline.Segment.SegmentType.LINE_VERTICAL) {
                    line.update(
                            segment.getStartX(), segment.getStartY(), segment.getEndX(), segment.getEndY(),
                            CELL_SIZE, segmentType == Polyline.Segment.SegmentType.LINE_HORIZONTAL,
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
                    arc.update(
                            segment.getStartX(), segment.getStartY(),
                            CELL_SIZE, center, thickness, color
                    );
                    arc.render(shapeShaderProgram);
                }
            }
        }

    }

    public void renderGrid(ShaderProgram gridShaderProgram) {
        gridShaderProgram.bind();
        gridShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        int offset = CHUNK_SIZE * CELL_SIZE;
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                int worldPosX = x * offset;
                int worldPosY = y * offset;
                gridShaderProgram.setUniformf("u_worldPos", worldPosX, worldPosY);
                grid.render(gridShaderProgram);
            }
        }
    }

    public void renderChunkBorders(ShaderProgram gridShaderProgram) {
        gridShaderProgram.bind();
        gridShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        int offset = CHUNK_SIZE * CELL_SIZE;
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                int worldPosX = x * offset;
                int worldPosY = y * offset;
                gridShaderProgram.setUniformf("u_worldPos", worldPosX, worldPosY);
                grid.renderBorder(gridShaderProgram);
            }
        }
    }

    @Override
    public void dispose() {
        simulationChunk.dispose();
        simulationFrame.dispose();
        grid.dispose();
        arc.dispose();
        line.dispose();
    }

}

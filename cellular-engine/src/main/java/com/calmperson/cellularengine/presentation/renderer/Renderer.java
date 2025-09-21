package com.calmperson.cellularengine.presentation.renderer;

import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getX;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.getY;
import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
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
import com.calmperson.cellularengine.presentation.renderables.Arc;
import com.calmperson.cellularengine.presentation.renderables.Line;
import com.calmperson.cellularengine.presentation.renderables.SimulationFrame;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;


public abstract class Renderer {

    protected final static String U_PROJ_TRANS = "u_projTrans";
    protected final Matrix4 cameraProjection = new Matrix4();

    protected final SimulationFrame simulationFrame = new SimulationFrame();
    protected final Arc arc = new Arc();
    protected final Line line = new Line();
    private final PathFinder pathFinder = new PathFinder();

    protected final SimulationManager simulationManager;
    protected final ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>> simulationBoundsTripleBuffer;
    protected final ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers;

    protected int minChunkX;
    protected int minChunkY;
    protected int maxChunkY;
    protected int maxChunkX;

    protected Renderer(
            SimulationManager simulationManager,
            ThreadSafeTripleBuffer<Quadtree<SimulationBounds>, MutableQuadtree<MutableSimulationBounds>> simulationBoundsTripleBuffer,
            ObjectOpenHashSet<SpatialGridTripleBuffer> currentSimulationBuffers
    ) {
        this.simulationManager = simulationManager;
        this.simulationBoundsTripleBuffer = simulationBoundsTripleBuffer;
        this.currentSimulationBuffers = currentSimulationBuffers;
    }

    public void calculateVisibleBounds(float cameraX, float cameraY, float zoom) {
        float haftWidth = getHalfWidth(zoom);
        float halfHeight = getHalfHeight(zoom);
        minChunkX = minChunkX(cameraX, haftWidth);
        maxChunkX = maxChunkX(cameraX, haftWidth);
        minChunkY = minChunkY(cameraY, halfHeight);
        maxChunkY = maxChunkY(cameraY, halfHeight);
    }

    protected void renderSimulationFrame(ShaderProgram shapeShaderProgram, SimulationBounds bounds, Color color, int thickness) {
        int width = bounds.getWidth() * CHUNK_SIZE;
        int height = bounds.getHeight() * CHUNK_SIZE;
        simulationFrame.update(
                bounds.getLeftChunk(), bounds.getBottomChunk(), width, height,
                CELL_SIZE, thickness, color
        );
        simulationFrame.render(shapeShaderProgram);
    }

    public void setCameraProjection(Matrix4 cameraProjection) {
        this.cameraProjection.set(cameraProjection);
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
        return (int) Math.floor(camLeft / CHUNK_SIZE);
    }

    private int maxChunkX(float cameraX, float halfWidth) {
        float camRight = (cameraX + halfWidth) / CELL_SIZE;
        return (int) Math.floor(camRight / CHUNK_SIZE);
    }

    private int minChunkY(float cameraY, float halfHeight) {
        float camBottom = (cameraY - halfHeight) / CELL_SIZE;
        return (int) Math.floor(camBottom / CHUNK_SIZE);
    }

    private int maxChunkY(float cameraY, float halfHeight) {
        float camTop = (cameraY + halfHeight) / CELL_SIZE;
        return (int) Math.floor(camTop / CHUNK_SIZE);
    }

    protected void renderConnections(
            ShaderProgram shaderProgram, Simulation simulation, SimulationBounds bounds,
            Color color, int thickness
    ) {
        SimulationBounds left = simulationManager.getBounds(simulation.getLeftSocketConnectedSimulationId());
        SimulationBounds top = simulationManager.getBounds(simulation.getTopSocketConnectedSimulationId());
        SimulationBounds right = simulationManager.getBounds(simulation.getRightSocketConnectedSimulationId());
        SimulationBounds bottom = simulationManager.getBounds( simulation.getBottomSocketConnectedSimulationId());

        if (left == null) return;


        pathFinder.find(
                bounds.getLeftChunk() - 1, bounds.getCenterChunkY(),
                left.getTopChunk() + 1, left.getCenterChunkX()
        );

        PathFinder.Direction currentDirection;
        PathFinder.Direction newDirection;

        for (int i = 1; i < pathFinder.path.size() - 1; i++) {
            int prevX = getX(pathFinder.path.getLong(i - 1));
            int prevY = getY(pathFinder.path.getLong(i - 1));
            int currX = getX(pathFinder.path.getLong(i));
            int currY = getY(pathFinder.path.getLong(i));
            int nextX = getX(pathFinder.path.getLong(i + 1));
            int nextY = getY(pathFinder.path.getLong(i + 1));

            currentDirection = pathFinder.determineCurrentDirection(prevX, prevY, currX, currY);
            newDirection = pathFinder.determineNewDirection(currX, currY, nextX, nextY);

            PathFinder.SegmentType segment = pathFinder.lookup[currentDirection.ordinal()][newDirection.ordinal()];

            if (segment == PathFinder.SegmentType.LINE_HORIZONTAL || segment == PathFinder.SegmentType.LINE_VERTICAL) {
                line.update(
                        currX, currY, CELL_SIZE,
                        segment == PathFinder.SegmentType.LINE_HORIZONTAL,
                        thickness, color
                );
                line.render(shaderProgram);
            } else {
                Arc.Center center;
                switch (segment) {
                    case ARC_TOP_LEFT: center = Arc.Center.TOP_LEFT; break;
                    case ARC_TOP_RIGHT: center = Arc.Center.TOP_RIGHT; break;
                    case ARC_BOTTOM_LEFT: center = Arc.Center.BOTTOM_LEFT; break;
                    default: center = Arc.Center.BOTTOM_RIGHT; break;
                }
                arc.update(currX, currY, CELL_SIZE, center, thickness, color);
                arc.render(shaderProgram);
            }

        }
    }

    private static class PathFinder {

        enum Direction {
            UP, DOWN, LEFT, RIGHT
        }

        enum SegmentType {
            LINE_HORIZONTAL,
            LINE_VERTICAL,
            ARC_TOP_LEFT,
            ARC_TOP_RIGHT,
            ARC_BOTTOM_LEFT,
            ARC_BOTTOM_RIGHT
        }

        private final SegmentType[][] lookup = new SegmentType[4][4];

        PathFinder() {
            //          curr                        new
            lookup[Direction.UP.ordinal()][Direction.UP.ordinal()] = SegmentType.LINE_VERTICAL;
            lookup[Direction.DOWN.ordinal()][Direction.DOWN.ordinal()] = SegmentType.LINE_VERTICAL;
            lookup[Direction.LEFT.ordinal()][Direction.LEFT.ordinal()] = SegmentType.LINE_HORIZONTAL;
            lookup[Direction.RIGHT.ordinal()][Direction.RIGHT.ordinal()] = SegmentType.LINE_HORIZONTAL;

            lookup[Direction.UP.ordinal()][Direction.LEFT.ordinal()] = SegmentType.ARC_BOTTOM_LEFT;
            lookup[Direction.UP.ordinal()][Direction.RIGHT.ordinal()] = SegmentType.ARC_BOTTOM_RIGHT;

            lookup[Direction.DOWN.ordinal()][Direction.LEFT.ordinal()] = SegmentType.ARC_TOP_LEFT;
            lookup[Direction.DOWN.ordinal()][Direction.RIGHT.ordinal()] = SegmentType.ARC_TOP_RIGHT;

            lookup[Direction.LEFT.ordinal()][Direction.UP.ordinal()] = SegmentType.ARC_TOP_RIGHT;
            lookup[Direction.LEFT.ordinal()][Direction.DOWN.ordinal()] = SegmentType.ARC_BOTTOM_RIGHT;

            lookup[Direction.RIGHT.ordinal()][Direction.UP.ordinal()] = SegmentType.ARC_TOP_LEFT;
            lookup[Direction.RIGHT.ordinal()][Direction.DOWN.ordinal()] = SegmentType.ARC_BOTTOM_LEFT;
        }

        private final LongArrayList path = new LongArrayList();

        private void find(int startX, int startY, int endX, int endY) {
            path.clear();

            int x = startX;
            int y = startY;
            int dx = Math.abs(endX - startX);
            int dy = Math.abs(endY - startY);
            int sx = Integer.compare(endX, startX);
            int sy = Integer.compare(endY, startY);

            // Add starting point
            path.add(pack(x, y));

            // Determine which axis is longer and move along it first
            if (dx > dy) {
                // Move fully along x first
                for (int i = 0; i < dx; i++) {
                    x += sx;
                    path.add(pack(x, y));
                }
                // Then along y
                for (int i = 0; i < dy; i++) {
                    y += sy;
                    path.add(pack(x, y));
                }
            } else {
                // Move fully along y first
                for (int i = 0; i < dy; i++) {
                    y += sy;
                    path.add(pack(x, y));
                }
                // Then along x
                for (int i = 0; i < dx; i++) {
                    x += sx;
                    path.add(pack(x, y));
                }
            }
        }

        private Direction determineCurrentDirection(int prevX, int prevY, int currX, int currY) {
            if (currX > prevX) return Direction.RIGHT;
            else if (currX < prevX) return Direction.LEFT;
            else if (currY < prevY) return Direction.DOWN;
            else return Direction.UP;
        }

        private Direction determineNewDirection(int currX, int currY, int nextX, int nextY) {
            if (nextX > currX) return Direction.RIGHT;
            else if (nextX < currX) return Direction.LEFT;
            else if (nextY < currY) return Direction.DOWN;
            else return Direction.UP;
        }
    }

    protected void dispose() {
        simulationFrame.dispose();
        arc.dispose();
    }


}

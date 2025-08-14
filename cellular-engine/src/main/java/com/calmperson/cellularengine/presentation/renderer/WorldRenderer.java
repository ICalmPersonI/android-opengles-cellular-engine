package com.calmperson.cellularengine.presentation.renderer;


import static com.calmperson.cellularengine.Constants.CHUNK_SIZE;
import static com.calmperson.cellularengine.presentation.CellularField.CELL_SIZE;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.FrameBuffer;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Matrix4;
import com.calmperson.cellularengine.domain.simulation.SimulationManagerValueProvider;
import com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid;
import com.calmperson.cellularengine.domain.simulation.Simulation;
import com.calmperson.cellularengine.presentation.chunk.MetaChunk;


public class WorldRenderer extends Renderer {

    private final SimulationManagerValueProvider simValueProvider;

    private final Matrix4 cameraProjection = new Matrix4();

    public WorldRenderer(SimulationManagerValueProvider simValueProvider) {
        super();
        this.simValueProvider = simValueProvider;
    }

    public void renderShapeFrame(ShaderProgram shapeShaderProgram) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                Simulation simulation = simValueProvider.getByChunkCoords(x, y);
                if (simulation == null) continue;

                int dx = x - simulation.getX() - simulation.getGridWidth() / 2;
                int dy = y - simulation.getY() + simulation.getGridHeight() / 2;
                byte[] state = simulation.getGrid().getChunk(dx, dy);
                squareChunk.update(x, y, CELL_SIZE, state);
                squareChunk.render(shapeShaderProgram);

                int frameWidth = simulation.getGridWidth() * CHUNK_SIZE;
                int frameHeight = simulation.getGridHeight() * CHUNK_SIZE;
                float strokeWidth = 5f;
                shapeFrame.update(
                        simulation.getX(), simulation.getY(), frameWidth, frameHeight,
                        CELL_SIZE, strokeWidth, Color.LIGHT_GRAY
                );
                shapeFrame.render(shapeShaderProgram);
            }
        }
    }

    public void renderLineFrame(ShaderProgram pointShaderProgram) {
        pointShaderProgram.bind();
        pointShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                Simulation simulation = simValueProvider.getByChunkCoords(x, y);
                if (simulation == null) continue;

                int frameWidth = simulation.getGridWidth() * CHUNK_SIZE;
                int frameHeight = simulation.getGridHeight() * CHUNK_SIZE;
                lineFrame.update(
                        simulation.getX(), simulation.getY(), frameWidth, frameHeight,
                        CELL_SIZE, Color.LIGHT_GRAY
                );
                lineFrame.render(pointShaderProgram);
            }
        }
    }

    public void straightRender(ShaderProgram shapeShaderProgram) {
        shapeShaderProgram.bind();
        shapeShaderProgram.setUniformMatrix(U_PROJ_TRANS, cameraProjection);
        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                Simulation simulation = simValueProvider.getByChunkCoords(x, y);
                if (simulation == null) continue;

                int dx = x - simulation.getX() - simulation.getGridWidth() / 2;
                int dy = y - simulation.getY() + simulation.getGridHeight() / 2;
                byte[] state = simulation.getGrid().getChunk(dx, dy);
                squareChunk.update(x, y, CELL_SIZE, state);
                squareChunk.render(shapeShaderProgram);
            }
        }
    }

    public void updateCache(Color backgroundColor, ShaderProgram pointShaderProgram) {
        pointShaderProgram.bind();
        pointShaderProgram.setUniformMatrix(U_PROJ_TRANS, chunkFrameBufferProjection);

        for (int x = minChunkX; x <= maxChunkX; x++) {
            for (int y = minChunkY; y <= maxChunkY; y++) {
                Simulation simulation = simValueProvider.getByChunkCoords(x, y);
                if (simulation == null) continue;
                int dx = x - simulation.getX() - simulation.getGridWidth() / 2;
                int dy = y - simulation.getY() + simulation.getGridHeight() / 2;

                FrameBuffer fb = getOrCreateFrameBuffer(x, y);
                SpatialGrid grid = simulation.getGrid();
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
        for (int blockX = minChunkX; blockX <= maxChunkX; blockX += MetaChunk.WIDTH) {
            for (int blockY = minChunkY; blockY <= maxChunkY; blockY += MetaChunk.HEIGHT) {

                int index = 0;
                for (int dx = 0; dx < MetaChunk.WIDTH; dx++) {
                    for (int dy = 0; dy < MetaChunk.HEIGHT; dy++) {
                        int chunkX = blockX + dx;
                        int chunkY = blockY + dy;

                        if (chunkX > maxChunkX || chunkY > maxChunkY) {
                            metaChunk.bindTexture(metaChunkShaderProgram, blankTexture, index++);
                            continue;
                        }

                        FrameBuffer fb = getFrameBufferOrNull(chunkX, chunkY);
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


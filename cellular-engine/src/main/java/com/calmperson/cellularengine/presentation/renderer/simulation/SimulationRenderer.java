package com.calmperson.cellularengine.presentation.renderer.simulation;

import static com.calmperson.cellularengine.domain.cellstate.CellStateRegistry.CELL_STATES_NUMBER;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.presentation.renderer.simulation.SimulationRegionLodManager.MAX_ATLAS_SIZE;
import static com.calmperson.cellularengine.utils.CoordinateAdapter.pack;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.presentation.graphics.Texture;
import com.calmperson.cellularengine.presentation.graphics.TexturePool;
import com.calmperson.cellularengine.presentation.renderable.Renderable;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

public class SimulationRenderer {

    private final static String U_COLOR_LUT_TEXTURE = "u_colorLutTexture";
    private final static String U_COLOR_INDICES_TEXTURE = "u_colorIndicesTexture";
    private final static String U_OFFSET = "u_offset";
    private final static String U_SIZE = "u_size";

    public static final int COLOR_INDICES_TEXTURE_BIND_INDEX = 1;
    public static final int COLOR_LUT_TEXTURE_BIND_INDEX = 2;

    private final LongOpenHashSet visited = new LongOpenHashSet();

    private final Renderable quadMesh;
    private final TexturePool texturePool;
    private final SimulationRegionBuffer buffer;
    private final SimulationRegionLodManager lodManager;

    private final Texture colorLutTexture;

    public SimulationRenderer(
            Renderable quadMesh,
            TexturePool texturePool,
            SimulationRegionBuffer buffer,
            SimulationRegionLodManager lodManager
    ) {
        this.quadMesh = quadMesh;
        this.texturePool = texturePool;
        this.buffer = buffer;
        this.lodManager = lodManager;

        int colorLutTextureHandle = texturePool.createTexture(() -> new Texture(CELL_STATES_NUMBER, 1, GL30.GL_RGBA8, GL30.GL_RGBA));
        this.colorLutTexture = texturePool.get(colorLutTextureHandle);
    }

    public void bind(ShaderProgram shader) {
        quadMesh.bind(shader);
        colorLutTexture.bind(COLOR_LUT_TEXTURE_BIND_INDEX);
        shader.setUniformi(U_COLOR_LUT_TEXTURE, COLOR_LUT_TEXTURE_BIND_INDEX);
        shader.setUniformi(U_COLOR_INDICES_TEXTURE, COLOR_INDICES_TEXTURE_BIND_INDEX);
    }

    public void updateColors(Color[] colors) {
        buffer.updateColors(colors);
        buffer.applyColorLutBuffer(colorLutTexture);
    }

    public void determineLod(float zoom) {
       lodManager.determineLod(zoom);
    }

    public void render(
            ShaderProgram shader,
            int startX, int startY,
            int minChunkY, int maxChunkY, int minChunkX, int maxChunkX,
            int simulationWidthInChunks, byte[] chunks
    ) {
        visited.clear();

        for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                if (visited.contains(pack(chunkX, chunkY))) continue;

                int atlasSize = determineAtlasSize(chunkX, chunkY, maxChunkX, maxChunkY);

                fillColorIndicesTextureBuffer(chunkY, chunkX, atlasSize, simulationWidthInChunks, chunks);

                int atlasPixelSize = atlasSize * CHUNK_SIZE;
                applyColorIndicesTextureBuffer(atlasPixelSize);
                renderColorIndicesTexture(shader, chunkY, chunkX, startY, startX, atlasPixelSize);
            }

        }
    }

    private int determineAtlasSize(int chunkX, int chunkY, int maxChunkX, int maxChunkY) {
        for (int pot = 0; ; pot++) {
            int nextAtlasSize = 1 << pot;
            int nextX = chunkX + nextAtlasSize - 1;
            int nextY = chunkY + nextAtlasSize - 1;
            int nextAtlasPixelSize = nextAtlasSize * CHUNK_SIZE;

            if (nextAtlasPixelSize > MAX_ATLAS_SIZE || nextX > maxChunkX || nextY > maxChunkY) {
                return 1 << pot - 1;
            }
        }
    }

    private void fillColorIndicesTextureBuffer(
            int chunkY, int chunkX, int atlasSize,
            int simulationWidthInChunks, byte[] chunks
    ) {
        int chunkSizeLog2 = lodManager.getChunkSizeLog2();
        int scaledAtlasPixelSize = atlasSize << chunkSizeLog2;

        for (int offsetY = 0; offsetY < atlasSize; offsetY++) {
            for (int offsetX = 0; offsetX < atlasSize; offsetX++) {
                int dChunkY = chunkY + offsetY;
                int dChunkX = chunkX + offsetX;
                visited.add(pack(dChunkX, dChunkY));

                int chunkOffset  = (dChunkY * simulationWidthInChunks + dChunkX) << FLAT_CHUNK_SIZE_LOG_2;
                int bufferOffset = (offsetY << chunkSizeLog2) * scaledAtlasPixelSize + (offsetX << chunkSizeLog2);

                if (lodManager.getLodStep() == 1) {
                    buffer.put(bufferOffset, scaledAtlasPixelSize, chunkOffset, chunks);
                } else {
                    buffer.put(bufferOffset, scaledAtlasPixelSize, chunkOffset, chunks, lodManager.getLodStep());
                }
            }
        }
    }

    private void applyColorIndicesTextureBuffer(int atlasPixelSize) {
        int colorIndicesTextureHandle = lodManager.getIndicesTextureHandle(atlasPixelSize);
        Texture colorIndicesTexture = texturePool.get(colorIndicesTextureHandle);
        colorIndicesTexture.bind(COLOR_INDICES_TEXTURE_BIND_INDEX);

        buffer.applyColorIndicesBuffer(colorIndicesTexture, atlasPixelSize * atlasPixelSize);
    }

    private void renderColorIndicesTexture(
            ShaderProgram shader,
            int chunkY, int chunkX,
            int startY, int startX,
            int atlasPixelSize
    ) {
        float xOffset = chunkX + startX << CHUNK_SIZE_LOG_2;
        float yOffset = chunkY + startY << CHUNK_SIZE_LOG_2;
        shader.setUniformf(U_OFFSET, xOffset, yOffset);
        shader.setUniformf(U_SIZE, atlasPixelSize, atlasPixelSize);
        quadMesh.render(shader);
    }


    public void dispose() {
        colorLutTexture.dispose();
    }

}

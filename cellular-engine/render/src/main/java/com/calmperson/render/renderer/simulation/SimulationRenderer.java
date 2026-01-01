package com.calmperson.render.renderer.simulation;

import static com.calmperson.api.Constants.CELL_STATES_NUMBER;
import static com.calmperson.api.Constants.CHUNK_SIZE;
import static com.calmperson.api.Constants.CHUNK_SIZE_LOG2;
import static com.calmperson.render.renderer.simulation.SimulationRegionLodManager.MAX_REGION_SIZE;
import static com.calmperson.utils.CoordinatePacker.pack;

import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.api.SpatialGrid;
import com.calmperson.api.cellstate.Color;
import com.calmperson.api.simulation.SimulationInputBufferChunksProvider;
import com.calmperson.render.graphics.Texture;
import com.calmperson.render.graphics.TexturePool;
import com.calmperson.render.renderable.Renderable;

import java.nio.ByteBuffer;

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

    public void determineLod(float zoom, float lodThreshold) {
       lodManager.determineLod(zoom, lodThreshold);
    }

    public void renderInputBuffer(
            ShaderProgram shaderProgram,
            SimulationInputBufferChunksProvider inputBuffer,
            int leftEdge, int bottomEdge,
            int minChunkY, int maxChunkY, int minChunkX, int maxChunkX
    ) {
        if (inputBuffer.isEmpty()) return;

        for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                ByteBuffer chunk = inputBuffer.getChunk(chunkX, chunkY);
                if (chunk == null) continue;

                Texture texture = bindColorIndicesTexture(CHUNK_SIZE);

                chunk.rewind();
                texture.update(chunk);

                renderColorIndicesTexture(
                        shaderProgram,
                        chunkY, chunkX,
                        bottomEdge, leftEdge, CHUNK_SIZE
                );
            }
        }
    }

    public void render(
            ShaderProgram shader,
            int leftEdge, int bottomEdge,
            int minChunkY, int maxChunkY, int minChunkX, int maxChunkX,
            SpatialGrid spatialGrid
    ) {
        visited.clear();

        for (int chunkY = minChunkY; chunkY <= maxChunkY; chunkY++) {
            for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                if (visited.contains(pack(chunkX, chunkY))) continue;

                int regionSize = determineRegionSize(chunkY, chunkX, maxChunkY, maxChunkX);
                markVisitedChunks(chunkY, chunkX, regionSize);

                int regionChunkSize = lodManager.getChunkSize();
                int stride = lodManager.getStride();
                buffer.updateColorIndices(
                        spatialGrid,
                        chunkY, chunkX,
                        regionSize, regionChunkSize, stride
                );

                int regionPixelSize = regionSize * CHUNK_SIZE;
                Texture colorIndicesTexture = bindColorIndicesTexture(regionPixelSize);
                buffer.applyColorIndicesBuffer(colorIndicesTexture);
                renderColorIndicesTexture(shader, chunkY, chunkX, bottomEdge, leftEdge, regionPixelSize);
            }

        }
    }

    private int determineRegionSize(int startChunkY, int startChunkX, int maxChunkY, int maxChunkX) {
        for (int pot = 0; ; pot++) {
            int nextRegionSize = 1 << pot;
            int nextX = startChunkX + nextRegionSize - 1;
            int nextY = startChunkY + nextRegionSize - 1;
            int nextRegionPixelSize = nextRegionSize * CHUNK_SIZE;
            if (nextRegionPixelSize > MAX_REGION_SIZE || nextX > maxChunkX || nextY > maxChunkY) {
                return 1 << pot - 1;
            }
        }
    }

    private void markVisitedChunks(int startChunkY, int startChunkX, int regionSize) {
        for (int x = 0; x < regionSize; x++) {
            for (int y = 0; y < regionSize; y++) {
                visited.add(pack(startChunkX + x, startChunkY + y));
            }
        }
    }

    private Texture bindColorIndicesTexture(int regionPixelSize) {
        int colorIndicesTextureHandle = lodManager.getIndicesTextureHandle(regionPixelSize);
        Texture colorIndicesTexture = texturePool.get(colorIndicesTextureHandle);
        colorIndicesTexture.bind(COLOR_INDICES_TEXTURE_BIND_INDEX);
        return colorIndicesTexture;
    }

    private void renderColorIndicesTexture(
            ShaderProgram shader,
            int chunkY, int chunkX,
            int bottomEdge, int leftEdge,
            int size
    ) {
        float xOffset = chunkX + leftEdge << CHUNK_SIZE_LOG2;
        float yOffset = chunkY + bottomEdge << CHUNK_SIZE_LOG2;
        shader.setUniformf(U_OFFSET, xOffset, yOffset);
        shader.setUniformf(U_SIZE, size, size);
        quadMesh.render(shader);
    }


    public void dispose() {
        colorLutTexture.dispose();
    }

}

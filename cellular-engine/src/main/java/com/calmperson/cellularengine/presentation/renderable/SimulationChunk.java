package com.calmperson.cellularengine.presentation.renderable;

import static com.badlogic.gdx.math.MathUtils.log2;
import static com.calmperson.cellularengine.domain.cellstate.CellStateRegistry.CELL_STATES_NUMBER;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.utils.CoordinateAdapter.pack;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.presentation.Texture;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;


public class SimulationChunk implements Renderable {

    public final static int MAX_ATLAS_SIZE = 4096;
    private final static int MAX_ATLAS_SIZE_LOG_2 = (int) log2(MAX_ATLAS_SIZE);

    private final static String U_COLOR_LUT_TEXTURE = "u_colorLutTexture";
    private final static String U_COLOR_INDICES_TEXTURE = "u_colorIndicesTexture";

    public static final int COLOR_INDICES_TEXTURE_SLOT = 1;
    public static final int COLOR_LUT_TEXTURE_SLOT = 2;

    private static final int COLOR_INDICES_TEXTURE_BUFFER_SIZE = MAX_ATLAS_SIZE * MAX_ATLAS_SIZE;
    private static final int COLOR_LUT_TEXTURE_BUFFER_SIZE = CELL_STATES_NUMBER * 4;
    
    private static final float[] TEXTURE_VERTICES = {
            0, 0,                   // v0: BL
            1, 0,          // v1: BR
            1, 1, // v2: TR
            0, 1           // v3: TL
    };
    private static final short[] TEXTURE_INDICES = {
            0,1,3,2
    };

    private final Mesh textureMesh = new Mesh(
            true, 4, 4,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position")
    );

    private final Texture colorLutTexture = new Texture(CELL_STATES_NUMBER, 1, GL30.GL_RGBA8, GL30.GL_RGBA);

    private final Int2ObjectOpenHashMap<Int2ObjectOpenHashMap<Texture>> colorIndicesTextures = new Int2ObjectOpenHashMap<>();
    private final byte[] colorIndicesTextureBuffer = new byte[COLOR_INDICES_TEXTURE_BUFFER_SIZE];
    private final byte[] colorLutTextureBuffer = new byte[COLOR_LUT_TEXTURE_BUFFER_SIZE];

    private Texture currentColorIndicesTexture;
    private int chunkSize = CHUNK_SIZE;
    private int lodStep = 1;

    public SimulationChunk() {
        this.textureMesh.setVertices(TEXTURE_VERTICES);
        this.textureMesh.setIndices(TEXTURE_INDICES);

        Texture[] textures = new Texture[MAX_ATLAS_SIZE_LOG_2 + 1];
        for (int chunkLog = 1; chunkLog <= MAX_ATLAS_SIZE_LOG_2; chunkLog++) {
            int chunkSize = 1 << chunkLog;
            textures[chunkLog] = new Texture(chunkSize, chunkSize, GL30.GL_R8, GL30.GL_RED);
        }

        for (int lod = 1; lod <= CHUNK_SIZE_LOG_2; lod++) {
            int chunkLog = CHUNK_SIZE_LOG_2 - lod + 1;
            int key = 1 << CHUNK_SIZE_LOG_2 - chunkLog;


            Int2ObjectOpenHashMap<Texture> value = new Int2ObjectOpenHashMap<>();
            for (int i = chunkLog, j = CHUNK_SIZE_LOG_2; i <= MAX_ATLAS_SIZE_LOG_2 - lod + 1; i++, j++) {
                int chunkSize = 1 << j;
                value.put(chunkSize, textures[i]);
            }

            this.colorIndicesTextures.put(key, value);
        }
        System.err.println();
        this.currentColorIndicesTexture = colorIndicesTextures.get(lodStep).get(CHUNK_SIZE);
    }

    public void updateColors(Color[] colors) {
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            Color color = colors[i];
            colorLutTextureBuffer[i * 4 + 0] = (byte)(color.r * 255);
            colorLutTextureBuffer[i * 4 + 1] = (byte)(color.g * 255);
            colorLutTextureBuffer[i * 4 + 2] = (byte)(color.b * 255);
            colorLutTextureBuffer[i * 4 + 3] = (byte)(color.a * 255);
        }
        colorLutTexture.update(colorLutTextureBuffer, COLOR_LUT_TEXTURE_BUFFER_SIZE);
    }

    public void prepareChunk(ShaderProgram shader, float zoom) {
        textureMesh.bind(shader);

        this.chunkSize = CHUNK_SIZE;
        this.lodStep = 1;

        if (zoom >= 2) {
            calculateLOD(zoom);
        }

        this.currentColorIndicesTexture = colorIndicesTextures.get(lodStep).get(chunkSize);
    }

    private void calculateLOD(float zoom) {
        int step = (int) Math.floor(log2(zoom));

        int chunkLog = Math.max(2, CHUNK_SIZE_LOG_2 - step);
        this.chunkSize = 1 << chunkLog;

        this.lodStep = 1 << (CHUNK_SIZE_LOG_2 - chunkLog);
    }

    public final void update(int chunkY, int chunkX, int widthInChunks, byte[] chunks, int atlasSize, LongOpenHashSet visited) {
        int atlasPixelWidth = atlasSize * chunkSize;
        int atlasPixelHeight = atlasSize * chunkSize;
        for (int offsetY = 0; offsetY < atlasSize; offsetY++) {
            for (int offsetX = 0; offsetX < atlasSize; offsetX++) {
                int dChunkY = chunkY + offsetY;
                int dChunkX = chunkX + offsetX;
                visited.add(pack(dChunkX, dChunkY));

                int chunkOffset = (dChunkY * widthInChunks + dChunkX) << FLAT_CHUNK_SIZE_LOG_2;
                for (int y = 0, dy = 0; y < CHUNK_SIZE; y += lodStep, dy++) {
                    int row = (y << CHUNK_SIZE_LOG_2) + chunkOffset;
                    for (int x = 0, dx = 0; x < CHUNK_SIZE; x += lodStep, dx++) {
                        int i = row + x;

                        int dstX = offsetX * chunkSize + dx;
                        int dstY = offsetY * chunkSize + dy;
                        int bufferIndex = dstY * atlasPixelWidth + dstX;

                        colorIndicesTextureBuffer[bufferIndex] = chunks[i];
                    }
                }

            }
        }
        int size = atlasPixelWidth * atlasPixelHeight;
        currentColorIndicesTexture.update(colorIndicesTextureBuffer, size);
    }

    public final void bindTextures(ShaderProgram shader) {
        shader.setUniformi(U_COLOR_LUT_TEXTURE, SimulationChunk.COLOR_LUT_TEXTURE_SLOT);
        shader.setUniformi(U_COLOR_INDICES_TEXTURE, SimulationChunk.COLOR_INDICES_TEXTURE_SLOT);
        colorLutTexture.bind(COLOR_LUT_TEXTURE_SLOT);
        currentColorIndicesTexture.bind(COLOR_INDICES_TEXTURE_SLOT);
    }

    public final void setCurrentColorIndicesTexture(int chunkSize) {
        this.currentColorIndicesTexture = colorIndicesTextures.get(lodStep).get(chunkSize);
        currentColorIndicesTexture.bind(COLOR_INDICES_TEXTURE_SLOT);
    }

    @Override
    public void render(ShaderProgram shader) {
        textureMesh.render(shader, GL30.GL_TRIANGLE_STRIP, 0, 4, false);
    }

    @Override
    public void dispose() {
        colorIndicesTextures.values().forEach(e -> e.values().forEach(Texture::dispose));
        textureMesh.dispose();
    }

}

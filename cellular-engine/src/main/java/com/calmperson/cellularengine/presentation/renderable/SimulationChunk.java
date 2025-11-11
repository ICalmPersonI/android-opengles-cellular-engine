package com.calmperson.cellularengine.presentation.renderable;

import static com.badlogic.gdx.math.MathUtils.log2;
import static com.calmperson.cellularengine.domain.cellstate.CellStateRegistry.CELL_STATES_NUMBER;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.presentation.Texture;


import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;


public class SimulationChunk implements Renderable {

    public static final int COLOR_INDICES_TEXTURE_SLOT = 1;
    public static final int COLOR_LUT_TEXTURE_SLOT = 2;

    private static final int COLOR_INDICES_TEXTURE_BUFFER_SIZE = FLAT_CHUNK_SIZE;
    private static final int COLOR_LUT_TEXTURE_BUFFER_SIZE = CELL_STATES_NUMBER * 4;
    
    private static final float[] TEXTURE_VERTICES = {
            0, 0,                   // v0: BL
            CHUNK_SIZE, 0,          // v1: BR
            CHUNK_SIZE, CHUNK_SIZE, // v2: TR
            0, CHUNK_SIZE           // v3: TL
    };
    private static final short[] TEXTURE_INDICES = {
            0, 1, 2,  // BL-BR-TR
            0, 2, 3   // BL-TR-TL
    };

    private final Mesh textureMesh = new Mesh(
            true, 4, 6,
            new VertexAttribute(VertexAttributes.Usage.Position, 2, "a_position")
    );

    private final Texture colorLutTexture = new Texture(CELL_STATES_NUMBER, 1, GL30.GL_RGBA8, GL30.GL_RGBA);

    private final Int2ObjectOpenHashMap<Texture> colorIndicesTextures = new Int2ObjectOpenHashMap<>();
    private final byte[] colorIndicesTextureBuffer = new byte[COLOR_INDICES_TEXTURE_BUFFER_SIZE];
    private final byte[] colorLutTextureBuffer = new byte[COLOR_LUT_TEXTURE_BUFFER_SIZE];

    Texture currentColorIndicesTexture;
    private int chunkSize = CHUNK_SIZE;
    private int lodStep = 1;

    public SimulationChunk() {
        this.textureMesh.setVertices(TEXTURE_VERTICES);
        this.textureMesh.setIndices(TEXTURE_INDICES);

        for (int lod = 1; lod <= CHUNK_SIZE_LOG_2; lod++) {
            int chunkLog = CHUNK_SIZE_LOG_2 - lod + 1;
            int chunkSize = 1 << chunkLog;
            int key = 1 << CHUNK_SIZE_LOG_2 - chunkLog;

            this.colorIndicesTextures.put(key, new Texture(chunkSize, chunkSize, GL30.GL_R8, GL30.GL_RED));
        }

        this.currentColorIndicesTexture = colorIndicesTextures.get(lodStep);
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

        this.currentColorIndicesTexture = colorIndicesTextures.get(lodStep);
    }

    private void calculateLOD(float zoom) {
        int step = (int) Math.floor(log2(zoom));

        int chunkLog = Math.max(2, CHUNK_SIZE_LOG_2 - step);
        this.chunkSize = 1 << chunkLog;

        int stepLog = CHUNK_SIZE_LOG_2 - chunkLog;
        this.lodStep = 1 << stepLog;
    }

    public final void update(byte[] chunks, int chunkOffset) {
        int bufferIndex = 0;
        if (lodStep == 1) {
            currentColorIndicesTexture.update(chunks, chunkOffset, COLOR_INDICES_TEXTURE_BUFFER_SIZE);
        } else {
            for (int y = 0; y < CHUNK_SIZE; y += lodStep) {
                int row = (y << CHUNK_SIZE_LOG_2) + chunkOffset;
                for (int x = 0; x < CHUNK_SIZE; x += lodStep) {
                    int i = row + x;
                    colorIndicesTextureBuffer[bufferIndex++] = chunks[i];
                }
            }

            int bufferSize = chunkSize * chunkSize;
            currentColorIndicesTexture.update(colorIndicesTextureBuffer, bufferSize);
        }
    }

    @Override
    public void render(ShaderProgram shader) {
        colorLutTexture.bind(COLOR_LUT_TEXTURE_SLOT);
        currentColorIndicesTexture.bind(COLOR_INDICES_TEXTURE_SLOT);

        textureMesh.render(shader, GL20.GL_TRIANGLES, 0, 6, false);
    }

    @Override
    public void dispose() {
        colorIndicesTextures.values().forEach(Texture::dispose);
        textureMesh.dispose();
    }

}

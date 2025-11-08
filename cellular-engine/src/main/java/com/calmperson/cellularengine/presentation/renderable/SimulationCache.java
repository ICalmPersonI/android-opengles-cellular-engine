package com.calmperson.cellularengine.presentation.renderable;

import static com.badlogic.gdx.math.MathUtils.log2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.FLAT_CHUNK_SIZE;

import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.calmperson.cellularengine.presentation.SimulationChunkTexture;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;


public class SimulationCache implements Renderable {
    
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


    private final Int2ObjectOpenHashMap<SimulationChunkTexture> textures = new Int2ObjectOpenHashMap<>();
    private final int[] buffer = new int[FLAT_CHUNK_SIZE];

    SimulationChunkTexture currentTexture;
    private int chunkSize = CHUNK_SIZE;
    private int lodStep = 1;

    public SimulationCache() {
        this.textureMesh.setVertices(TEXTURE_VERTICES);
        this.textureMesh.setIndices(TEXTURE_INDICES);

        for (int lod = 1; lod < CHUNK_SIZE_LOG_2; lod++) {
            int chunkLog = CHUNK_SIZE_LOG_2 - lod + 1;
            int chunkSize = 1 << chunkLog;
            int key = 1 << CHUNK_SIZE_LOG_2 - chunkLog;
            this.textures.put(key, new SimulationChunkTexture(chunkSize, chunkSize));
        }

        this.currentTexture = textures.get(lodStep);
    }


    public void prepareShader(ShaderProgram shader, float zoom) {
        textureMesh.bind(shader);

        this.chunkSize = CHUNK_SIZE;
        this.lodStep = 1;

        if (zoom >= 2) {
            calculateLOD(zoom);
        }

        this.currentTexture = textures.get(lodStep);
    }

    private void calculateLOD(float zoom) {
        int step = (int) Math.floor(log2(zoom));

        int chunkLog = Math.max(2, CHUNK_SIZE_LOG_2 - step);
        this.chunkSize = 1 << chunkLog;

        int stepLog = CHUNK_SIZE_LOG_2 - chunkLog;
        this.lodStep = 1 << stepLog;
    }

    public void update(byte[] chunks, int chunkOffset, int[] colors) {
        int bufferIndex = 0;
        for (int y = 0; y < CHUNK_SIZE; y += lodStep) {
            int row = (y << CHUNK_SIZE_LOG_2) + chunkOffset;
            for (int x = 0; x < CHUNK_SIZE; x += lodStep) {
                int i = row + x;
                int colorIndex = chunks[i] & 0xFF;
                buffer[bufferIndex++] = colors[colorIndex];
            }
        }
        currentTexture.update(buffer, chunkSize * chunkSize);
    }

    @Override
    public void render(ShaderProgram shader) {
        currentTexture.bind();
        textureMesh.render(shader, GL20.GL_TRIANGLES, 0, 6, false);
    }

    @Override
    public void dispose() {
        textures.values().forEach(SimulationChunkTexture::dispose);
        textureMesh.dispose();
    }

}

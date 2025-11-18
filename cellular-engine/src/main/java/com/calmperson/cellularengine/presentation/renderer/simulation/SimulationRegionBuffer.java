package com.calmperson.cellularengine.presentation.renderer.simulation;

import static com.calmperson.cellularengine.domain.cellstate.CellStateRegistry.CELL_STATES_NUMBER;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.cellularengine.domain.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.cellularengine.presentation.renderer.simulation.SimulationRegionLodManager.MAX_ATLAS_SIZE;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.BufferUtils;
import com.calmperson.cellularengine.presentation.graphics.Texture;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class SimulationRegionBuffer {

    private static final int COLOR_INDICES_TEXTURE_BUFFER_SIZE = MAX_ATLAS_SIZE * MAX_ATLAS_SIZE;
    private static final int COLOR_LUT_TEXTURE_BUFFER_SIZE = CELL_STATES_NUMBER * 4;

    private final ByteBuffer colorIndicesTextureUploadBuffer = BufferUtils.newByteBuffer(COLOR_INDICES_TEXTURE_BUFFER_SIZE * Integer.BYTES).order(ByteOrder.nativeOrder());
    private final ByteBuffer colorLutTextureUploadBuffer = BufferUtils.newByteBuffer(COLOR_LUT_TEXTURE_BUFFER_SIZE * Integer.BYTES).order(ByteOrder.nativeOrder());

    private final byte[] colorIndicesTextureBuffer = new byte[COLOR_INDICES_TEXTURE_BUFFER_SIZE];
    private final byte[] colorLutTextureBuffer = new byte[COLOR_LUT_TEXTURE_BUFFER_SIZE];

    public final void updateColors(Color[] colors) {
        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            Color color = colors[i];
            colorLutTextureBuffer[i * 4 + 0] = (byte)(color.r * 255);
            colorLutTextureBuffer[i * 4 + 1] = (byte)(color.g * 255);
            colorLutTextureBuffer[i * 4 + 2] = (byte)(color.b * 255);
            colorLutTextureBuffer[i * 4 + 3] = (byte)(color.a * 255);
        }
    }

    public final void put(int bufferOffset, int atlasPixelSize, int chunkOffset, byte[] chunks) {
        int src = chunkOffset;
        int dst = bufferOffset;

        for (int y = 0; y < CHUNK_SIZE; y++) {
            System.arraycopy(chunks, src, colorIndicesTextureBuffer, dst, CHUNK_SIZE);
            src += CHUNK_SIZE;
            dst += atlasPixelSize;
        }
    }

    public final void put(int bufferOffset, int atlasPixelSize, int chunkOffset, byte[] chunks, int step) {
        for (int y = 0, dy = 0; y < CHUNK_SIZE; y += step, dy++) {
            int row = (y << CHUNK_SIZE_LOG_2) + chunkOffset;
            int bufferRow = dy * atlasPixelSize + bufferOffset;
            for (int x = 0, dx = 0; x < CHUNK_SIZE; x += step, dx++) {
                int i = row + x;
                int bufferIndex = bufferRow + dx;
                colorIndicesTextureBuffer[bufferIndex] = chunks[i];
            }
        }
    }

    public final void applyColorIndicesBuffer(Texture texture, int size) {
        BufferUtils.copy(colorIndicesTextureBuffer, 0, colorIndicesTextureUploadBuffer, size);
        texture.update(colorIndicesTextureUploadBuffer);
    }

    public final void applyColorLutBuffer(Texture texture) {
        BufferUtils.copy(colorLutTextureBuffer, 0, colorLutTextureUploadBuffer, COLOR_LUT_TEXTURE_BUFFER_SIZE);
        texture.update(colorLutTextureUploadBuffer);
    }

}

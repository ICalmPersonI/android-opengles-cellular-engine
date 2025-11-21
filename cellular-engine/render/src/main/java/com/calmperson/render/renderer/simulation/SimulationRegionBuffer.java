package com.calmperson.render.renderer.simulation;

import static com.calmperson.core.cellstate.CellStateRegistry.CELL_STATES_NUMBER;
import static com.calmperson.core.spatialgrid.SpatialGrid.CHUNK_SIZE;
import static com.calmperson.core.spatialgrid.SpatialGrid.CHUNK_SIZE_LOG_2;
import static com.calmperson.render.renderer.simulation.SimulationRegionLodManager.MAX_REGION_SIZE;

import com.badlogic.gdx.utils.BufferUtils;
import com.calmperson.android_native_bridge.AndroidNativeBridge;
import com.calmperson.core.cellstate.Color;
import com.calmperson.render.graphics.Texture;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class SimulationRegionBuffer {

    private final AndroidNativeBridge nativeBridge;

    public SimulationRegionBuffer(AndroidNativeBridge nativeBridge) {
        this.nativeBridge = nativeBridge;
    }

    private static final int COLOR_INDICES_TEXTURE_BUFFER_SIZE = MAX_REGION_SIZE * MAX_REGION_SIZE;
    private static final int COLOR_LUT_TEXTURE_BUFFER_SIZE = CELL_STATES_NUMBER * 4;

    private static final int COLOR_INDICES_TEXTURE_UPLOAD_BUFFER_SIZE = COLOR_INDICES_TEXTURE_BUFFER_SIZE * Integer.BYTES;
    private static final int COLOR_LUT_TEXTURE_UPLOAD_BUFFER_SIZE = COLOR_LUT_TEXTURE_BUFFER_SIZE * Integer.BYTES;

    private final ByteBuffer colorIndicesTextureUploadBuffer = ByteBuffer.allocateDirect(COLOR_INDICES_TEXTURE_UPLOAD_BUFFER_SIZE).order(ByteOrder.nativeOrder());
    private final ByteBuffer colorLutTextureUploadBuffer = BufferUtils.newByteBuffer(COLOR_LUT_TEXTURE_UPLOAD_BUFFER_SIZE).order(ByteOrder.nativeOrder());

    private final byte[] colorLutTextureBuffer = new byte[4];

    public void updateColors(Color[] colors) {
        colorLutTextureUploadBuffer.clear();

        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            Color color = colors[i];
            colorLutTextureBuffer[0] = (byte)(color.r * 255);
            colorLutTextureBuffer[1] = (byte)(color.g * 255);
            colorLutTextureBuffer[2] = (byte)(color.b * 255);
            colorLutTextureBuffer[3] = (byte)(color.a * 255);
            colorLutTextureUploadBuffer.put(colorLutTextureBuffer);
        }
    }

    public void put(int bufferOffset, int atlasPixelSize, int chunkOffset, byte[] chunks) {
        colorIndicesTextureUploadBuffer.clear();

        nativeBridge.copy(colorIndicesTextureUploadBuffer, bufferOffset, atlasPixelSize, chunks, chunkOffset, CHUNK_SIZE);
        /*
        int src = chunkOffset;
        int dst = bufferOffset;
        for (int y = 0; y < CHUNK_SIZE; y++) {
            colorIndicesTextureUploadBuffer.position(dst);
            colorIndicesTextureUploadBuffer.put(chunks, src, CHUNK_SIZE);
            src += CHUNK_SIZE;
            dst += atlasPixelSize;
        }

         */
    }

    public void put(int bufferOffset, int atlasPixelSize, int chunkOffset, byte[] chunks, int step) {
        colorIndicesTextureUploadBuffer.clear();

        nativeBridge.strideCopy(colorIndicesTextureUploadBuffer, bufferOffset, atlasPixelSize, chunks, chunkOffset, step, CHUNK_SIZE, CHUNK_SIZE_LOG_2);

        /*
        int dst = bufferOffset;
        for (int y = 0; y < CHUNK_SIZE; y += step) {
            int row = (y << CHUNK_SIZE_LOG_2) + chunkOffset;
            int bufferIndex = 0;
            for (int x = 0; x < CHUNK_SIZE; x += step) {
                int i = row + x;
                colorIndicesTextureBuffer[bufferIndex++] = chunks[i];
            }

            colorIndicesTextureUploadBuffer.position(dst);
            colorIndicesTextureUploadBuffer.put(colorIndicesTextureBuffer, 0, bufferIndex);
            dst += atlasPixelSize;
        }

         */

    }

    public void applyColorIndicesBuffer(Texture texture) {
        colorIndicesTextureUploadBuffer.flip();
        texture.update(colorIndicesTextureUploadBuffer);
    }

    public void applyColorLutBuffer(Texture texture) {
        colorLutTextureUploadBuffer.flip();
        texture.update(colorLutTextureUploadBuffer);
    }

}

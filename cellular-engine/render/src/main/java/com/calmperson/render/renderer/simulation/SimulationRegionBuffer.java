package com.calmperson.render.renderer.simulation;

import static com.calmperson.core.cellstate.CellStateRegistry.CELL_STATES_NUMBER;
import static com.calmperson.render.renderer.simulation.SimulationRegionLodManager.MAX_REGION_SIZE;

import com.badlogic.gdx.utils.BufferUtils;
import com.calmperson.android_native_bridge.ColorIndicesTextureBufferUpdater;
import com.calmperson.core.cellstate.Color;
import com.calmperson.render.graphics.Texture;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class SimulationRegionBuffer {

    private final ColorIndicesTextureBufferUpdater colorIndicesTextureBufferUpdater;

    public SimulationRegionBuffer(ColorIndicesTextureBufferUpdater colorIndicesTextureBufferUpdater) {
        this.colorIndicesTextureBufferUpdater = colorIndicesTextureBufferUpdater;
    }

    private static final int COLOR_INDICES_TEXTURE_BUFFER_SIZE = MAX_REGION_SIZE * MAX_REGION_SIZE * Integer.BYTES;
    private static final int COLOR_LUT_TEXTURE_BUFFER_SIZE = CELL_STATES_NUMBER * 4 * Integer.BYTES;

    private final ByteBuffer colorIndicesTextureBuffer = ByteBuffer.allocateDirect(COLOR_INDICES_TEXTURE_BUFFER_SIZE).order(ByteOrder.nativeOrder());
    private final ByteBuffer colorLutTextureBuffer = BufferUtils.newByteBuffer(COLOR_LUT_TEXTURE_BUFFER_SIZE).order(ByteOrder.nativeOrder());

    private final byte[] colorLutTextureTempBuffer = new byte[4];

    public void updateColors(Color[] colors) {
        colorLutTextureBuffer.clear();

        for (int i = 0; i < CELL_STATES_NUMBER; i++) {
            Color color = colors[i];
            colorLutTextureTempBuffer[0] = (byte)(color.r * 255);
            colorLutTextureTempBuffer[1] = (byte)(color.g * 255);
            colorLutTextureTempBuffer[2] = (byte)(color.b * 255);
            colorLutTextureTempBuffer[3] = (byte)(color.a * 255);
            colorLutTextureBuffer.put(colorLutTextureTempBuffer);
        }
    }

    public void updateColorIndices(
            int startChunkY, int startChunkX, int simulationWidthInChunks, int regionSize,
            int scaledChunkSizeLog2, ByteBuffer source, int stride
    )  {
        colorIndicesTextureBuffer.clear();
        colorIndicesTextureBufferUpdater.update(
                colorIndicesTextureBuffer, source,
                startChunkY, startChunkX, simulationWidthInChunks, regionSize,
                scaledChunkSizeLog2, stride
        );
    }

    public void applyColorIndicesBuffer(Texture texture) {
        colorIndicesTextureBuffer.flip();
        texture.update(colorIndicesTextureBuffer);
    }

    public void applyColorLutBuffer(Texture texture) {
        colorLutTextureBuffer.flip();
        texture.update(colorLutTextureBuffer);
    }
}

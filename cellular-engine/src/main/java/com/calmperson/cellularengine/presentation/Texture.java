package com.calmperson.cellularengine.presentation;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.utils.BufferUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class Texture {

    private final ByteBuffer buffer;
    private final int width, height;
    private final int format;
    private int textureHandle;

    public Texture(int width, int height, int internalFormat, int format) {
        this.width = width;
        this.height = height;
        this.format = format;
        this.buffer = BufferUtils.newByteBuffer(width * height * Integer.BYTES).order(ByteOrder.nativeOrder());

        textureHandle = Gdx.gl30.glGenTexture();
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, textureHandle);
        Gdx.gl30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_NEAREST);
        Gdx.gl30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_NEAREST);

        Gdx.gl30.glTexImage2D(GL30.GL_TEXTURE_2D, 0, internalFormat, width, height, 0, format, GL30.GL_UNSIGNED_BYTE, null);
    }

    public final void bind(int index) {
        Gdx.gl30.glActiveTexture(GL30.GL_TEXTURE0 + index);
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, textureHandle);
    }

    public final void update(byte[] bytes, int offset, int size) {
        BufferUtils.copy(bytes, offset, this.buffer, size);
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, textureHandle);
        Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL30.GL_UNSIGNED_BYTE, buffer);
    }

    public final void update(byte[] bytes, int size) {
        BufferUtils.copy(bytes, 0, this.buffer, size);
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, textureHandle);
        Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL30.GL_UNSIGNED_BYTE, buffer);
    }

    public final void update(int[] ints, int size) {
        BufferUtils.copy(ints, 0, this.buffer, size);
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, textureHandle);
        Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, width, height, format, GL30.GL_UNSIGNED_BYTE, buffer);
    }

    public void dispose() {
        Gdx.gl30.glDeleteTexture(textureHandle);
        textureHandle = 0;
    }
}

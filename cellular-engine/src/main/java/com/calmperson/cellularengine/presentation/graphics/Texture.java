package com.calmperson.cellularengine.presentation.graphics;


import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL30;

import java.nio.ByteBuffer;

public class Texture {

    private final int width, height;
    private final int format;
    private int textureHandle;

    public Texture(int width, int height, int internalFormat, int format) {
        this.width = width;
        this.height = height;
        this.format = format;

        this.textureHandle = Gdx.gl30.glGenTexture();
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, this.textureHandle);
        Gdx.gl30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MIN_FILTER, GL30.GL_NEAREST);
        Gdx.gl30.glTexParameteri(GL30.GL_TEXTURE_2D, GL30.GL_TEXTURE_MAG_FILTER, GL30.GL_NEAREST);

        Gdx.gl30.glTexImage2D(GL30.GL_TEXTURE_2D, 0, internalFormat, width, height, 0, format, GL30.GL_UNSIGNED_BYTE, null);
    }

    public final void bind(int index) {
        Gdx.gl30.glActiveTexture(GL30.GL_TEXTURE0 + index);
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, this.textureHandle);
    }

    public final void update(ByteBuffer bytes) {
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, this.textureHandle);
        Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, this.width, this.height, this.format, GL30.GL_UNSIGNED_BYTE, bytes);
    }

    /*
    public final void update(byte[] bytes, int size) {
        BufferUtils.copy(bytes, 0, this.buffer, size);
        Gdx.gl30.glBindTexture(GL30.GL_TEXTURE_2D, this.textureHandle);
        Gdx.gl30.glTexSubImage2D(GL30.GL_TEXTURE_2D, 0, 0, 0, this.width, this.height, this.format, GL30.GL_UNSIGNED_BYTE, this.buffer);
    }

     */

    public final int getTextureHandle() {
        return textureHandle;
    }


    public void dispose() {
        Gdx.gl30.glDeleteTexture(this.textureHandle);
        this.textureHandle = 0;
    }
}

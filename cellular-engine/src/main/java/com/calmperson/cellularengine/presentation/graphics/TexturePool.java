package com.calmperson.cellularengine.presentation.graphics;

import java.util.function.Supplier;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;

public class TexturePool {

    private final Int2ObjectOpenHashMap<Texture> textures = new Int2ObjectOpenHashMap<>();

    public int createTexture(Supplier<Texture> creator) {
        Texture texture = creator.get();
        int handle = texture.getTextureHandle();
        textures.put(handle, texture);
        return handle;
    }

    public Texture get(int key) {
        return textures.get(key);
    }

    public void releaseTexture(int key) {
        Texture texture = textures.remove(key);
        if (texture != null) {
            texture.dispose();
        }
    }


    public void clear() {
        textures.values().forEach(Texture::dispose);
        textures.clear();
    }
}

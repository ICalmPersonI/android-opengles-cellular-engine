package com.calmperson.cellularengine.presentation.cache;


import it.unimi.dsi.fastutil.shorts.Short2ObjectMap;
import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class ObjectCache {

    private final Short2ObjectMap<CachedObject> cache = new Short2ObjectOpenHashMap<>();

    public CachedObject get(short id) {
        return cache.get(id);
    }

    public CachedObject getOrCreate(short id, int width, int height) {
        return cache.computeIfAbsent(id, k -> new CachedObject(width, height));
    }

    public void dispose() {
        cache.values().forEach(CachedObject::dispose);
    }

}

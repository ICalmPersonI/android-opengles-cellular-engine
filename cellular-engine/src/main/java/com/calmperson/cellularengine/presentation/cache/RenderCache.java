package com.calmperson.cellularengine.presentation.cache;


import it.unimi.dsi.fastutil.shorts.Short2ObjectOpenHashMap;

public class RenderCache {

    private final Short2ObjectOpenHashMap<ObjectCache> cache = new Short2ObjectOpenHashMap<>();

    public ObjectCache get(short id) {
        return cache.get(id);
    }

    public ObjectCache getOrCreate(short id, int width, int height) {
        return cache.computeIfAbsent(id, k -> new ObjectCache(width, height));
    }

    public void dispose() {
        cache.values().forEach(ObjectCache::dispose);
    }

    public void print() {
        StringBuilder sb = new StringBuilder();
        for (short key : cache.keySet()) {
            sb.append(key).append(", ");
        }
        System.err.println(sb);
    }

}

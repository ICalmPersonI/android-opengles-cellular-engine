package com.calmperson.cellularengine.field;

import com.calmperson.cellularengine.field.chunk.Chunk;

import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;

public class LRUCache<T extends Chunk> extends Long2ObjectLinkedOpenHashMap<T> {

    LRUCache(int size) {
        super(size, 0.75f);
    }

    @Override
    public T put(long key, T value) {
        T oldValue = super.putAndMoveToLast(key, value);
        if (size() > super.size) {
            long firstKey = firstLongKey();
            remove(firstKey).getMesh().dispose();
        }
        return oldValue;
    }
}

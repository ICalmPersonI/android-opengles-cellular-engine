package com.calmperson.cellularengine.field.chunk

internal class LRUCache(private val maxSize: Int) : LinkedHashMap<Long, Chunk>(maxSize, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, Chunk>?): Boolean {
        if (size > maxSize) {
            eldest?.value?.mesh?.dispose()
            return true
        }
        return false
    }
}
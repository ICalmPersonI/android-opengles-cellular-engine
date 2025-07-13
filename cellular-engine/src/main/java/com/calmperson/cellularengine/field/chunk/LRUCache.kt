package com.calmperson.cellularengine.field.chunk

internal class LRUCache<T : Chunk>(private val maxSize: Int) : LinkedHashMap<Long, T>(maxSize, 0.75f, true) {
    override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Long, T>?): Boolean {
        if (size > maxSize) {
            eldest?.value?.mesh?.dispose()
            return true
        }
        return false
    }
}
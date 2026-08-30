package com.calmperson.rule_registry.rule_view.cache

import android.content.Context
import com.calmperson.resources.Text
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList

internal class StringResCache(private val context: Context) {

    private val cache = ObjectArrayList<Int2ObjectOpenHashMap<String>>()

    fun getString(id: Int, text: Text): String {
        if (id >= cache.size || cache[id] == null) {
            cache.size(id + 1)
            cache.add(id, Int2ObjectOpenHashMap(5))
        }

        val instanceCache = cache[id]

        val hash = text.hashCode()
        if (!instanceCache.containsKey(hash)) {
            instanceCache.put(hash, text.asString(context))
        }

        return instanceCache.get(hash)
    }

}
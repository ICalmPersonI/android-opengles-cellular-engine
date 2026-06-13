package com.calmperson.rule_registry.rule_view.cache

import android.content.Context
import androidx.annotation.StringRes
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
import it.unimi.dsi.fastutil.objects.ObjectArrayList

internal class StringResCache(private val context: Context) {

    private val cache = ObjectArrayList<Int2ObjectOpenHashMap<String>>()

    fun getString(id: Int, @StringRes resId: Int, vararg formatArgs: Any?): String {
        if (id >= cache.size || cache[id] == null) {
            cache.size(id + 1)
            cache.add(id, Int2ObjectOpenHashMap(5))
        }

        val instanceCache = cache[id]

        val hash = hashCode(resId, formatArgs)
        if (!instanceCache.containsKey(hash)) {
            instanceCache.put(hash, loadString(resId, *formatArgs))
        }

        return instanceCache.get(hash)
    }

    private fun hashCode(resId: Int, args: Array<out Any?>): Int {
        return 31 * resId + args.contentHashCode()
    }

    private fun loadString(@StringRes resId: Int, vararg formatArgs: Any?): String {
        val mappedArgs = formatArgs.map { arg ->
            when (arg) {
                is UByte -> arg.toInt()
                is UShort -> arg.toInt()
                is UInt -> arg.toLong()
                is ULong -> arg.toString()
                else -> arg
            }
        }.toTypedArray()

        return context.resources.getString(resId, *mappedArgs)
    }


}
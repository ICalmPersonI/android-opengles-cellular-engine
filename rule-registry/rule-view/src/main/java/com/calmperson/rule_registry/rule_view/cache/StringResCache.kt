package com.calmperson.rule_registry.rule_view.cache

import android.content.Context
import androidx.annotation.StringRes
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap

internal class StringResCache(private val context: Context) {

    private val cache = Array<Int2ObjectOpenHashMap<String>?>(InstanceId.MAX_VALUE) { null }

    fun getString(instanceId: InstanceId, @StringRes resId: Int, vararg formatArgs: Any?): String {
        val id = instanceId.value

        var instanceCache = cache[id]
        if (instanceCache == null) {
            instanceCache = Int2ObjectOpenHashMap(5)
            cache[id] = instanceCache
        }

        val hash = hashCode(resId, formatArgs)

        return instanceCache.getOrPut(hash) {
            loadString(resId, *formatArgs)
        }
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
package com.calmperson.rule_registry.rule_view.cache

import android.content.Context
import androidx.annotation.StringRes
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId
import java.util.Objects

internal class StringResCache(private val context: Context) {

    private class StringWrapper(
        val hash: Int,
        val string: String
    )
    private val cache = Array<StringWrapper?>(InstanceId.MAX_VALUE) { null }

    fun getString(instanceId: InstanceId, @StringRes resId: Int, vararg formatArgs: Any?): String {
        val key = instanceId.value
        val hash = Objects.hash(instanceId, resId, *formatArgs)

        val cached = cache[key]

        if (cached != null && cached.hash == hash) {
            return cached.string
        }

        val result = loadString(resId, *formatArgs)
        cache[key] = StringWrapper(hash, result)

        return result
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
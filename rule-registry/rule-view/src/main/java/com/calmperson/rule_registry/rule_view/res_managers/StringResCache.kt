package com.calmperson.rule_registry.rule_view.res_managers

import android.content.Context
import androidx.annotation.StringRes

class StringResCache(private val context: Context, val size: Int) {

    private val cache = Array<String?>(size) { null }

    fun getString(instanceId: Int, @StringRes resId: Int, vararg formatArgs: Any?): String {
        if (cache[instanceId] != null) return cache[instanceId] ?: throw IllegalStateException()

        val mappedArgs = formatArgs.map { arg ->
            when (arg) {
                is UByte -> arg.toInt()
                is UShort -> arg.toInt()
                is UInt -> arg.toLong()
                is ULong -> arg.toString()
                else -> arg
            }
        }.toTypedArray()

        val string = context.resources.getString(resId, *mappedArgs)
        cache[instanceId] = string
        return string
    }


    fun copy(): StringResCache {
        val cpy = StringResCache(context, size)
        for (i in 0 until cache.size) {
            cpy.cache[i] = cache[i]
        }
        return cpy
    }

}
package com.calmperson.rule_registry.rule_view

import android.content.Context

class StringResManager(private val context: Context) {

    private val cache = hashMapOf<Int, String>()

    fun getString(resId: Int): String {
        return context.resources.getString(resId)
    }

    fun getString(resId: Int, vararg formatArgs: Any?): String {
        if (cache.containsKey(resId)) return cache.getValue(resId)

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
        cache[resId] = string
        return string
    }

}
package com.calmperson.rule_registry.rule_view

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat

class DrawableResManager(private val context: Context) {

    private val cache = hashMapOf<Int, Drawable>()

    fun get(@DrawableRes resId: Int): Drawable {
        if (cache.containsKey(resId)) return cache.getValue(resId)
        val drawable = ResourcesCompat.getDrawable(context.resources, resId, null) ?: throw IllegalStateException()
        cache[resId] = drawable
        return drawable.mutate()
    }
}
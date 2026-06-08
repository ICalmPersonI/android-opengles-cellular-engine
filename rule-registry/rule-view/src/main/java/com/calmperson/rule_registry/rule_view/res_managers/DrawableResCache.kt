package com.calmperson.rule_registry.rule_view.res_managers

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat

class DrawableResCache(private val context: Context, val size: Int) {

    private val cache = Array<Drawable?>(size) { null }

    fun get(instanceId: Int, @DrawableRes redId: Int): Drawable {
        if (cache[instanceId] != null) return cache[instanceId] ?: throw IllegalStateException()

        val drawable = ResourcesCompat.getDrawable(context.resources, redId, null) ?: throw IllegalStateException()
        cache[instanceId] = drawable.constantState?.newDrawable() ?: throw IllegalStateException()

        return drawable
    }

    fun copy(): DrawableResCache {
        val cpy = DrawableResCache(context, size)
        for (i in 0 until cache.size) {
            cpy.cache[i] = cache[i]
        }
        return cpy
    }
}
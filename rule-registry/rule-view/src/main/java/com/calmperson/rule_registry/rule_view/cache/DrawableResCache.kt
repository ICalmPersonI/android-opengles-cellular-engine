package com.calmperson.rule_registry.rule_view.cache

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat
import it.unimi.dsi.fastutil.objects.ObjectArrayList

internal class DrawableResCache(private val context: Context) {

    private class DrawableWrapper(
        val resId: Int,
        val drawable: Drawable
    )

    private val cache = ObjectArrayList<DrawableWrapper>()

    fun get(id: Int, @DrawableRes resId: Int): Drawable {
        if (id >= cache.size || cache[id] == null || cache[id].resId != resId) {
            val result = DrawableWrapper(resId, loadDrawable(resId))
            cache.size(id + 1)
            cache.add(id, result)
        }

        return cache[id].drawable
    }


    private fun loadDrawable(@DrawableRes id: Int): Drawable {
        return ResourcesCompat.getDrawable(context.resources, id, null) ?: throw IllegalStateException()
    }


}
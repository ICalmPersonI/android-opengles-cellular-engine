package com.calmperson.rule_registry.rule_view.cache

import android.content.Context
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.res.ResourcesCompat
import com.calmperson.rule_registry.rule_view.tree.node.InstanceId

internal class DrawableResCache(private val context: Context) {

    private class DrawableWrapper(
        val resId: Int,
        val drawable: Drawable
    )

    private val cache = Array<DrawableWrapper?>(InstanceId.MAX_VALUE) { null }

    fun get(instanceId: InstanceId, @DrawableRes resId: Int): Drawable {
        val key = instanceId.value

        val cached = cache[key]

        if (cached != null && cached.resId == resId) {
            return cached.drawable
        }

        val result = DrawableWrapper(resId, loadDrawable(resId))
        cache[key] = result

        return result.drawable
    }


    private fun loadDrawable(@DrawableRes id: Int): Drawable {
        return ResourcesCompat.getDrawable(context.resources, id, null) ?: throw IllegalStateException()
    }


}
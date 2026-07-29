package com.calmperson.cellular_field_fragment.surface_view

import android.content.Context
import android.util.AttributeSet
import android.util.Log
import android.view.SurfaceView

class CellularFieldSurfaceView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : SurfaceView(context, attrs) {

    companion object {
        private val TAG = CellularFieldSurfaceView::class.simpleName!!
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        Log.d(TAG, "Surface ATTACHED to window. Context: ${context.javaClass.simpleName}")
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        Log.d(TAG, "Surface DETACHED from window. Cleaning up...")
    }

}
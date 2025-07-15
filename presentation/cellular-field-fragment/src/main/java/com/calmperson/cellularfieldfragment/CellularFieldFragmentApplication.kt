package com.calmperson.cellularfieldfragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.GestureDetector
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.cellularengine.Constants.CHUNK_SIZE
import com.calmperson.cellularengine.field.CellularField
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CellularFieldFragmentApplication : AndroidFragmentApplication() {

    companion object {
        private val TAG = this::class.simpleName
    }

    private val viewModel: CellularFieldFragmentViewModel by viewModels(ownerProducer = { requireParentFragment() })
    private val field: CellularField by lazy {
        val config = CellularField.Config(CHUNK_SIZE)
        CellularField(
            config = config,
            spatialGrid = viewModel.getSpatialGridProvider(),
            cellDataHolder = viewModel.getCellDataHolderProvider()
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return initializeForView(field).apply {
            initListeners(this)
        }
    }

    private fun initListeners(view: View) {

        val scaleListener = ScaleGestureDetector(
            requireContext(),
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    setZoom(detector.scaleFactor)
                    return true

                }
            }
        )

        val scrollListener = GestureDetector(
            requireContext(),
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onScroll(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    dX: Float,
                    dY: Float
                ): Boolean {
                    moveCamera(dX, dY)
                    return true
                }
            }
        )

        view.setOnTouchListener(
            object : View.OnTouchListener {
                @SuppressLint("ClickableViewAccessibility")
                override fun onTouch(p0: View?, event: MotionEvent?): Boolean {
                    if (event == null) return false
                    when(viewModel.fieldMode) {
                        FieldMode.MOVE -> {
                            scaleListener.onTouchEvent(event)
                            scrollListener.onTouchEvent(event)
                        }
                        FieldMode.DRAW -> {
                            addCells(event.x, event.y, viewModel.cellBrushSize)
                        }
                        else -> {
                            removeCells(event.x, event.y, viewModel.cellBrushSize)
                        }
                    }
                    return true
                }

            }
        )
    }

    fun moveCamera(deltaX: Float, deltaY: Float) {
        field.moveCamera(deltaX, deltaY)
    }

    fun setZoom(scaleFactor: Float) {
        field.setZoom(scaleFactor)
    }

    fun addCells(screenX: Float, screenY: Float, size: Int) {
        field.onClick(screenX, screenY) { x, y ->
            viewModel.addCells(
                start = x.toInt() + -size,
                top = y.toInt() + -size,
                end = x.toInt() + size,
                bottom = y.toInt() + size
            )
        }
    }

    fun removeCells(screenX: Float, screenY: Float, size: Int) {
        field.onClick(screenX, screenY) { x, y ->
            viewModel.removeCells(
                start = x.toInt() + -size,
                top = y.toInt() + -size,
                end = x.toInt() + size,
                bottom = y.toInt() + size
            )
        }
    }

    override fun exit() {

    }

}
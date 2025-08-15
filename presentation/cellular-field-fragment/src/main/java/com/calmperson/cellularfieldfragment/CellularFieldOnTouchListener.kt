package com.calmperson.cellularfieldfragment

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import androidx.fragment.app.FragmentManager
import com.calmperson.cellularengine.presentation.CellularField

class CellularFieldOnTouchListener(
    private val viewModel: CellularFieldFragmentViewModel,
    private val field: CellularField,
    private val fragmentManager: FragmentManager,
    context: Context
) : View.OnTouchListener {

    val scaleGestureDetector = ScaleGestureDetector(
        context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                setZoom(detector.scaleFactor)
                return true
            }
        }
    )

    val gestureDetector = GestureDetector(
        context, object : GestureDetector.SimpleOnGestureListener() {
            override fun onScroll(e1: MotionEvent?, e2: MotionEvent, dX: Float, dY: Float): Boolean {
                moveCamera(dX, dY)
                return true
            }

            override fun onLongPress(e: MotionEvent) {
                openSimulationControlDialogOrCreateSimulation(e.x, e.y)
            }
        }
    )

    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        if (event == null) return false

        val x = event.x
        val y = event.y
        when (viewModel.fieldMode) {
            FieldMode.MOVE -> {
                scaleGestureDetector.onTouchEvent(event)
                gestureDetector.onTouchEvent(event)
            }

            FieldMode.DRAW -> {
                addCells(x, y, viewModel.cellBrushSize)
            }

            else -> {
                removeCells(x, y, viewModel.cellBrushSize)
            }
        }

        return true
    }

    fun openSimulationControlDialogOrCreateSimulation(screenX: Float, screenY: Float) {
        field.onClick(screenX, screenY) { worldX, worldY ->
            if (viewModel.simulationManager.get(worldX, worldY) == null) {
                openCreateNewSimulationDialog(worldX, worldY)
            } else {
                openSimulationControlDialog(worldX, worldY)
            }
        }
    }

    private fun openSimulationControlDialog(worldX: Int, worldY: Int) {
        SimulationControlDialogFragment.newInstance(
            worldX, worldY
        ).show(fragmentManager, CreateNewSimulationDialogFragment.TAG)
    }

    fun openCreateNewSimulationDialog(worldX: Int, worldY: Int) {
        CreateNewSimulationDialogFragment.newInstance(
            worldX, worldY
        ).show(fragmentManager, CreateNewSimulationDialogFragment.TAG)
    }

    private fun moveCamera(deltaX: Float, deltaY: Float) {
        field.moveCamera(deltaX, deltaY)
    }

    private fun setZoom(scaleFactor: Float) {
        field.setZoom(scaleFactor)
    }

    fun addCells(screenX: Float, screenY: Float, size: Int) {
        field.onClick(screenX, screenY) { worldX, worldY ->
            /*
            viewModel.addCells(
                start = x.toInt() + -size,
                top = y.toInt() + -size,
                end = x.toInt() + size,
                bottom = y.toInt() + size
            )

             */
        }
    }

    fun removeCells(screenX: Float, screenY: Float, size: Int) {
        field.onClick(screenX, screenY) { worldX, worldY ->
            /*
            viewModel.removeCells(
                start = x.toInt() + -size,
                top = y.toInt() + -size,
                end = x.toInt() + size,
                bottom = y.toInt() + size
            )

             */
        }
    }

}
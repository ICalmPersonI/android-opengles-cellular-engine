package com.calmperson.cellularfieldfragment

import android.content.Context
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.cellularengine.presentation.CellularField

class CellularFieldOnTouchListener(
    private val fragment: AndroidFragmentApplication,
    private val viewModel: CellularFieldFragmentViewModel,
    private val field: CellularField,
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
                openSimulationControlOrCreateSimulationDialog(e.x, e.y)
            }
        }
    )

    override fun onTouch(view: View?, event: MotionEvent?): Boolean {
        if (event == null) return false
        if (event.action == MotionEvent.ACTION_UP) {
            viewModel.selectedSimulationId = -1
        }
        val screenX = event.x
        val screenY = event.y
        when (viewModel.fieldMode) {
            FieldMode.MOVE -> {
                viewModel.selectedSimulationId.takeIf { it.toInt() != -1 }?.let {
                    move(it, screenX, screenY)
                }
                scaleGestureDetector.onTouchEvent(event)
                gestureDetector.onTouchEvent(event)
            }

            FieldMode.DRAW -> {
                addCells(screenX, screenY, viewModel.cellBrushSize)
            }

            else -> {
                removeCells(screenX, screenY, viewModel.cellBrushSize)
            }
        }

        return true
    }

    fun move(id: Short, screenX: Float, screenY: Float) {
        Gdx.app.postRunnable {
            val (x, y) = field.screenToWorld(screenX, screenY)
            fragment.runOnUiThread {
                viewModel.simulationManager.move(id, x, y)
            }
        }
    }

    fun openSimulationControlOrCreateSimulationDialog(screenX: Float, screenY: Float) {
        Gdx.app.postRunnable {
            val (x, y) = field.screenToWorld(screenX, screenY)
            fragment.runOnUiThread {

                /*
                viewModel.simulationLookupTableTripleBuffer.getActiveBuffer().get(x, y)?.let {
                    viewModel.selectedSimulationId = it.simulationId
                }

                 */


                if (viewModel.simulationLookupTableTripleBuffer.getActiveBuffer().get(x, y) == null) {
                    openCreateNewSimulationDialog(x, y)
                } else {
                    openSimulationControlDialog(x, y)
                }

            }
        }
    }

    private fun moveCamera(deltaX: Float, deltaY: Float) = Gdx.app.postRunnable {
        field.moveCamera(deltaX, deltaY)
    }

    private fun setZoom(scaleFactor: Float) = Gdx.app.postRunnable {
        field.setZoom(scaleFactor)
    }

    private fun openSimulationControlDialog(worldX: Int, worldY: Int) {
        SimulationControlDialogFragment.newInstance(
            worldX, worldY
        ).show(fragment.parentFragmentManager, CreateNewSimulationDialogFragment.TAG)
    }

    private fun openCreateNewSimulationDialog(worldX: Int, worldY: Int) {
        CreateNewSimulationDialogFragment.newInstance(
            worldX, worldY
        ).show(fragment.parentFragmentManager, CreateNewSimulationDialogFragment.TAG)
    }

    fun addCells(screenX: Float, screenY: Float, size: Int) = Gdx.app.postRunnable {
        fragment.runOnUiThread {
            val (worldX, worldY) = field.screenToWorld(screenX, screenY)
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

    fun removeCells(screenX: Float, screenY: Float, size: Int) = Gdx.app.postRunnable  {
        fragment.runOnUiThread {
            val (worldX, worldY) = field.screenToWorld(screenX, screenY)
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
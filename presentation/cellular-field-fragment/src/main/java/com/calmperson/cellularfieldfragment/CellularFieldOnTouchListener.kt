package com.calmperson.cellularfieldfragment

import android.content.Context
import android.util.Log
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import com.badlogic.gdx.Gdx
import com.badlogic.gdx.backends.android.AndroidFragmentApplication
import com.calmperson.render.CellularField

public class CellularFieldOnTouchListener(
    private val fragment: AndroidFragmentApplication,
    private val viewModel: CellularFieldFragmentViewModel,
    private val field: CellularField,
    context: Context
) : View.OnTouchListener {

    public companion object {
        private val TAG = CellularFieldOnTouchListener::class.simpleName
    }

    public val scaleGestureDetector: ScaleGestureDetector = ScaleGestureDetector(
        context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                setZoom(detector.scaleFactor)
                return true
            }
        }
    )

    public val gestureDetector: GestureDetector = GestureDetector(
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
            viewModel.releaseInputBuffers()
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
                putCells(screenX, screenY)
            }

            else -> {
            }
        }

        return true
    }

    public fun move(id: Short, screenX: Float, screenY: Float) {
        Gdx.app.postRunnable {
            val (x, y) = field.screenToWorld(screenX, screenY)
            fragment.runOnUiThread {
                viewModel.simulationBoundsManager.move(id, x, y)
            }
        }
    }

    public fun openSimulationControlOrCreateSimulationDialog(screenX: Float, screenY: Float) {
        Gdx.app.postRunnable {
            val (x, y) = field.screenToWorld(screenX, screenY)
            fragment.runOnUiThread {

                val bounds = viewModel.simulationBoundsManager.get(x, y)

                /*
                if (bounds != null) {
                    viewModel.selectedSimulationId = bounds.simulationId
                }
                 */

                if (bounds != null) {
                    openSimulationControlDialog(x, y)
                } else {
                    openCreateNewSimulationDialog(x, y)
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
        ).show(fragment.parentFragmentManager, TAG)
    }

    private fun openCreateNewSimulationDialog(worldX: Int, worldY: Int) {
        CreateNewSimulationDialogFragment.newInstance(
            worldX, worldY
        ).show(fragment.parentFragmentManager, TAG)
    }

    private fun putCells(screenX: Float, screenY: Float) = Gdx.app.postRunnable {
        if (field.getZoom() > 1f) {
            fragment.runOnUiThread {
                Log.i(
                    CellularFieldOnTouchListener::class.simpleName,
                    "Drawing is not possible at a scale larger than 1:1.",
                )
            }
            return@postRunnable
        }

        val (worldX, worldY) = field.screenToWorld(screenX, screenY)
        fragment.runOnUiThread {
            viewModel.putCells(worldX, worldY)
        }
    }

}
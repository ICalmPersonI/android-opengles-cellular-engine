package com.calmperson.cellularengine.field.grid

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.GL20
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.glutils.ShaderProgram
import com.calmperson.cellularengine.Utils.toRgb

internal sealed class GridRenderer(
    private val context: Context
) {

    data class Context(
        val camera: OrthographicCamera,
        val grid: Grid,
        val shader: ShaderProgram,
        val color: Color,
        val cellSize: Float
    )

    abstract fun render()

    protected fun setUniformMatrix() = with(context) {
        shader.bind()
        shader.setUniformMatrix("u_projTrans", camera.combined)
    }

    protected fun renderCells(alpha: Float, lineWidth: Float) = with(context) {
        val (r, g, b) = color.toRgb()
        grid.updateGrid(camera, cellSize)
        shader.setUniformf("u_color", r, g, b, alpha)
        Gdx.gl.glLineWidth(lineWidth)
        grid.mesh.render(shader, GL20.GL_LINES)
    }

    protected fun renderChunkBorders(alpha: Float, lineWidth: Float) = with(context) {
        val (r, g, b) = color.toRgb()
        grid.updateBorders(camera, cellSize)
        shader.setUniformf("u_color", r, g, b, alpha)
        Gdx.gl.glLineWidth(lineWidth)
        grid.border.render(shader, GL20.GL_LINES)
    }

    class Full(context: Context) : GridRenderer(context) {
        companion object {
            const val MAX_CAMERA_ZOOM = 3f
            private const val CELL_COLOR_ALPHA = 0.2f
            private const val CELL_LINE_WIDTH = 1f
            private const val CHUNK_COLOR_ALPHA = 0.8f
            private const val CHUNK_LINE_WIDTH = 1.3f
        }

        override fun render() {
            setUniformMatrix()
            renderCells(CELL_COLOR_ALPHA, CELL_LINE_WIDTH)
            renderChunkBorders(CHUNK_COLOR_ALPHA, CHUNK_LINE_WIDTH)
        }

    }

    class OnlyBorder(context: Context) : GridRenderer(context) {
        companion object {
            const val MAX_CAMERA_ZOOM = 6f
            private const val CHUNK_COLOR_ALPHA = 0.4f
            private const val CHUNK_LINE_WIDTH = 1f
        }

        override fun render() {
            setUniformMatrix()
            renderChunkBorders(CHUNK_COLOR_ALPHA, CHUNK_LINE_WIDTH)
        }

    }

    class None(context: Context) : GridRenderer(context) {
        override fun render() { }
    }
}
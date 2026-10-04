package com.calmperson.renderer.renderer.spatial_grid_input_buffer

import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.GlObject
import com.calmperson.api.gl.gl_object.geomenty.UnitQuad
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.renderer.lookup_color_texture.LookupColorTexture
import com.calmperson.spatial_grid.api.SpatialGridBounds
import com.calmperson.spatial_grid.api.SpatialGridInputBuffer
import kotlin.math.max
import kotlin.math.min

internal class SpatialGridInputBufferRendererImpl(
    private val textureFactory: (Int, Int) -> Texture,
    private val unitQuad: UnitQuad,
    private val shaderProgram: ShaderProgram,
    private val deferredDeletionQueue: DeferredDeletionQueue
) : SpatialGridInputBufferRenderer {

    private companion object {

        const val COLOR_LUT_TEXTURE_BIND_INDEX = 3
        const val COLOR_INDICES_TEXTURE_BIND_INDEX = 2
        const val COLOR_INDICES_MASK_TEXTURE_BIND_INDEX = 1

        const val U_PROJ_TRANS = "u_projTrans"
        const val U_COLOR_LUT_TEXTURE = "u_colorLutTexture"
        const val U_COLOR_INDICES_TEXTURE = "u_colorIndicesTexture"
        const val U_COLOR_INDICES_MASK_TEXTURE = "u_colorIndicesMaskTexture"
        const val U_OFFSET = "u_offset"
        const val U_SIZE = "u_size"
    }

    private var colorIndicesTexture: Texture = textureFactory.invoke(16, 16)
    private var colorIndicesMaskTexture: Texture = textureFactory.invoke(16, 16)

    override fun draw(
        visibleTileBounds: IntArray, bounds: SpatialGridBounds,
        orthographicCamera: OrthographicCamera, inputBuffer: SpatialGridInputBuffer,
        lookupColorTexture: LookupColorTexture,
        tileSize: Int
    ) {
        if (inputBuffer.isEmpty()) return

        if (colorIndicesTexture.width != tileSize) {
            deferredDeletionQueue.enqueue(colorIndicesTexture)
            colorIndicesTexture = textureFactory.invoke(tileSize, tileSize)
        }

        if (colorIndicesMaskTexture.width != tileSize) {
            deferredDeletionQueue.enqueue(colorIndicesMaskTexture)
            colorIndicesMaskTexture = textureFactory.invoke(tileSize, tileSize)
        }

        unitQuad.bind()
        shaderProgram.bind()

        val minTileX = max(visibleTileBounds[0] - bounds.minTileX, 0)
        val maxTileX = min(visibleTileBounds[1] - bounds.minTileX, bounds.widthInTiles - 1)
        val minTileY = max(visibleTileBounds[2] - bounds.minTileY, 0)
        val maxTileY = min(visibleTileBounds[3] - bounds.minTileY, bounds.heightInTiles - 1)

        shaderProgram.setUniformProjectMat(U_PROJ_TRANS, orthographicCamera)
        shaderProgram.setUniform1i(U_COLOR_LUT_TEXTURE, COLOR_LUT_TEXTURE_BIND_INDEX)
        shaderProgram.setUniform1i(U_COLOR_INDICES_TEXTURE, COLOR_INDICES_TEXTURE_BIND_INDEX)
        shaderProgram.setUniform1i(U_COLOR_INDICES_MASK_TEXTURE, COLOR_INDICES_MASK_TEXTURE_BIND_INDEX)

        lookupColorTexture.bind(COLOR_LUT_TEXTURE_BIND_INDEX)
        var tileX = minTileX
        while (tileX <= maxTileX) {

            var tileY = minTileY
            while (tileY <= maxTileY) {
                val tile = inputBuffer.getTile(tileX, tileY)
                val mask = inputBuffer.getTileVisibilityMask(tileX, tileY)

                if (tile != null && mask != null) {
                    colorIndicesTexture.bind()
                    colorIndicesTexture.write(0, 0, tileSize, tileSize, tile)
                    colorIndicesMaskTexture.bind()
                    colorIndicesMaskTexture.write(0, 0, tileSize, tileSize, mask)

                    val xOffset = (bounds.minTileX + tileX) * tileSize
                    val yOffset = (bounds.minTileY + tileY) * tileSize
                    shaderProgram.setUniform2f(U_OFFSET, xOffset.toFloat(), yOffset.toFloat())
                    shaderProgram.setUniform2f(U_SIZE, tileSize.toFloat(), tileSize.toFloat())

                    colorIndicesTexture.bind(COLOR_INDICES_TEXTURE_BIND_INDEX)
                    colorIndicesMaskTexture.bind(COLOR_INDICES_MASK_TEXTURE_BIND_INDEX)
                    unitQuad.draw()
                }
                tileY++
            }
            tileX++

        }

    }

    override fun release(): Array<GlObject> = arrayOf(unitQuad, colorIndicesTexture, shaderProgram)

}
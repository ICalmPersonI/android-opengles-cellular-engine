package com.calmperson.renderer

import com.calmperson.api.gl.gl_object.factory.GlObjectFactory
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.deferred_deletion_queue.DeferredDeletionQueue
import com.calmperson.api.gl.gl_object.context.GlContextStatus
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.layout.api.SpatialGridBoundsProvider
import com.calmperson.renderer.api.CellularFieldRenderer
import com.calmperson.renderer.lookup_color_texture.LookupColorTextureImpl
import com.calmperson.renderer.native_ops.api.TextBuilder
import com.calmperson.renderer.renderer.procedural_grid.ProceduralGridRendererImpl
import com.calmperson.renderer.renderer.spatial_grid.SpatialGridRendererImpl
import com.calmperson.renderer.renderer.spatial_grid_frame.SpatialGridFrameRendererImpl
import com.calmperson.renderer.renderer.spatial_grid_input_buffer.SpatialGridInputBufferRendererImpl
import com.calmperson.renderer.renderer.text.TextRendererImpl
import com.calmperson.spatial_grid.api.SpatialGridInstanceProvider
import com.calmperson.spatial_grid.api.tile.TileSize
import kotlinx.coroutines.flow.MutableSharedFlow

object CellularFieldRendererFactory {

    private const val COLOR_LUT_TEXTURE_WIDTH = 256
    private const val COLOR_LUT_TEXTURE_HEIGHT = 1
    private const val MAX_TEXT_LENGTH = 1024

    fun create(
        onRenderGlContext: OnRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        deferredDeletionQueue: DeferredDeletionQueue,
        glObjectFactory: GlObjectFactory,
        worldCamera: OrthographicCamera,
        debugCamera: OrthographicCamera,

        textBuilder: TextBuilder,

        spatialGridInstanceProvider: SpatialGridInstanceProvider,
        spatialGridBoundsProvider: SpatialGridBoundsProvider,
        tileSize: TileSize,

        contextStatusSharedFlow: MutableSharedFlow<GlContextStatus>
    ): CellularFieldRenderer = CellularFieldRendererImpl(
        onRenderGlContext = onRenderGlContext,
        onRenderGlContextScope = onRenderGlContextScope,
        deferredDeletionQueue = deferredDeletionQueue,
        glObjectFactory = glObjectFactory,
        worldCamera = worldCamera,
        debugCamera = debugCamera,

        spatialGridInstanceProvider = spatialGridInstanceProvider,
        spatialGridBoundsProvider = spatialGridBoundsProvider,

        lookupColorTexture = LookupColorTextureImpl(
            texture = glObjectFactory.createTexture(
                COLOR_LUT_TEXTURE_WIDTH, COLOR_LUT_TEXTURE_HEIGHT,
                Texture.InternalFormat.GL_RGBA8UI, Texture.Format.GL_RGBA_INTEGER
            )
        ),
        proceduralGridRenderer = ProceduralGridRendererImpl(
            fullScreenQuad = glObjectFactory.createFullScreenQuad(),
            shaderProgram = glObjectFactory.loadShaderProgram(
                vertexPath = "/shaders/procedural_grid_vertex.glsl",
                fragmentPath = "/shaders/procedural_grid_fragment.glsl",
            )
        ),
        spatialGridRenderer = SpatialGridRendererImpl(
            unitQuad = glObjectFactory.createUnitQuad(),
            shaderProgram = glObjectFactory.loadShaderProgram(
                vertexPath = "/shaders/spatial_grid_region_vertex.glsl",
                fragmentPath = "/shaders/spatial_grid_region_fragment.glsl"
            )
        ),
        spatialGridFrameRenderer = SpatialGridFrameRendererImpl(
            rectFrame = glObjectFactory.createRectFrame(),
            shaderProgram = glObjectFactory.loadShaderProgram(
                vertexPath = "/shaders/spatial_grid_frame_vertex.glsl",
                fragmentPath = "/shaders/spatial_grid_frame_fragment.glsl"
            )
        ),
        spatialGridInputBufferRenderer = SpatialGridInputBufferRendererImpl(
            unitQuad = glObjectFactory.createUnitQuad(),
            shaderProgram = glObjectFactory.loadShaderProgram(
                vertexPath = "/shaders/spatial_grid_region_vertex.glsl",
                fragmentPath = "/shaders/spatial_grid_region_fragment.glsl"
            ),
            texture = glObjectFactory.createTexture(
                tileSize.size, tileSize.size,
                Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
            )
        ),
        textRenderer = TextRendererImpl(
            unitQuad = glObjectFactory.createUnitQuad(),
            shaderProgram = glObjectFactory.loadShaderProgram(
                vertexPath = "/shaders/text_vertex.glsl",
                fragmentPath = "/shaders/text_fragment.glsl"
            ),
            textBuilder = textBuilder,
            texture = glObjectFactory.createTexture(
                width = MAX_TEXT_LENGTH,
                height = TextBuilder.CHAR_HEIGHT,
                internalFormat = Texture.InternalFormat.GL_R8UI,
                format = Texture.Format.GL_RED_INTEGER
            )
        ),
        tileSize = tileSize,
        contextStatusSharedFlow = contextStatusSharedFlow
    )

    private fun GlObjectFactory.loadShaderProgram(
        vertexPath: String,
        fragmentPath: String
    ): ShaderProgram {
        val vertexCode = readResourceFile(vertexPath)
        val fragmentCode = readResourceFile(fragmentPath)
        return createShaderProgram(vertexCode, fragmentCode)
    }

    private fun readResourceFile(path: String): String {
        val resource = object {}.javaClass.getResource(path)
            ?: throw IllegalArgumentException("Resource not found: $path")
        return resource.readText()
    }
}
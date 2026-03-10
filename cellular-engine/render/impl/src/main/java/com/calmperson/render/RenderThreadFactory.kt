package com.calmperson.render

import com.calmperson.api.gl.allocator.GlObjectAllocator
import com.calmperson.api.gl.camera.OrthographicCamera
import com.calmperson.api.gl.coroutine_scope.OnRenderGlContextScope
import com.calmperson.api.gl.gl_object.context.OnRenderGlContext
import com.calmperson.api.gl.gl_object.shader_program.ShaderProgram
import com.calmperson.api.gl.gl_object.texture.Texture
import com.calmperson.layout.api.SpatialGridBoundsProvider
import com.calmperson.render.api.RenderThread
import com.calmperson.render.lookup_color_texture.LookupColorTextureImpl
import com.calmperson.render.native_ops.api.TextBuilder
import com.calmperson.render.renderer.procedural_grid.ProceduralGridRendererImpl
import com.calmperson.render.renderer.spatial_grid.SpatialGridRendererImpl
import com.calmperson.render.renderer.spatial_grid_frame.SpatialGridFrameRendererImpl
import com.calmperson.render.renderer.spatial_grid_input_buffer.SpatialGridInputBufferRendererImpl
import com.calmperson.render.renderer.text.TextRendererImpl
import com.calmperson.spatial_grid.api.SpatialGridInstanceProvider
import com.calmperson.spatial_grid.api.tile.TileSize

object RenderThreadFactory {


    private val TILE_SIZE: TileSize = TileSize(256)
    private const val COLOR_LUT_TEXTURE_WIDTH = 256
    private const val COLOR_LUT_TEXTURE_HEIGHT = 1
    private const val MAX_TEXT_LENGTH = 1024

    fun create(
        onRenderGlContext: OnRenderGlContext,
        onRenderGlContextScope: OnRenderGlContextScope,
        glObjectAllocator: GlObjectAllocator,
        worldCamera: OrthographicCamera,
        debugCamera: OrthographicCamera,

        textBuilder: TextBuilder,

        spatialGridInstanceProvider: SpatialGridInstanceProvider,
        spatialGridBoundsProvider: SpatialGridBoundsProvider,
    ): RenderThread = RenderThreadImpl(
        onRenderGlContext = onRenderGlContext,
        onRenderGlContextScope = onRenderGlContextScope,
        glObjectAllocator = glObjectAllocator,
        worldCamera = worldCamera,
        debugCamera = debugCamera,

        spatialGridInstanceProvider = spatialGridInstanceProvider,
        spatialGridBoundsProvider = spatialGridBoundsProvider,

        lookupColorTexture = LookupColorTextureImpl(
            texture = glObjectAllocator.createTexture(
                COLOR_LUT_TEXTURE_WIDTH, COLOR_LUT_TEXTURE_HEIGHT,
                Texture.InternalFormat.GL_RGBA8UI, Texture.Format.GL_RGBA_INTEGER
            )
        ),
        proceduralGridRenderer = ProceduralGridRendererImpl(
            fullScreenQuad = glObjectAllocator.createFullScreenQuad(),
            shaderProgram = glObjectAllocator.loadShaderProgram(
                vertexPath = "/shaders/procedural_grid_vertex.glsl",
                fragmentPath = "/shaders/procedural_grid_fragment.glsl",
            )
        ),
        spatialGridRenderer = SpatialGridRendererImpl(
            unitQuad = glObjectAllocator.createUnitQuad(),
            shaderProgram = glObjectAllocator.loadShaderProgram(
                vertexPath = "/shaders/spatial_grid_region_vertex.glsl",
                fragmentPath = "/shaders/spatial_grid_region_fragment.glsl"
            )
        ),
        spatialGridFrameRenderer = SpatialGridFrameRendererImpl(
            rectFrame = glObjectAllocator.createRectFrame(),
            shaderProgram = glObjectAllocator.loadShaderProgram(
                vertexPath = "/shaders/spatial_grid_frame_vertex.glsl",
                fragmentPath = "/shaders/spatial_grid_frame_fragment.glsl"
            )
        ),
        spatialGridInputBufferRenderer = SpatialGridInputBufferRendererImpl(
            unitQuad = glObjectAllocator.createUnitQuad(),
            shaderProgram = glObjectAllocator.loadShaderProgram(
                vertexPath = "/shaders/spatial_grid_region_vertex.glsl",
                fragmentPath = "/shaders/spatial_grid_region_fragment.glsl"
            ),
            texture = glObjectAllocator.createTexture(
                TILE_SIZE.size, TILE_SIZE.size,
                Texture.InternalFormat.GL_R8UI, Texture.Format.GL_RED_INTEGER
            )
        ),
        textRenderer = TextRendererImpl(
            unitQuad = glObjectAllocator.createUnitQuad(),
            shaderProgram = glObjectAllocator.loadShaderProgram(
                vertexPath = "/shaders/text_vertex.glsl",
                fragmentPath = "/shaders/text_fragment.glsl"
            ),
            textBuilder = textBuilder,
            texture = glObjectAllocator.createTexture(
                width = MAX_TEXT_LENGTH,
                height = TextBuilder.CHAR_HEIGHT,
                internalFormat = Texture.InternalFormat.GL_R8UI,
                format = Texture.Format.GL_RED_INTEGER
            )
        ),
        tileSize = TILE_SIZE
    )

    private fun GlObjectAllocator.loadShaderProgram(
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
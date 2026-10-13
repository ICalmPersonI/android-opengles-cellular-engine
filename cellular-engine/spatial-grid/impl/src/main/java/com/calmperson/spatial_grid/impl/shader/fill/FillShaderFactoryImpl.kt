package com.calmperson.spatial_grid.impl.shader.fill

import com.calmperson.spatial_grid.api.shader.fill.FillShader
import com.calmperson.spatial_grid.api.shader.fill.FillShaderFactory

object FillShaderFactoryImpl : FillShaderFactory {

    private val VERTEX_SHADER = run {
        val resource = object {}.javaClass.getResource("/shaders/base_vertex.glsl")
            ?: throw IllegalArgumentException("Resource not found: /shaders/base_vertex.glsl")
        resource.readText()
    }

    override fun create(fragmentShader: String): FillShader {
        return FillShaderImpl(
            vertex = VERTEX_SHADER,
            fragment = fragmentShader
        )
    }

}
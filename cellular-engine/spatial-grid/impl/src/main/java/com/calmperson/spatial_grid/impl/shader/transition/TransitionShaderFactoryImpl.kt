package com.calmperson.spatial_grid.impl.shader.transition

import com.calmperson.spatial_grid.api.shader.transition.TransitionShaderFactory
import com.calmperson.spatial_grid.api.shader.transition.TransitionShader

object TransitionShaderFactoryImpl : TransitionShaderFactory {

    private val VERTEX_SHADER = run {
        val resource = object {}.javaClass.getResource("/shaders/base_vertex.glsl")
            ?: throw IllegalArgumentException("Resource not found: /shaders/base_vertex.glsl")
        resource.readText()
    }

    override fun create(fragmentShader: String): TransitionShader {
        return TransitionShaderImpl(
            vertex = VERTEX_SHADER,
            fragment = fragmentShader
        )
    }

}
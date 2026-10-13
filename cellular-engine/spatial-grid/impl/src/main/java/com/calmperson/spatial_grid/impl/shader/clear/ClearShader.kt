package com.calmperson.spatial_grid.impl.shader.clear

class ClearShader {
    val vertex = run {
        val resource = object {}.javaClass.getResource("/shaders/base_vertex.glsl")
            ?: throw IllegalArgumentException("Resource not found: /shaders/base_vertex.glsl")
        resource.readText()
    }
    val fragment = run {
        val resource = object {}.javaClass.getResource("/shaders/clear_fragment.glsl")
            ?: throw IllegalArgumentException("Resource not found: /shaders/clear_fragment.glsl")
        resource.readText()
    }
}
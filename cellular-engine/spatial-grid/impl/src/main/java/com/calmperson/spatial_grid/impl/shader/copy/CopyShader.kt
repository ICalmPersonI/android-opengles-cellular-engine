package com.calmperson.spatial_grid.impl.shader.copy

class CopyShader {
    val vertex = run {
        val resource = object {}.javaClass.getResource("/shaders/base_vertex.glsl")
            ?: throw IllegalArgumentException("Resource not found: /shaders/base_vertex.glsl")
        resource.readText()
    }
    val fragment = run {
        val resource = object {}.javaClass.getResource("/shaders/copy_fragment.glsl")
            ?: throw IllegalArgumentException("Resource not found: /shaders/copy_fragment.glsl")
        resource.readText()
    }
}
package com.calmperson.spatial_grid.impl.shader.transition

import com.calmperson.spatial_grid.api.shader.transition.TransitionShader

internal class TransitionShaderImpl(
    override val vertex: String,
    override val fragment: String
) : TransitionShader
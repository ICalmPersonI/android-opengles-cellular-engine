package com.calmperson.spatial_grid.api.shader.transition

interface TransitionShaderFactory {
    /**
     * Defines the required structure of a transition fragment shader.
     *
     * The shader must conform to the structure below. All declarations,
     * output locations, and output assignments are mandatory.
     * Only the transition logic marked for implementation may be changed.
     *
     * ```glsl
     * #version 300 es
     * precision highp int;
     * // TODO: Declare `precision highp float;` if floating-point computations are needed.
     *
     * uniform highp usampler2D u_gridState; // Texture containing the current state
     * uniform highp uint u_transition;      // Global transition counter
     * uniform highp ivec2 u_size;           // SpatialGrid dimensions (width, height)
     *
     * // Output targets for the main and view buffers.
     * layout(location = 0) out uvec4 fragColor0;
     * layout(location = 1) out uvec4 fragColor1;
     *
     * // TODO: Optional variables, constants, and functions may be declared.
     *
     * void main() {
     *     uint result = 0u;
     *
     *     // TODO: Implement the transition logic.
     *     // The result must be in the range [0, 255].
     *
     *     fragColor0 = uvec4(result, 0u, 0u, 0u);
     *     fragColor1 = uvec4(result, 0u, 0u, 0u);
     * }
     * ```
     *
     * Requirements:
     * - The shader must conform to the required structure above.
     * - `u_gridState` provides access to the state being processed.
     * - `u_transition` can be used to implement transition-dependent or periodic logic,
     *   such as executing an action every N transitions.
     * - `u_size` provides the SpatialGrid dimensions.
     * - Both output targets must be written in the same shader pass.
     * - The computed result must be an unsigned integer in the range [0, 255].
     * - The result must be written to the red channel of both output
     *   targets; the green, blue, and alpha channels must be zero.
     */
    fun create(fragmentShader: String): TransitionShader
}
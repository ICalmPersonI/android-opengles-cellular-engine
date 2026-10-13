#version 300 es
precision mediump float;
precision highp int;

uniform highp usampler2D u_gridState;

// Two output targets for the main and view buffers; writing to both at once is cheaper than doing it separately.
layout(location = 0) out uvec4 fragColor0;
layout(location = 1) out uvec4 fragColor1;

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy);

    fragColor0 = texelFetch(u_gridState, coord, 0);
    fragColor1 = texelFetch(u_gridState, coord, 0);
}
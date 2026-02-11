#version 300 es

uniform lowp usampler2D u_tile;
uniform lowp usampler2D u_filterMask;

uniform uint u_emptyCellValue;

out uvec4 fragColor;

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy);

    uvec4 value = texelFetch(u_filterMask, coord, 0);

    if (value.r == u_emptyCellValue) {
        fragColor = texelFetch(u_tile, coord, 0);
    } else {
        fragColor = value;
    }
}
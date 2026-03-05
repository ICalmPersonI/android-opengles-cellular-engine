#version 300 es

uniform lowp usampler2D u_values;

out uvec4 fragColor;

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy);

    uint self = texelFetch(u_values, coord, 0).r;

    uint nw = texelFetch(u_values, ivec2(coord + ivec2(-1, -1)), 0).r;
    uint n = texelFetch(u_values, ivec2(coord + ivec2(0, -1)), 0).r;
    uint ne = texelFetch(u_values, ivec2(coord + ivec2(1, -1)), 0).r;

    uint  w = texelFetch(u_values, ivec2(coord + ivec2(-1, 0)), 0).r;
    uint  e = texelFetch(u_values, ivec2(coord + ivec2(1, 0)), 0).r;

    uint sw = texelFetch(u_values, ivec2(coord + ivec2(-1, 1)), 0).r;
    uint  s = texelFetch(u_values, ivec2(coord + ivec2(0, 1)), 0).r;
    uint se = texelFetch(u_values, ivec2(coord + ivec2(1, 1)), 0).r;

    uint result = 0u;

    //rule_block

    fragColor = uvec4(result & 0xFFu, 0u, 0u, 0u);
}
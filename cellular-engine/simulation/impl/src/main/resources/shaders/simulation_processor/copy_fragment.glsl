#version 300 es

uniform lowp usampler2D u_values;

out uvec4 fragColor;

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy);
    fragColor = texelFetch(u_values, coord, 0);
}
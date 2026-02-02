#version 300 es
precision highp float;

uniform highp usampler2D u_values;
uniform vec4 u_textColor;

in vec2 v_texCoord;
out vec4 fragColor;

const vec4 transparentBg = vec4(0.0, 0.0, 0.0, 0.0);

void main() {
    ivec2 size = textureSize(u_values, 0);
    ivec2 coord = ivec2(v_texCoord * vec2(size));

    uint value = texelFetch(u_values, coord, 0).r;
    if (value == 0u) {
        fragColor = transparentBg;
    } else {
        fragColor = u_textColor;
    }
}
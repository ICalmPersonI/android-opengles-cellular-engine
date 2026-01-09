#version 310 es
precision highp float;

uniform sampler2D u_colorLutTexture;
uniform sampler2D u_colorIndicesTexture;

in vec2 v_texCoord;
out vec4 fragColor;

void main() {
    float index = texture(u_colorIndicesTexture, v_texCoord).r;
    vec4 color = texture(u_colorLutTexture, vec2(index, 0.5));
    fragColor = color;
}
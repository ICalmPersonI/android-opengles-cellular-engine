#version 310 es
precision highp float;

uniform highp usampler2D u_colorLutTexture;
uniform highp usampler2D u_colorIndicesTexture;

in vec2 v_texCoord;
out vec4 fragColor;

void main() {
    ivec2 size = textureSize(u_colorIndicesTexture, 0);
    ivec2 coord = ivec2(v_texCoord * vec2(size));

    uint index = texelFetch(u_colorIndicesTexture, coord, 0).r;
    uvec4 color = texelFetch(u_colorLutTexture, ivec2(index, 0), 0);

    fragColor = vec4(color) / 255.0;
}
#version 300 es
precision highp float;

in vec2 a_position;

out vec2 v_texCoord;

uniform mat4 u_projTrans;

uniform vec2 u_offset;
uniform vec2 u_size;
uniform float u_textLen;
uniform float u_scale;

void main() {
    vec2 worldPos = a_position * vec2(u_textLen, u_size.y + 4.0) * u_scale + u_offset;
    gl_Position = u_projTrans * vec4(worldPos, 0.0, 1.0);
    v_texCoord = a_position * vec2(u_textLen / u_size.x, 1.0);
}
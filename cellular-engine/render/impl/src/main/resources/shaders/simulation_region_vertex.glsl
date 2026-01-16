#version 310 es
precision highp float;

in vec2 a_position;

out vec2 v_texCoord;

uniform mat4 u_projTrans;

uniform vec2 u_offset;
uniform vec2 u_size;

uniform vec2 u_texOffset;
uniform vec2 u_texScale;

void main() {
    vec2 worldPos = a_position * u_size + u_offset;
    gl_Position = u_projTrans * vec4(worldPos, 0.0, 1.0);
    v_texCoord = a_position * u_texScale + u_texOffset;
}
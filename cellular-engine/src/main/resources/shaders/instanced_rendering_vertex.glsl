#version 300 es
#ifdef GL_ES
precision mediump float;
#endif

in vec4 a_position;
in vec2 i_offset;
in vec4 i_color;

out vec4 v_color;

uniform mat4 u_projTrans;

void main () {
    v_color = i_color;
    gl_Position = u_projTrans * (a_position + vec4(i_offset, 0.0, 0.0));
}
#version 310 es

precision highp float;

in vec3 a_position;
in vec4 a_color;

uniform mat4 u_projTrans;

out vec4 color;

void main() {
    gl_Position = u_projTrans * vec4(a_position, 1.0);
    color = a_color;
}
#version 300 es
#ifdef GL_ES
precision mediump float;
#endif

precision mediump float;

in vec4 v_color;

out vec4 FragColor;


void main () {
    FragColor = v_color;
}
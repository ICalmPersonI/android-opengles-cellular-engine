#version 310 es

precision lowp float;

uniform vec4 u_lineColor;

out vec4 fragColor;

void main() {
    fragColor = u_lineColor;
}
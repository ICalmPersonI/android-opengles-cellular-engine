#version 310 es

precision lowp float;

in vec4 color;

out vec4 fragColor;

void main() {
    fragColor = color;
}
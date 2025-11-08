#version 310 es

precision mediump float;

in vec2 a_position;

uniform vec2 cameraOffset;
uniform float cameraScale;

out vec2 fragPosWorld;

void main() {
    fragPosWorld = a_position / cameraScale + cameraOffset;
    gl_Position = vec4(a_position, 0.0, 1.0);
}
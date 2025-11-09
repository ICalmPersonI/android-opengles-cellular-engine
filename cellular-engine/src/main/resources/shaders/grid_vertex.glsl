#version 310 es

precision mediump float;

in vec2 a_position;

uniform float u_cameraZoom;
//uniform float u_lineWidth;
uniform vec2 u_cameraOffset;
uniform vec2 u_viewport;
uniform mat4 u_projTrans;

out vec2 fragPosWorld;

void main() {
    fragPosWorld = a_position * (u_viewport * u_cameraZoom) + u_cameraOffset;
    gl_Position = u_projTrans * vec4(fragPosWorld, 0.0, 1.0);
}
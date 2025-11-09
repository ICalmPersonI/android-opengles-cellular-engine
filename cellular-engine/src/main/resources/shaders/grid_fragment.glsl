#version 310 es

precision mediump float;

out vec4 fragColor;
in vec2 fragPosWorld;

uniform float u_cellSize;
uniform float u_lineThickness;
uniform vec3 u_lineColor;

const vec4 transparentBg = vec4(0.0, 0.0, 0.0, 0.0);

void main() {
    float modX = mod(fragPosWorld.x, u_cellSize);
    float modY = mod(fragPosWorld.y, u_cellSize);

    if (modX < u_lineThickness || modY < u_lineThickness) {
        fragColor = vec4(u_lineColor, 1.0);
    } else {
        fragColor = transparentBg;
    }
}
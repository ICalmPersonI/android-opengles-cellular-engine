#version 310 es

precision mediump float;

out vec4 fragColor;
in vec2 fragPosWorld;

uniform int u_cellSize;
uniform vec3 u_lineColor;

const vec4 transparentBg = vec4(0.0, 0.0, 0.0, 0.0);

void main() {
    uint worldX = uint(abs(fragPosWorld.x));
    uint worldY = uint(abs(fragPosWorld.y));

    uint cellSize = uint(u_cellSize);

    if (worldX % cellSize == 0u || worldY % cellSize == 0u) {
        fragColor = vec4(u_lineColor, 1.0);
    } else {
        fragColor = transparentBg;
    }
}
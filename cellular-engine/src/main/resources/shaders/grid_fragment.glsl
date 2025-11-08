#version 310 es

precision mediump float;

out vec4 fragColor;
in vec2 fragPosWorld;

uniform float cameraScale;
uniform float gridSizePx;
uniform float lineWidthPx;
uniform vec3 lineColor;
uniform vec3 bgColor;

void main() {
    float gridPixelSize = gridSizePx;
    if (cameraScale < 1.0) {
        gridPixelSize *= 1.0 / cameraScale;
    }

    vec2 fragPosScreen = fragPosWorld * cameraScale;

    vec2 grid = abs(fract(fragPosScreen / gridPixelSize) - 0.5);
    float dist = min(grid.x, grid.y) * gridPixelSize;

    float lineWidthScreen = lineWidthPx;

    float alpha = smoothstep(lineWidthScreen, 0.0, dist);

    vec3 color = mix(bgColor, lineColor, alpha);
    fragColor = vec4(color, 1.0);
}
#version 300 es

precision highp float;

in vec2 a_position;
in float a_edgeFlag;

uniform mat4 u_projTrans;

uniform vec2 u_offset;
uniform vec2 u_size;
uniform float u_lineThickness;

void main() {
    vec2 worldPos = a_position * u_size + u_offset;

    float innerScaleX = 1.0 - (2.0 * u_lineThickness / u_size.x);
    float innerScaleY = 1.0 - (2.0 * u_lineThickness / u_size.y);
    vec2 innerScale = vec2(innerScaleX, innerScaleY);

    if (a_edgeFlag > 0.5) {
        vec2 center = u_offset + u_size * 0.5;
        worldPos = center + (worldPos - center) * innerScale;
    }

    gl_Position = u_projTrans * vec4(worldPos, 0.0, 1.0);
}
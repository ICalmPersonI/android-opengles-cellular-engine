#version 310 es
precision highp float;

const vec2 texCoords[4] = vec2[](
        vec2(0.0, 0.0),
        vec2(1.0, 0.0),
        vec2(1.0, 1.0),
        vec2(0.0, 1.0)
);

in vec2 a_position;

out vec2 v_texCoord;

uniform mat4 u_projTrans;

uniform float u_xOffset;
uniform float u_yOffset;
uniform vec2 u_size;

void main() {
    vec2 worldPos = a_position * u_size + vec2(u_xOffset, u_yOffset);
    gl_Position = u_projTrans * vec4(worldPos, 0.0, 1.0);
    v_texCoord = texCoords[gl_VertexID];
}
#ifdef GL_ES
precision mediump float;
#endif
attribute vec2 a_position;
attribute vec4 a_color;

uniform float u_offset;
uniform vec2 u_worldPos;
uniform mat4 u_projTrans;

varying vec4 v_color;

void main() {
    v_color = a_color;
    vec2 pos = u_worldPos * u_offset + a_position;
    gl_Position = u_projTrans * vec4(pos, 0.0, 1.0);
}
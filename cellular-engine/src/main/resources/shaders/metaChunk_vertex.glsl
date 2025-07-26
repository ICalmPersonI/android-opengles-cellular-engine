#ifdef GL_ES
precision mediump float;
#endif

uniform mat4 u_projTrans;

attribute vec2 a_position;
attribute vec2 a_texCoord0;
attribute float a_texIndex;

varying vec2 v_texCoord;
varying float v_texIndex;

void main() {
    gl_Position = u_projTrans * vec4(a_position, 0.0, 1.0);
    v_texCoord = a_texCoord0;
    v_texIndex = a_texIndex;
}

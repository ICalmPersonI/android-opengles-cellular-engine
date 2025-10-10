#ifdef GL_ES
precision mediump float;
#endif
attribute vec2 a_position;
attribute vec4 a_color;

uniform vec2 u_worldPos;
uniform mat4 u_projTrans;

varying vec4 v_color;

void main() {
    v_color = a_color;
    /*
      Offset vertex position by 0.5 to align drawing with pixel centers.
      This avoids artifacts like seams or blurry edges when rendering per-pixel meshes into a FrameBuffer.
      Without this, rasterization may sample between pixels due to float precision or interpolation.
    */
    vec2 pos = u_worldPos + a_position + vec2(0.5, 0.5);
    gl_Position = u_projTrans * vec4(pos, 0.0, 1.0);
}
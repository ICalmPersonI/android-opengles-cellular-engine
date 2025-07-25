#ifdef GL_ES
precision mediump float;
#endif

uniform sampler2D u_textures[16];
varying vec2 v_texCoord;
varying float v_texIndex;

void main() {
    int idx = int(v_texIndex);

    vec4 color;
    if (idx == 0) color = texture2D(u_textures[0], v_texCoord);
    else if (idx == 1) color = texture2D(u_textures[1], v_texCoord);
    else if (idx == 2) color = texture2D(u_textures[2], v_texCoord);
    else if (idx == 3) color = texture2D(u_textures[3], v_texCoord);
    else if (idx == 4) color = texture2D(u_textures[4], v_texCoord);
    else if (idx == 5) color = texture2D(u_textures[5], v_texCoord);
    else if (idx == 6) color = texture2D(u_textures[6], v_texCoord);
    else if (idx == 7) color = texture2D(u_textures[7], v_texCoord);
    else if (idx == 8) color = texture2D(u_textures[8], v_texCoord);
    else if (idx == 9) color = texture2D(u_textures[9], v_texCoord);
    else if (idx == 10) color = texture2D(u_textures[10], v_texCoord);
    else if (idx == 11) color = texture2D(u_textures[11], v_texCoord);
    else if (idx == 12) color = texture2D(u_textures[12], v_texCoord);
    else if (idx == 13) color = texture2D(u_textures[13], v_texCoord);
    else if (idx == 14) color = texture2D(u_textures[14], v_texCoord);
    else color = texture2D(u_textures[15], v_texCoord);

    gl_FragColor = color;
}
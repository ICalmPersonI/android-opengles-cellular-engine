#ifdef GL_ES
precision mediump float;
#endif

uniform sampler2D u_textures[64];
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
    else if (idx == 15) color = texture2D(u_textures[15], v_texCoord);
    else if (idx == 16) color = texture2D(u_textures[16], v_texCoord);
    else if (idx == 17) color = texture2D(u_textures[17], v_texCoord);
    else if (idx == 18) color = texture2D(u_textures[18], v_texCoord);
    else if (idx == 19) color = texture2D(u_textures[19], v_texCoord);
    else if (idx == 20) color = texture2D(u_textures[20], v_texCoord);
    else if (idx == 21) color = texture2D(u_textures[21], v_texCoord);
    else if (idx == 22) color = texture2D(u_textures[22], v_texCoord);
    else if (idx == 23) color = texture2D(u_textures[23], v_texCoord);
    else if (idx == 24) color = texture2D(u_textures[24], v_texCoord);
    else if (idx == 25) color = texture2D(u_textures[25], v_texCoord);
    else if (idx == 26) color = texture2D(u_textures[26], v_texCoord);
    else if (idx == 27) color = texture2D(u_textures[27], v_texCoord);
    else if (idx == 28) color = texture2D(u_textures[28], v_texCoord);
    else if (idx == 29) color = texture2D(u_textures[29], v_texCoord);
    else if (idx == 30) color = texture2D(u_textures[30], v_texCoord);
    else if (idx == 31) color = texture2D(u_textures[31], v_texCoord);
    else if (idx == 32) color = texture2D(u_textures[32], v_texCoord);
    else if (idx == 33) color = texture2D(u_textures[33], v_texCoord);
    else if (idx == 34) color = texture2D(u_textures[34], v_texCoord);
    else if (idx == 35) color = texture2D(u_textures[35], v_texCoord);
    else if (idx == 36) color = texture2D(u_textures[36], v_texCoord);
    else if (idx == 37) color = texture2D(u_textures[37], v_texCoord);
    else if (idx == 38) color = texture2D(u_textures[38], v_texCoord);
    else if (idx == 39) color = texture2D(u_textures[39], v_texCoord);
    else if (idx == 40) color = texture2D(u_textures[40], v_texCoord);
    else if (idx == 41) color = texture2D(u_textures[41], v_texCoord);
    else if (idx == 42) color = texture2D(u_textures[42], v_texCoord);
    else if (idx == 43) color = texture2D(u_textures[43], v_texCoord);
    else if (idx == 44) color = texture2D(u_textures[44], v_texCoord);
    else if (idx == 45) color = texture2D(u_textures[45], v_texCoord);
    else if (idx == 46) color = texture2D(u_textures[46], v_texCoord);
    else if (idx == 47) color = texture2D(u_textures[47], v_texCoord);
    else if (idx == 48) color = texture2D(u_textures[48], v_texCoord);
    else if (idx == 49) color = texture2D(u_textures[49], v_texCoord);
    else if (idx == 50) color = texture2D(u_textures[50], v_texCoord);
    else if (idx == 51) color = texture2D(u_textures[51], v_texCoord);
    else if (idx == 52) color = texture2D(u_textures[52], v_texCoord);
    else if (idx == 53) color = texture2D(u_textures[53], v_texCoord);
    else if (idx == 54) color = texture2D(u_textures[54], v_texCoord);
    else if (idx == 55) color = texture2D(u_textures[55], v_texCoord);
    else if (idx == 56) color = texture2D(u_textures[56], v_texCoord);
    else if (idx == 57) color = texture2D(u_textures[57], v_texCoord);
    else if (idx == 58) color = texture2D(u_textures[58], v_texCoord);
    else if (idx == 59) color = texture2D(u_textures[59], v_texCoord);
    else if (idx == 60) color = texture2D(u_textures[60], v_texCoord);
    else if (idx == 61) color = texture2D(u_textures[61], v_texCoord);
    else if (idx == 62) color = texture2D(u_textures[62], v_texCoord);
    else color = texture2D(u_textures[63], v_texCoord);

    gl_FragColor = color;
}

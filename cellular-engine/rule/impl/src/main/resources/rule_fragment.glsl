#version 300 es

uniform lowp usampler2D u_values;

// Two output targets for the main and view buffers; writing to both at once is cheaper than doing it separately.
layout(location = 0) out uvec4 fragColor0;
layout(location = 1) out uvec4 fragColor1;

uint self;
uint nw, n, ne;
uint w, e;
uint sw, s, se;

uint countMoore(uint target) {
    return uint(nw == target) + uint(n == target) + uint(ne == target) + uint(w == target) + uint(e == target) + uint(sw == target) + uint(s == target) + uint(se == target);
}

uint countVonNeumann(uint target) {
    return uint(n == target) + uint(w == target) + uint(e == target) + uint(s == target);
}

uint countMooreLsb() {
    return (nw & 1u) + (n & 1u) + (ne & 1u) + (w & 1u) + (e & 1u) + (sw & 1u) + (s & 1u) + (se & 1u);
}

uint countVonNeumannLsb() {
    return (n & 1u) + (w & 1u) + (e & 1u) + (s & 1u);
}

uint sumMoore() {
    return nw + n + ne + w + e + sw + s + se;
}

uint sumVonNeumann() {
    return n + w + e + s;
}

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy);

    self = texelFetch(u_values, coord, 0).r;

    nw = texelFetch(u_values, ivec2(coord + ivec2(-1, -1)), 0).r;
    n = texelFetch(u_values, ivec2(coord + ivec2(0, -1)), 0).r;
    ne = texelFetch(u_values, ivec2(coord + ivec2(1, -1)), 0).r;

    w = texelFetch(u_values, ivec2(coord + ivec2(-1, 0)), 0).r;
    e = texelFetch(u_values, ivec2(coord + ivec2(1, 0)), 0).r;

    sw = texelFetch(u_values, ivec2(coord + ivec2(-1, 1)), 0).r;
    s = texelFetch(u_values, ivec2(coord + ivec2(0, 1)), 0).r;
    se = texelFetch(u_values, ivec2(coord + ivec2(1, 1)), 0).r;

    uint acc = 0u;

    //constants_block

    //rule_block

    fragColor0 = uvec4(acc & 0xFFu, 0u, 0u, 0u);
    fragColor1 = uvec4(acc & 0xFFu, 0u, 0u, 0u);
}
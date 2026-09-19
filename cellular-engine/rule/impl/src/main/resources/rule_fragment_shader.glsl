#version 300 es
precision highp int;

uniform lowp usampler2D u_values;
uniform lowp uint u_frame;

// Two output targets for the main and view buffers; writing to both at once is cheaper than doing it separately.
layout(location = 0) out uvec4 fragColor0;
layout(location = 1) out uvec4 fragColor1;

struct CellState {
//struct_block
};

//pack_block

//unpack_block

uint hash(uvec3 p) {
    p = ((p >> 16u) ^ p) * 0x45d9f3bu;
    p = ((p >> 16u) ^ p) * 0x45d9f3bu;
    p = (p >> 16u) ^ p;
    return p.x ^ p.y ^ p.z;
}


uint random32() {
    return hash(uvec3(gl_FragCoord.xy, u_frame));
}

uint random8() {
    return random32() >> 24u;
}

uint randomChance(uint ppm) {
    return uint((random32() % 1000000u) < ppm);
}

uint x, y;

CellState self;
CellState nw, n, ne;
CellState w, e;
CellState sw, s, se;

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy);
    x = uint(coord.x);
    y = uint(coord.y);

    self = unpackCellState(texelFetch(u_values, coord, 0).r);

    nw = unpackCellState(texelFetch(u_values, ivec2(coord + ivec2(-1, -1)), 0).r);
    n = unpackCellState(texelFetch(u_values, ivec2(coord + ivec2(0, -1)), 0).r);
    ne = unpackCellState(texelFetch(u_values, ivec2(coord + ivec2(1, -1)), 0).r);

    w = unpackCellState(texelFetch(u_values, ivec2(coord + ivec2(-1, 0)), 0).r);
    e = unpackCellState(texelFetch(u_values, ivec2(coord + ivec2(1, 0)), 0).r);

    sw = unpackCellState(texelFetch(u_values, ivec2(coord + ivec2(-1, 1)), 0).r);
    s = unpackCellState(texelFetch(u_values, ivec2(coord + ivec2(0, 1)), 0).r);
    se = unpackCellState(texelFetch(u_values, ivec2(coord + ivec2(1, 1)), 0).r);

//definitions_block

//states_block

    CellState result = self;

//output_block

    fragColor0 = uvec4(packCellState(result), 0u, 0u, 0u);
    fragColor1 = uvec4(packCellState(result), 0u, 0u, 0u);
}
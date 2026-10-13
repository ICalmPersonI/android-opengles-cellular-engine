#version 300 es
precision highp int;

uniform highp usampler2D u_gridState; // Texture containing the current state
uniform highp uint u_transition;      // Global transition counter
uniform highp ivec2 u_size;           // SpatialGrid dimensions (width, height)

// Two output targets for the main and view buffers; writing to both at once is cheaper than doing it separately.
layout(location = 0) out uvec4 fragColor0;
layout(location = 1) out uvec4 fragColor1;

struct CellState {
//struct_block
};

//pack_block

//unpack_block

uint x, y;

CellState self;
CellState nw, n, ne;
CellState w, e;
CellState sw, s, se;

uint hash(uvec3 p) {
    p = p * 1664525u + 1013904223u;

    p.x += p.y * p.z;
    p.y += p.z * p.x;
    p.z += p.x * p.y;

    p ^= p >> 16u;

    p.x += p.y * p.z;
    p.y += p.z * p.x;
    p.z += p.x * p.y;

    p ^= p >> 16u;

    return p.x ^ p.y ^ p.z;
}


uint random32(uint seed) {
    return hash(uvec3(x, y, u_transition + seed));
}

uint random8(uint seed) {
    return random32(seed) >> 24u;
}

uint randomChance(uint ppm, uint seed) {
    return uint((random32(seed) % 1000000u) < ppm);
}

CellState get(int offsetX, int offsetY) {
    ivec2 coord = (ivec2(x, y) - ivec2(offsetX, offsetY)) & u_size;
    uint value = texelFetch(u_gridState, coord, 0).r;
    return unpackCellState(value);
}

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy);
    x = uint(coord.x);
    y = uint(coord.y);

    self = get(0, 0);

    nw = get(-1, -1);
    n = get(0, -1);
    ne = get(1, -1);

    w = get(-1, 0);
    e = get(1, 0);

    sw = get(-1, 1);
    s = get(0, 1);
    se = get(1, 1);

//definitions_block

//states_block

    CellState result = self;

//output_block

    fragColor0 = uvec4(packCellState(result), 0u, 0u, 0u);
    fragColor1 = uvec4(packCellState(result), 0u, 0u, 0u);
}
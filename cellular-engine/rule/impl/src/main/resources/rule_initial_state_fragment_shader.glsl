#version 300 es
precision highp float;
precision highp int;

uniform highp ivec2 u_size; // SpatialGrid dimensions (width, height)

// Two output targets for the main and view buffers; writing to both at once is cheaper than doing it separately.
layout(location = 0) out uvec4 fragColor0;
layout(location = 1) out uvec4 fragColor1;

uint x, y;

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

uint random(uint seed, uint min, uint max) {
    uint h = hash(uvec3(uint(x), uint(y), seed));
    return min + h % (max - min + 1u);
}

void main() {
    ivec2 coord = ivec2(gl_FragCoord.xy);
    x = uint(coord.x);
    y = uint(coord.y);

    uint result = 0u;

//code_block

    fragColor0 = uvec4(result, 0u, 0u, 0u);
    fragColor1 = uvec4(result, 0u, 0u, 0u);
}
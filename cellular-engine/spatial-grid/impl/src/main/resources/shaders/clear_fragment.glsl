#version 300 es

// Two output targets for the main and view buffers; writing to both at once is cheaper than doing it separately.
layout(location = 0) out uvec4 fragColor0;
layout(location = 1) out uvec4 fragColor1;

void main() {
    fragColor0 = uvec4(0u, 0u, 0u, 0u);
    fragColor1 = uvec4(0u, 0u, 0u, 0u);
}
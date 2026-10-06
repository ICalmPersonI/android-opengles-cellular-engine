package com.calmperson.cellular_engine.rule.compiler.impl.analyzer

object ForbiddenDictionary {

    const val GLSL_PREFIX = "gl_"
    const val GLSL_SUFFIX = "__"

    val GLSL_KEYWORDS = hashSetOf(
        // Qualifiers
        "const", "uniform", "buffer", "shared",
        "coherent", "volatile", "restrict", "readonly", "writeonly",
        "atomic_uint",
        "layout",
        "centroid", "flat", "smooth",
        "patch", "sample",
        "invariant", "precise",
        // Flow control
        "break", "continue", "do", "for", "while",
        "switch", "case", "default",
        "if", "else",
        "return", "discard",
        // Types
        "struct",
        "void", "bool", "int", "uint", "float",
        "vec2", "vec3", "vec4",
        "bvec2", "bvec3", "bvec4",
        "ivec2", "ivec3", "ivec4",
        "uvec2", "uvec3", "uvec4",
        "mat2", "mat3", "mat4",
        "mat2x2", "mat2x3", "mat2x4",
        "mat3x2", "mat3x3", "mat3x4",
        "mat4x2", "mat4x3", "mat4x4",
        // Function parameter qualifiers
        "in", "out", "inout",
        // Samplers
        "sampler2D", "sampler3D", "samplerCube",
        "sampler2DShadow", "samplerCubeShadow", "sampler2DArray", "sampler2DArrayShadow",
        "samplerCubeArray", "samplerCubeArrayShadow",
        "isampler2D", "isampler3D", "isamplerCube", "isampler2DArray", "isamplerCubeArray",
        "usampler2D", "usampler3D", "usamplerCube", "usampler2DArray", "usamplerCubeArray",
        "samplerBuffer", "isamplerBuffer", "usamplerBuffer",
        "sampler2DMS", "isampler2DMS", "usampler2DMS",
        "sampler2DMSArray", "isampler2DMSArray", "usampler2DMSArray",
        // Images
        "image2D", "iimage2D", "uimage2D",
        "image3D", "iimage3D", "uimage3D",
        "imageCube", "iimageCube", "uimageCube",
        "imageBuffer", "iimageBuffer", "uimageBuffer",
        "image2DArray", "iimage2DArray", "uimage2DArray",
        "imageCubeArray", "iimageCubeArray", "uimageCubeArray"
    )

    val GLSL_RESERVED_KEYWORDS = hashSetOf(
        "attribute", "varying",
        "noperspective",
        "subroutine",
        "common", "partition", "active",
        "asm",
        "class", "union", "enum", "typedef", "template", "this",
        "resource",
        "goto",
        "inline", "noinline",
        "public", "static", "extern", "external",
        "interface",
        "long", "short", "half", "fixed", "unsigned", "superp",
        "double",
        "input", "output",
        "hvec2", "hvec3", "hvec4",
        "fvec2", "fvec3", "fvec4",
        "dvec2", "dvec3", "dvec4",
        "dmat2", "dmat3", "dmat4",
        "dmat2x2", "dmat2x3", "dmat2x4",
        "dmat3x2", "dmat3x3", "dmat3x4",
        "dmat4x2", "dmat4x3", "dmat4x4",
        "filter",
        "sizeof", "cast",
        "namespace", "using",
        // Reserved sampler types
        "sampler1D", "sampler1DShadow", "sampler1DArray", "sampler1DArrayShadow",
        "isampler1D", "isampler1DArray",
        "usampler1D", "usampler1DArray",
        "sampler2DRect", "sampler2DRectShadow",
        "isampler2DRect", "usampler2DRect",
        "sampler3DRect",
        // Reserved image types
        "image1D", "iimage1D", "uimage1D",
        "image1DArray", "iimage1DArray", "uimage1DArray",
        "image2DRect", "iimage2DRect", "uimage2DRect",
        "image2DMS", "iimage2DMS", "uimage2DMS",
        "image2DMSArray", "iimage2DMSArray", "uimage2DMSArray"
    )
}
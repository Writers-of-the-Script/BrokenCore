package net.thebrokenscript.brokencore.api.client.shader.injector

enum class UniformType(val typeName: String, val glslName: String) {
    INT("int", "int"),
    FLOAT("float", "float"),
    FLOAT_ARRAY("float", "float"),
    INT_ARRAY("int", "int"),
    VEC2("float", "vec2"),
    VEC3("float", "vec3"),
    VEC4("float", "vec4"),
    IVEC2("int", "ivec2"),
    IVEC3("int", "ivec3"),
    IVEC4("int", "ivec4"),
    MAT4("matrix4x4", "mat4"),
    SAMPLER2D("", "sampler2D"),
}
struct PixelInfo {
    vec3 pos;
    float depth;
};

vec4 calcEyeFromWindow(in float depth, in mat4 inverseMatrix, in vec4 viewport) {
    vec3 ndcPos;
    ndcPos.xy = ((2.0 * gl_FragCoord.xy) - (2.0 * viewport.xy)) / (viewport.zw) - 1;
    ndcPos.z = (2.0 * depth - gl_DepthRange.near - gl_DepthRange.far) / (gl_DepthRange.far - gl_DepthRange.near);
    vec4 clipPos = vec4(ndcPos, 1.);
    vec4 homogeneous = inverseMatrix * clipPos;
    vec4 eyePos = vec4(homogeneous.xyz / homogeneous.w, homogeneous.w);
    return eyePos;
}

vec3 getPixelPostion(in float depth, in mat4 inverseMatrix, in vec4 viewport) {
    return calcEyeFromWindow(depth).xyz;
}

PixelInfo getPixelInfo(in sampler2D depthSampler, in mat4 inverseMatrix, in vec4 viewport, in vec2 texCoord) {
    float depth = texture(depthSampler, texCoord).x;
    return PixelPos(getPixelPosition(depth, inverseMatrix, viewport), depth * 0.5 + 0.5);
}




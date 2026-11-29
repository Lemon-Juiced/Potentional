#version 330
#extension GL_ARB_separate_shader_objects : require

#include <minecraft:globals.glsl>

// Wobble: bends the screen with slowly drifting waves, so the world looks like it's made of jelly

uniform sampler2D InSampler;

layout(location = 0) in vec2 texCoord;

layout(std140) uniform SamplerInfo {
    vec2 OutSize;
    vec2 InSize;
};

layout(std140) uniform WobbleConfig {
    float Amount;
    float Frequency;
    float Speed;
};

layout(location = 0) out vec4 fragColor;

void main() {
    // GameTime goes 0 to 1 over a 20 minute day; whole waves per day keep it smooth when it wraps
    float time = GameTime * 6.2831853 * 1200.0 * Speed;

    vec2 uv = texCoord;
    uv.x += sin(uv.y * Frequency + time) * Amount;
    uv.y += cos(uv.x * Frequency * 0.8 + time * 1.3) * Amount;

    fragColor = vec4(texture(InSampler, clamp(uv, 0.0, 1.0)).rgb, 1.0);
}

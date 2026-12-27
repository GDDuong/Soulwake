#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D InSampler;
layout(location = 0) in vec2 texCoord;
layout(location = 0) out vec4 fragColor;

void main() {
    vec2 p = texCoord * 2.0 - 1.0;
    // Magnify the center and bend straight lines without sampling outside the frame.
    vec2 falloff = 1.0 - p * p;
    vec2 uv = 0.5 + 0.5 * p * (1.0 - 0.22 * falloff.x * falloff.y);
    vec3 color = texture(InSampler, uv).rgb;
    float edge = smoothstep(0.30, 1.20, p.x * p.x + 0.52 * p.y * p.y);
    fragColor = vec4(mix(color, vec3(0.52, 0.85, 1.0), edge * 0.40), 1.0);
}

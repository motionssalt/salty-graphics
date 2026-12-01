package com.motionssalt.saltygraphics.engine.effect

/** E3/E4: shader sources, passes, definition and looks for Deep Glow. GLSL mirrors DeepGlowReference. */
object DeepGlowEffect {
    const val ID = "deep_glow"
    const val CATEGORY = "Light & Glow"

    const val HIGHPASS_FRAG = """#version 300 es
precision highp float;
in vec2 vTexCoord; out vec4 fragColor;
uniform sampler2D uTexture; uniform float uThreshold;
void main() {
  vec4 t = texture(uTexture, vTexCoord);
  float luma = dot(t.rgb, vec3(0.299, 0.587, 0.114));
  float a = smoothstep(uThreshold, uThreshold + 0.01, luma);
  fragColor = mix(vec4(0.0), t, a);
}"""

    /** Separable blur; uRadius is the kernel radius (3,5,7,9,11). Out-of-range reads are transparent. */
    const val BLUR_FRAG = """#version 300 es
precision highp float;
in vec2 vTexCoord; out vec4 fragColor;
uniform sampler2D uTexture; uniform vec2 uDirection; uniform vec2 uTexelSize; uniform int uRadius;
vec4 fetch(vec2 uv) { return (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) ? vec4(0.0) : texture(uTexture, uv); }
void main() {
  float sigma = float(uRadius);
  float wsum = 0.39894 / sigma; vec4 acc = fetch(vTexCoord) * wsum;
  for (int i = 1; i <= 11; i++) {
    if (i > uRadius) break;
    float fi = float(i);
    float w = 0.39894 * exp(-0.5 * fi * fi / (sigma * sigma)) / sigma;
    vec2 off = fi * uDirection * uTexelSize;
    acc += (fetch(vTexCoord + off) + fetch(vTexCoord - off)) * w;
    wsum += 2.0 * w;
  }
  fragColor = acc / wsum;
}"""

    /** 2x2 overlapping bilinear box downsample (no sparse taps, no ray spikes). */
    const val DOWNSAMPLE_FRAG = """#version 300 es
precision highp float;
in vec2 vTexCoord; out vec4 fragColor;
uniform sampler2D uTexture; uniform vec2 uTexelSize;
vec4 fetch(vec2 uv) { return (uv.x < 0.0 || uv.x > 1.0 || uv.y < 0.0 || uv.y > 1.0) ? vec4(0.0) : texture(uTexture, uv); }
void main() {
  vec2 o = 0.5 * uTexelSize;
  fragColor = 0.25 * (fetch(vTexCoord + vec2(-o.x,-o.y)) + fetch(vTexCoord + vec2(o.x,-o.y))
                    + fetch(vTexCoord + vec2(-o.x, o.y)) + fetch(vTexCoord + vec2(o.x, o.y)));
}"""

    const val COMPOSITE_FRAG = """#version 300 es
precision highp float;
in vec2 vTexCoord; out vec4 fragColor;
uniform sampler2D uBase; uniform sampler2D uB1; uniform sampler2D uB2; uniform sampler2D uB3; uniform sampler2D uB4; uniform sampler2D uB5;
uniform float uIntensity; uniform float uRadius; uniform float uExposure; uniform vec3 uTint; uniform int uGlowOnly;
float lerpF(float f) { return mix(f, 1.2 - f, uRadius); }
float hash(vec2 p) { return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453); }
void main() {
  vec4 base = texture(uBase, vTexCoord);
  vec4 g = uIntensity * (lerpF(1.0) * texture(uB1, vTexCoord) + lerpF(0.8) * texture(uB2, vTexCoord)
         + lerpF(0.6) * texture(uB3, vTexCoord) + lerpF(0.4) * texture(uB4, vTexCoord) + lerpF(0.2) * texture(uB5, vTexCoord));
  g = max(g, vec4(0.0));
  vec3 mapped = vec3(1.0) - exp(-(g.rgb * uTint) * uExposure);
  float ma = 1.0 - exp(-g.a * uExposure);
  // triangular-PDF dither on the glow only, vanishing where glow is zero
  float d = (hash(gl_FragCoord.xy) + hash(gl_FragCoord.yx + 19.19) - 1.0) / 255.0;
  float k = clamp(ma * 8.0, 0.0, 1.0);
  mapped = max(mapped + d * k, 0.0); ma = max(ma + d * k, 0.0);
  if (uGlowOnly == 1) { fragColor = vec4(mapped, ma); return; }
  fragColor = vec4(min(vec3(1.0), base.rgb + mapped), min(1.0, base.a + ma));
}"""

    /** Pass graph: cheap params (intensity/exposure/tint/output) only re-run "composite". */
    val GRAPH = EffectPassGraph(listOf(
        PassSpec("high", 1f, listOf(EffectPassGraph.SOURCE), setOf("threshold")),
        PassSpec("level1", 0.5f, listOf("high"), setOf("radius_kernel")),
        PassSpec("level2", 0.25f, listOf("level1"), setOf("radius_kernel")),
        PassSpec("level3", 0.125f, listOf("level2"), setOf("radius_kernel")),
        PassSpec("level4", 0.0625f, listOf("level3"), setOf("radius_kernel")),
        PassSpec("level5", 0.03125f, listOf("level4"), setOf("radius_kernel")),
        PassSpec("composite", 1f, listOf(EffectPassGraph.SOURCE, "level1", "level2", "level3", "level4", "level5"),
            setOf("intensity", "radius", "exposure", "tint", "tint_color", "output"))
    ))

    val THUMBNAIL = ThumbnailRef(template = ThumbnailTemplates.LIGHTING, preset = mapOf("threshold" to 0.62f, "intensity" to 1.7f, "radius" to 1.0f, "exposure" to 1.2f, "tint" to false))

    val LOOKS = listOf("Custom", "Cyberpunk", "Solar Flare", "Deep Violet", "Quantum Core", "Off")

    /** Look -> parameter map (plain serializable data). */
    fun lookParams(name: String): Map<String, Any>? = when (name) {
        "Cyberpunk" -> mapOf("tint" to true, "tint_color" to 0xFF00F0FFL, "intensity" to 4.2f, "radius" to 1.3f, "threshold" to 0.08f, "exposure" to 1.8f)
        "Solar Flare" -> mapOf("tint" to true, "tint_color" to 0xFFFFAA00L, "intensity" to 5.0f, "radius" to 1.6f, "threshold" to 0.05f, "exposure" to 2.0f)
        "Deep Violet" -> mapOf("tint" to true, "tint_color" to 0xFFE056FDL, "intensity" to 3.8f, "radius" to 1.4f, "threshold" to 0.12f, "exposure" to 1.5f)
        "Quantum Core" -> mapOf("tint" to true, "tint_color" to 0xFF00FF99L, "intensity" to 3.2f, "radius" to 1.0f, "threshold" to 0.15f, "exposure" to 1.4f)
        "Off" -> mapOf("tint" to false, "intensity" to 0f, "exposure" to 1.0f)
        else -> null
    }

    fun applyLook(inst: EffectInstance, name: String): EffectInstance {
        val p = lookParams(name) ?: return inst.copy(stringParams = inst.stringParams + ("look" to "Custom"))
        val f = inst.floatParams.toMutableMap(); val b = inst.boolParams.toMutableMap(); val c = inst.colorParams.toMutableMap()
        for ((k, v) in p) when (v) { is Float -> f[k] = v; is Boolean -> b[k] = v; is Long -> c[k] = v }
        return inst.copy(floatParams = f, boolParams = b, colorParams = c, stringParams = inst.stringParams + ("look" to name))
    }

    fun toParams(inst: EffectInstance) = DeepGlowParams(
        threshold = inst.getFloat("threshold", 0.10f), intensity = inst.getFloat("intensity", 3.5f),
        radius = inst.getFloat("radius", 1.2f), exposure = inst.getFloat("exposure", 1.6f),
        tintEnabled = inst.getBool("tint", false), tintColor = inst.getColor("tint_color", 0xFF00F0FFL),
        glowOnly = inst.getString("output", "Final") == "Glow only")

    val DEFINITION = EffectDefinition(
        id = ID, name = "Deep Glow",
        description = "Soft, wide, layered scattering glow (multi-resolution bloom).",
        glslShader = COMPOSITE_FRAG,
        controls = listOf(
            ControlDefinition("threshold", "Threshold", ControlType.SLIDER, 0.10f, 0f, 1f, 0.01f),
            ControlDefinition("intensity", "Intensity", ControlType.SLIDER, 3.5f, 0f, 100f, 0.1f),
            ControlDefinition("radius", "Radius", ControlType.SLIDER, 1.2f, 0f, 10f, 0.05f),
            ControlDefinition("exposure", "Exposure", ControlType.SLIDER, 1.6f, 0.01f, 20f, 0.05f),
            ControlDefinition("tint", "Tint", ControlType.TOGGLE, defaultToggle = false),
            ControlDefinition("tint_color", "Tint color", ControlType.COLOR_PICKER, defaultColor = 0xFF00F0FFL),
            ControlDefinition("output", "Output", ControlType.DROPDOWN, options = listOf("Final", "Glow only")),
            ControlDefinition("look", "Look", ControlType.DROPDOWN, options = LOOKS)
        )
    )
}

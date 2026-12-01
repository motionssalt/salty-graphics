# Effect categories (note for future agents)

Every effect has a `category`. Categories are NOT applied in the UI yet (Victor's decision, Dec 2026); this document records them so new effects are filed correctly later. Each category owns one **real photo** used for its split before/after thumbnail (left half = original, right half = effect applied, thin divider). Photos must be free to use (Unsplash/Pexels/CC0), stored under `app/src/main/assets/thumbnails/<template>.jpg`, never bundled with names or watermarks.

## Categories, how to pick one from parameters, and the thumbnail photo

| Category | Template id | Choose it when the effect... | Thumbnail photo brief |
|---|---|---|---|
| Light & Glow | `lighting-preview` | adds light around bright areas: threshold, intensity, scatter/radius, exposure, tint (Deep Glow, bloom, lens flare, light rays, halation) | Night city/neon: dark scene with bright lights |
| Geometric Distortion | `distortion-shape` | moves pixels: amount, frequency, center, angle, displacement (warp, wave, twirl, bulge, ripple, pinch, liquify) | Straight lines/grid: architecture, checkered floor |
| Color Adjustment | `color-comparison` | changes color values only: hue, saturation, brightness, contrast, curves, temperature, LUT, color-balance | Colorful scene with skin tones and saturated colors |
| Blur and Sharpen | `focus-comparison` | spreads or restores detail: radius, angle, sharpness (gaussian, motion, radial, zoom, unsharp) | Fine detail: foliage, fabric, text on a sign |
| Noise and Texture | `texture-preview` | adds grain or surface: amount, size, roughness, seed (noise, grain, halftone, paper, emboss texture) | Smooth gradient sky or plain wall |
| Pattern and Repetition | `pattern-preview` | repeats or tiles: count, offset, mirror, columns/rows (tile, kaleidoscope, mirror, mosaic) | Simple centered subject on plain background |
| Channel and Glitch | `channel-separation` | shifts or breaks channels: offset per RGB channel, slices, scanlines, jitter (chromatic aberration, RGB split, glitch, VHS) | High-contrast shapes on plain background |
| Particle and Simulation | `particle-preview` | generates moving or scattered elements: count, speed, spread, gravity (sparks, snow, dust, confetti) | Dark background with open space |
| Stylize | `stylize-preview` (planned) | turns the image into a look: edges, posterize, threshold, cartoon, sketch, pixelate | Portrait or object with clear edges |
| Generate | `generic` (planned) | creates content without needing the layer: gradients, shapes, grids, fractal noise | Neutral gray backdrop |

Rules for choosing: decide from the **parameter set**, first match wins in this order: (1) any `threshold`+`intensity` that adds brightness → Light & Glow; (2) displacement, center or frequency → Geometric Distortion; (3) hue/saturation/curves → Color Adjustment; (4) radius or sharpness only → Blur and Sharpen; (5) seed/amount/size grain → Noise and Texture; (6) per-channel offsets → Channel and Glitch; (7) count/rows/columns/mirror → Pattern and Repetition; (8) count/speed/gravity → Particle and Simulation; otherwise Stylize. Add the category to the effect definition and register its `ThumbnailRef(template, preset)` (see `EffectThumbnails.kt`). Until a template is implemented the category falls back to `generic`.

Currently implemented templates: `generic`, `lighting-preview`. Deep Glow is the first effect (Light & Glow, a restrained high-threshold, tint-off preset as the thumbnail (Cyberpunk is too strong on photos)).

## Photo credits
- Light & Glow (`lighting-preview`): "City street at night with neon lights and people" by Jay Lee (Sydney), Unsplash License (free to use, attribution optional). Source: unsplash.com/photos/VlgYkk-CgwM. Rebuild with the "Thumbnail preview" workflow (`tools/make_split_thumbnail.py`).

## Thumbnail preset rule (lesson learned)
A thumbnail preset is tuned for the category's PHOTO, not copied from a look. Deep Glow's Cyberpunk look (threshold 0.08, intensity 4.2, tint on) washes a normal photo into solid cyan. The preset uses threshold 0.62, intensity 1.7, radius 1.0, exposure 1.2, tint off so only the highlights glow.

"""Builds the Light & Glow split thumbnail from a real photo (CPU port of DeepGlowReference, Cyberpunk look)."""
import sys, math, numpy as np
from PIL import Image
src_path, out_split, out_asset = sys.argv[1:4]
import os
for _p in (out_split, out_asset): os.makedirs(os.path.dirname(_p), exist_ok=True)
N = 512
im = Image.open(src_path).convert('RGB'); w, h = im.size; s = min(w, h)
im = im.crop(((w - s) // 2, (h - s) // 2, (w - s) // 2 + s, (h - s) // 2 + s)).resize((N, N), Image.LANCZOS)
im.save(out_asset, quality=88)
srgb = np.asarray(im, dtype=np.float64) / 255.0
lin = srgb  # engine works on display values; no gamma conversion
a = np.dstack([lin, np.ones((N, N))])
def down(x):
    h, w, _ = x.shape; H, W = (h + 1) // 2, (w + 1) // 2; p = np.zeros((H * 2, W * 2, 4)); p[:h, :w] = x
    return p.reshape(H, 2, W, 2, 4).mean((1, 3))
def blur(x, r):
    sg = float(r); wt = np.array([0.39894 * math.exp(-.5 * i * i / (sg * sg)) / sg for i in range(r + 1)]); wt /= wt[0] + 2 * wt[1:].sum()
    def ax(x, k):
        o = x * wt[0]
        for i in range(1, r + 1):
            for sh in (i, -i):
                b = np.roll(x, sh, k); sl = [slice(None)] * 3
                sl[k] = slice(0, sh) if sh > 0 else slice(sh, None); b[tuple(sl)] = 0; o = o + b * wt[i]
        return o
    return ax(ax(x, 0), 1)
def up(b):
    h, w, _ = b.shape
    ys = (np.arange(N) + .5) / N * h - .5; xs = (np.arange(N) + .5) / N * w - .5
    pad = np.pad(b, ((1, 1), (1, 1), (0, 0)))
    y0 = np.floor(ys).astype(int); x0 = np.floor(xs).astype(int); ty = (ys - y0)[:, None, None]; tx = (xs - x0)[None, :, None]
    g = lambda yi, xi: pad[(yi + 1)[:, None], (xi + 1)[None, :]]
    return (g(y0, x0) * (1 - tx) + g(y0, x0 + 1) * tx) * (1 - ty) + (g(y0 + 1, x0) * (1 - tx) + g(y0 + 1, x0 + 1) * tx) * ty
thr, inten, rad, expo = 0.62, 1.7, 1.0, 1.2
luma = a[..., :3] @ [.299, .587, .114]; t = np.clip((luma - thr) / .01, 0, 1); al = t * t * (3 - 2 * t)
lv = a * al[..., None]; bl = []
for r in (3, 5, 7, 9, 11):
    lv = blur(down(lv), r); bl.append(lv)
g = np.zeros((N, N, 4))
for f, b in zip((1, .8, .6, .4, .2), bl): g += (f * (1 - rad) + (1.2 - f) * rad) * up(b)
g = np.maximum(inten * g, 0); tint = np.array([1.0, 1.0, 1.0])  # tint off: keep the photo colors
m = 1 - np.exp(-(g[..., :3] * tint) * expo)
out = np.minimum(1, a[..., :3] + m)
res = out.copy(); res[:, :N // 2] = a[:, :N // 2, :3]
res[:, N // 2 - 1:N // 2 + 1] = 1.0
Image.fromarray((np.clip(res, 0, 1) * 255).astype('uint8')).save(out_split)

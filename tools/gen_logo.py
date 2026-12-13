#!/usr/bin/env python3
"""
Generate the NEROSTORAGE mod logo (square), in the shared Neroland family style: a deep-space
starfield with two nebula glows and the family faceted hexagonal core-prism with a glowing centre
node + specular sparkle.

NeroStorage is the storage and backpack mod, so the exhibit is a field pack with the family core-prism
as its clasp, a bedroll on top and two side pockets, standing in front of two stacked freight crates,
all in front of an amber (#ffa940) halo on the family perspective grid. The wordmark and tagline are drawn in a built-in 5x7 pixel font (no system font needed, so
the output is identical on every OS). Renders supersampled, then downsamples.

Outputs:
  art/logo/nerostorage_logo.png       (1024x1024 master)
  art/logo/nerostorage_logo_400.png   (CurseForge-ready)
  common/src/main/resources/nerostorage_logo.png  (256x256 in-game mods-list icon)

Usage: python tools/gen_logo.py   (needs Pillow and numpy)
"""
SEED = 61
MOD = 'nerostorage'
NAME = 'NEROSTORAGE'
TAG = 'PACK · STORE · CARRY'
ACCENT = (255, 169, 64)          # family colour #ffa940 (cargo amber)
ACCENT_BRIGHT = (255, 214, 150)
BRIGHT = (255, 246, 232)
NEBULA = (110, 70, 40)
STAR_TINT = (255, 232, 205)
TAG_COL = (255, 232, 205)
METAL_LT = (142, 152, 164)       # crate bands, light and dark
METAL_DK = (44, 49, 55)
CANVAS_LT = (120, 104, 82)       # pack canvas, light and dark
CANVAS_DK = (52, 44, 36)
CRATE_LT = (96, 108, 120)        # freight crate panels
CRATE_DK = (34, 40, 48)

import math, os, random
import numpy as np
from PIL import Image, ImageDraw, ImageFilter

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "art", "logo")
ICON = os.path.join(ROOT, "common", "src", "main", "resources")

FINAL = 1024
SS = 2
R = FINAL * SS
rng = random.Random(SEED)

NERO_ALLOY = (38, 166, 154)     # family teal
STARSTEEL  = (140, 178, 208)    # family steel-blue
PLASMA     = (96, 212, 232)     # family cyan
FACET_COLS = [STARSTEEL, NERO_ALLOY, ACCENT, STARSTEEL, NERO_ALLOY, ACCENT]

# ---- 5x7 pixel font ------------------------------------------------------------------------------
GLYPHS = {
    'A': ["01110", "10001", "10001", "11111", "10001", "10001", "10001"],
    'B': ["11110", "10001", "10001", "11110", "10001", "10001", "11110"],
    'C': ["01111", "10000", "10000", "10000", "10000", "10000", "01111"],
    'D': ["11110", "10001", "10001", "10001", "10001", "10001", "11110"],
    'E': ["11111", "10000", "10000", "11110", "10000", "10000", "11111"],
    'G': ["01111", "10000", "10000", "10011", "10001", "10001", "01111"],
    'H': ["10001", "10001", "10001", "11111", "10001", "10001", "10001"],
    'I': ["11111", "00100", "00100", "00100", "00100", "00100", "11111"],
    'K': ["10001", "10010", "10100", "11000", "10100", "10010", "10001"],
    'L': ["10000", "10000", "10000", "10000", "10000", "10000", "11111"],
    'M': ["10001", "11011", "10101", "10101", "10001", "10001", "10001"],
    'N': ["10001", "11001", "10101", "10011", "10001", "10001", "10001"],
    'O': ["01110", "10001", "10001", "10001", "10001", "10001", "01110"],
    'P': ["11110", "10001", "10001", "11110", "10000", "10000", "10000"],
    'R': ["11110", "10001", "10001", "11110", "10100", "10010", "10001"],
    'S': ["01111", "10000", "10000", "01110", "00001", "00001", "11110"],
    'T': ["11111", "00100", "00100", "00100", "00100", "00100", "00100"],
    'X': ["10001", "10001", "01010", "00100", "01010", "10001", "10001"],
    'U': ["10001", "10001", "10001", "10001", "10001", "10001", "01110"],
    'Y': ["10001", "10001", "01010", "00100", "00100", "00100", "00100"],
    '·': ["00000", "00000", "00000", "00100", "00000", "00000", "00000"],
    ' ': ["00000"] * 7,
}



def text_cells(text, gap=1):
    """(col, row) of every lit pixel, and the text's width in pixel columns."""
    cells, x = [], 0
    for ch in text:
        g = GLYPHS[ch]
        for r, row in enumerate(g):
            for c, bit in enumerate(row):
                if bit == '1':
                    cells.append((x + c, r))
        x += len(g[0]) + gap
    return cells, x - gap


def sprite_cells(rows):
    return [(c, r) for r, row in enumerate(rows) for c, bit in enumerate(row) if bit == '1']


# ---- background ----------------------------------------------------------------------------------
def background():
    top = np.array([6, 11, 17], float)
    bot = np.array([13, 18, 28], float)
    yy = np.linspace(0, 1, R)[:, None, None]
    img = top[None, None, :] * (1 - yy) + bot[None, None, :] * yy
    img = np.repeat(img, R, axis=1)
    Y, X = np.mgrid[0:R, 0:R].astype(float)

    def glow(cx, cy, rad, color, strength):
        d = np.sqrt((X - cx) ** 2 + (Y - cy) ** 2)
        f = np.clip(1 - d / rad, 0, 1) ** 2 * strength
        for c in range(3):
            img[:, :, c] += color[c] * f

    glow(R * 0.22, R * 0.26, R * 0.55, (20, 80, 84), 0.42)   # family teal nebula
    glow(R * 0.80, R * 0.40, R * 0.55, NEBULA, 0.50)         # mod accent nebula
    glow(R * 0.5, R * 0.36, R * 0.40, (92, 58, 30), 0.30)    # glow behind the exhibit

    d = np.sqrt((X - R / 2) ** 2 + (Y - R / 2) ** 2) / (R * 0.72)
    vig = np.clip(1 - (d ** 2) * 0.85, 0.25, 1)
    img *= vig[:, :, None]
    return Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGB").convert("RGBA")


def add_stars(base):
    layer = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    for _ in range(380):
        x, y = rng.randint(0, R), rng.randint(0, int(R * 0.66))
        s = rng.choice([1, 1, 1, 2, 2, 3]) * SS
        b = rng.randint(120, 255)
        tint = rng.choice([(b, b, b), (b, 255, 255), STAR_TINT, (200, 200, 255)])
        d.rectangle([x, y, x + s, y + s], fill=tint + (rng.randint(120, 255),))  # square: pixel stars
    base.alpha_composite(layer.filter(ImageFilter.GaussianBlur(2 * SS)))
    base.alpha_composite(layer)
    return base


def soft(draw_fn, blur):
    layer = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    draw_fn(ImageDraw.Draw(layer))
    return layer.filter(ImageFilter.GaussianBlur(blur))


def neon(base, draw_fn, blur=10):
    """A shape drawn three times: wide glow, tight glow, crisp core."""
    base.alpha_composite(soft(draw_fn, blur * SS))
    base.alpha_composite(soft(draw_fn, max(1, blur * SS // 4)))
    layer = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    draw_fn(ImageDraw.Draw(layer))
    base.alpha_composite(layer)


def grid_floor(base, horizon):
    """A retro perspective grid from the horizon to the bottom edge, fading out with distance."""
    layer = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    vx = R / 2
    for i in range(-14, 15):
        x_bottom = vx + i * R * 0.11
        d.line([(vx + i * R * 0.012, horizon), (x_bottom, R)], fill=ACCENT + (120,), width=SS * 2)
    for k in range(1, 14):
        t = (k / 13) ** 2.1
        y = horizon + (R - horizon) * t
        d.line([(0, y), (R, y)], fill=ACCENT + (int(40 + 110 * t),), width=SS * 2)
    # fade toward the horizon
    mask = np.zeros((R, R), np.uint8)
    ys = np.arange(R)
    fade = np.clip((ys - horizon) / (R - horizon), 0, 1) ** 0.8
    mask[:] = (fade * 255).astype(np.uint8)[:, None]
    a = np.array(layer.split()[3]).astype(float) * (mask / 255.0)
    layer.putalpha(Image.fromarray(a.astype(np.uint8)))
    base.alpha_composite(layer.filter(ImageFilter.GaussianBlur(4 * SS)))
    base.alpha_composite(layer)
    # horizon glow line
    neon(base, lambda dr: dr.line([(0, horizon), (R, horizon)], fill=ACCENT_BRIGHT + (200,), width=SS * 2), 12)


# ---- the family core-prism ----------------------------------------------------------------------
def draw_core_prism(base, cx, cy, rad):
    base.alpha_composite(soft(
        lambda dr: dr.ellipse([cx - rad * 1.3, cy - rad * 1.3, cx + rad * 1.3, cy + rad * 1.3],
                              fill=ACCENT + (110,)), 20 * SS))
    hexpts = [(cx + math.cos(math.radians(60 * i - 90)) * rad,
               cy + math.sin(math.radians(60 * i - 90)) * rad) for i in range(6)]
    layer = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    for i in range(6):
        shade = 0.58 + 0.42 * (i / 5.0)
        col = tuple(int(c * shade) for c in FACET_COLS[i])
        d.polygon([(cx, cy), hexpts[i], hexpts[(i + 1) % 6]], fill=col + (255,))
    ir = rad * 0.36
    d.ellipse([cx - ir, cy - ir, cx + ir, cy + ir], fill=ACCENT_BRIGHT + (255,))
    d.ellipse([cx - ir * 0.5, cy - ir * 0.5, cx + ir * 0.5, cy + ir * 0.5], fill=BRIGHT + (255,))
    for i in range(6):
        d.line([hexpts[i], hexpts[(i + 1) % 6]], fill=(230, 240, 250, 235), width=max(1, SS * 2))
        d.line([(cx, cy), hexpts[i]], fill=(220, 230, 240, 150), width=max(1, SS))
    base.alpha_composite(layer)
    sx, sy = cx - rad * 0.16, cy - rad * 0.46
    base.alpha_composite(soft(lambda dr: dr.ellipse([sx - 7 * SS, sy - 7 * SS, sx + 7 * SS, sy + 7 * SS],
                                                    fill=(255, 255, 255, 255)), 4 * SS))
    dd = ImageDraw.Draw(base)
    L = 13 * SS
    dd.line([sx - L, sy, sx + L, sy], fill=(255, 255, 255, 230), width=SS * 2)
    dd.line([sx, sy - L, sx, sy + L], fill=(255, 255, 255, 230), width=SS * 2)


def pixels(d, cells, ox, oy, px, fill, inset=0.12):
    g = px * inset
    for c, r in cells:
        x, y = ox + c * px, oy + r * px
        d.rectangle([x + g, y + g, x + px - g, y + px - g], fill=fill)


# ---- the exhibit ---------------------------------------------------------------------------------
def exhibit(base):
    cx = R / 2
    # halo
    base.alpha_composite(soft(lambda dr: dr.ellipse([cx - R * 0.32, R * 0.06, cx + R * 0.32, R * 0.64],
                                                     fill=ACCENT + (110,)), 50 * SS))

    def shaded(pts, light, dark, rounded=None):
        """A polygon (or rounded box) with a left-to-right gradient."""
        layer = Image.new("RGBA", (R, R), (0, 0, 0, 0))
        dl = ImageDraw.Draw(layer)
        if rounded is None:
            dl.polygon(pts, fill=(255, 255, 255, 255))
        else:
            dl.rounded_rectangle(pts, radius=rounded, fill=(255, 255, 255, 255))
        xs = np.linspace(0, 1, R)[None, :]
        band = 0.5 + 0.5 * np.cos((xs - 0.42) * math.pi * 2.6)
        rgb = np.zeros((R, R, 3))
        for c in range(3):
            rgb[:, :, c] = dark[c] + (light[c] - dark[c]) * band
        al = np.array(layer.split()[3])
        base.alpha_composite(Image.fromarray(np.dstack([np.clip(rgb, 0, 255), al]).astype(np.uint8), "RGBA"))

    d = ImageDraw.Draw(base)
    line = max(1, SS * 3)

    # two stacked freight crates behind the pack, one each side
    for (x0, y0, w, h) in [(cx - R * 0.27, R * 0.40, R * 0.17, R * 0.185),
                           (cx + R * 0.10, R * 0.43, R * 0.16, R * 0.155),
                           (cx - R * 0.25, R * 0.27, R * 0.13, R * 0.13)]:
        shaded([(x0, y0), (x0 + w, y0), (x0 + w, y0 + h), (x0, y0 + h)], CRATE_LT, CRATE_DK)
        d.rectangle([x0, y0, x0 + w, y0 + h], outline=METAL_LT + (255,), width=line)
        d.line([(x0, y0), (x0 + w, y0 + h)], fill=METAL_DK + (255,), width=line)
        d.line([(x0 + w, y0), (x0, y0 + h)], fill=METAL_DK + (255,), width=line)
        # amber stencil band
        by = y0 + h * 0.42
        neon(base, lambda dr, x0=x0, w=w, by=by, h=h: dr.rectangle([x0 + w * 0.08, by, x0 + w * 0.92, by + h * 0.12],
                                                                fill=ACCENT + (255,)), 6)

    # the pack body
    bx0, bx1, by0, by1 = cx - R * 0.12, cx + R * 0.12, R * 0.23, R * 0.585
    # side pockets
    for side in (-1, 1):
        px0 = cx + side * R * 0.12 - (R * 0.045 if side < 0 else 0)
        shaded([px0, R * 0.40, px0 + R * 0.045, R * 0.56], CANVAS_LT, CANVAS_DK, rounded=int(R * 0.012))
        d.line([(px0 + R * 0.006, R * 0.43), (px0 + R * 0.039, R * 0.43)], fill=ACCENT + (255,), width=line)
    shaded([bx0, by0, bx1, by1], CANVAS_LT, CANVAS_DK, rounded=int(R * 0.04))
    d.rounded_rectangle([bx0, by0, bx1, by1], radius=int(R * 0.04), outline=(30, 26, 22, 255), width=line)
    # front pocket
    shaded([cx - R * 0.085, R * 0.43, cx + R * 0.085, R * 0.56], CANVAS_LT, CANVAS_DK, rounded=int(R * 0.02))
    d.rounded_rectangle([cx - R * 0.085, R * 0.43, cx + R * 0.085, R * 0.56], radius=int(R * 0.02),
                        outline=(30, 26, 22, 255), width=line)
    d.line([(cx - R * 0.07, R * 0.455), (cx + R * 0.07, R * 0.455)], fill=ACCENT_BRIGHT + (255,), width=line)
    # bedroll across the top
    shaded([cx - R * 0.15, R * 0.185, cx + R * 0.15, R * 0.245], (150, 96, 60), (70, 42, 28), rounded=int(R * 0.03))
    for k in (-1, 1):
        d.rectangle([cx + k * R * 0.09 - R * 0.008, R * 0.18, cx + k * R * 0.09 + R * 0.008, R * 0.25],
                    fill=METAL_DK + (255,))
    # the flap and its straps
    flap = [(bx0 + R * 0.005, by0 + R * 0.02), (bx1 - R * 0.005, by0 + R * 0.02),
            (bx1 - R * 0.015, R * 0.37), (cx, R * 0.40), (bx0 + R * 0.015, R * 0.37)]
    shaded(flap, (138, 120, 96), (64, 54, 44))
    d.line(flap + [flap[0]], fill=(30, 26, 22, 255), width=line)
    for k in (-1, 1):
        x = cx + k * R * 0.06
        d.rectangle([x - R * 0.009, R * 0.33, x + R * 0.009, R * 0.47], fill=(40, 34, 28, 255))
        neon(base, lambda dr, x=x: dr.rectangle([x - R * 0.011, R * 0.455, x + R * 0.011, R * 0.47],
                                                 fill=ACCENT_BRIGHT + (255,)), 5)
    # the family core-prism as the clasp
    draw_core_prism(base, cx, R * 0.345, int(R * 0.055))
    # floor glow under the pack
    base.alpha_composite(soft(lambda dr: dr.ellipse([cx - R * 0.28, R * 0.575, cx + R * 0.28, R * 0.625],
                                                     fill=ACCENT + (150,)), 14 * SS))


# ---- pixel wordmark -----------------------------------------------------------------------------
def pixel_text(base, text, cy, max_w, px_max, face_top, face_bot, glow, extrude=0.0, gap=1):
    cells, cols = text_cells(text, gap)
    px = min(px_max, max_w / cols)
    w = cols * px
    ox, oy = (R - w) / 2, cy - 7 * px / 2
    # glow
    gl = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    pixels(ImageDraw.Draw(gl), cells, ox, oy, px, glow + (255,), inset=0.0)
    base.alpha_composite(gl.filter(ImageFilter.GaussianBlur(px * 1.1)))
    # extrusion (retro 3-D drop)
    if extrude > 0:
        ex = Image.new("RGBA", (R, R), (0, 0, 0, 0))
        ed = ImageDraw.Draw(ex)
        steps = int(px * extrude)
        for k in range(steps, 0, -SS):
            shade = 0.25 + 0.35 * (1 - k / steps)
            pixels(ed, cells, ox + k * 0.55, oy + k, px, tuple(int(c * shade) for c in ACCENT) + (255,), 0.0)
        base.alpha_composite(ex)
    # face: vertical gradient, each pixel a bevelled block
    face = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    fd = ImageDraw.Draw(face)
    for c, r in cells:
        t = r / 6.0
        col = tuple(int(face_top[i] * (1 - t) + face_bot[i] * t) for i in range(3))
        x, y = ox + c * px, oy + r * px
        g = px * 0.06
        fd.rectangle([x + g, y + g, x + px - g, y + px - g], fill=col + (255,))
        hi = tuple(min(255, int(v + (255 - v) * 0.55)) for v in col)
        fd.rectangle([x + g, y + g, x + px - g, y + g + px * 0.18], fill=hi + (255,))
        lo = tuple(int(v * 0.72) for v in col)
        fd.rectangle([x + g, y + px - g - px * 0.14, x + px - g, y + px - g], fill=lo + (255,))
    base.alpha_composite(face)
    return oy + 7 * px


def main():
    os.makedirs(OUT, exist_ok=True)
    os.makedirs(ICON, exist_ok=True)
    img = background()
    img = add_stars(img)
    horizon = R * 0.60
    grid_floor(img, horizon)
    exhibit(img)
    # dark band behind the wordmark so it reads over the grid
    img.alpha_composite(soft(lambda dr: dr.rectangle([0, R * 0.665, R, R * 0.935], fill=(6, 8, 14, 205)), 30 * SS))
    pixel_text(img, NAME, R * 0.755, R * 0.90, R * 0.016, BRIGHT, ACCENT, ACCENT, extrude=0.55)
    pixel_text(img, TAG, R * 0.885, R * 0.62, R * 0.0072, TAG_COL, TAG_COL, ACCENT)

    final = img.convert("RGB").resize((FINAL, FINAL), Image.LANCZOS)
    p1 = os.path.join(OUT, MOD + "_logo.png")
    p2 = os.path.join(OUT, MOD + "_logo_400.png")
    p3 = os.path.join(ICON, MOD + "_logo.png")
    final.save(p1)
    final.resize((400, 400), Image.LANCZOS).save(p2)
    final.resize((256, 256), Image.LANCZOS).save(p3)
    for p in (p1, p2, p3):
        print("wrote", os.path.relpath(p, ROOT))




def generate_gif(source=None, output=None):
    source = source or os.path.join(OUT, "nerostorage_logo.png")
    output = output or os.path.join(OUT, "nerostorage_logo.gif")
    with Image.open(source) as image:
        logo = image.convert("RGB")
    logo.thumbnail((400, 400), Image.Resampling.LANCZOS)
    w, h = logo.size
    color = ACCENT
    frames = []
    for index in range(14):
        t = index / 14
        phase = 2 * math.pi * t
        overlay = Image.new("RGBA", (w, h), (0, 0, 0, 0))
        draw = ImageDraw.Draw(overlay)
        # a glint sweeping across the exhibit
        x = w * (0.25 + 0.5 * t)
        draw.line((x, h * 0.12, x + w * 0.06, h * 0.40), fill=color + (110 + int(60 * math.sin(phase) ** 2),),
                  width=max(1, w // 120))
        overlay = overlay.filter(ImageFilter.MaxFilter(3))
        image = logo.convert("RGBA")
        image.alpha_composite(overlay.filter(ImageFilter.GaussianBlur(max(1, w * 0.008))))
        image.alpha_composite(overlay)
        frames.append(image.convert("RGB"))
    frames[0].save(output, save_all=True, append_images=frames[1:], duration=200, loop=0, optimize=True)
    return output


if __name__ == "__main__":
    import argparse
    parser = argparse.ArgumentParser(description="Generate the logo or animate its existing master PNG.")
    parser.add_argument("--gif", action="store_true", help="generate the animated logo")
    args = parser.parse_args()
    if args.gif:
        print("wrote", os.path.relpath(generate_gif(), ROOT))
    else:
        main()

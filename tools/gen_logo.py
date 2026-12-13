#!/usr/bin/env python3
"""
Generate the NEROSTORAGE mod logo (square), in the shared Neroland family style: a deep-space
starfield with two nebula glows and the family faceted hexagonal core-prism with a glowing centre
node + specular sparkle.

NeroStorage is the storage and backpack mod, so the exhibit is the Void Pack in isometric view: a
chamfered hard-shell pack with the family core-prism as its clasp, its open mouth a void pocket with a
spiral of light, and a stream of item cubes rising out of it on an arc (bigger on the inside), over a
fading hex storage-cell lattice and amber (#ffa940) trim, on the family perspective grid. The wordmark and tagline are drawn in a built-in 5x7 pixel font (no system font needed, so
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
TAG = 'BIGGER ON THE INSIDE'
ACCENT = (255, 169, 64)          # family colour #ffa940 (cargo amber)
ACCENT_BRIGHT = (255, 214, 150)
BRIGHT = (255, 246, 232)
NEBULA = (110, 70, 40)
STAR_TINT = (255, 232, 205)
TAG_COL = (255, 232, 205)
METAL_LT = (142, 152, 164)       # crate bands, light and dark
METAL_DK = (44, 49, 55)
SHELL = (74, 84, 98)             # the pack's hard shell
VOID_GLOW = (196, 120, 255)      # light inside the void pocket
CUBE_COLS = [(255, 169, 64), (38, 166, 154), (140, 178, 208), (196, 120, 255)]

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
# Isometric helpers: x to the right-down, z to the left-down, y up. One unit = U pixels.
U = R * 0.0150
ISO_CX, ISO_CY = R * 0.47, R * 0.45


def iso(x, y, z):
    return (ISO_CX + (x - z) * U * 0.866, ISO_CY + (x + z) * U * 0.5 - y * U)


def shade(col, f):
    return tuple(max(0, min(255, int(c * f))) for c in col)


def iso_cube(d, x, y, z, s, col, edge=None):
    """A cube with its lowest corner at (x, y, z), size s: top, left (z face) and right (x face)."""
    top = [iso(x, y + s, z), iso(x + s, y + s, z), iso(x + s, y + s, z + s), iso(x, y + s, z + s)]
    left = [iso(x, y, z + s), iso(x + s, y, z + s), iso(x + s, y + s, z + s), iso(x, y + s, z + s)]
    right = [iso(x + s, y, z), iso(x + s, y, z + s), iso(x + s, y + s, z + s), iso(x + s, y + s, z)]
    d.polygon(top, fill=shade(col, 1.15) + (255,))
    d.polygon(left, fill=shade(col, 0.80) + (255,))
    d.polygon(right, fill=shade(col, 0.58) + (255,))
    if edge:
        for face in (top, left, right):
            d.line(face + [face[0]], fill=edge + (255,), width=max(1, SS * 2))


def hex_lattice(base):
    """The storage-cell lattice behind the emblem: hexagon outlines fading out from the centre."""
    layer = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    rad = R * 0.045
    w, h = rad * math.sqrt(3), rad * 1.5
    cx, cy = R * 0.5, R * 0.36
    for row in range(-8, 9):
        for col in range(-8, 9):
            x = cx + col * w + (w / 2 if row % 2 else 0)
            y = cy + row * h
            dist = math.hypot(x - cx, (y - cy) * 1.15) / (R * 0.36)
            if dist > 1.0 or y > R * 0.60:
                continue
            a = int(150 * (1 - dist) ** 1.5)
            pts = [(x + math.cos(math.radians(60 * i + 30)) * rad * 0.92,
                    y + math.sin(math.radians(60 * i + 30)) * rad * 0.92) for i in range(6)]
            lit = (row * 7 + col * 13) % 11 == 0
            if lit:
                d.polygon(pts, fill=ACCENT + (int(a * 0.45),))
            d.line(pts + [pts[0]], fill=ACCENT_BRIGHT + (a,), width=SS * 2)
    base.alpha_composite(layer.filter(ImageFilter.GaussianBlur(SS)))
    base.alpha_composite(layer)


PACK_TOP = 7.0   # y of the pack's open mouth (y0 + H in exhibit)
# The rising arc of item cubes: (x, height above the mouth, z, size, colour).
STREAM = [(-0.6, 0.8, 0.0, 0.9, CUBE_COLS[0]), (-2.4, 3.0, -0.8, 1.2, CUBE_COLS[1]),
          (-3.2, 5.8, -2.6, 1.5, CUBE_COLS[2]), (-2.0, 8.4, -4.8, 1.8, CUBE_COLS[3]),
          (1.0, 10.2, -6.2, 2.0, CUBE_COLS[0]), (4.8, 10.8, -5.6, 1.9, CUBE_COLS[1]),
          (7.6, 9.6, -3.4, 1.6, CUBE_COLS[2])]


def draw_stream(base, items):
    """Item cubes (x, height above the mouth, z, size, colour, alpha) with a violet glow."""
    cubes = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    for (x, y, z, sz, col, alpha) in items:
        one = Image.new("RGBA", (R, R), (0, 0, 0, 0))
        iso_cube(ImageDraw.Draw(one), x - sz / 2, PACK_TOP + y, z - sz / 2, sz, col, edge=(18, 20, 26))
        if alpha < 255:
            one.putalpha(one.split()[3].point(lambda v, a=alpha: v * a // 255))
        cubes.alpha_composite(one)
    base.alpha_composite(soft(lambda dr: dr.bitmap((0, 0), cubes.split()[3], fill=VOID_GLOW + (120,)), 10 * SS))
    base.alpha_composite(cubes)


def stream_at(u):
    """A point on the arc, u from 0 (inside the mouth) to 1 (past the last cube), as (x, y, z, size)."""
    path = [(0.0, -0.6, 0.0, 0.6)] + [(x, y, z, sz) for (x, y, z, sz, _) in STREAM] + [(9.4, 7.6, -0.8, 1.3)]
    f = u * (len(path) - 1)
    i = min(int(f), len(path) - 2)
    t = f - i
    t = t * t * (3 - 2 * t)
    a, b = path[i], path[i + 1]
    return tuple(a[k] + (b[k] - a[k]) * t for k in range(4))


def exhibit(base, stream=True):
    cx = R / 2
    base.alpha_composite(soft(lambda dr: dr.ellipse([cx - R * 0.30, R * 0.08, cx + R * 0.30, R * 0.62],
                                                     fill=NEBULA + (140,)), 50 * SS))
    hex_lattice(base)

    # The Void Pack, seen from above-left: a chamfered hard-shell pack, 12 wide (x), 7 deep (z), 15 tall (y).
    W, Dp, H = 12.0, 8.0, 13.0
    x0, z0, y0 = -W / 2, -Dp / 2, -6.0
    # floor glow under the pack, drawn first so the pack sits in front of it
    fx, fy = iso(0, y0, 0)
    base.alpha_composite(soft(lambda dr: dr.ellipse([fx - R * 0.22, fy - R * 0.02, fx + R * 0.22, fy + R * 0.05],
                                                     fill=ACCENT + (130,)), 14 * SS))
    layer = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    c = 1.6  # chamfer on the vertical edges
    # front face (z = z0 + Dp), chamfer face, side face (x = x0 + W)
    zf, xr = z0 + Dp, x0 + W
    front = [iso(x0, y0, zf), iso(xr - c, y0, zf), iso(xr - c, y0 + H, zf), iso(x0, y0 + H, zf)]
    cham = [iso(xr - c, y0, zf), iso(xr, y0, zf - c), iso(xr, y0 + H, zf - c), iso(xr - c, y0 + H, zf)]
    side = [iso(xr, y0, zf - c), iso(xr, y0, z0), iso(xr, y0 + H, z0), iso(xr, y0 + H, zf - c)]
    top = [iso(x0, y0 + H, z0), iso(xr, y0 + H, z0), iso(xr, y0 + H, zf - c), iso(xr - c, y0 + H, zf),
           iso(x0, y0 + H, zf)]
    d.polygon(front, fill=SHELL + (255,))
    d.polygon(cham, fill=shade(SHELL, 0.78) + (255,))
    d.polygon(side, fill=shade(SHELL, 0.6) + (255,))
    d.polygon(top, fill=shade(SHELL, 1.2) + (255,))
    for face in (front, cham, side, top):
        d.line(face + [face[0]], fill=(18, 20, 26, 255), width=SS * 3)
    # carry handle across the back of the lid
    handle = [iso(x0 + 3.0 + 6.0 * t / 20, y0 + H + 1.6 * math.sin(math.pi * t / 20), z0 + 0.5) for t in range(21)]
    d.line(handle, fill=(30, 32, 38, 255), width=SS * 9)
    d.line(handle, fill=shade(SHELL, 1.3) + (255,), width=SS * 3)
    # panel seams and amber trim on the front
    for k in (0.32, 0.68):
        y = y0 + H * k
        d.line([iso(x0, y, zf), iso(xr - c, y, zf)], fill=(18, 20, 26, 255), width=SS * 2)
    trim = [iso(x0 + 0.8, y0 + H * 0.70, zf), iso(xr - c - 0.8, y0 + H * 0.70, zf),
            iso(xr - c - 0.8, y0 + H * 0.73, zf), iso(x0 + 0.8, y0 + H * 0.73, zf)]
    d.polygon(trim, fill=ACCENT + (255,))
    # padded shoulder straps arching off the side face: they make it a pack, not a box
    for zz in (z0 + 1.4, zf - c - 1.4):
        outer, inner = [], []
        for t in range(0, 21):
            f = t / 20
            y = y0 + 1.5 + (H - 3.0) * f
            bulge = 2.4 * math.sin(math.pi * f) ** 0.8
            outer.append(iso(xr + bulge + 0.2, y, zz))
            inner.append(iso(xr + bulge * 0.55, y, zz))
        strap = outer + inner[::-1]
        d.polygon(strap, fill=(36, 38, 46, 255))
        d.line(outer, fill=ACCENT + (255,), width=SS * 2)
    # front pocket with the hex clasp spot
    pocket = [iso(x0 + 1.5, y0 + 1.2, zf), iso(xr - c - 1.5, y0 + 1.2, zf), iso(xr - c - 1.5, y0 + H * 0.55, zf),
              iso(x0 + 1.5, y0 + H * 0.55, zf)]
    d.polygon(pocket, fill=shade(SHELL, 0.88) + (255,))
    d.line(pocket + [pocket[0]], fill=(18, 20, 26, 255), width=SS * 2)
    # amber status lights down the chamfer edge
    for i in range(4):
        y = y0 + H * (0.2 + 0.12 * i)
        px, py = iso(xr - c / 2, y, zf - c / 2)
        d.ellipse([px - SS * 5, py - SS * 5, px + SS * 5, py + SS * 5], fill=ACCENT_BRIGHT + (255,))
    base.alpha_composite(soft(lambda dr: dr.polygon(front + cham + side, fill=ACCENT + (60,)), 30 * SS))
    base.alpha_composite(layer)

    # The open mouth: a void pocket, darker and deeper than the pack could hold, with a spiral of light.
    mouth = [iso(x0 + 1.2, y0 + H, z0 + 1.0), iso(xr - 1.2, y0 + H, z0 + 1.0),
             iso(xr - 1.2, y0 + H, zf - 1.0), iso(x0 + 1.2, y0 + H, zf - 1.0)]
    mx = sum(p[0] for p in mouth) / 4
    my = sum(p[1] for p in mouth) / 4
    void = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    vd = ImageDraw.Draw(void)
    vd.polygon(mouth, fill=(6, 4, 14, 255))
    spiral = Image.new("RGBA", (R, R), (0, 0, 0, 0))
    sd = ImageDraw.Draw(spiral)
    for arm in range(3):
        pts = []
        for t in range(0, 120):
            a = t * 0.09 + arm * 2 * math.pi / 3
            rr = (t / 120) * U * 7
            pts.append((mx + math.cos(a) * rr, my + math.sin(a) * rr * 0.5))
        sd.line(pts, fill=VOID_GLOW + (220,), width=SS * 4)
    for _ in range(40):
        a, rr = rng.uniform(0, 2 * math.pi), rng.uniform(0, U * 6)
        px, py = mx + math.cos(a) * rr, my + math.sin(a) * rr * 0.5
        sd.ellipse([px - SS * 2, py - SS * 2, px + SS * 2, py + SS * 2], fill=(255, 255, 255, 230))
    mask = void.split()[3]
    spiral.putalpha(Image.fromarray(np.minimum(np.array(spiral.split()[3]), np.array(mask))))
    base.alpha_composite(void)
    base.alpha_composite(spiral.filter(ImageFilter.GaussianBlur(SS * 3)))
    base.alpha_composite(spiral)
    d2 = ImageDraw.Draw(base)
    d2.line(mouth + [mouth[0]], fill=ACCENT_BRIGHT + (255,), width=SS * 3)
    base.alpha_composite(soft(lambda dr: dr.ellipse([mx - U * 6, my - U * 5, mx + U * 6, my + U * 2],
                                                     fill=VOID_GLOW + (150,)), 24 * SS))

    # Items streaming up out of the pocket: small cubes on a rising arc, growing as they climb.
    if stream:
        draw_stream(base, [(x, y, z, sz, col, 255) for (x, y, z, sz, col) in STREAM])
        trail = [iso(x, PACK_TOP + y + sz / 2, z) for (x, y, z, sz, _) in STREAM]
        neon(base, lambda dr: dr.line(trail, fill=ACCENT_BRIGHT + (90,), width=SS * 2), 8)

    # The family core-prism as the clasp on the front pocket.
    px, py = iso((x0 + xr - c) / 2, y0 + H * 0.36, zf)
    draw_core_prism(base, px, py, int(R * 0.04))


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
    img = render_base()

    final = img.convert("RGB").resize((FINAL, FINAL), Image.LANCZOS)
    p1 = os.path.join(OUT, MOD + "_logo.png")
    p2 = os.path.join(OUT, MOD + "_logo_400.png")
    p3 = os.path.join(ICON, MOD + "_logo.png")
    final.save(p1)
    final.resize((400, 400), Image.LANCZOS).save(p2)
    final.resize((256, 256), Image.LANCZOS).save(p3)
    for p in (p1, p2, p3):
        print("wrote", os.path.relpath(p, ROOT))




def render_base(stream=True):
    """The whole logo at render size, optionally without the item stream."""
    img = background()
    img = add_stars(img)
    grid_floor(img, R * 0.60)
    exhibit(img, stream=stream)
    # dark band behind the wordmark so it reads over the grid
    img.alpha_composite(soft(lambda dr: dr.rectangle([0, R * 0.665, R, R * 0.935], fill=(6, 8, 14, 205)), 30 * SS))
    pixel_text(img, NAME, R * 0.755, R * 0.90, R * 0.016, BRIGHT, ACCENT, ACCENT, extrude=0.55)
    pixel_text(img, TAG, R * 0.885, R * 0.62, R * 0.0072, TAG_COL, TAG_COL, ACCENT)
    return img


FRAMES = 24
COUNT = 7


def generate_gif(source=None, output=None):
    """The animated logo: item cubes float up out of the void pocket and along the arc, on a loop.

    With a source PNG (used by the tests), small amber squares float up over that image instead."""
    output = output or os.path.join(OUT, "nerostorage_logo.gif")
    frames = []
    if source is None:
        base = render_base(stream=False)
        for index in range(FRAMES):
            frame = base.copy()
            items = []
            for k in range(COUNT):
                u = (k + index / FRAMES) / COUNT
                x, y, z, sz = stream_at(u)
                bob = 0.25 * math.sin(2 * math.pi * (index / FRAMES + k * 0.37))
                alpha = int(255 * min(1.0, u / 0.08, (1.0 - u) / 0.12))
                items.append((x, y + bob, z, sz, CUBE_COLS[k % len(CUBE_COLS)], max(0, alpha)))
            draw_stream(frame, items)
            frames.append(frame.convert("RGB").resize((400, 400), Image.LANCZOS))
    else:
        with Image.open(source) as image:
            logo = image.convert("RGB")
        logo.thumbnail((400, 400), Image.Resampling.LANCZOS)
        w, h = logo.size
        for index in range(FRAMES):
            image = logo.convert("RGBA")
            d = ImageDraw.Draw(image)
            for k in range(COUNT):
                u = (k + index / FRAMES) / COUNT
                x, y = w * (0.45 + 0.3 * math.sin(math.pi * u)), h * (0.5 - 0.4 * u)
                sz = max(1, w // 40)
                d.rectangle([x - sz, y - sz, x + sz, y + sz], fill=CUBE_COLS[k % len(CUBE_COLS)] + (255,))
            frames.append(image.convert("RGB"))
    frames[0].save(output, save_all=True, append_images=frames[1:], duration=90, loop=0, optimize=True)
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

#!/usr/bin/env python3
"""Paints NeroStorage's 16x16 block and item textures, deterministically, in the family palette (cargo amber
accent #ffa940 on steel). Needs Pillow. Run: ``python3 tools/gen_textures.py``; ``--check`` writes nothing and fails
when a texture is missing or differs. Edit this script, never the PNGs it writes.

Freight Crates: a framed panel crate per tier (wood and iron, steel with amber corners, dark plate with amber
bands); the front carries a latch plate. Bulk Bins: a steel housing whose front is a recessed dark panel, framed so
the face renderer's item and count sit inside it; the size shows as one, two or three amber pips.

Packs: a pack icon per tier (leather satchel, teal field pack, steel expedition pack, void-violet pack with amber
trim) and the Pack Harness (straps and a buckle). The worn pack's entity texture is greyscale: the render layer tints
the body in the tier's colour and the flap in its trim colour.
"""
from __future__ import annotations

import io
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
TEX = ROOT / "common" / "src" / "main" / "resources" / "assets" / "nerostorage" / "textures"

AMBER = (255, 169, 64, 255)
AMBER_DK = (186, 112, 30, 255)
BLACK = (14, 15, 18, 255)

CRATES = {
    # id: (panel, panel dark, frame, frame light, corner)
    "freight_crate": ((150, 106, 62, 255), (118, 80, 44, 255), (96, 102, 110, 255), (150, 158, 168, 255),
                      (150, 158, 168, 255)),
    "reinforced_freight_crate": ((112, 122, 134, 255), (88, 96, 108, 255), (58, 64, 72, 255),
                                 (142, 152, 164, 255), AMBER),
    "heavy_freight_crate": ((62, 68, 76, 255), (46, 50, 57, 255), (30, 33, 38, 255), (98, 106, 116, 255),
                            AMBER),
}
BINS = {"small_bulk_bin": 1, "bulk_bin": 2, "large_bulk_bin": 3}
STEEL = (110, 120, 132, 255)
STEEL_DK = (74, 82, 92, 255)
STEEL_LT = (150, 160, 172, 255)


def canvas(fill):
    return Image.new("RGBA", (16, 16), fill)


def rect(img, x0, y0, x1, y1, colour):
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            img.putpixel((x, y), colour)


def frame(img, colour, light):
    rect(img, 0, 0, 15, 0, light)
    rect(img, 0, 0, 0, 15, light)
    rect(img, 0, 15, 15, 15, colour)
    rect(img, 15, 0, 15, 15, colour)
    rect(img, 1, 1, 14, 1, colour)
    rect(img, 1, 14, 14, 14, colour)
    rect(img, 1, 1, 1, 14, colour)
    rect(img, 14, 1, 14, 14, colour)


def crate_side(spec, front=False, top=False):
    panel, dark, rim, light, corner = spec
    img = canvas(panel)
    # Planks or plates: horizontal seams every 4 px.
    for y in (5, 9):
        rect(img, 2, y, 13, y, dark)
    if top:
        rect(img, 2, 2, 13, 13, panel)
        for x in (5, 10):
            rect(img, x, 2, x, 13, dark)
    else:
        # A diagonal brace.
        for i in range(2, 14):
            img.putpixel((i, 15 - i), dark)
    frame(img, rim, light)
    for x, y in ((0, 0), (14, 0), (0, 14), (14, 14)):
        rect(img, x, y, x + 1, y + 1, corner)
    if front:
        rect(img, 6, 6, 9, 9, rim)
        rect(img, 7, 7, 8, 8, AMBER)
        rect(img, 7, 9, 8, 9, AMBER_DK)
    return img


def bin_side(pips, front=False, top=False):
    img = canvas(STEEL)
    frame(img, STEEL_DK, STEEL_LT)
    if top:
        rect(img, 3, 3, 12, 12, STEEL_DK)
        rect(img, 4, 4, 11, 11, STEEL)
    elif front:
        rect(img, 2, 2, 13, 13, STEEL_DK)
        rect(img, 3, 3, 12, 12, BLACK)
        for i in range(pips):
            img.putpixel((4 + 2 * i, 13), AMBER)
    else:
        for y in (5, 10):
            rect(img, 2, y, 13, y, STEEL_DK)
        for i in range(pips):
            img.putpixel((3 + 2 * i, 3), AMBER)
    return img


def kit(colour_a, colour_b):
    img = canvas((0, 0, 0, 0))
    # A folded plate with rivets and a strap.
    rect(img, 3, 4, 12, 12, colour_a)
    rect(img, 3, 4, 12, 4, colour_b)
    rect(img, 3, 12, 12, 12, BLACK)
    rect(img, 12, 4, 12, 12, BLACK)
    rect(img, 7, 3, 8, 13, AMBER)
    for x, y in ((4, 6), (11, 6), (4, 10), (11, 10)):
        img.putpixel((x, y), colour_b)
    return img


PACKS = {
    # id: (body, body dark, trim, trim dark)
    "satchel": ((139, 94, 60, 255), (104, 68, 42, 255), (58, 65, 72, 255), (38, 42, 48, 255)),
    "field_pack": ((63, 167, 160, 255), (40, 120, 115, 255), (58, 65, 72, 255), (38, 42, 48, 255)),
    "expedition_pack": ((124, 135, 148, 255), (88, 97, 108, 255), (58, 65, 72, 255), (38, 42, 48, 255)),
    "void_pack": ((196, 120, 255, 255), (128, 70, 190, 255), AMBER, AMBER_DK),
}
CLEAR = (0, 0, 0, 0)


def pack_icon(spec):
    body, dark, trim, trim_dk = spec
    img = canvas(CLEAR)
    # Carry loop, body, flap, pocket and two side straps.
    rect(img, 6, 1, 9, 1, trim_dk)
    rect(img, 6, 2, 6, 3, trim_dk)
    rect(img, 9, 2, 9, 3, trim_dk)
    rect(img, 3, 4, 12, 14, body)
    rect(img, 3, 14, 12, 14, dark)
    rect(img, 12, 4, 12, 14, dark)
    rect(img, 3, 4, 12, 7, trim)
    rect(img, 3, 7, 12, 7, trim_dk)
    rect(img, 7, 7, 8, 8, AMBER if trim != AMBER else (255, 230, 170, 255))
    rect(img, 5, 10, 10, 13, dark)
    rect(img, 5, 10, 10, 10, trim)
    rect(img, 2, 6, 2, 13, trim_dk)
    rect(img, 13, 6, 13, 13, trim_dk)
    return img


def harness_icon():
    img = canvas(CLEAR)
    leather = (139, 94, 60, 255)
    leather_dk = (104, 68, 42, 255)
    # Two crossed shoulder straps with a steel buckle where they meet.
    for i in range(12):
        img.putpixel((2 + i, 2 + i), leather)
        img.putpixel((3 + i, 2 + i), leather_dk)
        img.putpixel((13 - i, 2 + i), leather)
        img.putpixel((12 - i, 2 + i), leather_dk)
    rect(img, 6, 6, 9, 9, STEEL_DK)
    rect(img, 7, 7, 8, 8, AMBER)
    return img


def cube_uv(img, u, v, w, h, d, shade):
    """Fills one box's UV net: top and bottom, then the four sides, in vanilla's box layout."""
    rect(img, u + d, v, u + d + w - 1, v + d - 1, shade(1.0))
    rect(img, u + d + w, v, u + d + 2 * w - 1, v + d - 1, shade(0.6))
    rect(img, u, v + d, u + d - 1, v + d + h - 1, shade(0.8))
    rect(img, u + d, v + d, u + d + w - 1, v + d + h - 1, shade(0.7))
    rect(img, u + d + w, v + d, u + 2 * d + w - 1, v + d + h - 1, shade(0.8))
    rect(img, u + 2 * d + w, v + d, u + 2 * d + 2 * w - 1, v + d + h - 1, shade(0.95))


def pack_entity():
    img = Image.new("RGBA", (64, 32), CLEAR)

    def grey(f):
        g = int(235 * f)
        return (g, g, g, 255)

    # Body: 8 x 10 x 3 at (0, 0). The outward face (+z) gets a pocket and seams.
    cube_uv(img, 0, 0, 8, 10, 3, grey)
    rect(img, 14, 3, 21, 3, grey(0.75))
    rect(img, 15, 7, 20, 11, grey(0.8))
    rect(img, 15, 7, 20, 7, grey(0.65))
    rect(img, 14, 12, 21, 12, grey(0.7))
    # Flap: 8 x 4 x 3 at (0, 16), with a buckle on the outward face.
    cube_uv(img, 0, 16, 8, 4, 3, grey)
    rect(img, 14, 22, 21, 22, grey(0.75))
    rect(img, 17, 20, 18, 22, grey(0.5))
    return img


def outputs():
    out = {}
    for crate, spec in CRATES.items():
        out[TEX / "block" / f"{crate}_side.png"] = crate_side(spec)
        out[TEX / "block" / f"{crate}_front.png"] = crate_side(spec, front=True)
        out[TEX / "block" / f"{crate}_top.png"] = crate_side(spec, top=True)
    for bin_id, pips in BINS.items():
        out[TEX / "block" / f"{bin_id}_side.png"] = bin_side(pips)
        out[TEX / "block" / f"{bin_id}_front.png"] = bin_side(pips, front=True)
        out[TEX / "block" / f"{bin_id}_top.png"] = bin_side(pips, top=True)
    out[TEX / "item" / "reinforced_crate_kit.png"] = kit((112, 122, 134, 255), (150, 160, 172, 255))
    out[TEX / "item" / "heavy_crate_kit.png"] = kit((62, 68, 76, 255), (98, 106, 116, 255))
    for pack, spec in PACKS.items():
        out[TEX / "item" / f"{pack}.png"] = pack_icon(spec)
    out[TEX / "item" / "pack_harness.png"] = harness_icon()
    out[TEX / "entity" / "pack.png"] = pack_entity()
    return out


def png(img) -> bytes:
    buf = io.BytesIO()
    img.save(buf, format="PNG", optimize=False)
    return buf.getvalue()


def main(argv):
    check = "--check" in argv
    stale = []
    for path, img in outputs().items():
        data = png(img)
        if path.exists() and path.read_bytes() == data:
            continue
        if check:
            stale.append(path.relative_to(ROOT))
            continue
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)
    for path in stale:
        print(f"stale or missing: {path}")
    return 1 if stale else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

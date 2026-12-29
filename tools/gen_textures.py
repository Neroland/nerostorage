#!/usr/bin/env python3
"""Paints NeroStorage's 16x16 block and item textures, deterministically, in the family palette (cargo amber
accent #ffa940 on steel). Needs Pillow. Run: ``python3 tools/gen_textures.py``; ``--check`` writes nothing and fails
when a texture is missing or differs. Edit this script, never the PNGs it writes.

Freight Crates: a framed panel crate per tier (wood and iron, steel with amber corners, dark plate with amber
bands); the front carries a latch plate. Bulk Bins: a steel housing whose front is a recessed dark panel, framed so
the face renderer's item and count sit inside it; the size shows as one, two or three amber pips.

Packs: a pack icon per tier in two layers: a greyscale body the item model tints (with the pack's dye colour from the
Pack Station or, undyed, the tier's colour: leather satchel, teal field pack, steel expedition pack, void-violet
pack) and an untinted trim layer (steel, amber on the Void Pack); and the Pack Harness (straps and a buckle).

Pack Station: a steel workbench with an amber-edged dock on top (a pack shows in it while docked) and a tool rack on
the front. Camp: a canvas pack with a steel flap and amber buckle, and a padded canvas bedroll with a pillow. The worn pack's entity texture is greyscale: the render layer tints
the body in the tier's colour and the flap in its trim colour.

Locker: a tall steel cabinet whose door runs over both halves, with vents above and a handle and amber name card below.
Drop Box: a dark posting slot under a raised amber lip. Supply Cache: a steel box with a teal band and a parcel mark.

Pack modules: one circuit card in Core's steel with a teal edge and amber contacts, and a symbol per module (an amber
horseshoe magnet, an amber funnel, a void-violet rift, a teal refill arrow over a stack, and four teal arrows pressing
into an amber block).

Bin Linker: a steel switchboard; the front shows four compartments wired to a hub, dark while it is off and teal and
amber while it works. Item Finder: a steel hand scanner with a teal lens, an amber blip and an amber trigger. The
highlight texture is plain white: outlines drawn in the world take their colour from the vertices.

Block textures are finished by tools/neroland_style.py (the shared Neroland block style) as they are written; the
colours below are the ones before that step. ``--check`` compares pixels, and that every block texture is finished.
"""
from __future__ import annotations

import io
import sys
import tempfile
from pathlib import Path

from PIL import Image

from neroland_style import is_finished, save_block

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


def pack_icon_parts(spec):
    """The pack icon in two layers: a greyscale body (layer0, tinted with the pack's dye colour or, undyed, the
    tier's own colour) and the untinted trim (layer1: carry loop, flap, buckle, pocket edge and side straps)."""
    _body, _dark, trim, trim_dk = spec
    grey = (235, 235, 235, 255)
    grey_dk = (165, 165, 165, 255)
    body = canvas(CLEAR)
    rect(body, 3, 4, 12, 14, grey)
    rect(body, 3, 14, 12, 14, grey_dk)
    rect(body, 12, 4, 12, 14, grey_dk)
    rect(body, 5, 10, 10, 13, grey_dk)
    over = canvas(CLEAR)
    rect(over, 6, 1, 9, 1, trim_dk)
    rect(over, 6, 2, 6, 3, trim_dk)
    rect(over, 9, 2, 9, 3, trim_dk)
    rect(over, 3, 4, 12, 7, trim)
    rect(over, 3, 7, 12, 7, trim_dk)
    rect(over, 7, 7, 8, 8, AMBER if trim != AMBER else (255, 230, 170, 255))
    rect(over, 5, 10, 10, 10, trim)
    rect(over, 2, 6, 2, 13, trim_dk)
    rect(over, 13, 6, 13, 13, trim_dk)
    return body, over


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


TEAL = (63, 182, 200, 255)
TEAL_DK = (36, 120, 134, 255)
VOID = (196, 120, 255, 255)
VOID_DK = (110, 56, 170, 255)
CARD = (82, 90, 101, 255)


def module_card():
    img = canvas(CLEAR)
    rect(img, 1, 2, 14, 13, STEEL_DK)
    rect(img, 2, 3, 13, 12, CARD)
    rect(img, 1, 2, 14, 2, TEAL)
    rect(img, 1, 2, 1, 13, TEAL_DK)
    rect(img, 14, 3, 14, 13, BLACK)
    rect(img, 2, 13, 14, 13, BLACK)
    for x in (3, 6, 9, 12):
        img.putpixel((x, 14), AMBER)
    return img


def module_icon(kind):
    img = module_card()
    if kind == "magnet_module":
        rect(img, 4, 5, 5, 10, AMBER)
        rect(img, 10, 5, 11, 10, AMBER)
        rect(img, 5, 10, 10, 11, AMBER_DK)
        rect(img, 4, 4, 5, 5, STEEL_LT)
        rect(img, 10, 4, 11, 5, STEEL_LT)
    elif kind == "pickup_filter_module":
        rect(img, 3, 4, 12, 5, AMBER)
        rect(img, 4, 6, 11, 6, AMBER)
        rect(img, 5, 7, 10, 7, AMBER_DK)
        rect(img, 6, 8, 9, 8, AMBER_DK)
        rect(img, 7, 9, 8, 11, AMBER)
        img.putpixel((5, 4), STEEL_LT)
        img.putpixel((10, 4), STEEL_LT)
    elif kind == "void_filter_module":
        rect(img, 5, 4, 10, 11, VOID_DK)
        rect(img, 4, 5, 11, 10, VOID_DK)
        rect(img, 5, 5, 10, 10, VOID)
        rect(img, 6, 6, 9, 9, BLACK)
        img.putpixel((6, 6), VOID_DK)
        img.putpixel((9, 9), VOID_DK)
    elif kind == "refill_module":
        rect(img, 4, 9, 11, 11, STEEL_LT)
        rect(img, 4, 11, 11, 11, STEEL)
        rect(img, 7, 5, 8, 8, TEAL)
        rect(img, 5, 6, 10, 6, TEAL)
        rect(img, 6, 5, 9, 5, TEAL)
        rect(img, 7, 4, 8, 4, TEAL_DK)
    elif kind == "compactor_module":
        rect(img, 6, 6, 9, 9, AMBER)
        rect(img, 6, 9, 9, 9, AMBER_DK)
        rect(img, 9, 6, 9, 9, AMBER_DK)
        rect(img, 7, 4, 8, 4, TEAL)
        rect(img, 7, 11, 8, 11, TEAL)
        rect(img, 4, 7, 4, 8, TEAL)
        rect(img, 11, 7, 11, 8, TEAL)
        for x, y in ((3, 4), (12, 4), (3, 11), (12, 11)):
            img.putpixel((x, y), STEEL_LT)
    elif kind == "battery_module":
        # An upright cell with its terminal, three of four charge bars lit.
        rect(img, 7, 3, 8, 3, STEEL_LT)
        rect(img, 5, 4, 10, 12, STEEL_LT)
        rect(img, 6, 5, 9, 11, BLACK)
        rect(img, 6, 11, 9, 11, TEAL)
        rect(img, 6, 9, 9, 9, TEAL)
        rect(img, 6, 7, 9, 7, TEAL)
        rect(img, 10, 5, 10, 12, STEEL)
    elif kind == "uplink_module":
        # A crate below, sending up through a signal arc.
        rect(img, 5, 9, 10, 12, AMBER)
        rect(img, 5, 12, 10, 12, AMBER_DK)
        rect(img, 7, 9, 8, 10, AMBER_DK)
        rect(img, 7, 6, 8, 7, TEAL)
        rect(img, 5, 5, 5, 6, TEAL)
        rect(img, 10, 5, 10, 6, TEAL)
        rect(img, 6, 4, 9, 4, TEAL)
        rect(img, 3, 4, 3, 6, TEAL_DK)
        rect(img, 12, 4, 12, 6, TEAL_DK)
    elif kind == "oxygen_reservoir_module":
        rect(img, 7, 4, 8, 4, AMBER)
        rect(img, 6, 5, 9, 11, STEEL_LT)
        rect(img, 5, 6, 10, 10, STEEL_LT)
        rect(img, 6, 6, 9, 10, STEEL_DK)
        rect(img, 6, 8, 9, 10, TEAL)
        rect(img, 6, 8, 9, 8, (150, 226, 236, 255))
        img.putpixel((3, 6), TEAL)
        img.putpixel((12, 9), TEAL)
        img.putpixel((3, 10), TEAL_DK)
        img.putpixel((12, 5), TEAL_DK)
    elif kind == "shielded_lining_module":
        rect(img, 4, 4, 11, 8, STEEL_LT)
        rect(img, 5, 9, 10, 9, STEEL_LT)
        rect(img, 6, 10, 9, 10, STEEL_LT)
        rect(img, 7, 11, 8, 11, STEEL_LT)
        rect(img, 5, 5, 10, 8, BLACK)
        rect(img, 6, 9, 9, 9, BLACK)
        rect(img, 7, 10, 8, 10, BLACK)
        # The trefoil: two upper blades, one lower, round a hub.
        rect(img, 5, 5, 6, 6, AMBER)
        rect(img, 9, 5, 10, 6, AMBER)
        rect(img, 7, 9, 8, 10, AMBER)
        rect(img, 7, 7, 8, 7, AMBER)
    return img


MODULES = ["magnet_module", "pickup_filter_module", "void_filter_module", "refill_module", "compactor_module",
           "battery_module", "uplink_module", "oxygen_reservoir_module", "shielded_lining_module"]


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


CANVAS = (176, 152, 112, 255)
CANVAS_DK = (132, 110, 76, 255)
CANVAS_LT = (204, 184, 146, 255)


def station(face):
    """The Pack Station: a steel workbench with an amber-edged dock on top; the front carries a tool rack."""
    img = canvas(STEEL)
    frame(img, STEEL_DK, STEEL_LT)
    if face == "top" or face == "top_docked":
        rect(img, 3, 3, 12, 12, STEEL_DK)
        rect(img, 4, 4, 11, 11, BLACK)
        for x, y in ((3, 3), (12, 3), (3, 12), (12, 12)):
            img.putpixel((x, y), AMBER)
        if face == "top_docked":
            rect(img, 5, 5, 10, 10, CANVAS)
            rect(img, 5, 5, 10, 6, STEEL_LT)
            rect(img, 7, 6, 8, 7, AMBER)
            rect(img, 10, 5, 10, 10, CANVAS_DK)
    elif face == "front":
        rect(img, 2, 3, 13, 3, AMBER_DK)
        rect(img, 2, 4, 13, 4, AMBER)
        for x in (4, 7, 10):
            rect(img, x, 6, x, 11, STEEL_LT)
            img.putpixel((x, 12), STEEL_DK)
        rect(img, 2, 13, 13, 13, STEEL_DK)
    else:
        rect(img, 2, 4, 13, 4, AMBER)
        for y in (8, 12):
            rect(img, 2, y, 13, y, STEEL_DK)
    return img


def locker(face):
    """The locker: one door over two blocks, so the halves share its side seams and leave out the edge between them."""
    img = canvas(STEEL)
    if face == "top":
        frame(img, STEEL_DK, STEEL_LT)
        rect(img, 3, 3, 12, 12, CARD)
        return img
    rect(img, 0, 0, 0, 15, STEEL_LT)
    rect(img, 15, 0, 15, 15, STEEL_DK)
    if face == "side":
        rect(img, 5, 0, 5, 15, STEEL_DK)
        rect(img, 10, 0, 10, 15, STEEL_DK)
        return img
    rect(img, 1, 0, 1, 15, STEEL_DK)
    rect(img, 14, 0, 14, 15, STEEL_DK)
    rect(img, 2, 0, 13, 15, CARD)
    rect(img, 2, 0, 2, 15, STEEL_LT)
    if face == "upper":
        rect(img, 0, 0, 15, 0, STEEL_LT)
        rect(img, 1, 1, 14, 1, STEEL_DK)
        rect(img, 2, 2, 13, 2, STEEL_LT)
        for y in (4, 6, 8):
            rect(img, 5, y, 10, y, BLACK)
        rect(img, 5, 11, 10, 13, AMBER_DK)
        rect(img, 5, 11, 10, 12, AMBER)
    else:
        rect(img, 11, 1, 12, 5, STEEL_LT)
        rect(img, 12, 1, 12, 5, BLACK)
        img.putpixel((11, 7), AMBER)
        for y in (10, 12):
            rect(img, 5, y, 10, y, BLACK)
        rect(img, 1, 14, 14, 14, STEEL_DK)
        rect(img, 0, 15, 15, 15, STEEL_DK)
    return img


def drop_box(face):
    img = canvas(STEEL)
    frame(img, STEEL_DK, STEEL_LT)
    if face == "top":
        rect(img, 3, 3, 12, 12, CARD)
        rect(img, 3, 3, 12, 3, STEEL_LT)
    elif face == "front":
        rect(img, 2, 3, 13, 4, AMBER)
        rect(img, 2, 5, 13, 5, AMBER_DK)
        rect(img, 3, 6, 12, 7, BLACK)
        rect(img, 3, 10, 12, 13, CARD)
        rect(img, 3, 10, 12, 10, STEEL_LT)
        rect(img, 7, 11, 8, 12, BLACK)
    else:
        rect(img, 2, 4, 13, 4, AMBER)
        rect(img, 2, 9, 13, 9, STEEL_DK)
    return img


def supply_cache(face):
    img = canvas(CARD)
    frame(img, STEEL_DK, STEEL_LT)
    if face == "top":
        rect(img, 2, 7, 13, 8, TEAL)
        rect(img, 7, 2, 8, 13, TEAL)
        rect(img, 6, 6, 9, 9, TEAL_DK)
        return img
    rect(img, 2, 3, 13, 4, TEAL)
    rect(img, 2, 5, 13, 5, TEAL_DK)
    if face == "front":
        rect(img, 5, 7, 10, 12, AMBER)
        rect(img, 5, 12, 10, 12, AMBER_DK)
        rect(img, 10, 7, 10, 12, AMBER_DK)
        rect(img, 7, 7, 8, 12, BLACK)
        rect(img, 5, 9, 10, 9, BLACK)
    else:
        rect(img, 2, 10, 13, 10, STEEL_DK)
    return img


def camp_pack(face):
    """A camp's pack, set down: canvas with a steel flap and an amber buckle."""
    img = canvas(CANVAS)
    if face == "top":
        rect(img, 0, 0, 15, 15, STEEL)
        rect(img, 0, 0, 15, 0, STEEL_LT)
        rect(img, 7, 6, 8, 9, AMBER)
        return img
    rect(img, 0, 0, 15, 4, STEEL)
    rect(img, 0, 4, 15, 4, STEEL_DK)
    rect(img, 0, 15, 15, 15, CANVAS_DK)
    if face == "front":
        rect(img, 7, 4, 8, 6, AMBER)
        rect(img, 4, 9, 11, 13, CANVAS_DK)
        rect(img, 4, 9, 11, 9, STEEL)
    else:
        rect(img, 2, 5, 2, 14, STEEL_DK)
        rect(img, 13, 5, 13, 14, STEEL_DK)
    return img


def bedroll(face):
    """A camp's bedroll: a padded canvas roll with steel ties; the head end has a pillow."""
    img = canvas(CANVAS)
    if face == "side":
        img = canvas(CLEAR)
        rect(img, 0, 13, 15, 15, CANVAS_DK)
        rect(img, 0, 13, 15, 13, CANVAS_LT)
        return img
    for y in (4, 11):
        rect(img, 0, y, 15, y, CANVAS_DK)
    rect(img, 0, 0, 0, 15, CANVAS_DK)
    rect(img, 15, 0, 15, 15, CANVAS_DK)
    if face == "head_top":
        rect(img, 2, 1, 13, 6, CANVAS_LT)
        rect(img, 2, 6, 13, 6, CANVAS_DK)
    else:
        rect(img, 0, 14, 15, 14, STEEL_DK)
        rect(img, 7, 14, 8, 14, AMBER)
    return img


LEATHER = (139, 94, 60, 255)
LEATHER_DK = (104, 68, 42, 255)
LEATHER_LT = (170, 122, 82, 255)


def pouch_icon(kind):
    """A drawstring leather pouch with an amber tie and a sample of what it holds peeking out."""
    img = canvas(CLEAR)
    if kind == "tool_roll":
        # A rolled leather wrap with two amber straps and tool handles poking out of the top.
        rect(img, 3, 1, 3, 5, (120, 84, 52, 255))
        rect(img, 6, 2, 6, 5, STEEL_LT)
        rect(img, 9, 1, 9, 5, (120, 84, 52, 255))
        rect(img, 12, 3, 12, 5, STEEL)
        rect(img, 1, 5, 14, 13, LEATHER)
        rect(img, 1, 5, 14, 5, LEATHER_LT)
        rect(img, 1, 13, 14, 13, LEATHER_DK)
        rect(img, 14, 6, 14, 13, LEATHER_DK)
        rect(img, 4, 5, 5, 13, AMBER)
        rect(img, 10, 5, 11, 13, AMBER)
        rect(img, 5, 5, 5, 13, AMBER_DK)
        rect(img, 11, 5, 11, 13, AMBER_DK)
        return img
    samples = {
        "ore_pouch": ((216, 175, 147, 255), (150, 110, 80, 255)),
        "seed_pouch": ((120, 190, 70, 255), (70, 130, 40, 255)),
        "charge_pouch": ((220, 220, 230, 255), (120, 120, 130, 255)),
    }
    hi, lo = samples[kind]
    # Contents above the neck.
    if kind == "charge_pouch":
        for x in (5, 8, 11):
            rect(img, x, 1, x, 4, (120, 84, 52, 255))
            img.putpixel((x, 1), hi)
    else:
        rect(img, 5, 2, 10, 4, lo)
        rect(img, 6, 2, 9, 3, hi)
    # Neck, tie and body.
    rect(img, 5, 4, 10, 5, LEATHER_DK)
    rect(img, 4, 5, 11, 5, AMBER)
    rect(img, 11, 6, 12, 7, AMBER_DK)
    rect(img, 3, 6, 12, 14, LEATHER)
    rect(img, 2, 8, 13, 13, LEATHER)
    rect(img, 3, 6, 4, 13, LEATHER_LT)
    rect(img, 2, 13, 13, 14, LEATHER_DK)
    rect(img, 12, 8, 13, 13, LEATHER_DK)
    rect(img, 7, 9, 8, 10, AMBER)
    return img


def dolly_icon():
    """A hand truck: steel frame and handle, an amber toe plate and two black wheels."""
    img = canvas(CLEAR)
    rect(img, 4, 1, 6, 1, STEEL_LT)
    rect(img, 5, 1, 5, 12, STEEL)
    rect(img, 6, 2, 6, 12, STEEL_DK)
    rect(img, 7, 5, 11, 10, (142, 108, 70, 255))
    rect(img, 7, 5, 11, 5, (170, 132, 88, 255))
    rect(img, 9, 7, 9, 8, AMBER)
    rect(img, 5, 11, 13, 12, AMBER)
    rect(img, 5, 12, 13, 12, AMBER_DK)
    for cx in (5, 11):
        rect(img, cx - 1, 13, cx + 1, 15, BLACK)
        img.putpixel((cx, 14), STEEL)
    return img


def tether_icon():
    """A coiled amber cord through a steel ring with a void-crystal charm."""
    img = canvas(CLEAR)
    ring = [(6, 2), (7, 2), (8, 2), (9, 2), (5, 3), (10, 3), (5, 4), (10, 4), (6, 5), (9, 5)]
    for x, y in ring:
        img.putpixel((x, y), STEEL_LT)
    for i in range(7):
        img.putpixel((7 + (i % 2), 5 + i), AMBER if i % 2 == 0 else AMBER_DK)
    for x, y in [(3, 9), (4, 8), (5, 8), (6, 9), (9, 9), (10, 8), (11, 8), (12, 9), (4, 10), (11, 10)]:
        img.putpixel((x, y), AMBER)
    rect(img, 6, 11, 9, 14, VOID_DK)
    rect(img, 7, 11, 8, 13, VOID)
    img.putpixel((7, 11), (230, 200, 255, 255))
    return img


def linker(face):
    """The Bin Linker: four compartments wired to a hub on the front, a sorting grate on top."""
    img = canvas(STEEL)
    frame(img, STEEL_DK, STEEL_LT)
    if face == "top":
        rect(img, 3, 3, 12, 12, STEEL_DK)
        rect(img, 4, 4, 11, 11, BLACK)
        rect(img, 7, 4, 8, 11, STEEL_LT)
        rect(img, 4, 7, 11, 8, STEEL_LT)
        rect(img, 7, 7, 8, 8, AMBER_DK)
    elif face == "side":
        rect(img, 2, 7, 13, 8, STEEL_DK)
        for x in (4, 11):
            rect(img, x, 3, x, 12, STEEL_DK)
            rect(img, x, 7, x, 8, AMBER_DK)
    else:
        lit = face == "front_lit"
        wire = TEAL if lit else (52, 60, 68, 255)
        hub = AMBER if lit else (88, 70, 46, 255)
        cell = (120, 226, 238, 255) if lit else (66, 74, 84, 255)
        rect(img, 2, 2, 13, 13, STEEL_DK)
        rect(img, 3, 3, 12, 12, BLACK)
        for i in range(4, 12):
            img.putpixel((i, i), wire)
            img.putpixel((15 - i, i), wire)
        for x, y in ((3, 3), (10, 3), (3, 10), (10, 10)):
            rect(img, x, y, x + 2, y + 2, wire)
            rect(img, x + 1, y + 1, x + 1, y + 1, cell)
        rect(img, 6, 6, 9, 9, (AMBER_DK if lit else (58, 48, 34, 255)))
        rect(img, 7, 7, 8, 8, hub)
    return img


def finder_icon():
    """A hand scanner: a round teal lens in a steel ring, an amber blip and a grip with an amber trigger."""
    img = canvas(CLEAR)
    for y in range(1, 11):
        for x in range(3, 13):
            d = (x - 7.5) ** 2 + (y - 5.5) ** 2
            if d <= 24:
                img.putpixel((x, y), STEEL_LT if x + y < 11 else STEEL_DK)
            if d <= 13:
                img.putpixel((x, y), TEAL_DK)
            if d <= 5:
                img.putpixel((x, y), TEAL)
    rect(img, 9, 4, 10, 5, AMBER)
    img.putpixel((5, 3), (170, 240, 248, 255))
    img.putpixel((6, 3), (170, 240, 248, 255))
    rect(img, 6, 11, 9, 15, STEEL_DK)
    rect(img, 6, 11, 6, 14, STEEL)
    rect(img, 7, 12, 8, 13, AMBER)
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
        body, trim = pack_icon_parts(spec)
        out[TEX / "item" / f"{pack}.png"] = body
        out[TEX / "item" / f"{pack}_trim.png"] = trim
    for face in ("side", "front", "top", "top_docked"):
        out[TEX / "block" / f"pack_station_{face}.png"] = station(face)
    for name, face in (("top", "top"), ("side", "side"), ("front", "lower"), ("upper_front", "upper")):
        out[TEX / "block" / f"locker_{name}.png"] = locker(face)
    for face in ("side", "front", "top"):
        out[TEX / "block" / f"drop_box_{face}.png"] = drop_box(face)
        out[TEX / "block" / f"supply_cache_{face}.png"] = supply_cache(face)
    for face in ("side", "front", "top"):
        out[TEX / "block" / f"camp_pack_{face}.png"] = camp_pack(face)
    for face in ("head_top", "foot_top", "side"):
        out[TEX / "block" / f"bedroll_{face}.png"] = bedroll(face)
    out[TEX / "item" / "pack_harness.png"] = harness_icon()
    for module in MODULES:
        out[TEX / "item" / f"{module}.png"] = module_icon(module)
    for pouch in ("ore_pouch", "seed_pouch", "tool_roll", "charge_pouch"):
        out[TEX / "item" / f"{pouch}.png"] = pouch_icon(pouch)
    out[TEX / "item" / "crate_dolly.png"] = dolly_icon()
    out[TEX / "item" / "pack_tether.png"] = tether_icon()
    for face in ("side", "front", "front_lit", "top"):
        out[TEX / "block" / f"bin_linker_{face}.png"] = linker(face)
    out[TEX / "item" / "item_finder.png"] = finder_icon()
    out[TEX / "misc" / "highlight.png"] = canvas((255, 255, 255, 255))
    out[TEX / "entity" / "pack.png"] = pack_entity()
    return out


def is_block(path) -> bool:
    return path.parent == TEX / "block"


def png(path, img) -> bytes:
    """The PNG file for a texture; a block texture goes through the shared finishing step."""
    if is_block(path):
        with tempfile.TemporaryDirectory() as tmp:
            file = Path(tmp) / path.name
            save_block(img, str(file), "nerostorage")
            return file.read_bytes()
    buf = io.BytesIO()
    img.save(buf, format="PNG", optimize=False)
    return buf.getvalue()


def up_to_date(path, data) -> bool:
    """Whether the file on disk has the pixels of `data` and, for a block texture, the finished mark."""
    if not path.exists():
        return False
    with Image.open(path) as now, Image.open(io.BytesIO(data)) as want:
        return (now.size == want.size and now.convert("RGBA").tobytes() == want.convert("RGBA").tobytes()
                and (is_finished(now) or not is_block(path)))


def main(argv):
    check = "--check" in argv
    stale = []
    for path, img in outputs().items():
        data = png(path, img)
        if up_to_date(path, data):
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

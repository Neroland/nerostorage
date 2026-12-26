#!/usr/bin/env python3
"""Generate NeroStorage's colony building for NeroColonies: the Quartermaster's Store (a mod building).

Run from the repository root:

    python3 tools/gen_colony_blueprints.py           # write the JSON, then check it
    python3 tools/gen_colony_blueprints.py --check   # check the shipped JSON only (fails on drift)

NeroColonies (1.0.0+) builds blueprints another mod ships under ``data/<modid>/nerocolonies/blueprints/``.
NeroStorage ships one chain there, the Quartermaster's Store, levels I to III. It is data only: NeroStorage never
depends on NeroColonies, and nothing here gates a NeroStorage block, recipe or item.

What it is: a storehouse with a wide loading door and shelves of Freight Crates and Bulk Bins stacked two high,
around the colony's own boxes (a Colony Depot from level I, Storage Crates from level II). The colony boxes hold
the colony's goods. The crates and bins are placed empty. Every level opens a place for the Quartermaster, who
keeps colony storage tidy; from level II a Hauler works there too. Level III adds a Pack Station.

Only blocks the player can craft are in the bill: Reinforced and Heavy Freight Crates are made with a kit on a
placed crate, so they are never asked for. Never a Camp Pack or a Bedroll (those belong to a pitched camp).

The rules checked (``check``): the mod-building purity rule NeroColonies applies (only ``nerostorage:``,
``nerolandcore:`` and ``nerocolonies:`` blocks plus air, only those namespaces as materials, at least one
material, never ``"stage": "founding"``, ``upgrade_to`` only inside ``nerostorage``); every block a registered
NeroStorage block with an item; NeroColonies' default size limits; a full floor; a south entrance; a walkable
way to every fitting; block light of at least 1, spread around the shelves, on every roofed cell a mob could
stand on (reachable or not); no floating block; upgrades never shrink; the fittings of a level standing on the
same plot cell, in the same state, in every higher level (an upgrade never replaces a block entity); more colony
boxes, crates and bins than the level below; a bill that rises per level; stage settled or growing; display
names in ``en_us``. ``--check`` also fails on drift.

Coordinates: x runs west -> east, z runs north -> south, y up. The FRONT is the +Z (south) side, where the
entrance is. Layer 0 is the floor. The plot of a chain is its top level's footprint; a lower level stands
centred on X and flush with the plot's south edge, as NeroColonies places an upgrade. Standard library only.
"""
import json
import math
import os
import sys
from collections import deque

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
RES = os.path.join(ROOT, "common", "src", "main", "resources")
OUT_DIR = os.path.join(RES, "data", "nerostorage", "nerocolonies", "blueprints")
LANG = os.path.join(RES, "assets", "nerostorage", "lang", "en_us.json")
BLOCKSTATES = os.path.join(RES, "assets", "nerostorage", "blockstates")
ITEMS = os.path.join(RES, "assets", "nerostorage", "items")

OWN = "nerostorage"
AIR = "minecraft:air"
MAX_W, MAX_H = 32, 40          # NeroColonies' default maxBlueprintFootprint / maxBlueprintHeight
CLEAR_UP_TO = 3                # unset cells up to this layer are air (clears the level below on upgrade)
LEVELS = (1, 2, 3)


def ns(s):
    return "nerostorage:" + s


def core(s):
    return "nerolandcore:" + s


def nc(s):
    return "nerocolonies:" + s


def rng(a, b):
    return range(min(a, b), max(a, b) + 1)


def block_id(state):
    return state.split("[")[0]


# --------------------------------------------------------------------------- blocks

# Building blocks: plain full cubes with no block entity, nothing that moves, spreads or ticks.
FLOOR = core("nero_alloy_block")
WALL = core("nero_alloy_block")
TRIM = core("starsteel_block")
WINDOW = core("plasma_glass_block")     # a steady block light of 4
ROOF = core("nero_alloy_block")
LIGHT = core("void_crystal_block")      # a steady block light of 6

# The shelves. Every fitting has a block entity and faces the door.
FREIGHT = ns("freight_crate[facing=south]")
SMALL_BIN = ns("small_bulk_bin[facing=south]")
BIN = ns("bulk_bin[facing=south]")
LARGE_BIN = ns("large_bulk_bin[facing=south]")
STATION = ns("pack_station[docked=false,facing=south]")
DEPOT = nc("colony_depot")
CRATE = nc("storage_crate")

COLONY_BOXES = {nc("colony_depot"), nc("storage_crate")}
FREIGHT_CRATES = {ns("freight_crate")}
BINS = {ns("small_bulk_bin"), ns("bulk_bin"), ns("large_bulk_bin")}
# Priced one for one, never moved between levels, and a walker must be able to stand beside each.
FIXTURES = COLONY_BOXES | FREIGHT_CRATES | BINS | {ns("pack_station")}

# --------------------------------------------------------------------------- the chain

H = 5                          # floor, three layers of room, roof
PLOT = (13, 11)
# Each level's footprint in plot cells: (x0, z0, x1, z1). Centred on X, flush with the south edge (z = 10).
FOOTPRINTS = {1: (2, 4, 10, 10), 2: (1, 2, 11, 10), 3: (0, 0, 12, 10)}
DOOR = (5, 7)                  # plot x range of the south loading door, every level
ROW = 5                        # plot z of the first shelf, against level I's north wall
BACK = 2                       # plot z of the second shelf, level III

# (level first placed, plot x, layer, plot z, state). Shelves run west to east and stand two high.
FITTINGS = [
    # level I: one stack of crates, one stack of small bins, a Colony Depot between them
    (1, 4, 1, ROW, FREIGHT), (1, 4, 2, ROW, FREIGHT),
    (1, 6, 1, ROW, DEPOT),
    (1, 8, 1, ROW, SMALL_BIN), (1, 8, 2, ROW, SMALL_BIN),
    # level II: more crates, a stack of Bulk Bins and a Storage Crate close the shelf up
    (2, 3, 1, ROW, FREIGHT), (2, 3, 2, ROW, FREIGHT),
    (2, 5, 1, ROW, CRATE),
    (2, 7, 1, ROW, BIN), (2, 7, 2, ROW, BIN),
    # level III: a second shelf behind the first, and a Pack Station at the end of the first
    (3, 9, 1, ROW, STATION),
    (3, 3, 1, BACK, FREIGHT), (3, 3, 2, BACK, FREIGHT), (3, 4, 1, BACK, FREIGHT), (3, 4, 2, BACK, FREIGHT),
    (3, 5, 1, BACK, CRATE), (3, 7, 1, BACK, CRATE),
    (3, 8, 1, BACK, LARGE_BIN), (3, 9, 1, BACK, LARGE_BIN),
]

NAMES = {1: "Quartermaster's Store I", 2: "Quartermaster's Store II", 3: "Quartermaster's Store III"}
TRADES = {1: ["quartermaster"], 2: ["quartermaster", "hauler"], 3: ["quartermaster", "hauler"]}
STAGE = {1: "settled", 2: "growing", 3: "growing"}
DEPOT_SLOTS, CRATE_SLOTS = 18, 27   # what each box adds to colony storage (NeroColonies' ColonyStorageBlocks)


def bid_of(level):
    return "quartermasters_store_%d" % level


class B:
    """A voxel grid of a fixed footprint. Unset cells at or below CLEAR_UP_TO are air, above are holes."""

    def __init__(self, w, d):
        self.w = w
        self.d = d
        self.c = {}

    def inside(self, x, z):
        return 0 <= x < self.w and 0 <= z < self.d

    def set(self, x, y, z, s):
        if not self.inside(x, z) or y < 0 or y >= H:
            raise SystemExit("cell (%d,%d,%d) outside %dx%dx%d" % (x, y, z, self.w, H, self.d))
        self.c[(x, y, z)] = s

    def get(self, x, y, z):
        return self.c.get((x, y, z))

    def fill(self, x0, y0, z0, x1, y1, z1, s):
        for x in rng(x0, x1):
            for y in rng(y0, y1):
                for z in rng(z0, z1):
                    self.set(x, y, z, s)


def y_window(x, z, w, d):
    """A window every other wall cell, never beside a corner and never in the south wall (the doorway's)."""
    if z == d - 1:
        return False
    if z == 0:
        return 2 <= x <= w - 3 and x % 2 == 0
    return 2 <= z <= d - 3 and z % 2 == 0


def store(level):
    """One level of the Quartermaster's Store, in its own coordinates."""
    x0, z0, x1, z1 = FOOTPRINTS[level]
    w, d = x1 - x0 + 1, z1 - z0 + 1
    b = B(w, d)
    b.fill(0, 0, 0, w - 1, 0, d - 1, FLOOR)
    b.fill(0, 1, 0, w - 1, 3, d - 1, AIR)
    for x in range(w):
        for z in range(d):
            if x in (0, w - 1) or z in (0, d - 1):
                corner = x in (0, w - 1) and z in (0, d - 1)
                for y in (1, 2, 3):
                    b.set(x, y, z, TRIM if corner else WALL)
                if not corner and y_window(x, z, w, d):
                    b.set(x, 2, z, WINDOW)
            b.set(x, 4, z, ROOF)
    for x in range(w):
        b.set(x, 4, 0, TRIM)
        b.set(x, 4, d - 1, TRIM)
    for z in range(d):
        b.set(0, 4, z, TRIM)
        b.set(w - 1, 4, z, TRIM)
    for px in rng(*DOOR):
        for y in (1, 2, 3):
            b.set(px - x0, y, d - 1, AIR)
        # A worn track in the floor from the door to the first shelf.
        for pz in rng(ROW + 1, z1):
            if px != sum(DOOR) // 2:
                b.set(px - x0, 0, pz - z0, TRIM)
    for tier, px, y, pz, state in FITTINGS:
        if tier <= level:
            if not (x0 < px < x1 and z0 < pz < z1):
                raise SystemExit("level %d: fitting %s at plot %d,%d is not inside the room" % (level, state, px, pz))
            b.set(px - x0, y, pz - z0, state)
    return b


# --------------------------------------------------------------------------- materials

def materials_for(level, states, lower_states):
    """The bill. Fittings (boxes, crates, bins, the station) are priced for what this level adds over the level
    below, one for one: the standing ones are kept, never re-laid. Lights and windows one for one; bulk building
    blocks at 45 % (rounded up), as NeroColonies prices its own. Largest first."""
    counts = {}
    for s in states:
        bid = block_id(s)
        if bid != AIR:
            counts[bid] = counts.get(bid, 0) + 1
    before = {}
    for s in lower_states:
        bid = block_id(s)
        if bid in FIXTURES:
            before[bid] = before.get(bid, 0) + 1
    out = []
    for bid, n in counts.items():
        if bid in FIXTURES:
            cnt = n - before.get(bid, 0)
        elif bid in (LIGHT, WINDOW):
            cnt = n
        else:
            cnt = max(1, int(math.ceil(n * 0.45)))
        if cnt > 0:
            out.append((bid, cnt))
    out.sort(key=lambda t: (-t[1], t[0]))
    return [{"item": bid, "count": cnt} for (bid, cnt) in out]


# --------------------------------------------------------------------------- emit

POOL = "#ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789$%&+=-~<>/|!?:;@,'`()[]{}"


def cells(b):
    grid = dict(b.c)
    for x in range(b.w):
        for z in range(b.d):
            for y in range(1, CLEAR_UP_TO + 1):
                grid.setdefault((x, y, z), AIR)
    return grid


def storage_slots(level):
    """What this level's boxes add to colony storage (descriptive, like every blueprint's capacity)."""
    total = 0
    for tier, _x, _y, _z, state in FITTINGS:
        if tier <= level and state == DEPOT:
            total += DEPOT_SLOTS
        elif tier <= level and state == CRATE:
            total += CRATE_SLOTS
    return total


def to_doc(level, b, lower_states):
    W, D = b.w, b.d
    grid = cells(b)
    states = sorted(set(grid.values()), key=lambda s: (s != AIR, s))
    palette = {}
    pool = [ch for ch in POOL if ch != "."]
    for s in states:
        palette[s] = "_" if s == AIR else pool.pop(0)
    layers = []
    for y in range(H):
        rows = []
        for z in range(D):
            rows.append("".join(palette[grid[(x, y, z)]] if (x, y, z) in grid else "." for x in range(W)))
        layers.append(rows)
    doc = {"name": "blueprint.nerostorage.%s" % bid_of(level), "category": "storage", "stage": STAGE[level],
           "priority": 52 + level, "max": 1, "level": level}
    if level < 3:
        doc["upgrade_to"] = "nerostorage:%s" % bid_of(level + 1)
    doc["unlocks"] = [nc(t) for t in TRADES[level]]
    doc["capacity"] = {"housing": 0, "storage": storage_slots(level), "jobs": 0}
    doc["palette"] = {ch: s for s, ch in sorted(palette.items(), key=lambda kv: kv[1])}
    doc["layers"] = layers
    doc["materials"] = materials_for(level, grid.values(), lower_states)
    doc["rotate"] = True
    return doc


def dumps(doc):
    lines = ["{"]
    keys = list(doc.keys())
    for i, k in enumerate(keys):
        v = doc[k]
        comma = "," if i < len(keys) - 1 else ""
        if k == "palette":
            lines.append('  "palette": {')
            items = list(v.items())
            for j, (ch, s) in enumerate(items):
                lines.append("    %s: %s%s" % (json.dumps(ch), json.dumps(s), "," if j < len(items) - 1 else ""))
            lines.append("  }" + comma)
        elif k == "layers":
            lines.append('  "layers": [')
            for j, layer in enumerate(v):
                lines.append("    [")
                for r, row in enumerate(layer):
                    lines.append("      %s%s" % (json.dumps(row), "," if r < len(layer) - 1 else ""))
                lines.append("    ]" + ("," if j < len(v) - 1 else ""))
            lines.append("  ]" + comma)
        elif k == "materials":
            lines.append('  %s: [' % json.dumps(k))
            for j, m in enumerate(v):
                lines.append("    %s%s" % (json.dumps(m), "," if j < len(v) - 1 else ""))
            lines.append("  ]" + comma)
        else:
            lines.append("  %s: %s%s" % (json.dumps(k), json.dumps(v), comma))
    lines.append("}")
    return "\n".join(lines) + "\n"


# --------------------------------------------------------------------------- checks

ALLOWED_NS = (OWN, "nerolandcore", "nerocolonies")
MOD_AIR = {"minecraft:air", "minecraft:cave_air", "minecraft:void_air"}
CORE_BLOCKS = {"nero_alloy_block", "starsteel_block", "plasma_glass_block", "void_crystal_block"}
COLONY_BLOCKS = {"colony_depot", "storage_crate"}
LIGHTS = {core("void_crystal_block"): 6, core("plasma_glass_block"): 4}
STAGES = ("settled", "growing")


def grid_of(doc):
    pal = doc["palette"]
    g = {}
    for y, layer in enumerate(doc["layers"]):
        for z, row in enumerate(layer):
            for x, ch in enumerate(row):
                if ch in pal:
                    g[(x, y, z)] = pal[ch]
    return g


def dims(doc):
    L = doc["layers"]
    return len(L[0][0]), len(L[0]), len(L)


def passable(s):
    return s is None or block_id(s) in MOD_AIR


def stand_fn(g, W, D):
    def stand(x, y, z):
        if not (0 <= x < W and 0 <= z < D) or y < 1:
            return False
        if not passable(g.get((x, y, z))) or not passable(g.get((x, y + 1, z))):
            return False
        below = g.get((x, y - 1, z))
        return below is not None and block_id(below) not in MOD_AIR
    return stand


def walk(doc):
    """Cells a walker reaches from the south edge: standing cells with ground below and two clear cells, stepping
    up or down one block."""
    g = grid_of(doc)
    W, D, Hh = dims(doc)
    stand = stand_fn(g, W, D)
    seen = set()
    q = deque()
    for x in range(W):
        if stand(x, 1, D - 1):
            seen.add((x, 1, D - 1))
            q.append((x, 1, D - 1))
    while q:
        x, y, z = q.popleft()
        for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            for dy in (0, 1, -1):
                n = (x + dx, y + dy, z + dz)
                if n in seen:
                    continue
                if dy == 1 and not passable(g.get((x, y + 2, z))):
                    continue
                if stand(*n):
                    seen.add(n)
                    q.append(n)
    return seen, g


def light_map(g, W, D, Hh):
    """Block light spread from every light through open cells, one level less per step; full blocks stop it."""
    light = {}
    q = deque()
    for p, s in g.items():
        if block_id(s) in LIGHTS:
            light[p] = LIGHTS[block_id(s)]
            q.append(p)
    while q:
        x, y, z = q.popleft()
        next_level = light[(x, y, z)] - 1
        if next_level < 1:
            continue
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            n = (x + dx, y + dy, z + dz)
            if not (0 <= n[0] < W and 0 <= n[1] < Hh and 0 <= n[2] < D) or light.get(n, 0) >= next_level:
                continue
            if passable(g.get(n)):
                light[n] = next_level
                q.append(n)
    return light


def dark_cells(doc, g):
    """Every roofed cell a mob could stand on, reachable or not, whose feet get no block light (hostile mobs
    spawn only at block light 0)."""
    W, D, Hh = dims(doc)
    stand = stand_fn(g, W, D)
    light = light_map(g, W, D, Hh)
    out = []
    for x in range(W):
        for z in range(D):
            for y in range(1, Hh - 1):
                if not stand(x, y, z):
                    continue
                roofed = any(g.get((x, yy, z)) is not None and block_id(g[(x, yy, z)]) not in MOD_AIR
                             for yy in range(y + 2, Hh))
                if roofed and light.get((x, y, z), 0) < 1:
                    out.append((x, y, z))
    return out


def light_up(level, b, lower_states):
    """Sets lights into the floor, each time where it lights the most dark cells, until no roofed standing cell is
    dark."""
    for _ in range(200):
        doc = to_doc(level, b, lower_states)
        g = grid_of(doc)
        dark = dark_cells(doc, g)
        if not dark:
            return doc
        best = None
        for fx in range(1, b.w - 1):
            for fz in range(1, b.d - 1):
                # Never under a fitting, and never in the floor track.
                if b.get(fx, 1, fz) != AIR or b.get(fx, 0, fz) != FLOOR:
                    continue
                trial = dict(g)
                trial[(fx, 0, fz)] = LIGHT
                left = len(dark_cells(doc, trial))
                key = (left, abs(2 * fx - b.w + 1), fz, fx)
                if best is None or key < best[0]:
                    best = (key, fx, fz)
        if best is None or best[0][0] >= len(dark):
            break
        b.set(best[1], 0, best[2], LIGHT)
    raise SystemExit("%s: could not light every roofed cell" % bid_of(level))


def check(bid, doc, lang, all_docs):
    problems = []
    pal = doc["palette"]
    W, D, Hh = dims(doc)
    if doc.get("stage") not in STAGES:
        problems.append("stage %r (settled or growing; never founding)" % doc.get("stage"))
    if not doc.get("materials"):
        problems.append("no materials")
    if W > MAX_W or D > MAX_W or Hh > MAX_H:
        problems.append("size %dx%dx%d over %dx%dx%d" % (W, D, Hh, MAX_W, MAX_W, MAX_H))
    for k, s in pal.items():
        if len(k) != 1:
            problems.append("palette key %r" % k)
        b = block_id(s)
        if b in MOD_AIR:
            continue
        nsp, name = b.split(":", 1)
        if nsp not in ALLOWED_NS:
            problems.append("impure block %s" % b)
        elif nsp == OWN and not (os.path.exists(os.path.join(BLOCKSTATES, name + ".json"))
                                 and os.path.exists(os.path.join(ITEMS, name + ".json"))):
            problems.append("unknown NeroStorage block or block without an item: %s" % b)
        elif nsp == "nerolandcore" and name not in CORE_BLOCKS:
            problems.append("unchecked Neroland Core block %s" % b)
        elif nsp == "nerocolonies" and name not in COLONY_BLOCKS:
            problems.append("unexpected NeroColonies block %s" % b)
    for m in doc.get("materials", []):
        if m["item"].split(":", 1)[0] not in ALLOWED_NS:
            problems.append("impure material %s" % m["item"])
        if m.get("count", 0) <= 0:
            problems.append("material %s with no count" % m["item"])
    up = doc.get("upgrade_to")
    if up:
        if not up.startswith(OWN + ":"):
            problems.append("upgrade_to %s leaves the namespace" % up)
        target = all_docs.get(up.split(":", 1)[1])
        if target is None:
            problems.append("upgrade_to %s missing" % up)
        else:
            tw, td, _ = dims(target)
            if tw < W or td < D:
                problems.append("upgrade_to %s shrinks" % up)
    g = grid_of(doc)
    for x in range(W):
        for z in range(D):
            s = g.get((x, 0, z))
            if s is None or block_id(s) in MOD_AIR:
                problems.append("floor hole at %d,%d" % (x, z))
    for (x, y, z), s in g.items():
        if y == 0 or block_id(s) in MOD_AIR:
            continue
        if not any((g.get(p) is not None and block_id(g[p]) not in MOD_AIR) for p in (
                (x + a, y + b2, z + c2) for a in (-1, 0, 1) for b2 in (-1, 0, 1) for c2 in (-1, 0, 1)
                if (a, b2, c2) != (0, 0, 0))):
            problems.append("%s at %d,%d,%d floats" % (block_id(s), x, y, z))
    if not any(block_id(s) in LIGHTS for s in pal.values()):
        problems.append("no light")
    dark = dark_cells(doc, g)
    if dark:
        problems.append("%d roofed standing cells at block light 0, e.g. %d,%d,%d" % ((len(dark),) + dark[0]))
    seen, g = walk(doc)
    if not seen:
        problems.append("no south (+Z) entrance")
    for (x, y, z), s in g.items():
        if block_id(s) not in FIXTURES:
            continue
        near = any((x + dx, y + dy, z + dz) in seen for dx, dz in ((1, 0), (-1, 0), (0, 1), (0, -1))
                   for dy in (-1, 0, 1))
        if not near:
            problems.append("%s at %d,%d,%d cannot be reached on foot" % (block_id(s), x, y, z))
    if doc["name"] not in lang:
        problems.append("display name %s missing from en_us" % doc["name"])
    return problems


def fitted_cells(doc, plot_w, plot_d):
    """Every fitted cell as (state, plot x, y, plot z): the level centred on X, flush with the south edge."""
    W, D, _ = dims(doc)
    x0, z0 = (plot_w - W) // 2, plot_d - D
    return {(s, x + x0, y, z + z0) for (x, y, z), s in grid_of(doc).items() if block_id(s) in FIXTURES}


def count(doc, blocks):
    return sum(1 for s in grid_of(doc).values() if block_id(s) in blocks)


def check_chain(docs):
    """A lower level's fitted cells stand, in the same state, in every higher level; each level adds colony
    boxes, crates and bins; the bill rises."""
    problems = []
    top = docs[bid_of(3)]
    pw, pd, _ = dims(top)
    if (pw, pd) != PLOT:
        problems.append("the plot is %dx%d, not %dx%d" % (pw, pd, PLOT[0], PLOT[1]))
    for lower in LEVELS:
        for upper in LEVELS:
            if upper <= lower:
                continue
            a = fitted_cells(docs[bid_of(lower)], pw, pd)
            b = fitted_cells(docs[bid_of(upper)], pw, pd)
            if not a <= b:
                problems.append("%s: fittings move in %s: %s" % (bid_of(lower), bid_of(upper), sorted(a - b)))
    for level in LEVELS[1:]:
        doc, below = docs[bid_of(level)], docs[bid_of(level - 1)]
        for what, blocks in (("colony boxes", COLONY_BOXES), ("freight crates", FREIGHT_CRATES),
                             ("bulk bins", BINS)):
            if count(doc, blocks) <= count(below, blocks):
                problems.append("%s: no more %s than the level below" % (bid_of(level), what))
        if sum(m["count"] for m in doc["materials"]) <= sum(m["count"] for m in below["materials"]):
            problems.append("%s: the bill does not rise" % bid_of(level))
    for level in LEVELS:
        if count(docs[bid_of(level)], COLONY_BOXES) < 1:
            problems.append("%s: no colony box" % bid_of(level))
    return problems


def load_lang():
    with open(LANG, encoding="utf-8") as f:
        return json.load(f)


def summary(docs):
    print("%-24s %-8s %-8s %-7s %5s %s" % ("id", "category", "stage", "WxDxH", "bill", "fittings"))
    for bid in sorted(docs):
        d = docs[bid]
        W, D, Hh = dims(d)
        parts = []
        for label, blocks in (("boxes", COLONY_BOXES), ("crates", FREIGHT_CRATES), ("bins", BINS),
                              ("stations", {ns("pack_station")})):
            parts.append("%d %s" % (count(d, blocks), label))
        print("%-24s %-8s %-8s %-7s %5d %s" % (bid, d["category"], d["stage"], "%dx%dx%d" % (W, D, Hh),
                                               sum(x["count"] for x in d["materials"]), ", ".join(parts)))


def build():
    docs = {}
    lower_states = []
    for level in LEVELS:
        doc = light_up(level, store(level), lower_states)
        docs[bid_of(level)] = doc
        lower_states = list(grid_of(doc).values())
    return docs


def main(argv):
    check_only = "--check" in argv
    docs = build()
    texts = {os.path.join(OUT_DIR, bid + ".json"): dumps(doc) for bid, doc in docs.items()}
    drift = 0
    if check_only:
        for path, text in sorted(texts.items()):
            if not os.path.exists(path) or open(path, encoding="utf-8").read() != text:
                print("DRIFT %s" % os.path.relpath(path, ROOT))
                drift += 1
        if os.path.isdir(OUT_DIR):
            for f in sorted(os.listdir(OUT_DIR)):
                if f.endswith(".json") and os.path.join(OUT_DIR, f) not in texts:
                    print("DRIFT %s (no longer generated)" % os.path.relpath(os.path.join(OUT_DIR, f), ROOT))
                    drift += 1
    else:
        os.makedirs(OUT_DIR, exist_ok=True)
        for f in os.listdir(OUT_DIR):
            if f.endswith(".json") and os.path.join(OUT_DIR, f) not in texts:
                os.remove(os.path.join(OUT_DIR, f))
        for path, text in texts.items():
            with open(path, "w", encoding="utf-8", newline="\n") as f:
                f.write(text)
        print("wrote %d blueprints" % len(docs))
    for path in texts:
        if os.path.exists(path):
            with open(path, encoding="utf-8") as f:
                json.load(f)
    lang = load_lang()
    names = {"blueprint.nerostorage.%s" % bid_of(level): NAMES[level] for level in LEVELS}
    missing = 0
    for k, v in sorted(names.items()):
        if lang.get(k) != v:
            print("LANG en_us needs %s: %s" % (json.dumps(k), json.dumps(v)))
            missing += 1
    summary(docs)
    failed = drift + missing
    for bid in sorted(docs):
        for p in check(bid, docs[bid], lang, docs):
            print("ERROR %s: %s" % (bid, p))
            failed += 1
    for p in check_chain(docs):
        print("ERROR %s" % p)
        failed += 1
    print("%d blueprints, %d problems" % (len(docs), failed))
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

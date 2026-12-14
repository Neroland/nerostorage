#!/usr/bin/env python3
"""Writes NeroStorage's hand-authored-equivalent JSON: block states, block and item models, item definitions, loot
tables, recipes and their recipe-book unlocks, tags and the English lang file.

Stdlib only. Run from the repository root (or anywhere): ``python3 tools/gen_resources.py``. ``--check`` writes
nothing and fails when a generated file is missing or differs. Edit this script, never the JSON it writes.

Formats: the base tree holds the format every line reads; ``resources-26.3`` holds the 26.3+ recipe-unlock form
(``recipes`` in place of ``recipe`` in the ``recipe_unlocked`` trigger), as in the sibling mods.
"""
from __future__ import annotations

import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MAIN = ROOT / "common" / "src" / "main"
RES = MAIN / "resources"
RES_263 = MAIN / "resources-26.3"
NS = "nerostorage"

CRATES = ["freight_crate", "reinforced_freight_crate", "heavy_freight_crate"]
BINS = ["small_bulk_bin", "bulk_bin", "large_bulk_bin"]
BLOCKS = CRATES + BINS
KITS = ["reinforced_crate_kit", "heavy_crate_kit"]
PACKS = ["satchel", "field_pack", "expedition_pack", "void_pack"]
HARNESS = "pack_harness"
ITEMS = KITS + PACKS + [HARNESS]

NAMES = {
    "freight_crate": "Freight Crate",
    "reinforced_freight_crate": "Reinforced Freight Crate",
    "heavy_freight_crate": "Heavy Freight Crate",
    "small_bulk_bin": "Small Bulk Bin",
    "bulk_bin": "Bulk Bin",
    "large_bulk_bin": "Large Bulk Bin",
    "reinforced_crate_kit": "Reinforced Crate Kit",
    "heavy_crate_kit": "Heavy Crate Kit",
    "satchel": "Satchel",
    "field_pack": "Field Pack",
    "expedition_pack": "Expedition Pack",
    "void_pack": "Void Pack",
    "pack_harness": "Pack Harness",
}

# Every string the mod shows, besides the block and item names above.
LANG = {
    "itemGroup.nerostorage": "NeroStorage",
    "nerostorage.menu.open_failed": "That could not be opened. Please try again.",
    # Screens.
    "screen.nerostorage.search": "Search",
    "screen.nerostorage.search.hint": "Search... (@mod)",
    "screen.nerostorage.sort.name": "Sort by name",
    "screen.nerostorage.sort.name.short": "Az",
    "screen.nerostorage.sort.name.hint": "Merges stacks and sorts them A to Z. Locked slots stay put.",
    "screen.nerostorage.sort.count": "Sort by count",
    "screen.nerostorage.sort.count.short": "#",
    "screen.nerostorage.sort.count.hint": "Merges stacks and puts the largest amounts first. Locked slots stay put.",
    "screen.nerostorage.sort.mod": "Sort by mod",
    "screen.nerostorage.sort.mod.short": "@",
    "screen.nerostorage.sort.mod.hint": "Merges stacks and groups them by the mod they come from. Locked slots stay put.",
    "screen.nerostorage.quick_stack": "Quick stack",
    "screen.nerostorage.quick_stack.short": "QS",
    "screen.nerostorage.quick_stack.hint":
        "Moves items from your inventory (not your hotbar) into this crate and storage within 8 blocks that already holds them.",
    "screen.nerostorage.lock_mode": "Lock slots",
    "screen.nerostorage.lock_mode.short": "L",
    "screen.nerostorage.lock_mode.hint":
        "Click a slot to lock or unlock it. Locked slots keep their place when sorting, and quick stack and automation skip them.",
    "screen.nerostorage.lock_mode.slot": "Click to lock or unlock this slot",
    "screen.nerostorage.bin.empty": "Empty",
    "screen.nerostorage.bin.count": "%s / %s",
    "screen.nerostorage.bin.lock.short": "Lock",
    "screen.nerostorage.bin.locked": "Locked to this item",
    "screen.nerostorage.bin.unlocked": "Not locked",
    "screen.nerostorage.bin.lock.hint": "A locked bin keeps its item when it is emptied.",
    "screen.nerostorage.bin.modules": "Capacity modules",
    # In-world messages.
    "block.nerostorage.bulk_bin.full": "This bin is full, or holds a different item.",
    "block.nerostorage.bulk_bin.hint":
        "Use an item on the bin to store it. Use with an empty hand to store every matching item you carry. Sneak and use to open it.",
    "item.nerostorage.crate_kit.protected": "You cannot change storage on protected ground.",
    "nerostorage.quick_stack.done": "Moved %s items into %s containers",
    "nerostorage.quick_stack.none": "Nothing nearby holds those items",
    # Tooltips.
    "tooltip.nerostorage.crate.slots": "%s slots",
    "tooltip.nerostorage.crate.contents": "Holds %s items in %s stacks",
    "tooltip.nerostorage.crate_kit": "Use on a %s to make it a %s. The contents stay inside.",
    "tooltip.nerostorage.bin.stacks": "Holds %s stacks of one item",
    "tooltip.nerostorage.bin.contents": "Holds %s x %s",
    "tooltip.nerostorage.bin.locked": "Locked to its item",
    "tooltip.nerostorage.bin.modules": "%s module slot(s) in use",
    "tooltip.nerostorage.pack.use":
        "Use to open. Sneak and use to wear it on your back; press the Open Pack key to open a worn pack.",
    "tooltip.nerostorage.pack_harness": "Use to unlock your back slot, where one pack can be worn.",
    # Packs and the back slot.
    "key.category.nerostorage.nerostorage": "NeroStorage",
    "key.nerostorage.open_pack": "Open Pack",
    "nerostorage.back_slot": "Back slot",
    "nerostorage.back_slot.hint.locked": "Use a Pack Harness to unlock this slot.",
    "nerostorage.back_slot.hint.open": "Wear one pack here. Press the Open Pack key to open it.",
    "nerostorage.back_slot.locked": "Your back slot is locked. Use a Pack Harness to unlock it.",
    "nerostorage.back_slot.occupied": "You already wear a pack.",
    "nerostorage.back_slot.worn": "Pack worn on your back",
    "nerostorage.back_slot.empty": "You are not wearing a pack.",
    "nerostorage.harness.unlocked": "Back slot unlocked",
    "nerostorage.harness.already": "Your back slot is already unlocked.",
    "nerostorage.harness.not_needed": "This server does not need a harness: your back slot is always open.",
    # Gallery.
    "nerostorage.gallery.players_only": "Only a player can use the gallery.",
    "nerostorage.gallery.creative_only": "The gallery works in creative mode only.",
    "nerostorage.gallery.no_room": "There is no room: the gallery needs clear air in front of you.",
    "nerostorage.gallery.built": "Placed %s exhibits. Use /nerostorage gallery clear to remove them.",
    "nerostorage.gallery.none": "No gallery exhibits within 32 blocks.",
    "nerostorage.gallery.cleared": "Removed %s gallery exhibits.",
}

RECIPES = {
    "freight_crate": {
        "pattern": ["IPI", "PCP", "IPI"],
        "key": {"I": "minecraft:iron_ingot", "P": "#minecraft:planks", "C": "minecraft:chest"},
        "unlock": "minecraft:chest",
    },
    "reinforced_crate_kit": {
        "pattern": ["INI", "N N", "INI"],
        "key": {"I": "minecraft:iron_ingot", "N": "#c:ingots/nero_alloy"},
        "unlock": "nerostorage:freight_crate",
        "count": 1,
    },
    "heavy_crate_kit": {
        "pattern": ["SPS", "P P", "SPS"],
        "key": {"S": "#c:ingots/starsteel", "P": "#c:plates/nero_alloy"},
        "unlock": "nerostorage:reinforced_freight_crate",
    },
    "small_bulk_bin": {
        "pattern": ["PIP", "IBI", "PIP"],
        "key": {"P": "#minecraft:planks", "I": "minecraft:iron_ingot", "B": "minecraft:barrel"},
        "unlock": "minecraft:barrel",
    },
    "bulk_bin": {
        "pattern": ["NIN", "IBI", "NIN"],
        "key": {"N": "#c:ingots/nero_alloy", "I": "minecraft:iron_ingot", "B": "minecraft:barrel"},
        "unlock": "minecraft:barrel",
    },
    "large_bulk_bin": {
        "pattern": ["SPS", "PBP", "SPS"],
        "key": {"S": "#c:ingots/starsteel", "P": "#c:plates/nero_alloy", "B": "minecraft:barrel"},
        "unlock": "minecraft:barrel",
    },
    "satchel": {
        "pattern": ["SLS", "L L", "LLL"],
        "key": {"S": "minecraft:string", "L": "minecraft:leather"},
        "unlock": "minecraft:leather",
    },
    "pack_harness": {
        "pattern": ["S S", "LIL", "S S"],
        "key": {"S": "minecraft:string", "L": "minecraft:leather", "I": "minecraft:iron_ingot"},
        "unlock": "minecraft:leather",
    },
}

# Pack upgrades on the smithing table: the base pack keeps its contents (the smithing result copies the base's
# components, or its tag below 1.20.5). Smithing needs no recipe-book unlock.
SMITHING = {
    "field_pack": {"template": "#c:ingots/nero_alloy", "base": "nerostorage:satchel", "addition": "minecraft:chest"},
    "expedition_pack": {"template": "#c:plates/nero_alloy", "base": "nerostorage:field_pack",
                        "addition": "#c:ingots/starsteel"},
    "void_pack": {"template": "#c:gems/void_crystal", "base": "nerostorage:expedition_pack",
                  "addition": "minecraft:ender_chest"},
}

FACING_Y = {"north": 0, "east": 90, "south": 180, "west": 270}


def dump(value) -> str:
    return json.dumps(value, indent=2, ensure_ascii=False) + "\n"


def outputs() -> dict[Path, str]:
    files: dict[Path, str] = {}
    assets = RES / "assets" / NS
    data = RES / "data" / NS
    for block in BLOCKS:
        files[assets / "blockstates" / f"{block}.json"] = dump({
            "variants": {
                f"facing={facing}": ({"model": f"{NS}:block/{block}"} if y == 0
                                     else {"model": f"{NS}:block/{block}", "y": y})
                for facing, y in FACING_Y.items()
            }
        })
        files[assets / "models" / "block" / f"{block}.json"] = dump({
            "parent": "minecraft:block/orientable",
            "textures": {
                "top": f"{NS}:block/{block}_top",
                "front": f"{NS}:block/{block}_front",
                "side": f"{NS}:block/{block}_side",
                "particle": f"{NS}:block/{block}_side",
            },
        })
        files[assets / "models" / "item" / f"{block}.json"] = dump({"parent": f"{NS}:block/{block}"})
        files[assets / "items" / f"{block}.json"] = dump(
            {"model": {"type": "minecraft:model", "model": f"{NS}:block/{block}"}})
        # Contents travel on the item the block entity drops itself; the loot table drops nothing.
        files[data / "loot_table" / "blocks" / f"{block}.json"] = dump({"type": "minecraft:block", "pools": []})
    for kit in ITEMS:
        files[assets / "models" / "item" / f"{kit}.json"] = dump(
            {"parent": "minecraft:item/generated", "textures": {"layer0": f"{NS}:item/{kit}"}})
        files[assets / "items" / f"{kit}.json"] = dump(
            {"model": {"type": "minecraft:model", "model": f"{NS}:item/{kit}"}})

    for result, recipe in RECIPES.items():
        key = {k: (v if not v.startswith("#") else v) for k, v in recipe["key"].items()}
        files[data / "recipe" / f"{result}.json"] = dump({
            "type": "minecraft:crafting_shaped",
            "category": "misc",
            "pattern": recipe["pattern"],
            "key": key,
            "result": {"id": f"{NS}:{result}", "count": recipe.get("count", 1)},
        })
        for tree, field in ((RES, "recipe"), (RES_263, "recipes")):
            files[tree / "data" / NS / "advancement" / "recipes" / "misc" / f"{result}.json"] = dump({
                "parent": "minecraft:recipes/root",
                "criteria": {
                    "has_item": {"trigger": "minecraft:inventory_changed",
                                 "conditions": {"items": [{"items": recipe["unlock"]}]}},
                    "has_the_recipe": {"trigger": "minecraft:recipe_unlocked",
                                       "conditions": {field: f"{NS}:{result}"}},
                },
                "requirements": [["has_the_recipe", "has_item"]],
                "rewards": {"recipes": [f"{NS}:{result}"]},
            })

    for result, recipe in SMITHING.items():
        files[data / "recipe" / f"{result}.json"] = dump({
            "type": "minecraft:smithing_transform",
            "template": recipe["template"],
            "base": recipe["base"],
            "addition": recipe["addition"],
            "result": {"id": f"{NS}:{result}", "count": 1},
        })

    ids = [f"{NS}:{b}" for b in BLOCKS]
    files[RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "pickaxe.json"] = dump(
        {"replace": False, "values": [f"{NS}:{b}" for b in BLOCKS if b != "freight_crate"]})
    files[RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "axe.json"] = dump(
        {"replace": False, "values": [f"{NS}:freight_crate"]})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "machines.json"] = dump(
        {"replace": False, "values": ids})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "upgrades.json"] = dump(
        {"replace": False, "values": [f"{NS}:{k}" for k in KITS]})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "tools.json"] = dump(
        {"replace": False, "values": [f"{NS}:{k}" for k in PACKS + [HARNESS]]})
    # Items that may never go into NeroStorage storage: every pack (filled crates and bins are refused in code).
    files[RES / "data" / NS / "tags" / "item" / "no_nesting.json"] = dump(
        {"replace": False, "values": [f"{NS}:{p}" for p in PACKS]})

    lang = {f"block.{NS}.{b}": NAMES[b] for b in BLOCKS}
    lang.update({f"item.{NS}.{k}": NAMES[k] for k in ITEMS})
    lang.update(LANG)
    files[assets / "lang" / "en_us.json"] = dump(dict(sorted(lang.items())))
    return files


def main(argv: list[str]) -> int:
    check = "--check" in argv
    stale = []
    for path, text in outputs().items():
        current = path.read_text(encoding="utf-8") if path.exists() else None
        if current == text:
            continue
        if check:
            stale.append(path.relative_to(ROOT))
            continue
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(text, encoding="utf-8")
    if stale:
        for path in stale:
            print(f"stale or missing: {path}")
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))

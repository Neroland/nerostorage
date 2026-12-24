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
MODULES = ["magnet_module", "pickup_filter_module", "void_filter_module", "refill_module", "compactor_module"]
ITEMS = KITS + [HARNESS] + MODULES
STATION = "pack_station"
CAMP_PACK = "camp_pack"
BEDROLL = "bedroll"
# Each pack tier's own body colour (PackTier.colour): the item model's dye tint default.
PACK_COLOURS = {"satchel": 0x8B5E3C, "field_pack": 0x3FA7A0, "expedition_pack": 0x7C8794, "void_pack": 0xC478FF}
# Neroland Core's built-in palette finishes (CoreFinishes), named for the Pack Station's swatches.
FINISHES = {
    "nero_alloy": "Nero Alloy", "starsteel": "Starsteel", "void_crystal": "Void Crystal",
    "plasma_glass": "Plasma Glass", "white": "White", "light_gray": "Light Gray", "gray": "Gray", "black": "Black",
    "red": "Red", "orange": "Orange", "yellow": "Yellow", "lime": "Lime", "green": "Green", "cyan": "Cyan",
    "light_blue": "Light Blue", "blue": "Blue", "purple": "Purple", "magenta": "Magenta", "pink": "Pink",
    "brown": "Brown",
}
# The Pack Station's upgrade materials (StationRules.materialKey), named for its tooltip.
MATERIALS = {
    "#c:ingots/nero_alloy": "a Nero Alloy ingot",
    "minecraft:chest": "a chest",
    "#c:plates/nero_alloy": "a Nero Alloy plate",
    "#c:ingots/starsteel": "a Starsteel ingot",
    "#c:gems/void_crystal": "a Void Crystal",
    "minecraft:ender_chest": "an ender chest",
}

NAMES = {
    "freight_crate": "Freight Crate",
    "reinforced_freight_crate": "Reinforced Freight Crate",
    "heavy_freight_crate": "Heavy Freight Crate",
    "small_bulk_bin": "Small Bulk Bin",
    "bulk_bin": "Bulk Bin",
    "large_bulk_bin": "Large Bulk Bin",
    "pack_station": "Pack Station",
    "camp_pack": "Camp Pack",
    "bedroll": "Bedroll",
    "reinforced_crate_kit": "Reinforced Crate Kit",
    "heavy_crate_kit": "Heavy Crate Kit",
    "satchel": "Satchel",
    "field_pack": "Field Pack",
    "expedition_pack": "Expedition Pack",
    "void_pack": "Void Pack",
    "pack_harness": "Pack Harness",
    "magnet_module": "Magnet Module",
    "pickup_filter_module": "Pickup Filter Module",
    "void_filter_module": "Void Filter Module",
    "refill_module": "Refill Module",
    "compactor_module": "Compactor Module",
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
    # Pack modules.
    "key.nerostorage.toggle_magnet": "Toggle Pack Magnet",
    "tooltip.nerostorage.magnet_module":
        "Pulls nearby dropped items to you. Range Modules reach further, Speed Modules pull more often.",
    "tooltip.nerostorage.pickup_filter_module":
        "Items you pick up that match its list go straight into the pack instead of your inventory.",
    "tooltip.nerostorage.void_filter_module":
        "Destroys items you pick up that match its list exactly.",
    "tooltip.nerostorage.void_filter_module.warning":
        "Voided items are gone for good. Only listed items are voided; named or enchanted items only by an exact match.",
    "tooltip.nerostorage.refill_module":
        "When the stack in your hand runs out, refills it from the pack.",
    "tooltip.nerostorage.compactor_module":
        "Packs items in the pack into their block form when the recipe can be undone (9 nuggets to an ingot).",
    "tooltip.nerostorage.pack_module.worn": "Fit it in a pack's module tab. Works while the pack is worn on your back.",
    "screen.nerostorage.modules": "Modules",
    "screen.nerostorage.modules.short": "Mod",
    "screen.nerostorage.modules.hint": "Shows the pack's module slots and the settings of the fitted modules.",
    "screen.nerostorage.modules.empty": "Fit modules here",
    "screen.nerostorage.pack.module_slot": "Pack module slot",
    "screen.nerostorage.pack.module_slot.note": "Modules work while the pack is worn on your back.",
    "screen.nerostorage.on.short": "On",
    "screen.nerostorage.off.short": "Off",
    "screen.nerostorage.magnet": "Magnet",
    "screen.nerostorage.magnet.on": "On",
    "screen.nerostorage.magnet.off": "Off",
    "screen.nerostorage.magnet.hint": "Turns the magnet on or off. The Toggle Pack Magnet key does the same.",
    "screen.nerostorage.pickup_list": "Pickup list",
    "screen.nerostorage.pickup_list.allow": "Allow list: only listed items go into the pack",
    "screen.nerostorage.pickup_list.allow.short": "Alw",
    "screen.nerostorage.pickup_list.deny": "Deny list: everything but listed items goes into the pack",
    "screen.nerostorage.pickup_list.deny.short": "Dny",
    "screen.nerostorage.pickup_list.hint": "Switches the pickup list between allow and deny.",
    "screen.nerostorage.pickup_match": "Pickup match",
    "screen.nerostorage.pickup_match.hint": "How a listed item matches: by item, exact item, tag or mod.",
    "screen.nerostorage.void_match": "Void match",
    "screen.nerostorage.void_match.hint": "How a listed item matches for voiding: by item or exact item only.",
    "screen.nerostorage.match.item": "Match the item",
    "screen.nerostorage.match.item.short": "Itm",
    "screen.nerostorage.match.components": "Match the exact item, with its data",
    "screen.nerostorage.match.components.short": "Ex",
    "screen.nerostorage.match.tag": "Match items sharing a common tag",
    "screen.nerostorage.match.tag.short": "Tag",
    "screen.nerostorage.match.mod": "Match items from the same mod",
    "screen.nerostorage.match.mod.short": "Mod",
    "screen.nerostorage.pickup_filter": "Pickup filter",
    "screen.nerostorage.pickup_filter.hint": "Click with an item to list it, or with an empty hand to clear the entry.",
    "screen.nerostorage.void_filter": "Void filter",
    "screen.nerostorage.void_filter.hint":
        "Click with an item to list it, or with an empty hand to clear the entry. Listed items are destroyed on pickup.",
    "notice.nerostorage.magnet": "Pack magnet",
    "notice.nerostorage.magnet.on": "Magnet on",
    "notice.nerostorage.magnet.off": "Magnet off",
    "notice.nerostorage.pack_full": "Pack full",
    "notice.nerostorage.pack_full.body": "Filtered items go to your inventory until the pack has room.",
    "notice.nerostorage.voided": "Items voided",
    "notice.nerostorage.voided.body": "The Void Filter destroyed %s items.",
    "message.nerostorage.magnet.none": "Your worn pack has no Magnet Module.",
    # Gallery.
    "demo.nerostorage.name": "NeroStorage",
    "demo.nerostorage.guide.1": "Crates, bulk bins and packs you wear.",
    "demo.nerostorage.guide.2": "Everything here is stocked: open it and try it.",
    "demo.nerostorage.guide.3": "Take a harness and a pack from the chest.",
    "demo.nerostorage.crates.title": "Freight Crates: 27, 54 and 81 slots",
    "demo.nerostorage.crates.try": "Open the left one and press Sort",
    "demo.nerostorage.bins.title": "Bulk Bins: one item, thousands deep",
    "demo.nerostorage.bins.try": "Use the empty bin with any item to fill it",
    "demo.nerostorage.flow.title": "Works with hoppers",
    "demo.nerostorage.flow.try": "Watch the lower count climb",
    "demo.nerostorage.packs.title": "Packs and pack modules",
    "demo.nerostorage.packs.try": "Use the harness, sneak-use a pack in the air",
    "demo.nerostorage.station.title": "Pack Station",
    "demo.nerostorage.station.try": "Upgrade or dye its pack from the crate",
    "demo.nerostorage.camp.title": "A pitched camp",
    "demo.nerostorage.camp.try": "Open the pack, or sneak-use it to pack up",
    "nerostorage.gallery.players_only": "Only a player can use the gallery.",
    "nerostorage.gallery.creative_only": "The gallery works in creative mode only.",
    "nerostorage.gallery.no_room": "There is no room: the gallery needs clear air in front of you.",
    "nerostorage.gallery.built": "Placed %s exhibits. Use /nerostorage gallery clear to remove them.",
    "nerostorage.gallery.none": "No gallery exhibits within 32 blocks.",
    "nerostorage.gallery.cleared": "Removed %s gallery exhibits.",
    # Pack Station.
    "tooltip.nerostorage.station.docked": "Docked: %s",
    "tooltip.nerostorage.station.use": "Use with a pack to dock it; use empty-handed to open",
    "screen.nerostorage.station.dock": "Dock",
    "screen.nerostorage.station.empty": "Dock a pack to work on it.",
    "screen.nerostorage.station.slots": "%s slots",
    "screen.nerostorage.station.upgrade.short": "Upgrade",
    "screen.nerostorage.station.upgrade": "Upgrade the docked pack; its contents and modules stay inside",
    "screen.nerostorage.station.upgrade.to": "Makes: %s",
    "screen.nerostorage.station.upgrade.needs": "Needs %s and %s in the two material slots",
    "screen.nerostorage.station.upgrade.state.done": "Ready",
    "screen.nerostorage.station.upgrade.state.no_pack": "No pack docked",
    "screen.nerostorage.station.upgrade.state.top_tier": "This is the top tier",
    "screen.nerostorage.station.upgrade.state.missing_template": "The first material is missing",
    "screen.nerostorage.station.upgrade.state.missing_addition": "The second material is missing",
    "screen.nerostorage.station.open.short": "Open",
    "screen.nerostorage.station.open": "Open the docked pack",
    "screen.nerostorage.station.open.hint": "Its Modules tab fits and removes modules",
    "screen.nerostorage.station.colour": "Colour",
    "screen.nerostorage.station.clear.short": "Clear",
    "screen.nerostorage.station.clear": "Remove the pack's colour",
    "screen.nerostorage.station.swatch.hint": "Uses one dye from the dye slot",
    "nerostorage.station.no_dye": "Put a dye in the dye slot first.",
    # Camp.
    "nerostorage.camp.pitched": "Camp pitched.",
    "nerostorage.camp.packed_up": "Camp packed up.",
    "nerostorage.camp.not_yours": "This camp belongs to someone else.",
    "nerostorage.camp.ok": "Camp pitched.",
    "nerostorage.camp.disabled": "Camps are turned off on this server.",
    "nerostorage.camp.no_room": "No room: a camp needs three free blocks in front of you.",
    "nerostorage.camp.no_ground": "A camp needs solid ground under all three blocks.",
    "nerostorage.camp.protected": "You cannot pitch a camp on protected ground here.",
    "nerostorage.camp.too_many": "You already have the most camps you may pitch.",
    "block.nerostorage.bedroll.no_sleep": "You can only sleep on a bedroll at night, where beds work.",
    # Lost packs on a map.
    "map.layer.nerostorage.lost_packs": "Lost packs",
    "map.nerostorage.lost_pack": "Lost pack",
    "map.nerostorage.lost_pack.detail": "Your pack fell here when you died",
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
    # Pack modules: a shared steel frame with one functional core.
    "magnet_module": {
        "pattern": ["NRN", "IMI", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "R": "minecraft:redstone", "I": "minecraft:iron_ingot",
                "M": "minecraft:lodestone"},
        "unlock": "nerostorage:satchel",
    },
    "pickup_filter_module": {
        "pattern": ["NRN", "IHI", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "R": "minecraft:redstone", "I": "minecraft:iron_ingot",
                "H": "minecraft:hopper"},
        "unlock": "nerostorage:satchel",
    },
    "void_filter_module": {
        "pattern": ["NRN", "VLV", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "R": "minecraft:redstone", "V": "#c:gems/void_crystal",
                "L": "minecraft:obsidian"},
        "unlock": "nerostorage:satchel",
    },
    "refill_module": {
        "pattern": ["NRN", "IDI", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "R": "minecraft:redstone", "I": "minecraft:iron_ingot",
                "D": "minecraft:dropper"},
        "unlock": "nerostorage:satchel",
    },
    "compactor_module": {
        "pattern": ["NRN", "PCP", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "R": "minecraft:redstone", "P": "minecraft:piston",
                "C": "minecraft:crafting_table"},
        "unlock": "nerostorage:satchel",
    },
    "pack_station": {
        "pattern": ["LTL", "NCN", "III"],
        "key": {"L": "minecraft:leather", "T": "minecraft:smithing_table", "N": "#c:ingots/nero_alloy",
                "C": "minecraft:chest", "I": "minecraft:iron_ingot"},
        "unlock": "nerostorage:satchel",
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
    # Pack Station: an orientable block whose top shows a docked pack.
    files[assets / "blockstates" / f"{STATION}.json"] = dump({
        "variants": {
            f"docked={docked},facing={facing}": (
                {"model": f"{NS}:block/{STATION}{'_docked' if docked == 'true' else ''}"}
                | ({"y": y} if y else {}))
            for docked in ("false", "true") for facing, y in FACING_Y.items()
        }
    })
    for suffix, top in (("", "top"), ("_docked", "top_docked")):
        files[assets / "models" / "block" / f"{STATION}{suffix}.json"] = dump({
            "parent": "minecraft:block/orientable",
            "textures": {
                "top": f"{NS}:block/{STATION}_{top}",
                "front": f"{NS}:block/{STATION}_front",
                "side": f"{NS}:block/{STATION}_side",
                "particle": f"{NS}:block/{STATION}_side",
            },
        })
    files[assets / "models" / "item" / f"{STATION}.json"] = dump({"parent": f"{NS}:block/{STATION}"})
    files[assets / "items" / f"{STATION}.json"] = dump(
        {"model": {"type": "minecraft:model", "model": f"{NS}:block/{STATION}"}})
    files[data / "loot_table" / "blocks" / f"{STATION}.json"] = dump({"type": "minecraft:block", "pools": []})

    # Camp pack: a small canvas pack standing on the ground (no item, no loot).
    files[assets / "blockstates" / f"{CAMP_PACK}.json"] = dump({
        "variants": {
            f"facing={facing}": ({"model": f"{NS}:block/{CAMP_PACK}"} | ({"y": y} if y else {}))
            for facing, y in FACING_Y.items()
        }
    })
    def face(tex, uv, cull=None):
        out = {"uv": uv, "texture": tex}
        if cull:
            out["cullface"] = cull
        return out
    files[assets / "models" / "block" / f"{CAMP_PACK}.json"] = dump({
        "parent": "minecraft:block/block",
        "textures": {
            "front": f"{NS}:block/{CAMP_PACK}_front",
            "side": f"{NS}:block/{CAMP_PACK}_side",
            "top": f"{NS}:block/{CAMP_PACK}_top",
            "particle": f"{NS}:block/{CAMP_PACK}_side",
        },
        "elements": [{
            "from": [3, 0, 3], "to": [13, 12, 13],
            "faces": {
                "north": face("#front", [3, 4, 13, 16]),
                "south": face("#side", [3, 4, 13, 16]),
                "east": face("#side", [3, 4, 13, 16]),
                "west": face("#side", [3, 4, 13, 16]),
                "up": face("#top", [3, 3, 13, 13]),
                "down": face("#side", [3, 3, 13, 13], "down"),
            },
        }],
    })
    # Bedroll: two low halves along the camp's facing (the head has the pillow).
    files[assets / "blockstates" / f"{BEDROLL}.json"] = dump({
        "variants": {
            f"facing={facing},occupied={occupied},part={part}": (
                {"model": f"{NS}:block/{BEDROLL}_{part}"} | ({"y": y} if y else {}))
            for facing, y in FACING_Y.items() for occupied in ("false", "true") for part in ("foot", "head")
        }
    })
    for part in ("foot", "head"):
        files[assets / "models" / "block" / f"{BEDROLL}_{part}.json"] = dump({
            "parent": "minecraft:block/block",
            "textures": {
                "top": f"{NS}:block/{BEDROLL}_{part}_top",
                "side": f"{NS}:block/{BEDROLL}_side",
                "particle": f"{NS}:block/{BEDROLL}_{part}_top",
            },
            "elements": [{
                "from": [0, 0, 0], "to": [16, 3, 16],
                "faces": {
                    "north": face("#side", [0, 13, 16, 16], "north"),
                    "south": face("#side", [0, 13, 16, 16], "south"),
                    "east": face("#side", [0, 13, 16, 16], "east"),
                    "west": face("#side", [0, 13, 16, 16], "west"),
                    "up": face("#top", [0, 0, 16, 16]),
                    "down": face("#side", [0, 0, 16, 16], "down"),
                },
            }],
        })
    for block in (CAMP_PACK, BEDROLL):
        files[data / "loot_table" / "blocks" / f"{block}.json"] = dump({"type": "minecraft:block", "pools": []})

    # Packs: a greyscale body tinted with the pack's dye colour (the tier's own colour when undyed) under an untinted
    # trim layer. Lines below 1.21.4 tint layer 0 through a per-loader item colour handler instead.
    for pack in PACKS:
        files[assets / "models" / "item" / f"{pack}.json"] = dump({
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"{NS}:item/{pack}", "layer1": f"{NS}:item/{pack}_trim"},
        })
        default = 0xFF000000 | PACK_COLOURS[pack]
        files[assets / "items" / f"{pack}.json"] = dump({"model": {
            "type": "minecraft:model", "model": f"{NS}:item/{pack}",
            "tints": [{"type": "minecraft:dye", "default": default - (1 << 32)}],
        }})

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

    ids = [f"{NS}:{b}" for b in BLOCKS + [STATION]]
    files[RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "pickaxe.json"] = dump(
        {"replace": False, "values": [f"{NS}:{b}" for b in BLOCKS + [STATION] if b != "freight_crate"]})
    files[RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "axe.json"] = dump(
        {"replace": False, "values": [f"{NS}:freight_crate"]})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "machines.json"] = dump(
        {"replace": False, "values": ids})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "upgrades.json"] = dump(
        {"replace": False, "values": [f"{NS}:{k}" for k in KITS + MODULES]})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "tools.json"] = dump(
        {"replace": False, "values": [f"{NS}:{k}" for k in PACKS + [HARNESS]]})
    # Items that may never go into NeroStorage storage: every pack (filled crates and bins are refused in code).
    files[RES / "data" / NS / "tags" / "item" / "no_nesting.json"] = dump(
        {"replace": False, "values": [f"{NS}:{p}" for p in PACKS]})

    lang = {f"block.{NS}.{b}": NAMES[b] for b in BLOCKS + [STATION, CAMP_PACK, BEDROLL]}
    lang.update({f"item.{NS}.{k}": NAMES[k] for k in ITEMS + PACKS})
    lang.update({f"{NS}.finish.neroland.{k}": v for k, v in FINISHES.items()})
    lang.update({"screen.nerostorage.station.material."
                 + (("tag." + m[1:]) if m.startswith("#") else m).replace(":", ".").replace("/", "."): v
                 for m, v in MATERIALS.items()})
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

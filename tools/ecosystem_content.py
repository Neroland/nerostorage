"""NeroStorage's NeroQuests chapter ("Packed and Ready") and the lang keys of its data-only ecosystem content.

``gen_resources.py`` imports this and writes the files; run that script, not this one. The chapter is inert data:
NeroStorage never depends on NeroQuests. Quests only watch crafting and NeroStorage's own record gates
(``progression/StorageMilestones``), and reward XP and ordinary items. A quest whose gate a server setting can switch
off (camps, the Crate Dolly, the Tool Roll's swap) is never a prerequisite of another quest.
"""
from __future__ import annotations

NS = "nerostorage"
CHAPTER = "packed_and_ready"
CHAPTER_TITLE = "Packed and Ready"
CHAPTER_ICON = "field_pack"


def craft(item: str, count: int = 1) -> dict:
    return {"type": "neroquests:craft_item", "item": f"{NS}:{item}", "count": count}


def gate(name: str) -> dict:
    return {"type": "neroquests:gate_open", "gate": f"{NS}:{name}"}


# id -> x, y, icon, title, description, prerequisites, objectives, XP, item rewards (item id, count).
QUESTS = {
    # Storage that stays at home.
    "freight_crate": (0, 0, "freight_crate", "Somewhere to Put It",
                      "Craft a Freight Crate. It sorts and searches, and keeps its contents when you break it.",
                      [], [craft("freight_crate")], 50, [("minecraft:item_frame", 2)]),
    "small_bulk_bin": (2, -1, "small_bulk_bin", "By the Thousand",
                       "Craft a Small Bulk Bin. It holds one kind of item, and a lot of it.",
                       ["freight_crate"], [craft("small_bulk_bin")], 50, [("minecraft:hopper", 1)]),
    "large_bulk_bin": (4, -1, "large_bulk_bin", "Room for a Mountain",
                       "Craft a Large Bulk Bin, the biggest bin there is.",
                       ["small_bulk_bin"], [craft("large_bulk_bin")], 150, []),
    "crate_kit": (2, 0, "reinforced_crate_kit", "Room to Grow",
                  "Craft a Reinforced Crate Kit, then use it on a Freight Crate to double its slots.",
                  ["freight_crate"], [craft("reinforced_crate_kit")], 75, []),
    "crate_dolly": (2, 1, "crate_dolly", "Moving Day",
                    "Lift a container with a Crate Dolly and set it down somewhere else, contents and all.",
                    ["freight_crate"], [gate("first_dolly_move")], 100, [(f"{NS}:freight_crate", 1)]),
    # Storage that comes along.
    "satchel": (0, 4, "satchel", "Pack a Bag",
                "Craft a Satchel, and a Pack Harness to unlock your back slot.",
                [], [craft("satchel"), craft("pack_harness")], 50, [("minecraft:bread", 6)]),
    "wear_pack": (2, 4, "pack_harness", "Shoulder It",
                  "Wear a pack in your back slot. Sneak and use the pack, then press the Open Pack key.",
                  ["satchel"], [gate("first_pack")], 75, [("minecraft:torch", 16)]),
    "first_camp": (4, 3, "satchel", "Under the Stars",
                   "Pitch a camp: sneak and use your pack on open ground.",
                   ["wear_pack"], [gate("first_camp")], 100, [("minecraft:campfire", 1)]),
    "first_module": (4, 4, "magnet_module", "Kitted Out",
                     "Fit a module in the Modules tab of a pack.",
                     ["wear_pack"], [gate("first_module")], 100, []),
    "pack_tether": (4, 5, "pack_tether", "Never Let Go",
                    "Craft a Pack Tether. Carry it, and one death will not cost you your worn pack.",
                    ["wear_pack"], [craft("pack_tether")], 100, [("minecraft:ender_pearl", 2)]),
    # The Pack Station and the top of the line.
    "pack_station": (2, 6, "pack_station", "The Workbench",
                     "Craft a Pack Station to upgrade, dye and fit out your packs.",
                     ["satchel"], [craft("pack_station")], 75, []),
    "first_upgrade": (4, 6, "field_pack", "A Bigger Bag",
                      "Upgrade a pack at a Pack Station. Its contents and modules stay inside.",
                      ["pack_station"], [gate("first_upgrade")], 150, []),
    "void_pack": (6, 6, "void_pack", "Into the Void",
                  "Wear a Void Pack, the largest pack of all.",
                  ["first_upgrade"], [gate("void_pack")], 300, [(f"{NS}:pack_tether", 1)]),
    # Pouches.
    "first_pouch": (0, 8, "ore_pouch", "Sorted",
                    "Craft an Ore Pouch, then open any pouch. It collects what it accepts as you pick it up.",
                    [], [craft("ore_pouch"), gate("first_pouch")], 50, []),
    "tool_roll": (2, 8, "tool_roll", "The Right Tool",
                  "Put your tools in a Tool Roll, start digging, and let it hand you the right one.",
                  ["first_pouch"], [gate("tool_roll_swap")], 100, []),
}

# The Quartermaster's Store (tools/gen_colony_blueprints.py checks these names).
BLUEPRINT_NAMES = {
    "quartermasters_store_1": "Quartermaster's Store I",
    "quartermasters_store_2": "Quartermaster's Store II",
    "quartermasters_store_3": "Quartermaster's Store III",
}


def files() -> dict[str, dict]:
    """The quest pack: path under ``data/nerostorage/neroquests/`` to JSON."""
    out = {f"chapters/{CHAPTER}.json": {
        "title": f"chapter.{NS}.{CHAPTER}.title",
        "icon": f"{NS}:{CHAPTER_ICON}",
        "quests": [{"quest": f"{NS}:{CHAPTER}/{quest}", "x": row[0], "y": row[1]} for quest, row in QUESTS.items()],
    }}
    for quest, (_x, _y, icon, _title, _desc, needs, objectives, xp, items) in QUESTS.items():
        out[f"quests/{CHAPTER}/{quest}.json"] = {
            "title": f"quest.{NS}.{CHAPTER}.{quest}.title",
            "description": f"quest.{NS}.{CHAPTER}.{quest}.desc",
            "icon": f"{NS}:{icon}",
            "prerequisites": [f"{NS}:{CHAPTER}/{need}" for need in needs],
            "objectives": objectives,
            "rewards": [{"type": "neroquests:xp", "amount": xp}]
                       + [{"type": "neroquests:item", "item": item, "count": count} for item, count in items],
            "scope": "player",
        }
    return out


def lang() -> dict[str, str]:
    out = {f"chapter.{NS}.{CHAPTER}.title": CHAPTER_TITLE}
    for quest, row in QUESTS.items():
        out[f"quest.{NS}.{CHAPTER}.{quest}.title"] = row[3]
        out[f"quest.{NS}.{CHAPTER}.{quest}.desc"] = row[4]
    out.update({f"blueprint.{NS}.{blueprint}": name for blueprint, name in BLUEPRINT_NAMES.items()})
    return out

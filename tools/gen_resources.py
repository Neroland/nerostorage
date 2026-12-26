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

import ecosystem_content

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
MODULES = ["magnet_module", "pickup_filter_module", "void_filter_module", "refill_module", "compactor_module",
           "battery_module", "uplink_module", "oxygen_reservoir_module", "shielded_lining_module"]
POUCHES = ["ore_pouch", "seed_pouch", "tool_roll", "charge_pouch"]
DOLLY = "crate_dolly"
TETHER = "pack_tether"
FINDER = "item_finder"
ITEMS = KITS + [HARNESS] + MODULES + POUCHES + [DOLLY, TETHER, FINDER]
STATION = "pack_station"
LINKER = "bin_linker"
CAMP_PACK = "camp_pack"
BEDROLL = "bedroll"
# Storage that belongs to players: the two-block locker, and the two boxes a player owns.
LOCKER = "locker"
OWNED = ["drop_box", "supply_cache"]
SHARED = [LOCKER] + OWNED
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
    "locker": "Locker",
    "drop_box": "Drop Box",
    "supply_cache": "Supply Cache",
    "bin_linker": "Bin Linker",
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
    "battery_module": "Battery Module",
    "uplink_module": "Uplink Module",
    "oxygen_reservoir_module": "Oxygen Reservoir Module",
    "shielded_lining_module": "Shielded Lining Module",
    "ore_pouch": "Ore Pouch",
    "seed_pouch": "Seed Pouch",
    "tool_roll": "Tool Roll",
    "charge_pouch": "Charge Pouch",
    "crate_dolly": "Crate Dolly",
    "pack_tether": "Pack Tether",
    "item_finder": "Item Finder",
}


def opt(entry: str) -> dict:
    """An optional tag entry: absent when the tag or item is missing (an older line or a sibling not installed)."""
    return {"id": entry, "required": False}


# What each pouch takes (PouchKind.tagPath): datapack-editable item tags under nerostorage:pouch/.
POUCH_TAGS = {
    "ores": [opt("#c:ores"), opt("#c:raw_materials"), "#minecraft:coal_ores", "#minecraft:iron_ores",
             "#minecraft:copper_ores", "#minecraft:gold_ores", "#minecraft:redstone_ores", "#minecraft:lapis_ores",
             "#minecraft:diamond_ores", "#minecraft:emerald_ores", "minecraft:nether_quartz_ore",
             "minecraft:nether_gold_ore", "minecraft:ancient_debris", "minecraft:raw_iron", "minecraft:raw_copper",
             "minecraft:raw_gold"],
    "seeds": [opt("#c:seeds"), "minecraft:wheat_seeds", "minecraft:beetroot_seeds", "minecraft:melon_seeds",
              "minecraft:pumpkin_seeds", "minecraft:torchflower_seeds", "minecraft:pitcher_pod",
              opt("#neroagriculture:resource_seeds")],
    "tools": ["#minecraft:pickaxes", "#minecraft:axes", "#minecraft:shovels", "#minecraft:hoes", "minecraft:shears"],
    "charges": ["minecraft:arrow", "minecraft:spectral_arrow", "minecraft:tipped_arrow", "minecraft:fire_charge",
                "minecraft:firework_rocket", opt("minecraft:wind_charge")],
}

# The cores of the modules that work with another mod, from that mod: without it the tag is empty, so the recipe cannot
# be made and never shows in the recipe book.
CORE_TAGS = {
    "oxygen_tanks": [opt("nerospace:life_support_tank")],
    "radiation_shielding": [opt("neropower:shielding_block"), opt("neropower:shielding_glass")],
}

# Blocks the Crate Dolly never lifts (nerostorage:dolly_blacklist): world machinery, multiblock parts, blocks that
# record an owner or a colony, and every block another mod marks as not relocatable.
DOLLY_BLACKLIST = [
    "minecraft:spawner", opt("minecraft:trial_spawner"), opt("minecraft:vault"), "minecraft:end_portal_frame",
    "minecraft:end_portal", "minecraft:end_gateway", "minecraft:beacon", "minecraft:conduit",
    "minecraft:command_block", "minecraft:chain_command_block", "minecraft:repeating_command_block",
    "minecraft:structure_block", "minecraft:jigsaw", opt("minecraft:test_block"),
    opt("minecraft:test_instance_block"), "minecraft:moving_piston",
    "nerostorage:camp_pack", "nerostorage:bedroll",
    "nerostorage:locker", "nerostorage:drop_box", "nerostorage:supply_cache",
    opt("#c:relocation_not_supported"), opt("#forge:relocation_not_supported"),
    opt("#nerosecurity:devices"), opt("#neropower:multiblock_parts"), opt("#nerotech:foundry_shell"),
    opt("#nerotech:foundry_ports"), opt("#nerotech:drill_derrick"), opt("#neroships:helms"),
    opt("nerospace:cargo_pad"), opt("nerospace:rocket_launch_pad"), opt("nerocolonies:colony_beacon"),
    opt("nerocolonies:outpost_beacon"), opt("nerocolonies:storage_crate"), opt("nerocolonies:colony_depot"),
]
# Containers the Crate Dolly lifts while dollyAllowAnyContainer is off (nerostorage:dolly_allowed).
DOLLY_ALLOWED = [
    "nerostorage:freight_crate", "nerostorage:reinforced_freight_crate", "nerostorage:heavy_freight_crate",
    "nerostorage:small_bulk_bin", "nerostorage:bulk_bin", "nerostorage:large_bulk_bin", "nerostorage:pack_station",
    "nerostorage:bin_linker",
    "minecraft:chest", "minecraft:trapped_chest", "minecraft:barrel", "#minecraft:shulker_boxes",
    opt("#c:chests"), opt("#c:barrels"),
]

# Record gates (progression/StorageMilestones), each with its trophy: id -> (gate title, trophy id, icon, tier,
# trophy title, trophy description).
GATES = {
    "first_pack": ("First Pack", "shouldered", "satchel", "bronze", "Shouldered",
                   "Wear a pack in your back slot."),
    "first_module": ("First Module", "kitted_out", "magnet_module", "bronze", "Kitted Out",
                     "Fit a module to a pack."),
    "first_upgrade": ("First Upgrade", "bigger_bag", "pack_station", "bronze", "A Bigger Bag",
                      "Upgrade a pack at a Pack Station."),
    "void_pack": ("Void Pack", "into_the_void", "void_pack", "gold", "Into the Void", "Wear a Void Pack."),
    "first_camp": ("First Camp", "under_canvas", "camp_pack", "bronze", "Under Canvas",
                   "Pitch a camp with your pack."),
    "first_pouch": ("First Pouch", "sorted", "ore_pouch", "bronze", "Sorted", "Open a pouch."),
    "tool_roll_swap": ("Tool Roll Swap", "right_tool", "tool_roll", "silver", "The Right Tool",
                       "Let a Tool Roll hand you the right tool."),
    "first_dolly_move": ("First Dolly Move", "heavy_lifting", "crate_dolly", "silver", "Heavy Lifting",
                         "Move a full container with a Crate Dolly."),
    "tether_saved": ("Tether Saved", "lifeline", "pack_tether", "gold", "Lifeline",
                     "Keep your pack through a death with a Pack Tether."),
}
COLLECTION = ("outfitter", "Outfitter", "Earn every NeroStorage trophy.")
CAPSTONE = ("quartermaster", "void_pack", "Quartermaster", "Complete the Outfitter collection.")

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
    "screen.nerostorage.bin.modules": "Modules",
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
    "tooltip.nerostorage.battery_module":
        "Charges the energy items you carry. Takes energy from carried power cells and from NeroTech wireless chargers near you.",
    "tooltip.nerostorage.battery_module.charge": "%s / %s NE",
    "tooltip.nerostorage.uplink_module":
        "Sends picked-up items into a NeroLogistics network in range. What does not fit goes into your inventory as usual.",
    "tooltip.nerostorage.uplink_module.needs_mod": "Needs NeroLogistics",
    "tooltip.nerostorage.uplink_module.unlinked": "Not linked: sneak and use it on a NeroLogistics network block",
    "tooltip.nerostorage.uplink_module.linked": "Linked to %s, %s, %s in %s",
    "message.nerostorage.uplink.linked": "Uplink linked to this network.",
    "message.nerostorage.uplink.no_mod": "The Uplink Module needs NeroLogistics.",
    "message.nerostorage.uplink.disabled": "Uplinks are turned off on this server.",
    "message.nerostorage.uplink.no_access": "You cannot use this block, so you cannot link to it.",
    "message.nerostorage.uplink.no_network": "There is no NeroLogistics item network here.",
    "message.nerostorage.uplink.sent": "Sent %s items to the network.",
    "message.nerostorage.uplink.sent_some": "Sent %s items to the network. It has no room for the rest.",
    "notice.nerostorage.uplink": "Pack uplink",
    "notice.nerostorage.uplink.range": "Out of range",
    "notice.nerostorage.uplink.full": "The network is full",
    "notice.nerostorage.uplink.lost": "Network not found",
    "screen.nerostorage.battery.charge": "%s / %s NE",
    "screen.nerostorage.uplink": "Uplink",
    "screen.nerostorage.uplink.hint": "Turns sending picked-up items to the network on or off.",
    "screen.nerostorage.uplink.off": "Off: picked-up items stay with you",
    "screen.nerostorage.uplink.off.short": "Uplink off",
    "screen.nerostorage.uplink_send": "Send contents",
    "screen.nerostorage.uplink_send.short": "Snd",
    "screen.nerostorage.uplink_send.hint":
        "Sends what is in the worn pack to the network. Locked slots, named or enchanted items, packs and pouches stay.",
    "screen.nerostorage.uplink.state.ready": "Linked and in range",
    "screen.nerostorage.uplink.state.ready.short": "Uplink ready",
    "screen.nerostorage.uplink.state.no_mod": "Needs NeroLogistics",
    "screen.nerostorage.uplink.state.no_mod.short": "Needs mod",
    "screen.nerostorage.uplink.state.disabled": "Uplinks are turned off on this server",
    "screen.nerostorage.uplink.state.disabled.short": "Disabled",
    "screen.nerostorage.uplink.state.unlinked": "Not linked: sneak and use the module on a network block",
    "screen.nerostorage.uplink.state.unlinked.short": "Not linked",
    "screen.nerostorage.uplink.state.other_dimension": "The linked network is in another dimension",
    "screen.nerostorage.uplink.state.other_dimension.short": "Other world",
    "screen.nerostorage.uplink.state.out_of_range": "Out of range of the linked network",
    "screen.nerostorage.uplink.state.out_of_range.short": "Out of range",
    "screen.nerostorage.uplink.state.unloaded": "The linked place is not loaded",
    "screen.nerostorage.uplink.state.unloaded.short": "Not loaded",
    "screen.nerostorage.uplink.state.no_access": "You may not use the linked block",
    "screen.nerostorage.uplink.state.no_access.short": "No access",
    "screen.nerostorage.uplink.state.no_network": "There is no network at the linked place",
    "screen.nerostorage.uplink.state.no_network.short": "No network",
    "screen.nerostorage.station.battery": "Battery %s / %s NE",
    "tooltip.nerostorage.oxygen_reservoir_module":
        "Stores air wherever you can breathe, and tops up your sealed space suit from it.",
    "tooltip.nerostorage.oxygen_reservoir_module.needs": "Needs Nerospace, which is not installed.",
    "tooltip.nerostorage.shielded_lining_module":
        "Radioactive items in the pack no longer irradiate you.",
    "tooltip.nerostorage.shielded_lining_module.needs": "Needs NeroPower, which is not installed.",
    "tooltip.nerostorage.pack_module.carried": "Fit it in a pack's module tab. Works on your back and in your inventory.",
    "tooltip.nerostorage.pack.air": "Air: %s / %s",
    "tooltip.nerostorage.pack.shielded": "Shielded against radiation",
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
    # Lockers, Drop Boxes and Supply Caches.
    "tooltip.nerostorage.locker": "Everyone who opens it sees only their own compartment.",
    "tooltip.nerostorage.locker.kept": "If it is broken, your things wait in the next locker you open.",
    "tooltip.nerostorage.drop_box": "Anyone can put items in. Only you and players you let in can take them out.",
    "tooltip.nerostorage.supply_cache": "Stock it and lay out a kit: everyone else can take one, then waits.",
    "nerostorage.locker.moved": "%s stacks from a removed locker are in here now.",
    "nerostorage.locker.waiting": "%s stacks from a removed locker are in here now, %s more wait for room.",
    "nerostorage.locker.too_many": "You already keep things in 16 lockers. Empty one of them first.",
    "nerostorage.shared.gallery": "This one is on display only.",
    "nerostorage.shared.claimed": "This one had no owner. It is yours now.",
    "nerostorage.shared.not_yours": "Only its owner and players they let in can break this.",
    "nerostorage.kit.given": "You took a kit.",
    "nerostorage.kit.wait": "You already took a kit. Come back later.",
    "nerostorage.kit.no_kit": "No kit is set up here yet.",
    "nerostorage.kit.out_of_stock": "Out of stock.",
    "nerostorage.kit.no_room": "Make room in your inventory first.",
    "notice.nerostorage.drop_box": "Drop Box",
    "notice.nerostorage.drop_box.body": "Your Drop Box received %s items.",
    "screen.nerostorage.settings": "Settings",
    "screen.nerostorage.settings.short": "Set",
    "screen.nerostorage.settings.hint": "Who may open this box, and how it works for everyone else.",
    "screen.nerostorage.drop": "You cannot take these back.",
    "screen.nerostorage.kit.take": "Take one kit",
    "screen.nerostorage.kit.stock": "Kits left: %s",
    "screen.nerostorage.kit.minutes": "Next kit in %s min",
    "screen.nerostorage.kit.hours": "Next kit in %s hours",
    "screen.nerostorage.kit.days": "Next kit in %s days",
    "screen.nerostorage.shared.back": "Back",
    "screen.nerostorage.shared.add": "Let in",
    "screen.nerostorage.shared.remove": "Remove",
    "screen.nerostorage.shared.people": "Let in: %s of %s",
    "screen.nerostorage.shared.people.hint": "These players can open, fill and empty this box like you can. Below them are the players online now.",
    "screen.nerostorage.shared.nobody": "Nobody else is online.",
    "screen.nerostorage.shared.unknown": "Unknown player",
    "screen.nerostorage.shared.hopper.on": "Hopper: on",
    "screen.nerostorage.shared.hopper.off": "Hopper: off",
    "screen.nerostorage.shared.hopper.hint": "When on, hoppers and pipes below can take items out.",
    "screen.nerostorage.shared.wait.0": "One per hour",
    "screen.nerostorage.shared.wait.1": "One per 6 hours",
    "screen.nerostorage.shared.wait.2": "One per day",
    "screen.nerostorage.shared.wait.3": "One per week",
    "screen.nerostorage.shared.wait.4": "One per 30 days",
    "screen.nerostorage.shared.wait.hint": "How long a player waits before they can take another kit.",
    "screen.nerostorage.shared.kit": "The kit",
    "screen.nerostorage.shared.kit.hint": "Click with an item to lay it out (nothing is used up), with an empty hand to clear, right-click for one less.",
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
    # Pouches and the Tool Roll.
    "tooltip.nerostorage.pouch.ore_pouch": "Holds ores and raw materials",
    "tooltip.nerostorage.pouch.seed_pouch": "Holds seeds",
    "tooltip.nerostorage.pouch.tool_roll": "Holds tools, and hands you the right one when you start digging",
    "tooltip.nerostorage.pouch.charge_pouch": "Holds arrows, fire charges and firework rockets",
    "tooltip.nerostorage.pouch.auto_on": "Collects pick-ups: on",
    "tooltip.nerostorage.pouch.auto_off": "Collects pick-ups: off",
    "tooltip.nerostorage.tool_roll.swap_on": "Swaps tools: on",
    "tooltip.nerostorage.tool_roll.swap_off": "Swaps tools: off",
    "tooltip.nerostorage.pouch.use": "Use to open. Sneak and use to switch it on or off.",
    "message.nerostorage.pouch.auto_on": "This pouch now collects what you pick up.",
    "message.nerostorage.pouch.auto_off": "This pouch no longer collects what you pick up.",
    "message.nerostorage.tool_roll.swap_on": "This Tool Roll now swaps tools for you.",
    "message.nerostorage.tool_roll.swap_off": "This Tool Roll no longer swaps tools.",
    # The Crate Dolly.
    "tooltip.nerostorage.dolly.carrying": "Carrying: %s",
    "tooltip.nerostorage.dolly.place": "Use on a block to set it down.",
    "tooltip.nerostorage.dolly.empty": "Empty",
    "tooltip.nerostorage.dolly.lift": "Sneak and use on a container to lift it with its contents.",
    "message.nerostorage.dolly.lifted": "Lifted %s. You move slowly while you carry it.",
    "nerostorage.dolly.lift.disabled": "The Crate Dolly is turned off on this server.",
    "nerostorage.dolly.lift.already_loaded": "This dolly is already carrying something.",
    "nerostorage.dolly.lift.no_block_entity": "The dolly only lifts containers.",
    "nerostorage.dolly.lift.never_lift": "This block cannot be moved.",
    "nerostorage.dolly.lift.two_part": "The dolly cannot lift a double block.",
    "nerostorage.dolly.lift.unbreakable": "This block cannot be moved.",
    "nerostorage.dolly.lift.not_allowed": "The dolly cannot lift this container on this server.",
    "nerostorage.dolly.lift.protected": "You cannot move blocks on protected ground here.",
    "nerostorage.dolly.lift.locked": "This container is locked.",
    "nerostorage.dolly.place.disabled": "The Crate Dolly is turned off on this server.",
    "nerostorage.dolly.place.not_loaded": "This dolly is not carrying anything.",
    "nerostorage.dolly.place.no_room": "There is no room to set it down here.",
    "nerostorage.dolly.place.cannot_survive": "It cannot stand here.",
    "nerostorage.dolly.place.protected": "You cannot place blocks on protected ground here.",
    # The Pack Tether.
    "tooltip.nerostorage.pack_tether":
        "Carry it, or keep it in your worn pack: when you die, your worn pack stays on your back and one tether is used up.",
    # The Bin Linker.
    "tooltip.nerostorage.bin_linker":
        "Joins the crates and bins that touch it. What you put into one of them goes to the place that already holds it.",
    "block.nerostorage.bin_linker.filed": "Filed %s items",
    "block.nerostorage.bin_linker.no_place": "No joined crate or bin has room for that.",
    "screen.nerostorage.linker.state.working": "Working",
    "screen.nerostorage.linker.state.working.hint":
        "New items go to the bin or crate that already holds them. Items that were already here stay where they are.",
    "screen.nerostorage.linker.state.off": "Off",
    "screen.nerostorage.linker.state.off.hint": "This linker is turned off. Items stay where you put them.",
    "screen.nerostorage.linker.state.standby": "Standby",
    "screen.nerostorage.linker.state.standby.hint": "Another Bin Linker already runs this group. Remove one of them.",
    "screen.nerostorage.linker.state.alone": "Nothing joined",
    "screen.nerostorage.linker.state.alone.hint": "Place Freight Crates or Bulk Bins so that they touch this block.",
    "screen.nerostorage.linker.members": "Joined: %s / %s",
    "screen.nerostorage.linker.split": "%s bins, %s crates",
    "screen.nerostorage.linker.on": "On",
    "screen.nerostorage.linker.off": "Off",
    "screen.nerostorage.linker.toggle.hint": "Turns this linker on or off.",
    "screen.nerostorage.linker.outline": "Outline",
    "screen.nerostorage.linker.outline.hint": "Shows an outline around every joined crate and bin for a few seconds.",
    "screen.nerostorage.linker.modules": "Range modules",
    "screen.nerostorage.linker.intake": "Put items here to file them",
    "screen.nerostorage.linker.cut": "The group is larger than this linker",
    "screen.nerostorage.linker.cut.hint":
        "Only the nearest %s crates and bins are joined. Fit a Range Module to join more.",
    "screen.nerostorage.linker.left_out": "Protected and left out: %s",
    "screen.nerostorage.linker.left_out.hint":
        "%s crates or bins stand on protected ground. Someone who may use them has to open this screen once.",
    # The Item Finder.
    "tooltip.nerostorage.item_finder": "Use to name an item and see which containers nearby hold it.",
    "tooltip.nerostorage.item_finder.sneak":
        "Sneak and use to search for the item in your other hand, or to repeat your last search.",
    "screen.nerostorage.finder.box": "Item to find",
    "screen.nerostorage.finder.hint": "Name, id or @mod",
    "screen.nerostorage.finder.search": "Find",
    "screen.nerostorage.finder.empty": "No such item. Only renamed items can match.",
    "screen.nerostorage.finder.broad": "Too many items match. Type more of the name.",
    "screen.nerostorage.finder.kinds": "Matching items: %s",
    "nerostorage.finder.nothing": "Not found nearby",
    "nerostorage.finder.total": "Found: %s",
    "nerostorage.finder.found.one": "%s place, %s m away",
    "nerostorage.finder.found": "%s places, %s m away",
}

RECIPES = {
    # Pouches: a leather pouch with one sample of what it holds.
    "ore_pouch": {
        "pattern": ["SLS", "LCL", "LLL"],
        "key": {"S": "minecraft:string", "L": "minecraft:leather", "C": "minecraft:raw_iron"},
        "unlock": "minecraft:raw_iron",
    },
    "seed_pouch": {
        "pattern": ["SLS", "LCL", "LLL"],
        "key": {"S": "minecraft:string", "L": "minecraft:leather", "C": "minecraft:wheat_seeds"},
        "unlock": "minecraft:wheat_seeds",
    },
    "tool_roll": {
        "pattern": ["LLL", "SIS", "LLL"],
        "key": {"S": "minecraft:string", "L": "minecraft:leather", "I": "minecraft:iron_ingot"},
        "unlock": "minecraft:leather",
    },
    "charge_pouch": {
        "pattern": ["SLS", "LCL", "LLL"],
        "key": {"S": "minecraft:string", "L": "minecraft:leather", "C": "minecraft:arrow"},
        "unlock": "minecraft:arrow",
    },
    "crate_dolly": {
        "pattern": ["I  ", "IPP", "N N"],
        "key": {"I": "minecraft:iron_ingot", "P": "#minecraft:planks", "N": "#c:ingots/nero_alloy"},
        "unlock": "nerostorage:freight_crate",
    },
    "bin_linker": {
        "pattern": ["NHN", "ICI", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "H": "minecraft:hopper", "I": "minecraft:iron_ingot",
                "C": "minecraft:comparator", "R": "minecraft:redstone"},
        "unlock": "nerostorage:small_bulk_bin",
    },
    "item_finder": {
        "pattern": [" A ", "NCN", " R "],
        "key": {"A": "minecraft:amethyst_shard", "N": "#c:ingots/nero_alloy", "C": "minecraft:compass",
                "R": "minecraft:redstone"},
        "unlock": "minecraft:compass",
    },
    "pack_tether": {
        "pattern": ["SNS", "ELE", "SNS"],
        "key": {"S": "minecraft:string", "N": "#c:ingots/nero_alloy", "E": "minecraft:ender_pearl",
                "L": "minecraft:lead"},
        "unlock": "nerostorage:satchel",
    },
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
    "locker": {
        "pattern": ["INI", "ICI", "ICI"],
        "key": {"I": "minecraft:iron_ingot", "N": "#c:ingots/nero_alloy", "C": "minecraft:chest"},
        "unlock": "minecraft:chest",
    },
    "drop_box": {
        "pattern": ["IHI", "NCN", "III"],
        "key": {"I": "minecraft:iron_ingot", "H": "minecraft:hopper", "N": "#c:ingots/nero_alloy",
                "C": "minecraft:chest"},
        "unlock": "minecraft:chest",
    },
    "supply_cache": {
        "pattern": ["IDI", "NCN", "III"],
        "key": {"I": "minecraft:iron_ingot", "D": "minecraft:dispenser", "N": "#c:ingots/nero_alloy",
                "C": "minecraft:chest"},
        "unlock": "minecraft:chest",
    },
    "battery_module": {
        "pattern": ["NRN", "CBC", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "R": "minecraft:redstone", "C": "minecraft:copper_ingot",
                "B": "minecraft:redstone_block"},
        "unlock": "nerostorage:satchel",
    },
    "uplink_module": {
        "pattern": ["NRN", "IEI", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "R": "minecraft:redstone", "I": "minecraft:iron_ingot",
                "E": "minecraft:ender_pearl"},
        "unlock": "nerostorage:satchel",
    },
    "oxygen_reservoir_module": {
        "pattern": ["NRN", "ITI", "NRN"],
        "key": {"N": "#c:ingots/nero_alloy", "R": "minecraft:redstone", "I": "minecraft:iron_ingot",
                "T": "#nerostorage:oxygen_tanks"},
        "unlock": "#nerostorage:oxygen_tanks",
    },
    "shielded_lining_module": {
        "pattern": ["NLN", "SWS", "NLN"],
        "key": {"N": "#c:ingots/nero_alloy", "L": "minecraft:leather", "S": "#nerostorage:radiation_shielding",
                "W": "#minecraft:wool"},
        "unlock": "#nerostorage:radiation_shielding",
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
    for block in BLOCKS + OWNED:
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

    # Locker: two blocks tall, one model per half; its item is a small one of both.
    files[assets / "blockstates" / f"{LOCKER}.json"] = dump({
        "variants": {
            f"facing={facing},half={half}": (
                {"model": f"{NS}:block/{LOCKER}{'_upper' if half == 'upper' else ''}"} | ({"y": y} if y else {}))
            for facing, y in FACING_Y.items() for half in ("lower", "upper")
        }
    })
    for suffix in ("", "_upper"):
        files[assets / "models" / "block" / f"{LOCKER}{suffix}.json"] = dump({
            "parent": "minecraft:block/orientable",
            "textures": {
                "top": f"{NS}:block/{LOCKER}_top",
                "front": f"{NS}:block/{LOCKER}{suffix}_front",
                "side": f"{NS}:block/{LOCKER}_side",
                "particle": f"{NS}:block/{LOCKER}_side",
            },
        })
    whole = [0, 0, 16, 16]
    files[assets / "models" / "item" / f"{LOCKER}.json"] = dump({
        "parent": "minecraft:block/block",
        "textures": {
            "top": f"{NS}:block/{LOCKER}_top",
            "lower": f"{NS}:block/{LOCKER}_front",
            "upper": f"{NS}:block/{LOCKER}_upper_front",
            "side": f"{NS}:block/{LOCKER}_side",
            "particle": f"{NS}:block/{LOCKER}_side",
        },
        "elements": [{
            "from": [4, y, 4], "to": [12, y + 8, 12],
            "faces": {"north": {"uv": whole, "texture": front}}
            | {side: {"uv": whole, "texture": "#side"} for side in ("south", "east", "west")}
            | {end: {"uv": whole, "texture": "#top"}},
        } for y, front, end in ((0, "#lower", "down"), (8, "#upper", "up"))],
    })
    files[assets / "items" / f"{LOCKER}.json"] = dump(
        {"model": {"type": "minecraft:model", "model": f"{NS}:item/{LOCKER}"}})
    files[data / "loot_table" / "blocks" / f"{LOCKER}.json"] = dump({"type": "minecraft:block", "pools": []})
    # Bin Linker: an orientable block whose front lights up while it works.
    files[assets / "blockstates" / f"{LINKER}.json"] = dump({
        "variants": {
            f"facing={facing},lit={lit}": (
                {"model": f"{NS}:block/{LINKER}{'_lit' if lit == 'true' else ''}"} | ({"y": y} if y else {}))
            for facing, y in FACING_Y.items() for lit in ("false", "true")
        }
    })
    for suffix in ("", "_lit"):
        files[assets / "models" / "block" / f"{LINKER}{suffix}.json"] = dump({
            "parent": "minecraft:block/orientable",
            "textures": {
                "top": f"{NS}:block/{LINKER}_top",
                "front": f"{NS}:block/{LINKER}_front{suffix}",
                "side": f"{NS}:block/{LINKER}_side",
                "particle": f"{NS}:block/{LINKER}_side",
            },
        })
    files[assets / "models" / "item" / f"{LINKER}.json"] = dump({"parent": f"{NS}:block/{LINKER}"})
    files[assets / "items" / f"{LINKER}.json"] = dump(
        {"model": {"type": "minecraft:model", "model": f"{NS}:block/{LINKER}"}})
    files[data / "loot_table" / "blocks" / f"{LINKER}.json"] = dump({"type": "minecraft:block", "pools": []})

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

    ids = [f"{NS}:{b}" for b in BLOCKS + [STATION, LINKER] + SHARED]
    files[RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "pickaxe.json"] = dump(
        {"replace": False, "values": [f"{NS}:{b}" for b in BLOCKS + [STATION, LINKER] + SHARED if b != "freight_crate"]})
    files[RES / "data" / "minecraft" / "tags" / "block" / "mineable" / "axe.json"] = dump(
        {"replace": False, "values": [f"{NS}:freight_crate"]})
    # A box with an owner stays where its owner put it: no wither, no dragon, no block-moving mod.
    for tag in ("wither_immune", "dragon_immune"):
        files[RES / "data" / "minecraft" / "tags" / "block" / f"{tag}.json"] = dump(
            {"replace": False, "values": [f"{NS}:{b}" for b in OWNED]})
    files[RES / "data" / "c" / "tags" / "block" / "relocation_not_supported.json"] = dump(
        {"replace": False, "values": [f"{NS}:{b}" for b in SHARED]})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "machines.json"] = dump(
        {"replace": False, "values": ids})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "upgrades.json"] = dump(
        {"replace": False, "values": [f"{NS}:{k}" for k in KITS + MODULES]})
    files[RES / "data" / "neroland" / "tags" / "item" / "highlight" / "tools.json"] = dump(
        {"replace": False, "values": [f"{NS}:{k}" for k in PACKS + [HARNESS] + POUCHES + [DOLLY, TETHER, FINDER]]})
    # Items that may never go into NeroStorage storage: every pack (filled crates and bins are refused in code).
    for tag, values in POUCH_TAGS.items():
        files[RES / "data" / NS / "tags" / "item" / "pouch" / f"{tag}.json"] = dump(
            {"replace": False, "values": values})
    files[RES / "data" / NS / "tags" / "item" / "battery_sources.json"] = dump(
        {"replace": False, "values": [opt("#neropower:power_cells")]})
    for tag, values in CORE_TAGS.items():
        files[RES / "data" / NS / "tags" / "item" / f"{tag}.json"] = dump({"replace": False, "values": values})
    files[RES / "data" / NS / "tags" / "block" / "dolly_blacklist.json"] = dump(
        {"replace": False, "values": DOLLY_BLACKLIST})
    files[RES / "data" / NS / "tags" / "block" / "dolly_allowed.json"] = dump(
        {"replace": False, "values": DOLLY_ALLOWED})

    # Record gates: written by StorageMilestones, never read for access. Each opens one trophy.
    for order, (gate, (title, trophy, icon, tier, _t, _d)) in enumerate(GATES.items(), start=1):
        files[data / "neroland_gates" / f"{gate}.json"] = dump({"scope": "player", "title": title})
        files[data / "neroland_trophies" / f"{trophy}.json"] = dump({
            "schema": 1,
            "icon": f"{NS}:{icon}",
            "tier": tier,
            "trigger": {"type": "nero_event", "event": "gate", "gate": f"{NS}:{gate}"},
            "hidden": False,
            "title": f"trophy.{NS}.{trophy}.title",
            "description": f"trophy.{NS}.{trophy}.description",
            "requires_mod": NS,
            "category": NS,
            "order": order * 10,
        })
    files[data / "neroland_trophies" / f"{CAPSTONE[0]}.json"] = dump({
        "schema": 1,
        "icon": f"{NS}:{CAPSTONE[1]}",
        "tier": "nero",
        "hidden": False,
        "title": f"trophy.{NS}.{CAPSTONE[0]}.title",
        "description": f"trophy.{NS}.{CAPSTONE[0]}.description",
        "requires_mod": NS,
        "category": NS,
        "order": 100,
    })
    files[data / "neroland_trophy_collections" / f"{COLLECTION[0]}.json"] = dump({
        "schema": 1,
        "icon": f"{NS}:{CAPSTONE[1]}",
        "title": f"collection.{NS}.{COLLECTION[0]}.title",
        "description": f"collection.{NS}.{COLLECTION[0]}.description",
        "trim": "laurel_copper",
        "members": [f"{NS}:{t[1]}" for t in GATES.values()],
        "trophy": f"{NS}:{CAPSTONE[0]}",
        "requires_mod": NS,
    })

    # The NeroQuests chapter (ecosystem_content.py): inert data, never a dependency.
    for path, value in ecosystem_content.files().items():
        files[data / "neroquests" / path] = dump(value)

    files[RES / "data" / NS / "tags" / "item" / "no_nesting.json"] = dump(
        {"replace": False, "values": [f"{NS}:{p}" for p in PACKS]})

    lang = {f"block.{NS}.{b}": NAMES[b] for b in BLOCKS + [STATION, LINKER] + SHARED + [CAMP_PACK, BEDROLL]}
    lang.update({f"item.{NS}.{k}": NAMES[k] for k in ITEMS + PACKS})
    lang.update({f"{NS}.finish.neroland.{k}": v for k, v in FINISHES.items()})
    lang.update({"screen.nerostorage.station.material."
                 + (("tag." + m[1:]) if m.startswith("#") else m).replace(":", ".").replace("/", "."): v
                 for m, v in MATERIALS.items()})
    for gate, (title, trophy, _icon, _tier, t_title, t_desc) in GATES.items():
        lang[f"trophy.{NS}.{trophy}.title"] = t_title
        lang[f"trophy.{NS}.{trophy}.description"] = t_desc
    lang[f"trophy.{NS}.{CAPSTONE[0]}.title"] = CAPSTONE[2]
    lang[f"trophy.{NS}.{CAPSTONE[0]}.description"] = CAPSTONE[3]
    lang[f"collection.{NS}.{COLLECTION[0]}.title"] = COLLECTION[1]
    lang[f"collection.{NS}.{COLLECTION[0]}.description"] = COLLECTION[2]
    lang.update(LANG)
    lang.update(ecosystem_content.lang())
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

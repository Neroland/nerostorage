# Pack Station

The Pack Station is a workbench for packs. Dock a pack on it to upgrade it to the next tier, give it a colour or fit
its modules, all without emptying it. Hoppers and pipes can fill and empty the docked pack too.

## Making one

Craft it from two leather, a smithing table, two Nero Alloy ingots, a chest and three iron ingots:

| | | |
|---|---|---|
| Leather | Smithing table | Leather |
| Nero Alloy ingot | Chest | Nero Alloy ingot |
| Iron ingot | Iron ingot | Iron ingot |

It unlocks in the recipe book once you have a Satchel. Any mod's ingot in the `c:ingots/nero_alloy` tag works.

## Docking a pack

- **Dock:** use the station while holding a pack. The pack goes onto the station and shows on top of it.
- **Open the station:** use it with an empty hand. The station screen shows the docked pack in the **Dock** slot; take
  it out of that slot to undock it.
- One pack fits at a time. The station holds the pack item itself, so take it out to wear or carry it again.

## Upgrading

The station upgrades a docked pack with the same materials as the smithing table, one of each, put in the station's
two material slots. The pack keeps its contents, slot locks, modules and colour.

| Docked pack | First material | Second material | Becomes |
|-------------|----------------|-----------------|---------|
| Satchel | Nero Alloy ingot | Chest | Field Pack |
| Field Pack | Nero Alloy plate | Starsteel ingot | Expedition Pack |
| Expedition Pack | Void Crystal | Ender chest | Void Pack |

Press **Upgrade**. Hover over the button to see what is still missing. A Void Pack is the top tier.

## Colours

The station shows Neroland Core's shared palette: the sixteen dye colours plus Nero Alloy, Starsteel, Void Crystal and
Plasma Glass, and any finishes other Neroland mods add. Put any dye in the dye slot and press a swatch: the pack takes
that colour and one dye is used. **Clear** takes the colour off again for free.

The colour is part of the pack item. It shows on the item in your inventory and on your back (Minecraft 1.21.2 and
later draw worn packs). An undyed pack shows its tier's own colour.

## Modules

Press **Open** to open the docked pack's own screen, with its **Modules** tab. Fit and remove
[modules](Pack-Modules.md) there as you would with a pack in your hand. Most modules only run while a pack is worn, so
a docked pack's magnet and filters stay off.

A docked pack's **Battery Module** does charge, from power cells inside the pack and from NeroTech Induction Chargers
near the station. The station screen shows its charge.

## Automation

To hoppers, pipes and other mods' item handlers, the station is the docked pack's slots: what goes in lands in the
pack, and what comes out is taken from it. Locked slots are skipped. With no pack docked, nothing goes in or out. The
Neroland Core Configurator sets which sides take items in and let them out, as on a crate.

## Breaking it

A broken Pack Station keeps its docked pack, like a crate keeps its contents: place the station again and the pack is
still docked. The station item's tooltip names the docked pack. Materials and dye are only in the station while its
screen is open and go back to you when you close it.

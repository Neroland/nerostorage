# Pack Modules

Modules give a pack new tricks. Each pack has module slots, and modules work while the pack is worn in the
[back slot](Back-Slot.md). A pack in your hand or in a chest keeps its modules but does nothing with them. The Shielded
Lining also works while you carry the pack in your inventory, and a Battery Module also charges while its pack is docked
on a [Pack Station](Pack-Station.md).

![The NeroStorage gallery: the packs, with the pack modules in the row above them](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_06_packs_and_modules.png)

| Pack | Module slots |
|------|--------------|
| Satchel | 1 |
| Field Pack | 2 |
| Expedition Pack | 3 |
| Void Pack | 4 |

## Fitting modules

Open the pack and press **Mod** at the side of the screen to switch to the Modules tab. The top row holds the module
slots; hover over an empty one to see which modules it takes. Each NeroStorage module fits once per pack. Neroland
Core's Range and Speed Modules also fit, as many as you have slots for. Both strengthen the Magnet, and Range Modules
let the Uplink reach further.

Modules are stored on the pack item, so they come along when you drop, trade or upgrade the pack on the smithing
table. If a smaller pack ever has fewer slots than modules, the extra modules are handed back to you when you open it.

![The Modules tab with a Battery Module, a Magnet Module and a Range Module](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/gallery/nerostorage_gallery_14_pack_modules_screen.png)

## The modules

### Magnet Module

Pulls dropped items to you every half second.

- **Reach:** 4 blocks, plus 2 for each Core Range Module, up to the server's `magnetMaxRadius` (10 by default).
- **Rate:** 8 items per pull. Each Core Speed Module pulls 8 more (up to 32) and pulls more often.
- It skips items that cannot be picked up yet, items thrown for another player or dropped by another player, and items
  another mod has marked `PreventRemoteMovement`.
- Turn it on or off with the **Magnet** button in the Modules tab, or bind the **Toggle Pack Magnet** key (under the
  NeroStorage key category; unbound by default). A notice in the corner says which way it went.

### Pickup Filter Module

Items you pick up that match its list go straight into the pack instead of your inventory. When the pack is full,
they go to your inventory as usual and a notice says the pack is full.

In the Modules tab, click a list slot with an item to add it, or with an empty hand to clear the slot. The list has
nine entries. The buttons beside the tab switch between:

- **Allow** (only listed items go into the pack) and **Deny** (everything except listed items does).
- How an item matches: **Itm** (the same item), **Ex** (the same item with the same data, such as enchantments or a
  name), **Tag** (the items share a common tag, for example any ore) or **Mod** (the items come from the same mod).

### Void Filter Module

Destroys items you pick up that match its list. **Voided items are gone for good.** To keep that from going wrong:

- It matches only by the item (**Itm**) or the exact item (**Ex**), never by tag or mod.
- A named or enchanted item is voided only by an exact match.
- Packs, crates and bins are never voided, and cannot be listed.
- An empty list voids nothing.

Use it for things you never want, such as cobblestone while mining or rotten flesh. A notice tells you how many items
were destroyed.

### Refill Module

When the stack in your selected hotbar slot runs out (the last block placed, the last pearl thrown), the module
refills it from the pack: first with the exact same item, then, for tools, with another tool of the same kind. Locked
pack slots are never used.

### Compactor Module

Packs items in the pack into their compact form, using the crafting recipes vanilla and other mods provide: nine
nuggets into an ingot, nine ingots into a block, four of an item into its 2x2 block. It only uses a recipe that can be
undone (the compact item crafts back into the same items), so nothing is lost. Locked slots, named and enchanted items
are left alone. It runs shortly after the pack gains items, and every ten seconds.

### Battery Module

Holds Nero energy (500,000 NE by default) and once a second charges the energy items you hold, wear and carry, in your
inventory and in the pack. The module's bar and tooltip show its charge, and so does the Modules tab.

It fills up in three ways:

- **Power cells you carry.** Items in the item tag `nerostorage:battery_sources` give their energy to the battery and
  are never charged by it. With NeroPower installed its power cells are in the tag; a data pack can add more.
- **NeroTech Induction Chargers.** With NeroTech installed, a charger in reach fills the battery inside your worn pack.
- **Neroland chargers that charge items,** with the module on its own.

On a [Pack Station](Pack-Station.md) the battery fills from power cells inside the docked pack and from Induction
Chargers near the station. It does not charge other items there.

A tool you are using is left alone until it is below a quarter, so that charging does not interrupt your digging. Only
single items are charged, not stacks. Battery Modules never charge each other.

### Uplink Module

Sends the items you pick up straight into a NeroLogistics storage network. It needs NeroLogistics; without it the
module does nothing, and its tooltip says so.

- **Link it:** hold the module, sneak and use it on a block of your item network. The module remembers that block, and
  its tooltip shows where it is. Do it again on another block to change the link.
- **Reach:** 32 blocks from the linked block, plus 16 for each Core Range Module in the pack, in the same dimension.
  The linked place must be loaded, and you must be allowed to use the block there.
- **Order:** the Void Filter, the Pickup Filter and your [pouches](Pouches.md) get a picked-up item first. The uplink
  sends the rest. What the network does not take goes into your inventory as usual.
- **Uplink** in the Modules tab turns it on or off, and the tab shows the state of the link. **Snd** sends what is in
  the pack to the network at once. Locked slots stay as they are.

Packs, pouches, crates with contents, and named or enchanted items are never sent. A notice tells you when you are out
of range, when the network has no room or when the linked network is gone. It does not repeat for every item.

### Oxygen Reservoir Module

Needs [Nerospace](https://github.com/Neroland/nerospace/wiki) 2.22.0 or later. The pack stores air and shares it with
your space suit.

- **Filling:** while you wear the pack somewhere you can breathe, it fills by itself, in about a minute. That can be a
  planet with air, or a base with an oxygen supply. It does not fill under water.
- **Topping up:** where there is no air, it refills your suit whenever the suit is down by a twentieth or more. You need
  the full suit on.
- **How much:** 900 units, as much as a full suit without Life Support Tanks. The pack's tooltip shows what is left.

The air stays with the pack, so you can hand a filled one to someone else.

### Shielded Lining Module

Needs [NeroPower](https://github.com/Neroland/neropower/wiki) 0.14.0 or later. There, radioactive items such as fuel
irradiate whoever carries them, also from inside a pack, a [pouch](Pouches.md), or a crate or bin carried as an item. A
pack with this module keeps the radiation in, on your back or in your inventory. Radiation from anything else you carry
still reaches you, and so does radiation around you.

## Recipes

Most modules are crafted from four Nero Alloy ingots, two redstone and a core, and unlock in the recipe book once you
hold a Satchel:

| Module | Core |
|--------|------|
| Magnet Module | Two iron ingots and a lodestone |
| Pickup Filter Module | Two iron ingots and a hopper |
| Void Filter Module | Two Void Crystals and an obsidian |
| Refill Module | Two iron ingots and a dropper |
| Compactor Module | Two pistons and a crafting table |
| Battery Module | Two copper ingots and a block of redstone |
| Uplink Module | Two iron ingots and an ender pearl |

Two modules need a part from the mod they work with, and unlock once you hold that part. Without the mod they cannot be
made and are not listed in the creative tab.

| Module | Recipe |
|--------|--------|
| Oxygen Reservoir Module | Four Nero Alloy ingots, two redstone, two iron ingots and a Nerospace Life Support Tank |
| Shielded Lining Module | Four Nero Alloy ingots, two leather, any wool and two NeroPower Shielding Blocks or Shielding Glass |

Data packs can change those parts with the item tags `nerostorage:oxygen_tanks` and `nerostorage:radiation_shielding`.

## Server settings

In `config/nerostorage.properties`:

- `magnetEnabled` (default `true`): set to `false` to turn every Magnet Module off.
- `magnetMaxRadius` (default `10`, 1 to 16): the furthest a magnet reaches, however many Range Modules it has.
- `magnetScanInterval` (default `10` ticks, 2 to 100): how often a magnet without Speed Modules pulls.
- `batteryCapacity` (default `500000` NE): how much a Battery Module holds. A battery that holds more than a lowered
  value keeps its charge but takes no more.
- `batteryTransferPerTick` (default `1000` NE): how much a battery takes in, and gives out, per tick on average.
- `uplinkEnabled` (default `true`): set to `false` to turn every Uplink Module off.
- `uplinkRange` (default `32`): an uplink's reach in blocks without Range Modules.
- `oxygenReservoirCapacity` (default `900` units, 0 to 9000): how much air an Oxygen Reservoir holds. `0` turns the
  module off.

## Privacy

Modules and their lists are part of the pack item. Nothing about what a magnet pulled, a filter sorted or a Void
Filter destroyed is stored or logged, and the air in a reservoir belongs to the pack, not to you; the voided count is kept only long enough to show the notice.
An Uplink Module holds the position of the block it is linked to, as part of the item, and nothing about who linked it.

# Pack Modules

Modules give a pack new tricks. Each pack has module slots, and modules work while the pack is worn in the
[back slot](Back-Slot.md). A pack in your hand or in a chest keeps its modules but does nothing with them.

| Pack | Module slots |
|------|--------------|
| Satchel | 1 |
| Field Pack | 2 |
| Expedition Pack | 3 |
| Void Pack | 4 |

## Fitting modules

Open the pack and press **Mod** at the side of the screen to switch to the Modules tab. The top row holds the module
slots; hover over an empty one to see which modules it takes. Each NeroStorage module fits once per pack. Neroland
Core's Range and Speed Modules also fit, as many as you have slots for, and strengthen the Magnet.

Modules are stored on the pack item, so they come along when you drop, trade or upgrade the pack on the smithing
table. If a smaller pack ever has fewer slots than modules, the extra modules are handed back to you when you open it.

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

## Recipes

Every module is crafted from four Nero Alloy ingots, two redstone and its core, and unlocks in the recipe book once you
hold a Satchel:

| Module | Core |
|--------|------|
| Magnet Module | Two iron ingots and a lodestone |
| Pickup Filter Module | Two iron ingots and a hopper |
| Void Filter Module | Two Void Crystals and an obsidian |
| Refill Module | Two iron ingots and a dropper |
| Compactor Module | Two pistons and a crafting table |

## Server settings

In `config/nerostorage.properties`:

- `magnetEnabled` (default `true`): set to `false` to turn every Magnet Module off.
- `magnetMaxRadius` (default `10`, 1 to 16): the furthest a magnet reaches, however many Range Modules it has.
- `magnetScanInterval` (default `10` ticks, 2 to 100): how often a magnet without Speed Modules pulls.

## Privacy

Modules and their lists are part of the pack item. Nothing about what a magnet pulled, a filter sorted or a Void
Filter destroyed is stored or logged; the voided count is kept only long enough to show the notice.

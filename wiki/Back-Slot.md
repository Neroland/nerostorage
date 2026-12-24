# Back Slot

The back slot holds one [pack](Backpacks.md) on your back, so it does not take up a hotbar or inventory slot.

## Where it is

Open your inventory: the back slot sits just above the offhand slot, next to your player. An empty, locked back slot
shows a padlock; an empty, open one shows the outline of a pack. Hover over it to see which.

In creative mode, the back slot is on the Survival Inventory tab, to the right of the armour slots.

## Unlocking it

By default the back slot is locked. Craft a **Pack Harness** (string, leather and an iron ingot) and use it: the
harness is used up and your back slot opens for good. On a server that sets `backSlotRequiresHarness=false`, the back
slot is always open and a harness has nothing to do.

## Wearing a pack

- Sneak and use a pack in your hand to put it on your back, or move it into the back slot in your inventory.
- Press **Open Pack** (B by default; change it under Controls, in the NeroStorage category) to open the worn pack.
- Only packs go in the back slot, one at a time.

## Keeping your pack

The worn pack is saved with you, like your inventory: it stays when you log out and back in, travel to another
dimension or come back from the End.

When you die, the worn pack drops as one item with everything inside it, where your other items drop. It stays on
your back instead when:

- the world keeps inventories (`keepInventory`), or
- the server sets `keepPackOnDeath=true`.

### Finding a lost pack

When your worn pack drops on death, NeroStorage keeps a **lost-pack marker** for you: where it fell and when. Any map
mod that shows Neroland Core's map layers (NeroMaps, for one) draws it on the **Lost packs** layer, for you alone, and
the [NeroLink app](Companion-App.md) lists it. The dropped pack does not despawn after five minutes like other items; it
waits for you.

The marker goes as soon as anyone picks the pack up, after `lostPackRetentionDays` (7 days by default, 1 to 30), and
when your data is erased. You keep at most eight markers; a ninth replaces the oldest.

## Server settings

These live in `config/nerostorage.properties` and are set by the server:

| Setting | Default | What it does |
|---------|---------|--------------|
| `backSlotRequiresHarness` | `true` | The back slot stays locked until the player uses a Pack Harness. Set to `false` to open it for everyone. |
| `keepPackOnDeath` | `false` | The worn pack stays on the player's back when they die. |
| `lostPackRetentionDays` | `7` | Days a lost-pack marker is kept (1 to 30). |

## Your data

Whether your back slot is unlocked, and the pack you wear, are kept in your own player save, like your inventory.
NeroStorage keeps no separate record of them. Your lost-pack markers (dimension, position and time) are kept by the
server until they are cleared as above. Exporting your data through Neroland Core shows all of this; erasing it locks
your back slot again and deletes your markers (the pack itself is an item and stays where it is).

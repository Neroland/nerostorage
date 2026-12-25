# Freight Crates

Freight Crates are the everyday storage block of NeroStorage. They come in three tiers:

| Crate | Slots | Made from |
|-------|-------|-----------|
| Freight Crate | 27 (3 rows) | Iron ingots, planks and a chest |
| Reinforced Freight Crate | 54 (6 rows) | A Freight Crate and a Reinforced Crate Kit |
| Heavy Freight Crate | 81 (9 rows) | A Reinforced Freight Crate and a Heavy Crate Kit |

Every crate opens the [storage screen](Storage-Screen.md), with search, sorting, slot locks and quick stack.

## Crate kits

A kit upgrades a crate where it stands. Use the kit on the crate:

- **Reinforced Crate Kit** (iron ingots and Nero Alloy ingots): Freight Crate to Reinforced Freight Crate.
- **Heavy Crate Kit** (Starsteel ingots and Nero Alloy plates): Reinforced Freight Crate to Heavy Freight Crate.

The contents, slot locks and side settings stay in place. The kit is used up. You cannot use a kit on ground you are
not allowed to build on.

## Breaking a crate

A broken crate keeps everything inside it: the dropped crate carries its contents, and its tooltip says how many items
in how many stacks it holds. Place it again and everything is back where it was, including locked slots.

To stop crates being packed inside crates, a filled crate or bin cannot be put into another crate or bin. An empty
one can. Data packs can add more items to this rule with the item tag `nerostorage:no_nesting`.

## Hoppers, pipes and automation

Crates work with hoppers, pipes and other mods' item transport on NeoForge, Forge and Fabric. Automation never puts
items into or takes them out of a locked slot.

Use Neroland Core's **Configurator** on a crate to choose, face by face, whether automation may insert, extract or
both. A crate starts with every face open both ways.

A [Bin Linker](Bin-Linker.md) joins touching crates and bins, so new items go where that item already is.

## Protected ground

On claimed ground, only players the claim allows can open a crate.

# Quartermaster's Store

With **NeroColonies** 1.0.0 or later installed, a colony can build a **Quartermaster's Store**: a storehouse that adds
room to colony storage, trains Quartermasters, and stands ready with empty NeroStorage crates and bins for you to fill.

![The three levels of the Quartermaster's Store with the roof and front walls cut away](https://raw.githubusercontent.com/Neroland/nerostorage/main/art/wiki/quartermasters_store.png)

The building is data only. NeroStorage does not need NeroColonies, and without it nothing changes: no block, recipe or
item of NeroStorage is locked behind the building.

## How the colony builds it

The Quartermaster's Store is a mod building, so the colony builds it only from supplied materials and only once its
whole bill is in colony storage at the same time. It never holds up the colony's own buildings. It is upgraded in
place, and an upgrade keeps every crate, bin and box where it stands. A colony has one store.

| Level | Stage | Footprint | What it holds | Trades |
| --- | --- | --- | --- | --- |
| Quartermaster's Store I | Settled | 9 x 7 | A Colony Depot, two Freight Crates and two Small Bulk Bins | Quartermaster |
| Quartermaster's Store II | Growing | 11 x 9 | Adds a Storage Crate, two Freight Crates and two Bulk Bins | Quartermaster, Hauler |
| Quartermaster's Store III | Growing | 13 x 11 | Adds two Storage Crates, four Freight Crates, two Large Bulk Bins and a Pack Station | Quartermaster, Hauler |

The walls, roof and floor are Neroland Core metal blocks with Plasma Glass windows, lit by Void Crystal so no mob
spawns inside. The loading door is three blocks wide.

### What each level costs

| Level | Bill |
| --- | --- |
| I | 65 Nero Alloy Blocks, 23 Starsteel Blocks, 7 Plasma Glass Blocks, 2 Freight Crates, 2 Small Bulk Bins, a Colony Depot and a Void Crystal Block |
| II | 103 Nero Alloy Blocks, 27 Starsteel Blocks, 10 Plasma Glass Blocks, 2 Void Crystal Blocks, 2 Bulk Bins, 2 Freight Crates and a Storage Crate |
| III | 147 Nero Alloy Blocks, 30 Starsteel Blocks, 13 Plasma Glass Blocks, 5 Void Crystal Blocks, 4 Freight Crates, 2 Storage Crates, 2 Large Bulk Bins and a Pack Station |

An upgrade pays only for the crates, bins and boxes it adds; the ones already standing are kept.

## How it works

- **The colony's boxes** (the Colony Depot and the Storage Crates) add room to colony storage, as they would anywhere
  in the claim. The Quartermaster keeps that storage tidy.
- **The Freight Crates and Bulk Bins are yours.** They stand empty, and the colony neither fills them nor counts what
  is in them. Use them like any [Freight Crate](Freight-Crates.md) or [Bulk Bin](Bulk-Bins.md): upgrade a crate with a
  kit, or give a bin Capacity Modules.
- **The Pack Station** at level III works like any other [Pack Station](Pack-Station.md).

## Things to know

- **Supply empty crates and bins.** They are building materials here. A crate or bin item with something still inside
  is used up as a material, and what it held is lost.
- **Nothing about players is stored.** The building is ordinary blocks.

## In the gallery

`/nerostorage gallery` is unchanged. NeroColonies' own gallery shows the Quartermaster's Store in its mod-building
district.

## For pack makers

The blueprints live in `data/nerostorage/nerocolonies/blueprints/` (`quartermasters_store_1` to `_3`) and are generated
by `tools/gen_colony_blueprints.py` in the
[NeroStorage repository](https://github.com/Neroland/nerostorage/blob/main/tools/gen_colony_blueprints.py). A datapack
can override them like any other data file.

## See also

- [Freight Crates](Freight-Crates.md)
- [Bulk Bins](Bulk-Bins.md)
- [Pack Station](Pack-Station.md)

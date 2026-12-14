# NeroStorage

NeroStorage is the storage and backpack mod of the Neroland mod family, built on Neroland Core.

Version 0.0.2-alpha.1 adds the storage core: crates, bins and the screen they share. Field packs, the Pack Station and
the extra upgrades arrive in later versions, and each one gets its own page here.

## Pages

- [Freight Crates](Freight-Crates.md): three tiers of crate and the kits that upgrade them.
- [Bulk Bins](Bulk-Bins.md): large amounts of one item, shown on the front, with Capacity Modules.
- [Storage Screen](Storage-Screen.md): search, sorting, slot locks and quick stack.
- [Gallery](Gallery.md): every NeroStorage block in a creative world, for server owners and pack makers.

## Requirements

- Minecraft 1.20 to 26.4 on NeoForge (1.20.2 and later), Forge (all but 1.20.5) or Fabric with Fabric API.
- Neroland Core 1.35.1 or later.

## Configuration

`config/nerostorage.properties` holds one setting so far:

- `telemetryEnabled` (default `true`): anonymous crash reports about NeroStorage's own errors. Set it to `false` to
  opt out. It is your own setting; a server cannot change it.

## Privacy

NeroStorage stores nothing about players. Crates and bins hold items and their settings, never who placed or used
them.
